plugins {
	alias(libs.plugins.stonecutter)
	alias(libs.plugins.jsonlang.postprocess).apply(false)
	alias(libs.plugins.mod.publish.plugin).apply(false)
	alias(libs.plugins.kotlin.jvm).apply(false)
	alias(libs.plugins.devtools.ksp).apply(false)
	alias(libs.plugins.gradleup.shadow).apply(false)
	alias(libs.plugins.architectury.loom).apply(false)
}

stonecutter active file(".sc_active_version")

for (version in stonecutter.versions.map { it.version }.distinct()) tasks.register("publish$version") {
	group = "publishing"
	dependsOn(stonecutter.tasks.named("publishMods") { metadata.version == version && project.tasks.findByName("publishMods") != null })
}

stonecutter tasks {
	val ordering = versionComparator.thenComparingInt { task ->
		if (task.metadata.project.endsWith("fabric")) 1 else 0
	}

	listOf("publishModrinth", "publishCurseforge").forEach { taskName ->
		gradle.allprojects {
			if (project.tasks.findByName(taskName) != null) {
				order(taskName, ordering)
			}
		}
	}
}

stonecutter parameters {
	val parts = node.metadata.version.split(".")
	val majorVersion = parts[0].toInt()
	val minorVersion = parts[1].toInt()
	val isLegacyForge = majorVersion == 1 && minorVersion <= 12

	val envSetting = providers.gradleProperty("mod.environment").orElse("both").get().trim().lowercase()
	val mixinsSetting = providers.gradleProperty("enable.mixins").orElse("true").get().trim().lowercase() == "true"

	constants.match(node.metadata.project.substringAfterLast('-'), "fabric", "neoforge", "forge")
	filters.include("**/*.fsh", "**/*.vsh")

	swaps["mod_version"] = "\"" + providers.gradleProperty("mod.version").get() + "\";"
	swaps["mod_id"] = "\"" + providers.gradleProperty("mod.id").get() + "\";"
	swaps["mod_name"] = "\"" + providers.gradleProperty("mod.name").get() + "\";"
	swaps["mod_group"] = "\"" + providers.gradleProperty("mod.group").get() + "\";"
	swaps["mod_authors"] = "\"" + providers.gradleProperty("mod.authors").get() + "\";"
	swaps["mod_description"] = "\"" + providers.gradleProperty("mod.description").get() + "\";"
	swaps["mod_url"] = "\"" + providers.gradleProperty("mod.homepage_url").get() + "\";"
	swaps["minecraft"] = "\"" + node.metadata.version + "\";"

	constants["legacy_forge"] = isLegacyForge
	constants["client_enabled"] = envSetting != "server"
	constants["server_enabled"] = envSetting != "client"
	constants["mixins_enabled"] = mixinsSetting
	constants["release"] = providers.gradleProperty("mod.id").get() != "modtemplate"

	replacements.string(current.parsed > "1.18", "forge_imports_modern") {
		replace("FMLServerStartedEvent", "ServerStartedEvent")
		replace("FMLServerStartingEvent", "ServerStartingEvent")
		replace("FMLServerStoppingEvent", "ServerStoppingEvent")
	}

	swaps["fml_deobfuscated_subscribeevent"] = when {
		eval(current.version, ">=26.1") -> "import net.minecraftforge.eventbus.api.listener.SubscribeEvent;"
		else -> "import net.minecraftforge.eventbus.api.SubscribeEvent;"
	}
	swaps["fml_deobfuscated_isModLoaded"] = when {
		eval(current.version, ">=26.1") -> "return ModList.isLoaded(modId);"
		else -> "return ModList.get().isLoaded(modId);"
	}
	swaps["fml_deobfuscated_isDevelopmentEnvironment"] = when {
		eval(current.version, ">=26.1") -> "return !FMLLoader.getCurrent().isProduction();"
		else -> "return !FMLLoader.isProduction();"
	}
	swaps["neoforge_isDevelopmentEnvironment"] = when {
		eval(current.version, ">=26.1") -> "return !FMLLoader.getCurrent().isProduction();"
		else -> "return !FMLLoader.isProduction();"
	}
	swaps["neoforge_isClientEnvironment"] = when {
		eval(current.version, ">=26.1") -> "return FMLLoader.getCurrent().getDist().isClient();"
		else -> "return FMLLoader.getDist().isClient();"
	}
	swaps["fml_serverevents"] = when {
		eval(current.version, ">=1.18") -> "import net.minecraftforge.event.server.*;"
		eval(current.version, "~1.17") -> "import net.minecraftforge.fmlserverevents.*;"
		else -> "import net.minecraftforge.fml.event.server.*;"
	}
	swaps["fml_serverlifecyclehooks_1_18"] = when {
		eval(current.version, ">=1.18") -> "import net.minecraftforge.server.ServerLifecycleHooks;"
		eval(current.version, "~1.17") -> "import net.minecraftforge.fmllegacy.server.ServerLifecycleHooks;"
		else -> "import net.minecraftforge.fml.server.ServerLifecycleHooks;"
	}
}
