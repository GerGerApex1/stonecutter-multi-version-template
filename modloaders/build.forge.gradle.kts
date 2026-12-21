plugins {
	id("mod-platform")
	alias(libs.plugins.gradleup.shadow)
	alias(libs.plugins.jvmdowngrader)
	alias(libs.plugins.architectury.loom)
}

extra["loom.platform"] = "forge"

stonecutter {
	val (version, loader) = current.project.split('-', limit = 2)
	properties.tags(version, loader)
}

val modEnv = prop("mod.environment").ifBlank { "both" }
val minorVersion = prop("loader.minecraft").split(".")[1].toInt()
val enableMixins = propTrue("enable.mixins", true) && minorVersion >= 16

platform {
	loader.set(Loader.FORGE)
	dependencies {
		required("minecraft") {
			forgeVersionRange = "[${prop("deps.minecraft.min")}, ${prop("deps.minecraft.max")}]"
			environment = modEnv
		}
		required("forge") {
			forgeVersionRange = "(1,)"
		}
	}
}

val forgeAccessTransformerResource = when {
	minorVersion < 14 -> null
	minorVersion < 17 -> rootProject.file("modloaders/src/main/resources/forge/legacy/META-INF/accesstransformer.cfg")
	else -> rootProject.file("modloaders/src/main/resources/forge/modern/META-INF/accesstransformer.cfg")
}

val forgeDevelopmentAccessTransformer = if (minorVersion in 14..16) {
	rootProject.file("modloaders/access-transformers/forge-legacy-development.cfg")
} else {
	forgeAccessTransformerResource
}

loom {
	forge {
		forgeDevelopmentAccessTransformer?.takeIf { it.exists() }?.let { accessTransformer(it) }
		if (enableMixins) {
			mixinConfigs("${prop("mod.id")}.mixins.json")
		}
		if (minorVersion <= 12) {
			pack200Provider.set(dev.architectury.pack200.java.Pack200Adapter())
		}
	}
}

forgeAccessTransformerResource?.takeIf { it.exists() }?.let { transformer ->
	tasks.processResources {
		from(transformer.parentFile.parentFile)
	}
}

dependencies {
	shadowImpl(libs.jackson.core)
	shadowImpl(libs.jackson.dataformat.yaml)
	shadowImpl(libs.jackson.databind)
	shadowImpl(libs.jackson.annotations)
	shadowImpl(libs.snakeyaml)
	common(project(":common"))
	minecraft("com.mojang:minecraft:${prop("loader.minecraft")}")
	if (minorVersion >= 14) {
		mappings(loom.officialMojangMappings())
	} else {
		if (!providers.gradleProperty("mappings.mcp.channel").isPresent || property("mappings.mcp.channel") == "snapshot") {
			mappings("de.oceanlabs.mcp:mcp_snapshot:${prop("mappings.mcp")}")
		} else if (property("mappings.mcp.channel") == "stable") {
			mappings("de.oceanlabs.mcp:mcp_stable:${prop("mappings.mcp")}")
		} else {
			error("Unknown MCP channel ${property("mappings.mcp.channel")}")
		}
	}
	forge("net.minecraftforge:forge:${prop("loader.minecraft")}-${prop("loader.forge")}")
}
