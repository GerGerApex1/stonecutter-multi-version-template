package com.example.modtemplate.platform.forge

//? if forge && legacy_forge && <1.9 {
/*import com.example.modtemplate.command.CommandSenderAdapter
import com.example.modtemplate.command.ModTemplateCommand
import com.example.modtemplate.command.PermissionHelper
import net.minecraft.command.CommandBase
import net.minecraft.command.CommandException
import net.minecraft.command.ICommandSender
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.event.ClickEvent
import net.minecraft.event.HoverEvent
import net.minecraft.server.MinecraftServer
import net.minecraft.util.BlockPos
import net.minecraft.util.ChatComponentText
import net.minecraft.util.ChatStyle

class ForgeLegacyCommand : CommandBase() {
	override fun getCommandName(): String = ModTemplateCommand.COMMAND_NAME

	override fun getCommandUsage(sender: ICommandSender): String =
		"/${ModTemplateCommand.COMMAND_NAME} <info|reload|help>"

	override fun getCommandAliases(): List<String> = listOf(ModTemplateCommand.COMMAND_ALIAS)

	override fun getRequiredPermissionLevel(): Int = ModTemplateCommand.getRequiredOpLevel()

	override fun canCommandSenderUseCommand(sender: ICommandSender): Boolean =
		ModTemplateCommand.isAuthorized(wrapSender(sender))

	@Throws(CommandException::class)
	override fun processCommand(sender: ICommandSender, args: Array<String>) {
		ModTemplateCommand.execute(wrapSender(sender), args)
	}

	override fun addTabCompletionOptions(sender: ICommandSender, args: Array<String>, pos: BlockPos): List<String> {
		val suggestions = ModTemplateCommand.suggest(wrapSender(sender), args)
		return CommandBase.getListOfStringsMatchingLastWord(args, suggestions)
	}

	companion object {
		@JvmStatic
		fun wrapSender(sender: ICommandSender): CommandSenderAdapter {
			return object : CommandSenderAdapter {
				override fun isConsole(): Boolean = sender is MinecraftServer

				override fun hasPermission(node: String, opLevel: Int): Boolean {
					val entity = sender.getCommandSenderEntity()
					if (entity is EntityPlayer) {
						PermissionHelper.checkLuckPerms(entity.getUniqueID(), node)?.let { return it }
					}
					return sender.canCommandSenderUseCommand(opLevel, ModTemplateCommand.COMMAND_NAME)
				}

				override fun sendMessage(message: String) {
					sender.addChatMessage(ChatComponentText(message))
				}

				override fun sendClickableUrl(text: String, url: String) {
					if (isConsole()) {
						sendMessage("$text $url")
						return
					}
					val component = ChatComponentText(text)
					val style = ChatStyle()
					style.setChatClickEvent(ClickEvent(ClickEvent.Action.OPEN_URL, url))
					style.setChatHoverEvent(
						HoverEvent(HoverEvent.Action.SHOW_TEXT, ChatComponentText("\u00A7eClick to open URL:\n\u00A7b$url"))
					)
					component.setChatStyle(style)
					sender.addChatMessage(component)
				}

				override fun sendCopyableText(text: String, copyValue: String) {
					if (isConsole()) {
						sendMessage(copyValue)
						return
					}
					val component = ChatComponentText(text)
					val style = ChatStyle()
					style.setChatClickEvent(ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, copyValue))
					style.setChatHoverEvent(
						HoverEvent(HoverEvent.Action.SHOW_TEXT, ChatComponentText("\u00A7eClick to insert command into chat"))
					)
					component.setChatStyle(style)
					sender.addChatMessage(component)
				}
			}
		}
	}
}
*///? }

//? if forge && legacy_forge && >=1.9 && <1.11 {
/*import com.example.modtemplate.command.CommandSenderAdapter
import com.example.modtemplate.command.ModTemplateCommand
import com.example.modtemplate.command.PermissionHelper
import net.minecraft.command.CommandBase
import net.minecraft.command.CommandException
import net.minecraft.command.ICommandSender
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.server.MinecraftServer
import net.minecraft.util.math.BlockPos
import net.minecraft.util.text.Style
import net.minecraft.util.text.TextComponentString
import net.minecraft.util.text.event.ClickEvent
import net.minecraft.util.text.event.HoverEvent

class ForgeLegacyCommand : CommandBase() {
	override fun getCommandName(): String = ModTemplateCommand.COMMAND_NAME

	override fun getCommandUsage(sender: ICommandSender): String =
		"/${ModTemplateCommand.COMMAND_NAME} <info|reload|help>"

	override fun getCommandAliases(): List<String> = listOf(ModTemplateCommand.COMMAND_ALIAS)

	override fun getRequiredPermissionLevel(): Int = ModTemplateCommand.getRequiredOpLevel()

	override fun checkPermission(server: MinecraftServer, sender: ICommandSender): Boolean =
		ModTemplateCommand.isAuthorized(wrapSender(sender))

	@Throws(CommandException::class)
	override fun execute(server: MinecraftServer, sender: ICommandSender, args: Array<String>) {
		ModTemplateCommand.execute(wrapSender(sender), args)
	}

	override fun getTabCompletionOptions(
		server: MinecraftServer,
		sender: ICommandSender,
		args: Array<String>,
		pos: BlockPos
	): List<String> {
		val suggestions = ModTemplateCommand.suggest(wrapSender(sender), args)
		return CommandBase.getListOfStringsMatchingLastWord(args, suggestions)
	}

	companion object {
		@JvmStatic
		fun wrapSender(sender: ICommandSender): CommandSenderAdapter {
			return object : CommandSenderAdapter {
				override fun isConsole(): Boolean =
					sender is MinecraftServer || (sender.getCommandSenderEntity() == null && sender.getName().equals("Server", ignoreCase = true))

				override fun hasPermission(node: String, opLevel: Int): Boolean {
					val entity = sender.getCommandSenderEntity()
					if (entity is EntityPlayer) {
						PermissionHelper.checkLuckPerms(entity.getUniqueID(), node)?.let { return it }
					}
					return sender.canCommandSenderUseCommand(opLevel, ModTemplateCommand.COMMAND_NAME)
				}

				override fun sendMessage(message: String) {
					sender.addChatMessage(TextComponentString(message))
				}

				override fun sendClickableUrl(text: String, url: String) {
					if (isConsole()) {
						sendMessage("$text $url")
						return
					}
					val component = TextComponentString(text)
					val style = Style()
					style.setClickEvent(ClickEvent(ClickEvent.Action.OPEN_URL, url))
					style.setHoverEvent(
						HoverEvent(HoverEvent.Action.SHOW_TEXT, TextComponentString("\u00A7eClick to open URL:\n\u00A7b$url"))
					)
					component.setStyle(style)
					sender.addChatMessage(component)
				}

				override fun sendCopyableText(text: String, copyValue: String) {
					if (isConsole()) {
						sendMessage(copyValue)
						return
					}
					val component = TextComponentString(text)
					val style = Style()
					style.setClickEvent(ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, copyValue))
					style.setHoverEvent(
						HoverEvent(HoverEvent.Action.SHOW_TEXT, TextComponentString("\u00A7eClick to insert command into chat"))
					)
					component.setStyle(style)
					sender.addChatMessage(component)
				}
			}
		}
	}
}
*///? }

//? if forge && legacy_forge && >=1.11 {
/*import com.example.modtemplate.command.CommandSenderAdapter
import com.example.modtemplate.command.ModTemplateCommand
import com.example.modtemplate.command.PermissionHelper
import net.minecraft.command.CommandBase
import net.minecraft.command.CommandException
import net.minecraft.command.ICommandSender
import net.minecraft.entity.player.EntityPlayer
import net.minecraft.server.MinecraftServer
import net.minecraft.util.math.BlockPos
import net.minecraft.util.text.Style
import net.minecraft.util.text.TextComponentString
import net.minecraft.util.text.event.ClickEvent
import net.minecraft.util.text.event.HoverEvent

class ForgeLegacyCommand : CommandBase() {
	override fun getName(): String = ModTemplateCommand.COMMAND_NAME

	override fun getUsage(sender: ICommandSender): String =
		"/${ModTemplateCommand.COMMAND_NAME} <info|reload|help>"

	override fun getAliases(): List<String> = listOf(ModTemplateCommand.COMMAND_ALIAS)

	override fun getRequiredPermissionLevel(): Int = ModTemplateCommand.getRequiredOpLevel()

	override fun checkPermission(server: MinecraftServer, sender: ICommandSender): Boolean =
		ModTemplateCommand.isAuthorized(wrapSender(sender))

	@Throws(CommandException::class)
	override fun execute(server: MinecraftServer, sender: ICommandSender, args: Array<String>) {
		ModTemplateCommand.execute(wrapSender(sender), args)
	}

	override fun getTabCompletions(
		server: MinecraftServer,
		sender: ICommandSender,
		args: Array<String>,
		pos: BlockPos
	): List<String> {
		val suggestions = ModTemplateCommand.suggest(wrapSender(sender), args)
		return CommandBase.getListOfStringsMatchingLastWord(args, suggestions)
	}

	companion object {
		@JvmStatic
		fun wrapSender(sender: ICommandSender): CommandSenderAdapter {
			return object : CommandSenderAdapter {
				override fun isConsole(): Boolean =
					sender is MinecraftServer || (sender.getCommandSenderEntity() == null && sender.getName().equals("Server", ignoreCase = true))

				override fun hasPermission(node: String, opLevel: Int): Boolean {
					val entity = sender.getCommandSenderEntity()
					if (entity is EntityPlayer) {
						PermissionHelper.checkLuckPerms(entity.getUniqueID(), node)?.let { return it }
					}
					return sender.canUseCommand(opLevel, ModTemplateCommand.COMMAND_NAME)
				}

				override fun sendMessage(message: String) {
					sender.sendMessage(TextComponentString(message))
				}

				override fun sendClickableUrl(text: String, url: String) {
					if (isConsole()) {
						sendMessage("$text $url")
						return
					}
					val component = TextComponentString(text)
					val style = Style()
					style.setClickEvent(ClickEvent(ClickEvent.Action.OPEN_URL, url))
					style.setHoverEvent(
						HoverEvent(HoverEvent.Action.SHOW_TEXT, TextComponentString("\u00A7eClick to open URL:\n\u00A7b$url"))
					)
					component.setStyle(style)
					sender.sendMessage(component)
				}

				override fun sendCopyableText(text: String, copyValue: String) {
					if (isConsole()) {
						sendMessage(copyValue)
						return
					}
					val component = TextComponentString(text)
					val style = Style()
					style.setClickEvent(ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, copyValue))
					style.setHoverEvent(
						HoverEvent(HoverEvent.Action.SHOW_TEXT, TextComponentString("\u00A7eClick to insert command into chat"))
					)
					component.setStyle(style)
					sender.sendMessage(component)
				}
			}
		}
	}
}
*///? }
