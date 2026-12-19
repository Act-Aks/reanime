@file:Suppress("UnstableApiUsage")

pluginManagement {
    includeBuild("build-logic")
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

rootProject.name = "ReAnime"

include(":app")
include(":core:domain", ":core:network", ":core:designsystem", ":core:screen")
include(":source:reanime")
include(":feature:home:domain", ":feature:home:data", ":feature:home:presentation")
include(":feature:details:domain", ":feature:details:data", ":feature:details:presentation")
include(":feature:settings:domain", ":feature:settings:data", ":feature:settings:presentation")
