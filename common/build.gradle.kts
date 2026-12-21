import org.gradle.api.DefaultTask
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.TaskAction
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
	alias(libs.plugins.kotlin.jvm)
}

abstract class GenerateBuildConstantsTask : DefaultTask() {
	@get:Input
	abstract val modGroup: Property<String>

	@get:Input
	abstract val modId: Property<String>

	@get:Input
	abstract val modName: Property<String>

	@get:Input
	abstract val modVersion: Property<String>

	@get:Input
	abstract val modAuthor: Property<String>

	@get:Input
	abstract val modDescription: Property<String>

	@get:Input
	abstract val modUrl: Property<String>

	@get:OutputDirectory
	abstract val outputDir: DirectoryProperty

	@TaskAction
	fun generate() {
		val pkg = "${modGroup.get()}.${modId.get()}"
		val pkgPath = pkg.replace('.', '/')
		val targetFile = outputDir.file("$pkgPath/BuildConstants.kt").get().asFile
		targetFile.parentFile.mkdirs()

		fun escapeKotlin(value: String): String =
			value.replace("\\", "\\\\").replace("\"", "\\\"").replace("$", "\\$")

		targetFile.writeText(
			"""
			package $pkg

			object BuildConstants {
				const val MOD_ID: String = "${escapeKotlin(modId.get())}"
				const val MOD_FRIENDLY_NAME: String = "${escapeKotlin(modName.get())}"
				const val MOD_VERSION: String = "${escapeKotlin(modVersion.get())}"
				const val MOD_AUTHOR: String = "${escapeKotlin(modAuthor.get())}"
				const val MOD_DESCRIPTION: String = "${escapeKotlin(modDescription.get())}"
				const val MOD_URL: String = "${escapeKotlin(modUrl.get())}"
			}
			""".trimIndent() + "\n"
		)
	}
}

val generateBuildConstants = tasks.register<GenerateBuildConstantsTask>("generateBuildConstants") {
	modGroup.set(providers.gradleProperty("mod.group").orElse("com.example"))
	modId.set(providers.gradleProperty("mod.id").orElse("modtemplate"))
	modName.set(providers.gradleProperty("mod.name").orElse("ModTemplate"))
	val baseVersion = providers.gradleProperty("mod.version").orElse("1.0.0")
	val channelTag = providers.gradleProperty("mod.channel_tag").orElse("")
	modVersion.set(baseVersion.zip(channelTag) { v, c -> "$v$c" })
	modAuthor.set(providers.gradleProperty("mod.authors").orElse("YourName"))
	modDescription.set(providers.gradleProperty("mod.description").orElse(""))
	modUrl.set(providers.gradleProperty("mod.homepage_url").orElse("https://github.com/example/multi-version-template"))
	outputDir.set(layout.buildDirectory.dir("generated/sources/buildConstants/kotlin/main"))
}

sourceSets.main {
	kotlin.srcDir(generateBuildConstants)
}

group = "${providers.gradleProperty("mod.group").orElse("com.example").get()}.${providers.gradleProperty("mod.id").orElse("modtemplate").get()}"
version = providers.gradleProperty("mod.version").orElse("1.0.0").get()

repositories {
	mavenCentral()
}

java {
	sourceCompatibility = JavaVersion.VERSION_1_8
	targetCompatibility = JavaVersion.VERSION_1_8
}

kotlin {
	compilerOptions {
		jvmTarget.set(JvmTarget.JVM_1_8)
	}
}

dependencies {
	implementation(libs.jackson.core)
	implementation(libs.jackson.dataformat.yaml)
	implementation(libs.jackson.databind)
	implementation(libs.jackson.annotations)
	implementation(libs.snakeyaml)
	compileOnly(libs.slf4j.api)
}

tasks.test {
	useJUnitPlatform()
}
