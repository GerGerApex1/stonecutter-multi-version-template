package com.example.modtemplate.util;

import java.lang.reflect.Method;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Lightweight Java 8+ logger facade supporting SLF4J-style "{}" placeholders across
 * all Minecraft versions (SLF4J on 1.18+, Log4j2 on 1.8.9-1.17.1, JUL fallback).
 */
public final class ModLogger {
	private final Backend backend;

	private ModLogger(Backend backend) {
		this.backend = backend;
	}

	public static ModLogger getLogger(String name) {
		Backend slf4j = tryCreateSlf4j(name);
		if (slf4j != null) {
			return new ModLogger(slf4j);
		}
		Backend log4j = tryCreateLog4j(name);
		if (log4j != null) {
			return new ModLogger(log4j);
		}
		return new ModLogger(new JulBackend(Logger.getLogger(name)));
	}

	public void info(String message, Object... args) {
		backend.info(format(message, args), extractThrowable(args));
	}

	public void warn(String message, Object... args) {
		backend.warn(format(message, args), extractThrowable(args));
	}

	public void error(String message, Object... args) {
		backend.error(format(message, args), extractThrowable(args));
	}

	public void debug(String message, Object... args) {
		backend.debug(format(message, args), extractThrowable(args));
	}

	private static String format(String template, Object... args) {
		if (template == null || args == null || args.length == 0) {
			return template;
		}
		StringBuilder sb = new StringBuilder(template.length() + 32);
		int argIndex = 0;
		int cursor = 0;
		int limit = args.length;
		if (args[args.length - 1] instanceof Throwable && countPlaceholders(template) < args.length) {
			limit = args.length - 1;
		}
		while (cursor < template.length()) {
			int idx = template.indexOf("{}", cursor);
			if (idx < 0 || argIndex >= limit) {
				sb.append(template.substring(cursor));
				break;
			}
			sb.append(template, cursor, idx);
			sb.append(args[argIndex++]);
			cursor = idx + 2;
		}
		return sb.toString();
	}

	private static int countPlaceholders(String template) {
		int count = 0;
		int idx = 0;
		while ((idx = template.indexOf("{}", idx)) >= 0) {
			count++;
			idx += 2;
		}
		return count;
	}

	private static Throwable extractThrowable(Object... args) {
		if (args == null || args.length == 0) {
			return null;
		}
		Object last = args[args.length - 1];
		return (last instanceof Throwable) ? (Throwable) last : null;
	}

	private static Backend tryCreateSlf4j(String name) {
		try {
			Class<?> factory = Class.forName("org.slf4j.LoggerFactory");
			Object logger = factory.getMethod("getLogger", String.class).invoke(null, name);
			Class<?> loggerClass = Class.forName("org.slf4j.Logger");
			return new ReflectiveBackend(
				logger,
				loggerClass.getMethod("info", String.class),
				loggerClass.getMethod("info", String.class, Throwable.class),
				loggerClass.getMethod("warn", String.class),
				loggerClass.getMethod("warn", String.class, Throwable.class),
				loggerClass.getMethod("error", String.class),
				loggerClass.getMethod("error", String.class, Throwable.class),
				loggerClass.getMethod("debug", String.class),
				loggerClass.getMethod("debug", String.class, Throwable.class)
			);
		} catch (Throwable ignored) {
			return null;
		}
	}

	private static Backend tryCreateLog4j(String name) {
		try {
			Class<?> manager = Class.forName("org.apache.logging.log4j.LogManager");
			Object logger = manager.getMethod("getLogger", String.class).invoke(null, name);
			Class<?> loggerClass = Class.forName("org.apache.logging.log4j.Logger");
			return new ReflectiveBackend(
				logger,
				loggerClass.getMethod("info", String.class),
				loggerClass.getMethod("info", String.class, Throwable.class),
				loggerClass.getMethod("warn", String.class),
				loggerClass.getMethod("warn", String.class, Throwable.class),
				loggerClass.getMethod("error", String.class),
				loggerClass.getMethod("error", String.class, Throwable.class),
				loggerClass.getMethod("debug", String.class),
				loggerClass.getMethod("debug", String.class, Throwable.class)
			);
		} catch (Throwable ignored) {
			return null;
		}
	}

	private interface Backend {
		void info(String msg, Throwable t);
		void warn(String msg, Throwable t);
		void error(String msg, Throwable t);
		void debug(String msg, Throwable t);
	}

	private static final class ReflectiveBackend implements Backend {
		private final Object target;
		private final Method info;
		private final Method infoT;
		private final Method warn;
		private final Method warnT;
		private final Method error;
		private final Method errorT;
		private final Method debug;
		private final Method debugT;

		private ReflectiveBackend(
			Object target,
			Method info, Method infoT,
			Method warn, Method warnT,
			Method error, Method errorT,
			Method debug, Method debugT
		) {
			this.target = target;
			this.info = info;
			this.infoT = infoT;
			this.warn = warn;
			this.warnT = warnT;
			this.error = error;
			this.errorT = errorT;
			this.debug = debug;
			this.debugT = debugT;
		}

		@Override
		public void info(String msg, Throwable t) {
			invoke(info, infoT, msg, t);
		}

		@Override
		public void warn(String msg, Throwable t) {
			invoke(warn, warnT, msg, t);
		}

		@Override
		public void error(String msg, Throwable t) {
			invoke(error, errorT, msg, t);
		}

		@Override
		public void debug(String msg, Throwable t) {
			invoke(debug, debugT, msg, t);
		}

		private void invoke(Method plain, Method withThrowable, String msg, Throwable t) {
			try {
				if (t != null) {
					withThrowable.invoke(target, msg, t);
				} else {
					plain.invoke(target, msg);
				}
			} catch (Throwable ignored) {
			}
		}
	}

	private static final class JulBackend implements Backend {
		private final Logger logger;

		private JulBackend(Logger logger) {
			this.logger = logger;
		}

		@Override
		public void info(String msg, Throwable t) {
			logger.log(Level.INFO, msg, t);
		}

		@Override
		public void warn(String msg, Throwable t) {
			logger.log(Level.WARNING, msg, t);
		}

		@Override
		public void error(String msg, Throwable t) {
			logger.log(Level.SEVERE, msg, t);
		}

		@Override
		public void debug(String msg, Throwable t) {
			logger.log(Level.FINE, msg, t);
		}
	}
}
