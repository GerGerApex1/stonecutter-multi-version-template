pluginManagement {
	repositories {
		mavenLocal()
		mavenCentral()
		gradlePluginPortal()
		maven("https://maven.fabricmc.net/") { name = "Fabric" }
		maven("https://maven.neoforged.net/releases/") { name = "NeoForged" }
		maven("https://maven.kikugie.dev/snapshots") { name = "KikuGie Snapshots" }
		maven("https://maven.kikugie.dev/releases") { name = "KikuGie Releases" }
		maven("https://maven.parchmentmc.org") { name = "ParchmentMC" }
		maven("https://maven.minecraftforge.net/") { name = "Forge" }
		maven("https://jitpack.io") { name = "Jitpack" }
		maven("https://maven.architectury.dev/") { name = "Architectury" }
		exclusiveContent {
			forRepository { maven("https://api.modrinth.com/maven") { name = "Modrinth" } }
			filter { includeGroup("maven.modrinth") }
		}
		maven("https://repo.essential.gg/repository/maven-public")
		maven("https://repo.spongepowered.org/maven/")
		maven("https://maven.wagyourtail.xyz/releases") { name = "WagYourTail Releases" }
		maven("https://maven.wagyourtail.xyz/snapshots") { name = "WagYourTail Snapshots" }
	}
	includeBuild("build-logic")
}

plugins {
	id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
	id("dev.kikugie.stonecutter") version "0.9.6"
}

buildscript {
	dependencies {
		classpath("org.apache.commons:commons-compress:1.27.1")
	}
}

fun propTrue(name: String, default: Boolean = true): Boolean =
	providers.gradleProperty(name).orNull?.trim()?.lowercase()?.let { it == "true" } ?: default

val enableFabric = propTrue("enable.fabric")
val enableForge = propTrue("enable.forge")
val enableNeoforge = propTrue("enable.neoforge")

val enableLegacyForge = propTrue("enable.legacy_forge")
val enableModernObfuscated = propTrue("enable.modern_obfuscated")
val enableDeobfuscated = propTrue("enable.deobfuscated")

val enabledLoaders = buildList {
	if (enableForge) add("forge")
	if (enableFabric) add("fabric")
	if (enableNeoforge) add("neoforge")
}

val deobfuscatedLoaders = buildList {
	if (enableFabric) add("fabric")
	if (enableNeoforge) add("neoforge")
}

val legacyForgeVersions = listOf(
	"1.8.9",
	"1.9",
	"1.10",
	"1.11",
	"1.12",
)

val modernObfuscatedVersions = listOf(
	"1.14.4",
	"1.15.2",
	"1.16.5",
	"1.17.1",
	"1.18.2",
	"1.19.2",
	"1.20.2",
	"1.21.1",
)

val deobfuscatedVersions = listOf(
	"26.1",
	"26.2",
	"26.3",
	"26.4",
)

val enabledVersionsFilter = providers.gradleProperty("enabled.versions").orNull
	?.split(",", ";", " ")
	?.map { it.trim() }
	?.filter { it.isNotEmpty() }
	?.toSet()
	?.takeIf { it.isNotEmpty() }

val ciVersions = providers.gradleProperty("ci.versions").orNull
	?.split(",", ";", " ")
	?.map { it.trim().removePrefix(":modloaders:") }
	?.filter { it.isNotEmpty() }
	?.toSet()
	?.takeIf { it.isNotEmpty() }

fun shouldInclude(projectName: String, mcVersion: String): Boolean {
	if (enabledVersionsFilter != null && mcVersion !in enabledVersionsFilter && projectName !in enabledVersionsFilter) {
		return false
	}
	return ciVersions == null || projectName in ciVersions
}

fun isSupported(minorVersion: Int, loader: String): Boolean =
	when (loader) {
		"fabric" -> minorVersion >= 16
		"neoforge" -> minorVersion >= 20
		else -> true
	}

stonecutter {
	val modloaderEntries = mutableListOf<Triple<String, String, String>>()

	if (enableDeobfuscated) {
		for (mcVersion in deobfuscatedVersions) {
			for (loader in deobfuscatedLoaders) {
				val projectName = "$mcVersion-$loader"
				if (shouldInclude(projectName, mcVersion)) {
					modloaderEntries.add(Triple(projectName, mcVersion, "build.deobfuscated.gradle.kts"))
				}
			}
		}
	}

	val obfuscatedVersions = buildList {
		if (enableLegacyForge) addAll(legacyForgeVersions)
		if (enableModernObfuscated) addAll(modernObfuscatedVersions)
	}

	for (mcVersion in obfuscatedVersions) {
		for (loader in enabledLoaders) {
			val minorVersion = mcVersion.split(".").getOrNull(1)?.toIntOrNull() ?: continue
			if (!isSupported(minorVersion, loader)) continue
			val projectName = "$mcVersion-$loader"
			if (shouldInclude(projectName, mcVersion)) {
				modloaderEntries.add(Triple(projectName, mcVersion, "build.$loader.gradle.kts"))
			}
		}
	}

	if (modloaderEntries.isNotEmpty()) {
		val activeModloader = file("modloaders/.sc_active_version")
			.takeIf { it.exists() }
			?.readText()
			?.trim()
			?.takeIf { it.isNotEmpty() }
			?: "1.21.1-fabric"

		create("modloaders") {
			for ((projectName, mcVersion, buildScript) in modloaderEntries) {
				version(projectName, mcVersion).buildscript = buildScript
			}
			if (modloaderEntries.none { it.first == activeModloader }) {
				val activeMc = activeModloader.substringBefore('-')
				val activeLoader = activeModloader.substringAfter('-')
				val activeMajor = activeMc.substringBefore('.').toIntOrNull() ?: 1
				val activeScript = if (activeMajor >= 26) {
					"build.deobfuscated.gradle.kts"
				} else {
					"build.$activeLoader.gradle.kts"
				}
				version(activeModloader, activeMc).buildscript = activeScript
			}
			vcsVersion = activeModloader
		}
	}
}

rootProject.name = providers.gradleProperty("mod.id").orElse("modtemplate").get()
include("common")
