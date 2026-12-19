package com.reanime.convention

import com.reanime.convention.internal.applyPlugins
import com.reanime.convention.internal.version
import dev.detekt.gradle.Detekt
import dev.detekt.gradle.extensions.DetektExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.withType
import org.jlleitschuh.gradle.ktlint.KtlintExtension

class KotlinQualityConventionPlugin : Plugin<Project> {

    override fun apply(target: Project) = with(target) {
        applyPlugins("detekt", "ktlint")

        extensions.configure<KtlintExtension> {
            version.set(target.version("ktlint"))
            filter {
                exclude { element ->
                    val path = element.file.invariantSeparatorsPath
                    path.contains("/build/") || path.contains("/.gradle/")
                }
            }
        }
        tasks.matching { it.name == "check" }.configureEach {
            dependsOn("ktlintCheck")
        }

        extensions.configure<DetektExtension> {
            toolVersion.set(version("detekt"))

            // Analyze conventional Kotlin source sets.
            source.setFrom(
                "src/main/kotlin",
                "src/test/kotlin",
                "src/androidTest/kotlin"
            )

            // Analyze this project's Gradle build script as well.
            source.from(
                layout.projectDirectory.file("build.gradle.kts")
            )

            config.from(rootProject.file("config/detekt/detekt.yml"))
            buildUponDefaultConfig.set(true)

            parallel.set(true)
            autoCorrect.set(false)
            ignoreFailures.set(false)

            basePath.set(rootProject.projectDir)

            // Central report directory.
            reportsDir.set(
                rootProject.layout.buildDirectory.dir("reports/detekt")
            )
        }

        tasks.withType<Detekt>().configureEach {
            group = "verification"
            description = "Runs Detekt static analysis for this project."

            // Never analyze generated or build outputs.
            exclude("**/build/**")
            exclude("**/.gradle/**")
            exclude("**/generated/**")

            reports {
                checkstyle.required.set(true)
                checkstyle.outputLocation.set(
                    layout.buildDirectory.file("reports/detekt/detekt.xml")
                )

                html.required.set(true)
                html.outputLocation.set(
                    layout.buildDirectory.file("reports/detekt/detekt.html")
                )

                sarif.required.set(true)
                sarif.outputLocation.set(
                    layout.buildDirectory.file("reports/detekt/detekt.sarif")
                )

                markdown.required.set(true)
                markdown.outputLocation.set(
                    layout.buildDirectory.file("reports/detekt/detekt.md")
                )
            }
        }
    }
}
