import dev.detekt.gradle.Detekt

plugins {
    alias(libs.plugins.reanime.kotlin.quality)
}

ktlint {
    kotlinScriptAdditionalPaths {
        include(fileTree("build-logic") { include("settings.gradle.kts") })
    }
}

detekt {
    // Root and included-build settings; the convention module checks its own sources.
    source.setFrom(
        "settings.gradle.kts",
        "build.gradle.kts",
        "build-logic/settings.gradle.kts"
    )

    config.from(rootProject.file("config/detekt/detekt.yml"))
    buildUponDefaultConfig.set(true)

    parallel.set(true)
    basePath.set(rootProject.projectDir)
}

tasks.withType<Detekt>().configureEach {
    group = "verification"
    description = "Runs Detekt static analysis."

    exclude("**/build/**")
    exclude("**/.gradle/**")
    exclude("**/generated/**")

    reports {
        checkstyle.required.set(true)
        html.required.set(true)
        sarif.required.set(true)
        markdown.required.set(true)
    }
}

tasks.register("verifyFoundation") {
    group = "verification"
    description =
        "Checks formatting, static analysis, tests, Android lint, and debug assembly."

    dependsOn(
        "ktlintCheck",
        "detekt",
        "verifyModuleDependencies",
        ":app:check",
        ":app:testDebugUnitTest",
        ":core:designsystem:check",
        ":core:screen:check",
        ":feature:home:domain:check",
        ":feature:home:data:check",
        ":feature:home:presentation:check",
        ":feature:home:presentation:testDebugUnitTest",
        ":feature:details:domain:check",
        ":feature:details:data:check",
        ":feature:details:presentation:check",
        ":feature:details:presentation:testDebugUnitTest",
        ":feature:settings:domain:check",
        ":feature:settings:data:check",
        ":feature:settings:presentation:check",
        ":core:network:check",
        ":core:domain:check",
        ":source:reanime:check",
        ":app:lintDebug",
        ":app:assembleDebug"
    )

    dependsOn(
        gradle.includedBuild("build-logic").task(":convention:check")
    )
}

val verifyModuleDependencies = tasks.register("verifyModuleDependencies") {
    group = "verification"
    description = "Checks the allowed project dependencies between app layers."
}

gradle.projectsEvaluated {
    val violations = subprojects.flatMap { consumer ->
        consumer.configurations.flatMap { configuration ->
            configuration.dependencies.withType<ProjectDependency>().mapNotNull { dependency ->
                val target = dependency.path
                // AGP wires Android library tests to their own main variant.
                val allowed = target == consumer.path || allowsModuleDependency(consumer.path, target)
                if (allowed) null else "${consumer.path} → $target"
            }
        }
    }.distinct().sorted()
    verifyModuleDependencies.configure {
        inputs.property("violations", violations)
        doLast {
            check(violations.isEmpty()) { violations.joinToString("\n", "Forbidden project dependencies:\n") }
        }
    }
}

fun allowsModuleDependency(consumer: String, target: String): Boolean {
    val feature = consumer.substringBeforeLast(':')
    return when {
        consumer == ":app" -> true

        consumer == ":core:network" || consumer == ":core:designsystem" -> target == ":core:domain"

        consumer.startsWith(":core:") -> false

        consumer.startsWith(":source:") -> target in setOf(":core:domain", ":core:network")

        feature.startsWith(":feature:") -> when (consumer.substringAfterLast(':')) {
            "domain" -> target == ":core:domain"
            "data" -> target in setOf("$feature:domain", ":core:domain") || target.startsWith(":source:")
            "presentation" -> target in setOf("$feature:domain", ":core:domain", ":core:designsystem", ":core:screen")
            else -> false
        }

        else -> false
    }
}

tasks.register("verifyRelease") {
    group = "verification"
    description =
        "Checks release lint and R8/resource shrinking without signing or publishing."

    dependsOn(
        ":app:lintRelease",
        ":app:assembleRelease"
    )
}
