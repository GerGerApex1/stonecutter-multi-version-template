package com.example.modtemplate.config

import com.example.modtemplate.config.annotation.Comment

class ModConfig {
	@field:Comment("Whether the mod's runtime features are enabled.")
	var enabled: Boolean = true

	@field:Comment("Enable verbose debug logging.")
	var debug: Boolean = false

	@field:Comment("Restrict administration commands strictly to the server console.")
	var consoleOnlyCommands: Boolean = false

	@field:Comment("Minimum vanilla OP permission level required for commands (0-4) when no permission plugin is installed.")
	var requiredOpLevel: Int = 2
		get() = field.coerceIn(0, 4)

	@field:Comment("Message logged once the server finishes starting.")
	var welcomeMessage: String? = "Multi-version template loaded successfully!"
}
