package com.example.modtemplate.platform.common

//? if !legacy_forge {
import com.example.modtemplate.ModTemplate
import com.example.modtemplate.command.CommandSenderAdapter
import com.example.modtemplate.command.ModTemplateCommand
import com.example.modtemplate.command.PermissionHelper
import com.mojang.brigadier.CommandDispatcher
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import com.mojang.brigadier.suggestion.SuggestionsBuilder
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import net.minecraft.network.chat.ClickEvent
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.HoverEvent
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerPlayer
//? if <1.19 {
/*import net.minecraft.network.chat.TextComponent
*///? }
//? if >=1.16 {
import net.minecraft.network.chat.MutableComponent
//? }
//? if >=26.1 {
/*import java.net.URI
import net.minecraft.server.permissions.Permissions
*///? }

object BrigadierCommand {
	@JvmStatic
	fun bindServer(server: MinecraftServer?) {
		if (server == null) return
		ModTemplate.setCommandTreeSyncCallback(Runnable {
			try {
				server.execute {
					for (player in server.getPlayerList().getPlayers()) {
						server.getCommands().sendCommands(player)
					}
				}
			} catch (_: Throwable) {
			}
		})
	}

	@JvmStatic
	fun register(dispatcher: CommandDispatcher<CommandSourceStack>?) {
		if (dispatcher == null) return
		dispatcher.register(buildCommand(ModTemplateCommand.COMMAND_NAME))
		dispatcher.register(buildCommand(ModTemplateCommand.COMMAND_ALIAS))
	}

	private fun buildCommand(literalName: String): LiteralArgumentBuilder<CommandSourceStack> {
		val root = Commands.literal(literalName)
			.requires { source -> ModTemplateCommand.isAuthorized(wrapSource(source)) }
			.executes { ctx ->
				ModTemplateCommand.execute(wrapSource(ctx.getSource()), emptyArray())
				1
			}

		for (sub in ModTemplateCommand.SUBCOMMANDS) {
			root.then(
				Commands.literal(sub)
					.requires { source -> ModTemplateCommand.isAuthorized(wrapSource(source)) }
					.executes { ctx ->
						ModTemplateCommand.execute(wrapSource(ctx.getSource()), arrayOf(sub))
						1
					}
			)
		}

		root.then(
			Commands.argument("args", StringArgumentType.greedyString())
				.requires { source -> ModTemplateCommand.isAuthorized(wrapSource(source)) }
				.suggests { ctx: CommandContext<CommandSourceStack>, builder: SuggestionsBuilder ->
					val remaining = builder.getRemaining()
					val parts = if (remaining.isEmpty()) arrayOf("") else remaining.split(Regex("\\s+")).toTypedArray()
					for (suggestion in ModTemplateCommand.suggest(wrapSource(ctx.getSource()), parts)) {
						builder.suggest(suggestion)
					}
					builder.buildFuture()
				}
				.executes { ctx ->
					val raw = StringArgumentType.getString(ctx, "args").trim()
					val args = if (raw.isEmpty()) emptyArray() else raw.split(Regex("\\s+")).toTypedArray()
					ModTemplateCommand.execute(wrapSource(ctx.getSource()), args)
					1
				}
		)

		return root
	}

	@JvmStatic
	fun wrapSource(source: CommandSourceStack): CommandSenderAdapter {
		return object : CommandSenderAdapter {
			override fun isConsole(): Boolean = source.source is MinecraftServer

			override fun hasPermission(node: String, opLevel: Int): Boolean {
				PermissionHelper.checkFabricPermissionsApi(source, node, opLevel)?.let { return it }
				val entity = source.getEntity()
				if (entity is ServerPlayer) {
					PermissionHelper.checkLuckPerms(entity.getUUID(), node)?.let { return it }
				}
				return hasVanillaOpLevel(source, opLevel)
			}

			override fun sendMessage(message: String) {
				sendComponent(source, createLiteralComponent(message))
			}

			override fun sendClickableUrl(text: String, url: String) {
				if (isConsole()) {
					sendMessage("$text $url")
					return
				}
				sendClickableUrlComponent(source, text, url)
			}

			override fun sendCopyableText(text: String, copyValue: String) {
				if (isConsole()) {
					sendMessage(copyValue)
					return
				}
				sendCopyableTextComponent(source, text, copyValue)
			}
		}
	}

	//? if >=1.19 {
	private fun createLiteralComponent(text: String): MutableComponent = Component.literal(text)
	//? } else if >=1.16 {
	/*private fun createLiteralComponent(text: String): MutableComponent = TextComponent(text)
	*///? } else {
	/*private fun createLiteralComponent(text: String): Component = TextComponent(text)
	*///? }

	private fun sendComponent(source: CommandSourceStack, component: Component) {
		//? if >=1.20 {
		source.sendSuccess({ component }, false)
		//? } else {
		/*source.sendSuccess(component, false)
		*///? }
	}

	private fun hasVanillaOpLevel(source: CommandSourceStack, opLevel: Int): Boolean {
		//? if >=26.1 {
		/*return when {
			opLevel <= 0 -> true
			opLevel == 1 -> source.permissions().hasPermission(Permissions.COMMANDS_MODERATOR)
			opLevel == 2 -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)
			opLevel == 3 -> source.permissions().hasPermission(Permissions.COMMANDS_ADMIN)
			else -> source.permissions().hasPermission(Permissions.COMMANDS_OWNER)
		}
		*///? } else {
		return source.hasPermission(opLevel)
		//? }
	}

	private fun sendClickableUrlComponent(source: CommandSourceStack, text: String, url: String) {
		//? if >=26.1 {
		/*val hoverText: Component = createLiteralComponent("\u00A7eClick to open URL:\n\u00A7b$url")
		val comp = createLiteralComponent(text).withStyle { style ->
			style.withClickEvent(ClickEvent.OpenUrl(URI.create(url)))
				.withHoverEvent(HoverEvent.ShowText(hoverText))
		}
		sendComponent(source, comp)
		*///? } else if >=1.16 {
		val hoverText: Component = createLiteralComponent("\u00A7eClick to open URL:\n\u00A7b$url")
		val comp = createLiteralComponent(text).withStyle { style ->
			style.withClickEvent(ClickEvent(ClickEvent.Action.OPEN_URL, url))
				.withHoverEvent(HoverEvent(HoverEvent.Action.SHOW_TEXT, hoverText))
		}
		sendComponent(source, comp)
		//? } else {
		/*val hoverText: Component = createLiteralComponent("\u00A7eClick to open URL:\n\u00A7b$url")
		val comp = createLiteralComponent(text).withStyle { style ->
			style.setClickEvent(ClickEvent(ClickEvent.Action.OPEN_URL, url))
			style.setHoverEvent(HoverEvent(HoverEvent.Action.SHOW_TEXT, hoverText))
		}
		sendComponent(source, comp)
		*///? }
	}

	private fun sendCopyableTextComponent(source: CommandSourceStack, text: String, copyValue: String) {
		//? if >=26.1 {
		/*val hoverText: Component = createLiteralComponent("\u00A7eClick to copy command to clipboard")
		val comp = createLiteralComponent(text).withStyle { style ->
			style.withClickEvent(ClickEvent.CopyToClipboard(copyValue))
				.withHoverEvent(HoverEvent.ShowText(hoverText))
		}
		sendComponent(source, comp)
		*///? } else if >=1.16 {
		val hoverText: Component = createLiteralComponent("\u00A7eClick to copy command to clipboard")
		val comp = createLiteralComponent(text).withStyle { style ->
			style.withClickEvent(ClickEvent(ClickEvent.Action.COPY_TO_CLIPBOARD, copyValue))
				.withHoverEvent(HoverEvent(HoverEvent.Action.SHOW_TEXT, hoverText))
		}
		sendComponent(source, comp)
		//? } else if >=1.15 {
		/*val hoverText: Component = createLiteralComponent("\u00A7eClick to copy command to clipboard")
		val comp = createLiteralComponent(text).withStyle { style ->
			style.setClickEvent(ClickEvent(ClickEvent.Action.COPY_TO_CLIPBOARD, copyValue))
			style.setHoverEvent(HoverEvent(HoverEvent.Action.SHOW_TEXT, hoverText))
		}
		sendComponent(source, comp)
		*///? } else {
		/*val hoverText: Component = createLiteralComponent("\u00A7eClick to insert command into chat")
		val comp = createLiteralComponent(text).withStyle { style ->
			style.setClickEvent(ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, copyValue))
			style.setHoverEvent(HoverEvent(HoverEvent.Action.SHOW_TEXT, hoverText))
		}
		sendComponent(source, comp)
		*///? }
	}
}
//? }
