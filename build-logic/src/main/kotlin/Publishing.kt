import dev.kikugie.stonecutter.build.StonecutterBuildExtension
import me.modmuss50.mpp.ModPublishExtension
import me.modmuss50.mpp.ReleaseType
import org.gradle.api.Project
import org.gradle.api.provider.Property
import org.gradle.jvm.tasks.Jar
import org.gradle.kotlin.dsl.assign

object Publishing {
	fun Project.configurePublishing(
		ext: ModPlatformExtension,
		loader: String,
		stonecutter: StonecutterBuildExtension,
		modVersion: String,
		channelTag: String,
		fullVersion: String,
	) {
		val additionalVersions =
			(findProperty("publish.additionalVersions") as String?)?.split(',')?.map(String::trim)
				?.filter(String::isNotEmpty).orEmpty()

		val releaseType = ReleaseType.of(
			channelTag.substringAfter('-').substringBefore('.').ifEmpty { "stable" }
		)

		extensions.configure<ModPublishExtension>("publishMods") {
			if (prop("dont.publish") == "true") {
				return@configure
			}
			val mrStaging = envTrue("TEST_PUBLISHING_WITH_MR_STAGING")
			val enableCurseforge = envTrue("ENABLE_CURSEFORGE")

			val modrinthAccessToken = env("MODRINTH_API_TOKEN")
			val curseforgeAccessToken = env("CURSEFORGE_API_TOKEN")
			if (!envTrue("ENABLE_PUBLISHING")) {
				dryRun = true
			}

			val displayVersion = stonecutter.current.version
			val publishMcVersion = prop("loader.minecraft").ifBlank { displayVersion }
			val deps = ext.dependencies

			val prebuiltDir = rootProject.file("build/libs/$modVersion")
			val prebuiltJar = prebuiltDir.resolve("${prop("mod.id")}-$fullVersion.jar")
			val prebuiltSourcesJar = prebuiltDir.resolve("${prop("mod.id")}-$fullVersion-sources.jar")

			if (prebuiltJar.exists()) {
				file.set(prebuiltJar)
			} else {
				val jarTask = tasks.named(ext.jarTask.get()).map { it as Jar }
				file.set(jarTask.flatMap(Jar::getArchiveFile))
			}

			if (prebuiltSourcesJar.exists()) {
				additionalFiles.from(prebuiltSourcesJar)
			} else {
				val srcJarTask = tasks.named(ext.sourcesJarTask.get()).map { it as Jar }
				additionalFiles.from(srcJarTask.flatMap(Jar::getArchiveFile))
			}

			type = releaseType
			version = fullVersion
			val changelogFile = rootProject.file("CHANGELOG.md")
			changelog.set(if (changelogFile.exists()) changelogFile.readText() else "")
			modLoaders.add(loader)

			displayName =
				"${prop("mod.name")} $modVersion ${loader.replaceFirstChar(Char::titlecase)} $displayVersion"

			if (project.prop("publish.modrinth").isNotBlank()) {
				modrinth(deps, publishMcVersion, additionalVersions, mrStaging, modrinthAccessToken)
			}
			if (!mrStaging && enableCurseforge && project.prop("publish.curseforge").isNotBlank()) {
				curseforge(deps, publishMcVersion, additionalVersions, curseforgeAccessToken)
			}
		}
	}

	private fun whenNotNull(stringProp: Property<String>, action: (String) -> Unit) {
		if (!stringProp.orNull.isNullOrBlank()) action(stringProp.get())
	}

	private fun ModPublishExtension.modrinth(
		deps: DependenciesConfig,
		currentVersion: String,
		additionalVersions: List<String>,
		staging: Boolean,
		accessTokenValue: String?
	) = modrinth {
		if (staging) apiEndpoint = "https://staging-api.modrinth.com/v2"
		projectId = project.prop("publish.modrinth")
		accessToken = accessTokenValue
		minecraftVersions.addAll(listOf(currentVersion) + additionalVersions)

		if (!staging) {
			deps.required.forEach { dep -> whenNotNull(dep.modrinth) { requires(it) } }
			deps.optional.forEach { dep -> whenNotNull(dep.modrinth) { optional(it) } }
			deps.incompatible.forEach { dep -> whenNotNull(dep.modrinth) { incompatible(it) } }
			deps.embeds.forEach { dep -> whenNotNull(dep.modrinth) { embeds(it) } }
		}
	}

	private fun ModPublishExtension.curseforge(
		deps: DependenciesConfig,
		currentVersion: String,
		additionalVersions: List<String>,
		accessTokenValue: String?
	) = curseforge {
		projectId = project.prop("publish.curseforge")
		accessToken = accessTokenValue
		minecraftVersions.addAll(listOf(currentVersion) + additionalVersions)

		deps.required.forEach { dep -> whenNotNull(dep.curseforge) { requires(it) } }
		deps.optional.forEach { dep -> whenNotNull(dep.curseforge) { optional(it) } }
		deps.incompatible.forEach { dep -> whenNotNull(dep.curseforge) { incompatible(it) } }
		deps.embeds.forEach { dep -> whenNotNull(dep.curseforge) { embeds(it) } }
	}
}
