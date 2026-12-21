plugins {
	id("mod-platform")
	alias(libs.plugins.gradleup.shadow)
	alias(libs.plugins.jvmdowngrader)
	alias(libs.plugins.architectury.loom)
}

stonecutter {
	val (version, loader) = current.project.split('-', limit = 2)
	properties.tags(version, loader)
}

val modEnv = prop("mod.environment").ifBlank { "both" }

platform {
	loader.set(Loader.NEOFORGE)
	dependencies {
		required("minecraft") {
			forgeVersionRange = "[${prop("deps.minecraft.min")}, ${prop("deps.minecraft.max")}]"
			environment = modEnv
		}
		required("neoforge") {
			forgeVersionRange = "[1.0,)"
		}
	}
}

val awFile = rootProject.file("modloaders/src/main/resources/${prop("mod.id")}.accesswidener")
if (awFile.exists()) {
	loom {
		accessWidenerPath = awFile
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
	mappings(loom.officialMojangMappings())
	neoForge("net.neoforged:neoforge:${prop("loader.neoforge")}")
}

tasks.processResources {
	from(rootProject.file("modloaders/src/main/resources/neoforge"))
}

repositories {
	maven {
		name = "NeoForged"
		url = uri("https://maven.neoforged.net/releases")
	}
}
