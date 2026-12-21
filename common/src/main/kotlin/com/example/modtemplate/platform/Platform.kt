package com.example.modtemplate.platform

import java.nio.file.Path

interface Platform {
	/**
	 * Checks if a mod with the given id is loaded.
	 */
	fun isModLoaded(modId: String): Boolean

	/**
	 * Checks if the game is currently running in a development environment.
	 */
	fun isDevelopmentEnvironment(): Boolean

	/**
	 * Returns true when running on a physical Minecraft client distribution.
	 */
	fun isClientEnvironment(): Boolean

	/**
	 * Gets the name of the environment type as a string.
	 */
	fun getEnvironmentName(): String =
		if (isDevelopmentEnvironment()) "development" else "production"

	/**
	 * Gets the game root directory as a Path.
	 */
	fun getGameDirectory(): Path

	/**
	 * Gets the loader "config" directory as a Path.
	 */
	fun getConfigDirectory(): Path

	/**
	 * Gets the port of the active Minecraft server (or 25565 when unavailable).
	 */
	fun getServerPort(): Int

	/**
	 * Gets the bound address of the active Minecraft server.
	 */
	fun getLocalAddress(): String

	/**
	 * Gets the active mod loader platform.
	 */
	fun getPlatformName(): ModLoader

	enum class ModLoader {
		FABRIC,
		NEOFORGE,
		FORGE
	}
}
