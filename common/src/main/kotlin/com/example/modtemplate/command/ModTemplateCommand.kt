package com.example.modtemplate.command

import com.example.modtemplate.Constants
import com.example.modtemplate.ModPlatformInstance
import com.example.modtemplate.ModTemplate
import java.util.Locale

object ModTemplateCommand {
	const val COMMAND_NAME: String = Constants.MOD_ID
	const val COMMAND_ALIAS: String = "mt"
	const val PERMISSION_ADMIN: String = "${Constants.MOD_ID}.admin"

	@JvmField
	val SUBCOMMANDS: List<String> = listOf("help", "info", "reload")

	@JvmStatic
	fun getRequiredOpLevel(): Int = ModTemplate.getConfig()?.requiredOpLevel ?: 2

	@JvmStatic
	fun isAuthorized(sender: CommandSenderAdapter?): Boolean {
		if (sender == null) return false
		if (sender.isConsole()) return true
		if (ModTemplate.isConsoleOnlyCommands()) return false
		return sender.hasPermission(PERMISSION_ADMIN, getRequiredOpLevel())
	}

	@JvmStatic
	fun execute(sender: CommandSenderAdapter?, args: Array<String>?): Boolean {
		if (sender == null || !isAuthorized(sender)) {
			sender?.sendMessage("\u00A7cYou do not have permission to execute this command.")
			return true
		}

		val sub = if (args.isNullOrEmpty()) "info" else args[0].trim().lowercase(Locale.ROOT)
		when (sub) {
			"info" -> sendInfo(sender)
			"reload" -> ModTemplate.reload(sender)
			"help" -> sendHelp(sender)
			else -> sendHelp(sender)
		}
		return true
	}

	@JvmStatic
	fun suggest(sender: CommandSenderAdapter?, args: Array<String>?): List<String> {
		if (!isAuthorized(sender)) return emptyList()
		if (args == null || args.size <= 1) {
			val prefix = if (args.isNullOrEmpty()) "" else args[0].lowercase(Locale.ROOT)
			return SUBCOMMANDS.filter { it.startsWith(prefix) }
		}
		return emptyList()
	}

	private fun sendInfo(sender: CommandSenderAdapter) {
		val config = ModTemplate.getConfig()
		sender.sendMessage("\u00A7b\u00A7l${Constants.MOD_FRIENDLY_NAME} \u00A77v${Constants.MOD_VERSION}")
		sender.sendMessage(
			"\u00A77Platform: \u00A7f${ModPlatformInstance.xplat().getPlatformName()} " +
				"\u00A78(\u00A77${ModPlatformInstance.xplat().getEnvironmentName()}\u00A78)"
		)
		if (config != null) {
			sender.sendMessage("\u00A77Enabled: \u00A7f${config.enabled} \u00A78| \u00A77Debug: \u00A7f${config.debug}")
		}
		if (Constants.MOD_URL.isNotEmpty()) {
			sender.sendClickableUrl("\u00A7e[Open Project Homepage]", Constants.MOD_URL)
		}
		sender.sendCopyableText("\u00A7a[Click to copy reload command]", "/$COMMAND_NAME reload")
	}

	private fun sendHelp(sender: CommandSenderAdapter) {
		sender.sendMessage("\u00A7b${Constants.MOD_FRIENDLY_NAME} Commands:")
		sender.sendMessage("\u00A7e/$COMMAND_NAME info \u00A77- Show mod & platform status")
		sender.sendMessage("\u00A7e/$COMMAND_NAME reload \u00A77- Reload config.yml from disk")
		sender.sendMessage("\u00A7e/$COMMAND_NAME help \u00A77- Show this help message")
	}
}
