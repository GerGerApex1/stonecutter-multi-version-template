@file:Suppress("unused", "DuplicatedCode")

import ProjectConfiguration.configureDependencies
import ProjectConfiguration.configureIdea
import ProjectConfiguration.configureJarTask
import ProjectConfiguration.configureJava
import ProjectConfiguration.configureKotlin
import ProjectConfiguration.configureProcessResources
import ProjectConfiguration.registerBuildAndCollectTask
import Publishing.configurePublishing
import ShadowTask.configureShadow
import Utils.isVersionDeobfuscated
import Utils.resolveJavaVersion
import dev.kikugie.stonecutter.build.StonecutterBuildExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.internal.extensions.stdlib.toDefaultLowerCase
import org.gradle.kotlin.dsl.*
import javax.inject.Inject

fun Project.prop(name: String): String = (findProperty(name) ?: "").toString()

fun Project.propTrue(name: String, default: Boolean = false): Boolean =
	findProperty(name)?.toString()?.trim()?.toDefaultLowerCase()?.let { it == "true" } ?: default

fun Project.env(variable: String): String? = providers.environmentVariable(variable).orNull

fun Project.envTrue(variable: String): Boolean = env(variable)?.toDefaultLowerCase() == "true"

abstract class ModPlatformPlugin @Inject constructor() : Plugin<Project> {
	override fun apply(project: Project) = with(project) {
		val stonecutter = extensions.getByType<StonecutterBuildExtension>()

		val inferredLoader = project.buildFile.name.substringAfter('.').replace(".gradle.kts", "")
		val extension = extensions.create("platform", ModPlatformExtension::class.java).apply {
			loader.convention(Loader.valueOf(inferredLoader.uppercase()))
			jarTask.convention("shadowJar")
			sourcesJarTask.convention("sourcesJar")
		}

		listOf(
			"org.jetbrains.kotlin.jvm",
			"com.google.devtools.ksp",
			"xyz.wagyourtail.jvmdowngrader",
			"com.gradleup.shadow",
		).forEach { apply(plugin = it) }

		if (listOf(Loader.FABRIC, Loader.NEOFORGE, Loader.FORGE).contains(extension.loader.get())) {
			apply(plugin = "gg.essential.loom")
		}

		configureDependencies(stonecutter, extension)

		afterEvaluate {
			configureProject(extension)
		}
	}

	private fun Project.configureProject(extension: ModPlatformExtension) {
		val loader = extension.loader.get()
		val modId = prop("mod.id")
		val modVersion = prop("mod.version")
		val channelTag = prop("mod.channel_tag")
		val mcVersion = prop("loader.minecraft")
		val stonecutter = extensions.getByType<StonecutterBuildExtension>()

		listOf(
			"java",
			"me.modmuss50.mod-publish-plugin",
			"idea",
		).forEach { apply(plugin = it) }

		version = "$modVersion$channelTag+$mcVersion-${loader.loader}"
		val resolvedJava = resolveJavaVersion()
		extension.requiredJava.set(resolvedJava)

		val defaultFinalJarTask = when {
			isVersionDeobfuscated() -> "shadowJar"
			JavaVersion.current() > resolvedJava -> "shadeDowngradedApi"
			else -> "remapJar"
		}
		extension.jarTask.set(defaultFinalJarTask)

		if (loader === Loader.FABRIC) {
			extension.dependencies {
				required("java") {
					versionRange = ">=${resolvedJava.majorVersion}"
				}
			}
		}

		val enableMixins = propTrue("enable.mixins", true) && stonecutter.eval(stonecutter.current.version, ">=1.16")

		configureJarTask(modId, loader, enableMixins)
		configureShadow()
		configureIdea()
		configureProcessResources(
			stonecutter = stonecutter,
			loader = loader,
			modId = modId,
			modVersion = "$modVersion$channelTag",
			mcVersion = mcVersion,
			extension = extension,
			requiredJava = resolvedJava,
			enableMixins = enableMixins
		)
		configureJava(resolvedJava)
		configureKotlin(resolvedJava)
		registerBuildAndCollectTask(extension, "$modVersion$channelTag")
		configurePublishing(
			extension,
			loader.loader,
			stonecutter,
			"$modVersion$channelTag",
			channelTag,
			version.toString()
		)
	}
}
