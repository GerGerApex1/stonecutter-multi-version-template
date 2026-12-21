import Utils.isVersionDeobfuscated
import Utils.resolveJavaVersion
import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar
import net.fabricmc.loom.task.RemapJarTask
import org.gradle.api.Project
import org.gradle.jvm.tasks.Jar
import org.gradle.kotlin.dsl.assign
import org.gradle.kotlin.dsl.named
import xyz.wagyourtail.jvmdg.gradle.task.DowngradeJar
import xyz.wagyourtail.jvmdg.gradle.task.ShadeJar

object ShadowTask {
	fun Project.configureShadow() {
		configureShadowJar()
		createShadowImplConfiguration()
	}

	fun Project.configureDeobfuscatedJar() {
		tasks.named<Jar>("jar") {
			archiveClassifier.set("thin")
		}
		tasks.named<ShadowJar>("shadowJar") {
			archiveClassifier.set("")
		}
		tasks.named("assemble") {
			dependsOn(tasks.named("shadowJar"))
		}
	}

	fun Project.configureManagedDowngrade() {
		tasks.named<Jar>("jar") {
			archiveClassifier.set("thin")
		}

		tasks.named<RemapJarTask>("remapJar") {
			dependsOn(tasks.named("shadowJar"))
			inputFile.set(tasks.named<ShadowJar>("shadowJar").flatMap { it.archiveFile })
			archiveClassifier.set("remapped")
		}

		tasks.named<DowngradeJar>("downgradeJar") {
			dependsOn(tasks.named("remapJar"))
			inputFile.set(tasks.named<RemapJarTask>("remapJar").flatMap { it.archiveFile })
			archiveClassifier = "downgradedJar"
			downgradeTo = resolveJavaVersion()
		}

		tasks.named<ShadeJar>("shadeDowngradedApi") {
			dependsOn(tasks.named("downgradeJar"))
			inputFile.set(tasks.named<DowngradeJar>("downgradeJar").flatMap { it.archiveFile })
			archiveClassifier = ""
		}

		tasks.named("assemble") {
			dependsOn(tasks.named("shadeDowngradedApi"))
		}
	}

	fun Project.configureDirectRemap() {
		tasks.named<Jar>("jar") {
			archiveClassifier.set("thin")
		}
		pluginManager.withPlugin("gg.essential.loom") {
			tasks.named<RemapJarTask>("remapJar") {
				dependsOn("shadowJar")
				inputFile.set(tasks.named<ShadowJar>("shadowJar").flatMap { it.archiveFile })
				archiveClassifier.set("")
			}
			tasks.named("assemble") {
				dependsOn(tasks.named("remapJar"))
			}
		}
	}

	fun Project.configureShadowJar() {
		val shadePrefix = "${prop("mod.group")}.${prop("mod.id")}.shaded"
		val classifier = if (isVersionDeobfuscated()) "" else "shadow"
		pluginManager.withPlugin("com.gradleup.shadow") {
			tasks.named<ShadowJar>("shadowJar") {
				relocate("com.fasterxml.jackson", "$shadePrefix.fasterxml.jackson")
				relocate("org.yaml.snakeyaml", "$shadePrefix.org.yaml.snakeyaml")
				relocate("kotlin", "$shadePrefix.kotlin")
				relocate("org.jetbrains.annotations", "$shadePrefix.org.jetbrains.annotations")
				relocate("org.intellij.lang.annotations", "$shadePrefix.org.intellij.lang.annotations")
				exclude("module-info.class", "META-INF/versions/*/module-info.class")
				archiveClassifier.set(classifier)
			}
		}
	}

	fun Project.createShadowImplConfiguration() {
		val shadowImpl = configurations.maybeCreate("shadowImpl").apply {
			isCanBeResolved = true
			isCanBeConsumed = false
		}
		val commonDep = configurations.maybeCreate("common").apply {
			isCanBeResolved = true
			isCanBeConsumed = false
		}

		tasks.named<ShadowJar>("shadowJar") {
			configurations = listOf(commonDep, shadowImpl)
		}
	}
}
