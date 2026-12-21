import org.gradle.api.DefaultTask
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.TaskAction

plugins {
	id("java")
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
		val targetFile = outputDir.file("$pkgPath/BuildConstants.java").get().asFile
		targetFile.parentFile.mkdirs()

		fun escapeJava(value: String): String =
			value.replace("\\", "\\\\").replace("\"", "\\\"")

		targetFile.writeText(
			"""
			package $pkg;

			public final class BuildConstants {
				public static final String MOD_ID = "${escapeJava(modId.get())}";
				public static final String MOD_FRIENDLY_NAME = "${escapeJava(modName.get())}";
				public static final String MOD_VERSION = "${escapeJava(modVersion.get())}";
				public static final String MOD_AUTHOR = "${escapeJava(modAuthor.get())}";
				public static final String MOD_DESCRIPTION = "${escapeJava(modDescription.get())}";
				public static final String MOD_URL = "${escapeJava(modUrl.get())}";

				private BuildConstants() {}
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
	outputDir.set(layout.buildDirectory.dir("generated/sources/buildConstants/java/main"))
}

sourceSets.main {
	java.srcDir(generateBuildConstants)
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
