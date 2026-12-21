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

val awFile = rootProject.file("modloaders/src/main/resources/${prop("mod.id")}.accesswidener")
if (awFile.exists()) {
	loom {
		accessWidenerPath = awFile
	}
}

val modEnv = prop("mod.environment").ifBlank { "both" }

platform {
	loader.set(Loader.FABRIC)
	dependencies {
		required("minecraft") {
			versionRange = ">=${prop("deps.minecraft.min")} <=${prop("deps.minecraft.max")}"
			environment = modEnv
		}
		required("fabric-api") {
			slug("fabric-api")
			versionRange = ">=${prop("deps.fabric-api")}"
		}
		required("fabricloader") {
			versionRange = ">=${prop("fabric.loader")}"
		}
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
	modImplementation("net.fabricmc:fabric-loader:${prop("fabric.loader")}")
	modImplementation("net.fabricmc.fabric-api:fabric-api:${prop("deps.fabric-api")}")
}
