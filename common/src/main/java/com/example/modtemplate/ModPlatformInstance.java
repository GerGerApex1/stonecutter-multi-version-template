package com.example.modtemplate;

import com.example.modtemplate.platform.Platform;

public final class ModPlatformInstance {
	private static volatile Platform platform;

	private ModPlatformInstance() {
	}

	public static void setPlatform(Platform instance) {
		platform = instance;
	}

	public static Platform xplat() {
		Platform current = platform;
		if (current == null) {
			throw new IllegalStateException("Platform has not been initialized yet!");
		}
		return current;
	}

	public static boolean isInitialized() {
		return platform != null;
	}

	public static void onInitialize() {
		ModTemplate.init();
	}

	public static void onInitializeClient() {
		ModTemplate.initClient();
	}
}
