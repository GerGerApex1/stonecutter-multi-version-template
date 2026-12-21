package com.example.modtemplate.util

import java.lang.reflect.Method
import java.util.logging.Level
import java.util.logging.Logger

/**
 * Lightweight JVM 8+ logger facade supporting SLF4J-style "{}" placeholders across
 * all Minecraft versions (SLF4J on 1.18+, Log4j2 on 1.8.9-1.17.1, JUL fallback).
 */
class ModLogger private constructor(private val backend: Backend) {
	fun info(message: String, vararg args: Any?) {
		backend.info(format(message, args), extractThrowable(args))
	}

	fun warn(message: String, vararg args: Any?) {
		backend.warn(format(message, args), extractThrowable(args))
	}

	fun error(message: String, vararg args: Any?) {
		backend.error(format(message, args), extractThrowable(args))
	}

	fun debug(message: String, vararg args: Any?) {
		backend.debug(format(message, args), extractThrowable(args))
	}

	companion object {
		@JvmStatic
		fun getLogger(name: String): ModLogger {
			tryCreateSlf4j(name)?.let { return ModLogger(it) }
			tryCreateLog4j(name)?.let { return ModLogger(it) }
			return ModLogger(JulBackend(Logger.getLogger(name)))
		}

		private fun format(template: String, args: Array<out Any?>): String {
			if (args.isEmpty()) return template
			val sb = StringBuilder(template.length + 32)
			var argIndex = 0
			var cursor = 0
			val limit = if (args.last() is Throwable && countPlaceholders(template) < args.size) {
				args.size - 1
			} else {
				args.size
			}
			while (cursor < template.length) {
				val idx = template.indexOf("{}", cursor)
				if (idx < 0 || argIndex >= limit) {
					sb.append(template.substring(cursor))
					break
				}
				sb.append(template, cursor, idx)
				sb.append(args[argIndex++])
				cursor = idx + 2
			}
			return sb.toString()
		}

		private fun countPlaceholders(template: String): Int {
			var count = 0
			var idx = 0
			while (true) {
				idx = template.indexOf("{}", idx)
				if (idx < 0) return count
				count++
				idx += 2
			}
		}

		private fun extractThrowable(args: Array<out Any?>): Throwable? =
			args.lastOrNull() as? Throwable

		private fun tryCreateSlf4j(name: String): Backend? =
			tryCreateReflective(name, "org.slf4j.LoggerFactory", "org.slf4j.Logger")

		private fun tryCreateLog4j(name: String): Backend? =
			tryCreateReflective(name, "org.apache.logging.log4j.LogManager", "org.apache.logging.log4j.Logger")

		private fun tryCreateReflective(name: String, factoryClassName: String, loggerClassName: String): Backend? {
			return try {
				val factory = Class.forName(factoryClassName)
				val logger = factory.getMethod("getLogger", String::class.java).invoke(null, name)
				val loggerClass = Class.forName(loggerClassName)
				ReflectiveBackend(
					target = logger,
					info = loggerClass.getMethod("info", String::class.java),
					infoT = loggerClass.getMethod("info", String::class.java, Throwable::class.java),
					warn = loggerClass.getMethod("warn", String::class.java),
					warnT = loggerClass.getMethod("warn", String::class.java, Throwable::class.java),
					error = loggerClass.getMethod("error", String::class.java),
					errorT = loggerClass.getMethod("error", String::class.java, Throwable::class.java),
					debug = loggerClass.getMethod("debug", String::class.java),
					debugT = loggerClass.getMethod("debug", String::class.java, Throwable::class.java)
				)
			} catch (_: Throwable) {
				null
			}
		}
	}

	private interface Backend {
		fun info(msg: String, t: Throwable?)
		fun warn(msg: String, t: Throwable?)
		fun error(msg: String, t: Throwable?)
		fun debug(msg: String, t: Throwable?)
	}

	private class ReflectiveBackend(
		private val target: Any,
		private val info: Method,
		private val infoT: Method,
		private val warn: Method,
		private val warnT: Method,
		private val error: Method,
		private val errorT: Method,
		private val debug: Method,
		private val debugT: Method
	) : Backend {
		override fun info(msg: String, t: Throwable?) = invoke(info, infoT, msg, t)
		override fun warn(msg: String, t: Throwable?) = invoke(warn, warnT, msg, t)
		override fun error(msg: String, t: Throwable?) = invoke(error, errorT, msg, t)
		override fun debug(msg: String, t: Throwable?) = invoke(debug, debugT, msg, t)

		private fun invoke(plain: Method, withThrowable: Method, msg: String, t: Throwable?) {
			try {
				if (t != null) {
					withThrowable.invoke(target, msg, t)
				} else {
					plain.invoke(target, msg)
				}
			} catch (_: Throwable) {
			}
		}
	}

	private class JulBackend(private val logger: Logger) : Backend {
		override fun info(msg: String, t: Throwable?) = logger.log(Level.INFO, msg, t)
		override fun warn(msg: String, t: Throwable?) = logger.log(Level.WARNING, msg, t)
		override fun error(msg: String, t: Throwable?) = logger.log(Level.SEVERE, msg, t)
		override fun debug(msg: String, t: Throwable?) = logger.log(Level.FINE, msg, t)
	}
}
