plugins {
	id("mod-platform")
	alias(libs.plugins.gradleup.shadow)
	alias(libs.plugins.architectury.loom)
}

val (version, mcLoader) = stonecutter.current.project.split('-', limit = 2)

stonecutter {
	properties.tags(version, mcLoader)
}

val awFile = rootProject.file("modloaders/src/main/resources/${prop("mod.id")}.official.accesswidener")
if (awFile.exists()) {
	loom {
		accessWidenerPath = awFile
	}
}

java.toolchain.languageVersion = JavaLanguageVersion.of(25)

if (mcLoader == "neoforge") {
	tasks.processResources {
		from(rootProject.file("modloaders/src/main/resources/neoforge"))
	}
}

val modEnv = prop("mod.environment").ifBlank { "both" }

platform {
	loader.set(Loader.valueOf(mcLoader.uppercase()))
	dependencies {
		required("minecraft") {
			versionRange = ">=${prop("deps.minecraft.min")} <=${prop("deps.minecraft.max")}"
			forgeVersionRange = "[${prop("deps.minecraft.min")}, ${prop("deps.minecraft.max")}]"
			environment = modEnv
		}
		if (mcLoader == "fabric") {
			required("fabric-api") {
				slug("fabric-api")
				versionRange = ">=${prop("deps.fabric-api")}"
			}
			required("fabricloader") {
				versionRange = ">=${prop("fabric.loader")}"
			}
		}
		if (mcLoader == "forge") {
			required("forge") {
				forgeVersionRange = "(1,)"
			}
		}
		if (mcLoader == "neoforge") {
			required("neoforge") {
				forgeVersionRange = "[1.0,)"
			}
		}
	}
}

repositories {
	maven("https://maven.fabricmc.net/") { name = "Fabric" }
	maven("https://maven.neoforged.net/releases/") { name = "NeoForged" }
	maven("https://maven.minecraftforge.net/") { name = "Forge" }
	maven("https://repo.spongepowered.org/maven/")
}

dependencies {
	shadowImpl(libs.jackson.core)
	shadowImpl(libs.jackson.dataformat.yaml)
	shadowImpl(libs.jackson.databind)
	shadowImpl(libs.jackson.annotations)
	shadowImpl(libs.snakeyaml)

	minecraft("com.mojang:minecraft:${prop("loader.minecraft")}")
	if (mcLoader == "fabric") {
		implementation("net.fabricmc.fabric-api:fabric-api:${prop("deps.fabric-api")}")
		implementation("net.fabricmc:fabric-loader:${prop("fabric.loader")}")
	}
	if (mcLoader == "neoforge") {
		"neoForge"("net.neoforged:neoforge:${prop("loader.neoforge")}")
	}
	common(project(":common"))
}
