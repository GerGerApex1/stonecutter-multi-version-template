package com.example.modtemplate.config

import com.example.modtemplate.config.annotation.Comment
import com.fasterxml.jackson.databind.DeserializationFeature
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory
import java.io.BufferedReader
import java.io.ByteArrayInputStream
import java.io.IOException
import java.io.InputStreamReader
import java.lang.reflect.Modifier
import java.nio.charset.StandardCharsets
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption

class YamlHandler {
	private val yamlMapper: ObjectMapper = ObjectMapper(YAMLFactory.builder().build())
		.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
		.findAndRegisterModules()

	@Throws(IOException::class)
	fun <T> readFromYaml(filePath: Path, clazz: Class<T>): T? {
		Files.newBufferedReader(filePath, StandardCharsets.UTF_8).use { reader ->
			return yamlMapper.readValue(reader, clazz)
		}
	}

	@Throws(IOException::class)
	fun <T> readFromYamlBytes(yamlBytes: ByteArray, clazz: Class<T>): T? {
		BufferedReader(InputStreamReader(ByteArrayInputStream(yamlBytes), StandardCharsets.UTF_8)).use { reader ->
			return yamlMapper.readValue(reader, clazz)
		}
	}

	@Throws(IOException::class)
	fun <T : Any> writeToYaml(filePath: Path, value: T) {
		val bytes = renderToYamlBytes(value)
		writeBytesAtomically(filePath, bytes)
	}

	@Throws(IOException::class)
	fun <T : Any> renderToYamlBytes(value: T): ByteArray {
		val commentsByPath = LinkedHashMap<String, String>()
		collectComments(value, "", commentsByPath)

		val yamlString = yamlMapper.writerWithDefaultPrettyPrinter().writeValueAsString(value)
		val yamlWithComments = insertCommentsIntoYaml(yamlString, commentsByPath)
		return yamlWithComments.toByteArray(StandardCharsets.UTF_8)
	}

	companion object {
		@JvmStatic
		@Throws(IOException::class)
		fun writeBytesAtomically(targetPath: Path, bytes: ByteArray) {
			val absoluteTarget = targetPath.toAbsolutePath()
			val parent = absoluteTarget.parent
			if (parent != null) {
				Files.createDirectories(parent)
			}
			val prefix = "${absoluteTarget.fileName}."
			val stagedFile = if (parent != null) {
				Files.createTempFile(parent, prefix, ".tmp")
			} else {
				Files.createTempFile(prefix, ".tmp")
			}
			var moved = false
			try {
				Files.write(stagedFile, bytes)
				try {
					Files.move(stagedFile, absoluteTarget, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
				} catch (_: AtomicMoveNotSupportedException) {
					Files.move(stagedFile, absoluteTarget, StandardCopyOption.REPLACE_EXISTING)
				}
				moved = true
			} finally {
				if (!moved) {
					try {
						Files.deleteIfExists(stagedFile)
					} catch (_: IOException) {
					}
				}
			}
		}

		private fun collectComments(obj: Any?, prefix: String, out: MutableMap<String, String>) {
			if (obj == null) return
			val cls = obj.javaClass
			if (isSimpleValue(cls)
				|| cls.isArray
				|| Collection::class.java.isAssignableFrom(cls)
				|| Map::class.java.isAssignableFrom(cls)
				|| cls.name.startsWith("java.")
				|| cls.name.startsWith("kotlin.")
			) {
				return
			}

			cls.getAnnotation(Comment::class.java)?.let { typeComment ->
				val key = prefix.ifEmpty { cls.simpleName.lowercase() }
				out.putIfAbsent(key, typeComment.value)
			}

			for (field in cls.declaredFields) {
				if (Modifier.isStatic(field.modifiers) || field.isSynthetic) continue
				field.isAccessible = true
				val name = field.name
				val path = if (prefix.isEmpty()) name else "$prefix.$name"
				field.getAnnotation(Comment::class.java)?.let { comment ->
					out.putIfAbsent(path, comment.value)
				}

				val child = try {
					field.get(obj)
				} catch (_: IllegalAccessException) {
					null
				}
				if (child != null && !isSimpleValue(child.javaClass)) {
					collectComments(child, path, out)
				}
			}
		}

		private fun isSimpleValue(cls: Class<*>): Boolean =
			cls.isPrimitive
				|| Number::class.java.isAssignableFrom(cls)
				|| CharSequence::class.java.isAssignableFrom(cls)
				|| Boolean::class.javaObjectType.isAssignableFrom(cls)
				|| cls.isEnum

		private fun insertCommentsIntoYaml(yaml: String, commentsByPath: Map<String, String>): String {
			val entries = commentsByPath.entries.sortedByDescending { it.key.length }
			val mutable = yaml.split(Regex("\\r?\\n")).toMutableList()

			for ((path, commentText) in entries) {
				val parts = path.split(".")
				val lastKey = parts.last()
				val expectedIndent = maxOf(0, parts.size - 1) * 2
				val indent = " ".repeat(expectedIndent)

				for (i in mutable.indices) {
					val line = mutable[i]
					val stripped = line.trimStart(' ', '\t')
					if (stripped.startsWith("$lastKey:")) {
						val leading = line.indexOfFirst { it != ' ' }.let { if (it < 0) line.length else it }
						if (leading == expectedIndent) {
							val commentLines = commentText.split(Regex("\\r?\\n")).map { "$indent# $it" }
							mutable.addAll(i, commentLines)
							break
						}
					}
				}
			}

			return mutable.joinToString("\n")
		}
	}
}
