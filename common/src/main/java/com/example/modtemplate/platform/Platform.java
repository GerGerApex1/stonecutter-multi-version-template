package com.example.modtemplate.platform;

import java.nio.file.Path;

public interface Platform {
	/**
	 * Checks if a mod with the given id is loaded.
	 */
	boolean isModLoaded(String modId);

	/**
	 * Checks if the game is currently running in a development environment.
	 */
	boolean isDevelopmentEnvironment();

	/**
	 * Returns true when running on a physical Minecraft client distribution.
	 */
	boolean isClientEnvironment();

	/**
	 * Gets the name of the environment type as a string.
	 */
	default String getEnvironmentName() {
		return isDevelopmentEnvironment() ? "development" : "production";
	}

	/**
	 * Gets the game root directory as a Path.
	 */
	Path getGameDirectory();

	/**
	 * Gets the loader "config" directory as a Path.
	 */
	Path getConfigDirectory();

	/**
	 * Gets the port of the active Minecraft server (or 25565 when unavailable).
	 */
	int getServerPort();

	/**
	 * Gets the bound address of the active Minecraft server.
	 */
	String getLocalAddress();

	/**
	 * Gets the active mod loader platform.
	 */
	ModLoader getPlatformName();

	enum ModLoader {
		FABRIC,
		NEOFORGE,
		FORGE
	}
}
