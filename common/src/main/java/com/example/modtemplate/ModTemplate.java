package com.example.modtemplate;

import com.example.modtemplate.command.CommandSenderAdapter;
import com.example.modtemplate.config.ConfigManager;
import com.example.modtemplate.config.ModConfig;
import com.example.modtemplate.platform.Platform;

/**
 * Shared platform-agnostic lifecycle and state entrypoint for all supported loaders and versions.
 */
public final class ModTemplate {
	private static volatile ConfigManager configManager;
	private static volatile boolean serverRunning = false;
	private static volatile Runnable commandTreeSyncCallback;

	private ModTemplate() {
	}

	public static void init() {
		Platform platform = ModPlatformInstance.xplat();
		configManager = new ConfigManager();
		ModConfig config = configManager.getConfig();

		Constants.LOG.info(
			"Initializing {} v{} on {} ({} environment, clientSide={})",
			Constants.MOD_FRIENDLY_NAME,
			Constants.MOD_VERSION,
			platform.getPlatformName(),
			platform.getEnvironmentName(),
			platform.isClientEnvironment()
		);

		if (config != null && config.isDebug()) {
			Constants.LOG.info("Debug logging is enabled via {}", configManager.getConfigFile());
		}
	}

	public static void initClient() {
		ModConfig config = getConfig();
		if (config != null && !config.isEnabled()) {
			Constants.LOG.info("{} client initialization skipped (disabled in config).", Constants.MOD_FRIENDLY_NAME);
			return;
		}
		Constants.LOG.info("Initialized {} client hooks.", Constants.MOD_FRIENDLY_NAME);
	}

	public static void onServerStarting() {
		ModConfig config = getConfig();
		if (config != null && !config.isEnabled()) {
			Constants.LOG.info("{} server hooks skipped (disabled in config).", Constants.MOD_FRIENDLY_NAME);
			return;
		}
		if (config != null && config.isDebug()) {
			Constants.LOG.info("Server starting at {}:{}",
				ModPlatformInstance.xplat().getLocalAddress(),
				ModPlatformInstance.xplat().getServerPort()
			);
		}
	}

	public static void onServerStarted() {
		serverRunning = true;
		ModConfig config = getConfig();
		if (config != null && config.isEnabled()) {
			Constants.LOG.info("{} is ready! {}", Constants.MOD_FRIENDLY_NAME, config.getWelcomeMessage());
		}
	}

	public static void onServerStopping() {
		serverRunning = false;
		commandTreeSyncCallback = null;
		Constants.LOG.info("Stopping {}.", Constants.MOD_FRIENDLY_NAME);
	}

	public static boolean reload(CommandSenderAdapter sender) {
		if (configManager == null) {
			configManager = new ConfigManager();
		}
		boolean previousConsoleOnly = isConsoleOnlyCommands();
		boolean ok = configManager.reload();
		if (!ok) {
			if (sender != null) {
				sender.sendMessage("\u00A7c[" + Constants.MOD_FRIENDLY_NAME + "] Failed to reload config.yml. Check server logs.");
			}
			return false;
		}
		if (previousConsoleOnly != isConsoleOnlyCommands()) {
			notifyCommandTreeSync();
		}
		if (sender != null) {
			sender.sendMessage("\u00A7a[" + Constants.MOD_FRIENDLY_NAME + "] Reloaded config.yml successfully.");
		}
		return true;
	}

	public static ConfigManager getConfigManager() {
		return configManager;
	}

	public static ModConfig getConfig() {
		return configManager != null ? configManager.getConfig() : null;
	}

	public static boolean isServerRunning() {
		return serverRunning;
	}

	public static boolean isConsoleOnlyCommands() {
		ModConfig config = getConfig();
		return config != null && config.isConsoleOnlyCommands();
	}

	public static void setCommandTreeSyncCallback(Runnable callback) {
		commandTreeSyncCallback = callback;
	}

	public static void notifyCommandTreeSync() {
		Runnable cb = commandTreeSyncCallback;
		if (cb != null) {
			try {
				cb.run();
			} catch (Throwable t) {
				Constants.LOG.debug("Failed to sync command tree", t);
			}
		}
	}
}
