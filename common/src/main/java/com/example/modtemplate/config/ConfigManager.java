package com.example.modtemplate.config;

import com.example.modtemplate.Constants;
import com.example.modtemplate.ModPlatformInstance;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ConfigManager {
	private final YamlHandler yamlHandler = new YamlHandler();
	private final Path configFile;
	private volatile ModConfig config;
	private volatile boolean firstTime = false;

	public ConfigManager() {
		this.configFile = ModPlatformInstance.xplat()
			.getConfigDirectory()
			.resolve(Constants.CONFIG_DIR)
			.resolve(Constants.CONFIG_FILE_NAME);
		loadOrInitialize();
	}

	private synchronized void loadOrInitialize() {
		if (!Files.exists(configFile)) {
			this.firstTime = true;
			this.config = new ModConfig();
			save();
			Constants.LOG.info("Created default configuration at {}", configFile);
			return;
		}
		reload();
	}

	public synchronized boolean reload() {
		try {
			ModConfig loaded = yamlHandler.readFromYaml(configFile, ModConfig.class);
			if (loaded == null) {
				loaded = new ModConfig();
			}
			this.config = loaded;
			save();
			return true;
		} catch (IOException e) {
			Constants.LOG.error("Failed to load configuration from {}", configFile, e);
			if (this.config == null) {
				this.config = new ModConfig();
			}
			return false;
		}
	}

	public synchronized void save() {
		if (this.config == null) {
			return;
		}
		try {
			yamlHandler.writeToYaml(configFile, this.config);
		} catch (IOException e) {
			Constants.LOG.error("Failed to save configuration to {}", configFile, e);
		}
	}

	public ModConfig getConfig() {
		return config;
	}

	public Path getConfigFile() {
		return configFile;
	}

	public boolean isFirstTime() {
		return firstTime;
	}
}
