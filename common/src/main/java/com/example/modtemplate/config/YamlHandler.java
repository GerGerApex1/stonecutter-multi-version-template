package com.example.modtemplate.config;

import com.example.modtemplate.config.annotation.Comment;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;

public class YamlHandler {
	private final ObjectMapper yamlMapper;

	public YamlHandler() {
		YAMLFactory yamlFactory = YAMLFactory.builder().build();
		this.yamlMapper = new ObjectMapper(yamlFactory)
			.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
			.findAndRegisterModules();
	}

	public <T> T readFromYaml(Path filePath, Class<T> clazz) throws IOException {
		try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
			return yamlMapper.readValue(reader, clazz);
		}
	}

	public <T> T readFromYamlBytes(byte[] yamlBytes, Class<T> clazz) throws IOException {
		try (BufferedReader reader = new BufferedReader(
			new InputStreamReader(new ByteArrayInputStream(yamlBytes), StandardCharsets.UTF_8)
		)) {
			return yamlMapper.readValue(reader, clazz);
		}
	}

	public <T> void writeToYaml(Path filePath, T object) throws IOException {
		byte[] bytes = renderToYamlBytes(object);
		writeBytesAtomically(filePath, bytes);
	}

	public static void writeBytesAtomically(Path targetPath, byte[] bytes) throws IOException {
		Path absoluteTarget = targetPath.toAbsolutePath();
		Path parent = absoluteTarget.getParent();
		if (parent != null) {
			Files.createDirectories(parent);
		}
		String prefix = absoluteTarget.getFileName().toString() + ".";
		Path stagedFile = (parent != null)
			? Files.createTempFile(parent, prefix, ".tmp")
			: Files.createTempFile(prefix, ".tmp");
		boolean moved = false;
		try {
			Files.write(stagedFile, bytes);
			try {
				Files.move(stagedFile, absoluteTarget, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
			} catch (AtomicMoveNotSupportedException e) {
				Files.move(stagedFile, absoluteTarget, StandardCopyOption.REPLACE_EXISTING);
			}
			moved = true;
		} finally {
			if (!moved) {
				try {
					Files.deleteIfExists(stagedFile);
				} catch (IOException ignored) {
				}
			}
		}
	}

	public <T> byte[] renderToYamlBytes(T object) throws IOException {
		Map<String, String> commentsByPath = new LinkedHashMap<>();
		collectComments(object, "", commentsByPath);

		String yamlString = yamlMapper.writerWithDefaultPrettyPrinter().writeValueAsString(object);
		String yamlWithComments = insertCommentsIntoYaml(yamlString, commentsByPath);
		return yamlWithComments.getBytes(StandardCharsets.UTF_8);
	}

	private static void collectComments(Object obj, String prefix, Map<String, String> out) {
		if (obj == null) {
			return;
		}
		Class<?> cls = obj.getClass();
		if (isSimpleValue(cls)
			|| cls.isArray()
			|| Collection.class.isAssignableFrom(cls)
			|| Map.class.isAssignableFrom(cls)
			|| cls.getName().startsWith("java.")) {
			return;
		}

		Comment typeComment = cls.getAnnotation(Comment.class);
		if (typeComment != null) {
			String key = prefix.isEmpty() ? cls.getSimpleName().toLowerCase() : prefix;
			out.putIfAbsent(key, typeComment.value());
		}

		for (Field field : cls.getDeclaredFields()) {
			if (Modifier.isStatic(field.getModifiers()) || field.isSynthetic()) {
				continue;
			}
			field.setAccessible(true);
			String name = field.getName();
			String path = prefix.isEmpty() ? name : prefix + "." + name;
			Comment comment = field.getAnnotation(Comment.class);
			if (comment != null) {
				out.putIfAbsent(path, comment.value());
			}

			Object child = null;
			try {
				child = field.get(obj);
			} catch (IllegalAccessException ignored) {
			}

			if (child != null && !isSimpleValue(child.getClass())) {
				collectComments(child, path, out);
			}
		}
	}

	private static boolean isSimpleValue(Class<?> cls) {
		return cls.isPrimitive()
			|| Number.class.isAssignableFrom(cls)
			|| CharSequence.class.isAssignableFrom(cls)
			|| Boolean.class.isAssignableFrom(cls)
			|| cls.isEnum();
	}

	private static String insertCommentsIntoYaml(String yaml, Map<String, String> commentsByPath) {
		List<Entry<String, String>> entries = new ArrayList<>(commentsByPath.entrySet());
		entries.sort(Comparator.comparingInt(e -> -e.getKey().length()));

		List<String> mutable = splitLines(yaml);

		for (Entry<String, String> entry : entries) {
			String path = entry.getKey();
			String commentText = entry.getValue();
			String[] parts = path.split("\\.");
			String lastKey = parts[parts.length - 1];
			int expectedIndent = Math.max(0, parts.length - 1) * 2;

			for (int i = 0; i < mutable.size(); i++) {
				String line = mutable.get(i);
				String stripped = stripLeading(line);
				if (stripped.startsWith(lastKey + ":")) {
					int leading = countLeadingSpaces(line);
					if (leading == expectedIndent) {
						List<String> commentLines = Arrays.stream(splitLines(commentText).toArray(new String[0]))
							.map(cl -> repeat(" ", expectedIndent) + "# " + cl)
							.collect(Collectors.toList());
						mutable.addAll(i, commentLines);
						break;
					}
				}
			}
		}

		return String.join("\n", mutable);
	}

	private static List<String> splitLines(String text) {
		return new ArrayList<>(Arrays.asList(text.split("\r?\n", -1)));
	}

	private static String stripLeading(String text) {
		int i = 0;
		int len = text.length();
		while (i < len) {
			char c = text.charAt(i);
			if (c == ' ' || c == '\t') {
				i++;
			} else {
				break;
			}
		}
		return text.substring(i);
	}

	private static int countLeadingSpaces(String text) {
		int i = 0;
		int len = text.length();
		while (i < len && text.charAt(i) == ' ') {
			i++;
		}
		return i;
	}

	private static String repeat(String str, int count) {
		if (count <= 0) {
			return "";
		}
		StringBuilder sb = new StringBuilder(str.length() * count);
		for (int i = 0; i < count; i++) {
			sb.append(str);
		}
		return sb.toString();
	}
}
