package com.example.modtemplate.command;

import com.example.modtemplate.Constants;
import com.example.modtemplate.ModPlatformInstance;
import com.example.modtemplate.ModTemplate;
import com.example.modtemplate.config.ModConfig;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public final class ModTemplateCommand {
	public static final String COMMAND_NAME = Constants.MOD_ID;
	public static final String COMMAND_ALIAS = "mt";
	public static final String PERMISSION_ADMIN = Constants.MOD_ID + ".admin";
	public static final List<String> SUBCOMMANDS = Collections.unmodifiableList(
		Arrays.asList("help", "info", "reload")
	);

	private ModTemplateCommand() {
	}

	public static int getRequiredOpLevel() {
		ModConfig config = ModTemplate.getConfig();
		return config != null ? config.getRequiredOpLevel() : 2;
	}

	public static boolean isAuthorized(CommandSenderAdapter sender) {
		if (sender == null) {
			return false;
		}
		if (sender.isConsole()) {
			return true;
		}
		if (ModTemplate.isConsoleOnlyCommands()) {
			return false;
		}
		return sender.hasPermission(PERMISSION_ADMIN, getRequiredOpLevel());
	}

	public static boolean execute(CommandSenderAdapter sender, String[] args) {
		if (!isAuthorized(sender)) {
			if (sender != null) {
				sender.sendMessage("\u00A7cYou do not have permission to execute this command.");
			}
			return true;
		}

		String sub = (args == null || args.length == 0)
			? "info"
			: args[0].trim().toLowerCase(Locale.ROOT);

		switch (sub) {
			case "info":
				sendInfo(sender);
				return true;
			case "reload":
				ModTemplate.reload(sender);
				return true;
			case "help":
			default:
				sendHelp(sender);
				return true;
		}
	}

	public static List<String> suggest(CommandSenderAdapter sender, String[] args) {
		if (!isAuthorized(sender)) {
			return Collections.emptyList();
		}
		if (args == null || args.length <= 1) {
			String prefix = (args == null || args.length == 0) ? "" : args[0].toLowerCase(Locale.ROOT);
			List<String> matches = new ArrayList<>();
			for (String sub : SUBCOMMANDS) {
				if (sub.startsWith(prefix)) {
					matches.add(sub);
				}
			}
			return matches;
		}
		return Collections.emptyList();
	}

	private static void sendInfo(CommandSenderAdapter sender) {
		ModConfig config = ModTemplate.getConfig();
		sender.sendMessage("\u00A7b\u00A7l" + Constants.MOD_FRIENDLY_NAME + " \u00A77v" + Constants.MOD_VERSION);
		sender.sendMessage("\u00A77Platform: \u00A7f" + ModPlatformInstance.xplat().getPlatformName()
			+ " \u00A78(\u00A77" + ModPlatformInstance.xplat().getEnvironmentName() + "\u00A78)");
		if (config != null) {
			sender.sendMessage("\u00A77Enabled: \u00A7f" + config.isEnabled()
				+ " \u00A78| \u00A77Debug: \u00A7f" + config.isDebug());
		}
		if (Constants.MOD_URL != null && !Constants.MOD_URL.isEmpty()) {
			sender.sendClickableUrl("\u00A7e[Open Project Homepage]", Constants.MOD_URL);
		}
		sender.sendCopyableText(
			"\u00A7a[Click to copy reload command]",
			"/" + COMMAND_NAME + " reload"
		);
	}

	private static void sendHelp(CommandSenderAdapter sender) {
		sender.sendMessage("\u00A7b" + Constants.MOD_FRIENDLY_NAME + " Commands:");
		sender.sendMessage("\u00A7e/" + COMMAND_NAME + " info \u00A77- Show mod & platform status");
		sender.sendMessage("\u00A7e/" + COMMAND_NAME + " reload \u00A77- Reload config.yml from disk");
		sender.sendMessage("\u00A7e/" + COMMAND_NAME + " help \u00A77- Show this help message");
	}
}
