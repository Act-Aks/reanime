plugins {
    alias(libs.plugins.reanime.android.application)
    alias(libs.plugins.reanime.android.compose)
    alias(libs.plugins.reanime.android.compose.di)
    alias(libs.plugins.reanime.android.testing)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.reanime.app"
    buildFeatures {
        resValues = true
        buildConfig = true
    }
    defaultConfig {
        applicationId = libs.versions.projectApplicationId.get()
        versionCode = libs.versions.projectVersionCode.get().toInt()
        versionName = libs.versions.projectVersion.get()
        resValue("string", "app_name", libs.versions.projectApplicationName.get())
    }
    buildTypes {
        debug { applicationIdSuffix = ".debug" }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
}

dependencies {
    implementation(projects.core.domain)
    implementation(projects.core.network)
    implementation(projects.source.reanime)
    implementation(projects.core.designsystem)
    implementation(projects.feature.home.data)
    implementation(projects.feature.home.presentation)
    implementation(projects.feature.details.data)
    implementation(projects.feature.details.presentation)
    implementation(projects.feature.settings.data)
    implementation(projects.feature.settings.presentation)
    testImplementation(projects.feature.home.domain)
    testImplementation(projects.feature.details.domain)
    implementation(libs.compose.material3)
    implementation(libs.compose.animation.core)
    implementation(libs.compose.foundation)
    implementation(libs.activity.compose)
    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.navigation3.runtime)
    implementation(libs.navigation3.ui)
    implementation(libs.lifecycle.viewmodel.navigation3)
    implementation(libs.serialization.core)
    implementation(libs.savedstate)
    implementation(libs.ktor.client.core)
    implementation(libs.coil)
    implementation(libs.coil.network.ktor3)
    testImplementation(libs.serialization.json)
}
