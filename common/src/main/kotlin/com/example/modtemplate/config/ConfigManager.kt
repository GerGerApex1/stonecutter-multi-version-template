package com.example.modtemplate.config

import com.example.modtemplate.Constants
import com.example.modtemplate.ModPlatformInstance
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path

class ConfigManager {
	private val yamlHandler = YamlHandler()

	val configFile: Path = ModPlatformInstance.xplat()
		.getConfigDirectory()
		.resolve(Constants.CONFIG_DIR)
		.resolve(Constants.CONFIG_FILE_NAME)

	@Volatile
	var config: ModConfig = ModConfig()
		private set

	@Volatile
	var isFirstTime: Boolean = false
		private set

	init {
		loadOrInitialize()
	}

	@Synchronized
	private fun loadOrInitialize() {
		if (!Files.exists(configFile)) {
			isFirstTime = true
			config = ModConfig()
			save()
			Constants.LOG.info("Created default configuration at {}", configFile)
			return
		}
		reload()
	}

	@Synchronized
	fun reload(): Boolean {
		return try {
			config = yamlHandler.readFromYaml(configFile, ModConfig::class.java) ?: ModConfig()
			save()
			true
		} catch (e: IOException) {
			Constants.LOG.error("Failed to load configuration from {}", configFile, e)
			false
		}
	}

	@Synchronized
	fun save() {
		try {
			yamlHandler.writeToYaml(configFile, config)
		} catch (e: IOException) {
			Constants.LOG.error("Failed to save configuration to {}", configFile, e)
		}
	}
}
