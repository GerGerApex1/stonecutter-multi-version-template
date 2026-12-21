import ShadowTask.configureDeobfuscatedJar
import ShadowTask.configureDirectRemap
import ShadowTask.configureManagedDowngrade
import Utils.isVersionDeobfuscated
import Utils.resolveJavaVersion
import Utils.supportsJarInJar
import dev.kikugie.stonecutter.build.StonecutterBuildExtension
import org.gradle.api.JavaVersion
import org.gradle.api.NamedDomainObjectContainer
import org.gradle.api.Project
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.tasks.Copy
import org.gradle.jvm.tasks.Jar
import org.gradle.kotlin.dsl.expand
import org.gradle.kotlin.dsl.named
import org.gradle.kotlin.dsl.register
import org.gradle.kotlin.dsl.withType
import org.gradle.language.jvm.tasks.ProcessResources
import org.gradle.plugins.ide.idea.model.IdeaModel
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension
import java.util.Locale

object ProjectConfiguration {
	fun buildDependenciesBlock(
		isFabric: Boolean, modId: String, deps: DependenciesConfig
	): String = if (isFabric) {
		buildString {
			fun joinGroup(
				name: String, container: NamedDomainObjectContainer<Dependency>
			): String? {
				if (container.isEmpty()) return null
				val entries = container.joinToString(",\n    ") {
					"\"${it.modid.get()}\": \"${it.versionRange.get()}\""
				}
				return "\n  \"$name\": {\n    $entries\n  }"
			}

			val groups = listOfNotNull(
				joinGroup("depends", deps.required),
				joinGroup("recommends", deps.optional),
				joinGroup("breaks", deps.incompatible)
			)

			append(groups.joinToString(","))
		}
	} else {
		buildString {
			fun appendBlock(container: NamedDomainObjectContainer<Dependency>, type: String) {
				container.forEach {
					appendLine(
						"""

						[[dependencies.$modId]]
						modId = "${it.modid.get()}"
						side = "${it.environment.get().uppercase(Locale.getDefault())}"
						versionRange = "${it.forgeVersionRange.get()}"
						mandatory = ${if (type == "required") "true" else "false"}
						type = "$type"
						""".trimIndent()
					)
				}
			}

			appendBlock(deps.required, "required")
			appendBlock(deps.optional, "optional")
			appendBlock(deps.incompatible, "incompatible")
		}
	}

	fun Project.configureJarTask(modId: String, loader: Loader, enableMixins: Boolean) {
		tasks.withType<Jar>().configureEach {
			archiveBaseName.set(modId)
			if (loader == Loader.FORGE && enableMixins) {
				manifest {
					attributes(mapOf("MixinConfigs" to "$modId.mixins.json"))
				}
			}
		}
	}

	fun Project.configureJava(requiredJava: JavaVersion) {
		extensions.configure<JavaPluginExtension>("java") {
			withSourcesJar()
			withJavadocJar()
			sourceCompatibility = requiredJava
			targetCompatibility = requiredJava
		}
		tasks.withType<org.gradle.api.tasks.javadoc.Javadoc>().configureEach {
			isFailOnError = false
			(options as? org.gradle.external.javadoc.StandardJavadocDocletOptions)
				?.addStringOption("Xdoclint:none", "-quiet")
		}
	}

	fun Project.configureKotlin(requiredJava: JavaVersion) {
		val target = JvmTarget.fromTarget(requiredJava.toString())
		extensions.configure(KotlinJvmProjectExtension::class.java) {
			compilerOptions {
				jvmTarget.set(target)
			}
		}
	}

	fun Project.configureIdea() {
		extensions.configure<IdeaModel>("idea") {
			module {
				isDownloadJavadoc = true
				isDownloadSources = true
			}
		}
	}

	fun Project.configureProcessResources(
		stonecutter: StonecutterBuildExtension,
		loader: Loader,
		modId: String,
		modVersion: String,
		mcVersion: String,
		extension: ModPlatformExtension,
		requiredJava: JavaVersion,
		enableMixins: Boolean
	) {
		tasks.named<ProcessResources>("processResources") {
			dependsOn(tasks.named("stonecutterGenerate"))
			dependsOn("kspKotlin")

			val isFabric = loader == Loader.FABRIC
			val modGroup = prop("mod.group")
			val rawEnvironment = prop("mod.environment").trim().lowercase(Locale.ROOT).ifEmpty { "both" }
			val fabricEnvironment = when (rawEnvironment) {
				"client" -> "client"
				"server" -> "server"
				else -> "*"
			}

			val mixinJavaCompat = when {
				requiredJava.majorVersion.toInt() >= 21 -> "JAVA_21"
				requiredJava.majorVersion.toInt() >= 17 -> "JAVA_17"
				requiredJava.majorVersion.toInt() >= 16 -> "JAVA_16"
				else -> "JAVA_8"
			}

			filesMatching("*.mixins.json") {
				expand(
					"group" to modGroup,
					"id" to modId,
					"java" to mixinJavaCompat
				)
				if (rawEnvironment == "server") {
					filter { line -> line.replace("\"ExampleClientMixin\"", "") }
				}
			}
			if (!enableMixins) {
				exclude("*.mixins.json")
			}

			var contributors = prop("mod.contributors")
			var authors = prop("mod.authors")
			var issuesUrl = prop("mod.issues_url")
			if (issuesUrl.isBlank()) issuesUrl = prop("mod.sources_url") + "/issues"

			if (isFabric) {
				contributors = contributors.split(",")
					.map { it.trim() }
					.filter { it.isNotEmpty() }
					.joinToString("\", \"")
				authors = authors.split(",")
					.map { it.trim() }
					.filter { it.isNotEmpty() }
					.joinToString("\", \"")
			}

			val dependencies = buildDependenciesBlock(isFabric, modId, extension.dependencies)
			val accessWidenerFile = if (isVersionDeobfuscated()) {
				"$modId.official.accesswidener"
			} else {
				"$modId.accesswidener"
			}
			val tomlMixinsBlock = if (enableMixins) {
				"\n[[mixins]]\nconfig = \"$modId.mixins.json\"\n"
			} else {
				""
			}

			val props = mapOf(
				"version" to modVersion,
				"minecraft" to mcVersion,
				"id" to modId,
				"name" to prop("mod.name"),
				"group" to modGroup,
				"authors" to authors,
				"contributors" to contributors,
				"license" to prop("mod.license"),
				"description" to prop("mod.description"),
				"issues_url" to issuesUrl,
				"homepage_url" to prop("mod.homepage_url"),
				"sources_url" to prop("mod.sources_url"),
				"discord_url" to prop("mod.discord_url"),
				"environment" to fabricEnvironment,
				"access_widener" to accessWidenerFile,
				"toml_mixins" to tomlMixinsBlock,
				"dependencies" to dependencies
			)

			when (loader) {
				Loader.FABRIC -> {
					val clientClass = "\"$modGroup.$modId.platform.fabric.FabricClientEntrypoint\""
					filesMatching("fabric.mod.json") {
						expand(props)
						filter { line ->
							var updated = line
								.replace("[\"\"]", "[]")
								.replace("\"dependencies\": {}", dependencies)
							if (!enableMixins) {
								updated = updated.replace("\"$modId.mixins.json\"", "")
							}
							if (rawEnvironment == "server") {
								updated = updated.replace(clientClass, "")
							}
							updated
						}
					}
					exclude(
						"META-INF/mods.toml",
						"META-INF/neoforge.mods.toml",
						"aw/*.cfg",
						".cache",
						"pack.mcmeta"
					)
				}

				Loader.NEOFORGE -> {
					val usesLegacyModsToml = !stonecutter.eval(stonecutter.current.version, ">=1.20.5")
					if (usesLegacyModsToml) {
						filesMatching("META-INF/mods.toml") { expand(props) }
						exclude(
							"META-INF/neoforge.mods.toml",
							"fabric.mod.json",
							"*.accesswidener",
							".cache",
							"pack.mcmeta"
						)
					} else {
						filesMatching("META-INF/neoforge.mods.toml") { expand(props) }
						exclude(
							"META-INF/mods.toml",
							"fabric.mod.json",
							"*.accesswidener",
							".cache",
							"pack.mcmeta"
						)
					}
				}

				Loader.FORGE -> {
					filesMatching("META-INF/mods.toml") { expand(props) }
					exclude(
						"META-INF/neoforge.mods.toml",
						"fabric.mod.json",
						"*.accesswidener",
						".cache"
					)
				}

				else -> {}
			}
		}
	}

	fun Project.configureDependencies(
		stonecutter: StonecutterBuildExtension,
		modPlatformExtension: ModPlatformExtension,
	) {
		val shadowImpl = configurations.maybeCreate("shadowImpl").apply {
			isCanBeResolved = true
			isCanBeConsumed = false
			isCanBeDeclared = true
		}
		val includeDependency = configurations.maybeCreate("includeDep").apply {
			isCanBeConsumed = false
			isCanBeDeclared = true
		}
		val commonDependency = configurations.maybeCreate("common").apply {
			isCanBeResolved = true
			isCanBeConsumed = false
			isCanBeDeclared = true
		}
		configurations.matching { it.name == "implementation" }.all {
			extendsFrom(shadowImpl)
			extendsFrom(includeDependency)
			extendsFrom(commonDependency)
		}
		if (supportsJarInJar(modPlatformExtension.loader.get().loader)) {
			pluginManager.withPlugin("gg.essential.loom") {
				configurations.matching { it.name == "include" }.all {
					extendsFrom(includeDependency)
				}
			}
		}

		afterEvaluate {
			if (stonecutter.eval(stonecutter.current.version, ">=26.1")) {
				configureDeobfuscatedJar()
			} else {
				val needDowngrade = JavaVersion.current() > resolveJavaVersion()
				if (needDowngrade) {
					configureManagedDowngrade()
				} else {
					configureDirectRemap()
				}
			}
		}
	}

	fun Project.registerBuildAndCollectTask(
		extension: ModPlatformExtension,
		modVersion: String
	) {
		tasks.register<Copy>("buildAndCollect") {
			group = "build"
			from(
				tasks.named(extension.jarTask.get()),
				tasks.named(extension.sourcesJarTask.get()),
				tasks.named("javadocJar")
			)
			into(rootProject.layout.buildDirectory.file("libs/$modVersion"))
			dependsOn("build")
		}
	}
}
