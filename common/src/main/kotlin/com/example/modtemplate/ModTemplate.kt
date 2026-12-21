package com.example.modtemplate

import com.example.modtemplate.command.CommandSenderAdapter
import com.example.modtemplate.config.ConfigManager
import com.example.modtemplate.config.ModConfig

/**
 * Shared platform-agnostic lifecycle and state entrypoint for all supported loaders and versions.
 */
object ModTemplate {
	@Volatile
	var configManager: ConfigManager? = null
		private set

	@Volatile
	var isServerRunning: Boolean = false
		private set

	@Volatile
	private var commandTreeSyncCallback: Runnable? = null

	@JvmStatic
	fun init() {
		val platform = ModPlatformInstance.xplat()
		val manager = ConfigManager()
		configManager = manager
		val config = manager.config

		Constants.LOG.info(
			"Initializing {} v{} on {} ({} environment, clientSide={})",
			Constants.MOD_FRIENDLY_NAME,
			Constants.MOD_VERSION,
			platform.getPlatformName(),
			platform.getEnvironmentName(),
			platform.isClientEnvironment()
		)

		if (config.debug) {
			Constants.LOG.info("Debug logging is enabled via {}", manager.configFile)
		}
	}

	@JvmStatic
	fun initClient() {
		val cfg = getConfig()
		if (cfg != null && !cfg.enabled) {
			Constants.LOG.info("{} client initialization skipped (disabled in config).", Constants.MOD_FRIENDLY_NAME)
			return
		}
		Constants.LOG.info("Initialized {} client hooks.", Constants.MOD_FRIENDLY_NAME)
	}

	@JvmStatic
	fun onServerStarting() {
		val cfg = getConfig()
		if (cfg != null && !cfg.enabled) {
			Constants.LOG.info("{} server hooks skipped (disabled in config).", Constants.MOD_FRIENDLY_NAME)
			return
		}
		if (cfg != null && cfg.debug) {
			Constants.LOG.info(
				"Server starting at {}:{}",
				ModPlatformInstance.xplat().getLocalAddress(),
				ModPlatformInstance.xplat().getServerPort()
			)
		}
	}

	@JvmStatic
	fun onServerStarted() {
		isServerRunning = true
		val cfg = getConfig()
		if (cfg != null && cfg.enabled) {
			Constants.LOG.info("{} is ready! {}", Constants.MOD_FRIENDLY_NAME, cfg.welcomeMessage.orEmpty())
		}
	}

	@JvmStatic
	fun onServerStopping() {
		isServerRunning = false
		commandTreeSyncCallback = null
		Constants.LOG.info("Stopping {}.", Constants.MOD_FRIENDLY_NAME)
	}

	@JvmStatic
	fun reload(sender: CommandSenderAdapter?): Boolean {
		val manager = configManager ?: ConfigManager().also { configManager = it }
		val previousConsoleOnly = isConsoleOnlyCommands()
		val ok = manager.reload()
		if (!ok) {
			sender?.sendMessage("\u00A7c[${Constants.MOD_FRIENDLY_NAME}] Failed to reload config.yml. Check server logs.")
			return false
		}
		if (previousConsoleOnly != isConsoleOnlyCommands()) {
			notifyCommandTreeSync()
		}
		sender?.sendMessage("\u00A7a[${Constants.MOD_FRIENDLY_NAME}] Reloaded config.yml successfully.")
		return true
	}

	@JvmStatic
	fun getConfig(): ModConfig? = configManager?.config

	@JvmStatic
	fun isConsoleOnlyCommands(): Boolean = getConfig()?.consoleOnlyCommands == true

	@JvmStatic
	fun setCommandTreeSyncCallback(callback: Runnable?) {
		commandTreeSyncCallback = callback
	}

	@JvmStatic
	fun notifyCommandTreeSync() {
		val cb = commandTreeSyncCallback ?: return
		try {
			cb.run()
		} catch (t: Throwable) {
			Constants.LOG.debug("Failed to sync command tree", t)
		}
	}
}
