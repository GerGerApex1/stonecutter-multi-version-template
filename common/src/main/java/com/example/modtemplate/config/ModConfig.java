package com.example.modtemplate.config;

import com.example.modtemplate.config.annotation.Comment;

public class ModConfig {
	@Comment("Whether the mod's runtime features are enabled.")
	private boolean enabled = true;

	@Comment("Enable verbose debug logging.")
	private boolean debug = false;

	@Comment("Restrict administration commands strictly to the server console.")
	private boolean consoleOnlyCommands = false;

	@Comment("Minimum vanilla OP permission level required for commands (0-4) when no permission plugin is installed.")
	private int requiredOpLevel = 2;

	@Comment("Message logged once the server finishes starting.")
	private String welcomeMessage = "Multi-version template loaded successfully!";

	public ModConfig() {
	}

	public boolean isEnabled() {
		return enabled;
	}

	public void setEnabled(boolean enabled) {
		this.enabled = enabled;
	}

	public boolean isDebug() {
		return debug;
	}

	public void setDebug(boolean debug) {
		this.debug = debug;
	}

	public boolean isConsoleOnlyCommands() {
		return consoleOnlyCommands;
	}

	public void setConsoleOnlyCommands(boolean consoleOnlyCommands) {
		this.consoleOnlyCommands = consoleOnlyCommands;
	}

	public int getRequiredOpLevel() {
		return Math.max(0, Math.min(4, requiredOpLevel));
	}

	public void setRequiredOpLevel(int requiredOpLevel) {
		this.requiredOpLevel = requiredOpLevel;
	}

	public String getWelcomeMessage() {
		return welcomeMessage != null ? welcomeMessage : "";
	}

	public void setWelcomeMessage(String welcomeMessage) {
		this.welcomeMessage = welcomeMessage;
	}
}
