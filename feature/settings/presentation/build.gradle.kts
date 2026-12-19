plugins {
    alias(libs.plugins.reanime.android.library)
    alias(libs.plugins.reanime.android.compose)
    alias(libs.plugins.reanime.android.compose.di)
    alias(libs.plugins.kotlin.serialization)
}

android { namespace = "com.reanime.feature.settings.presentation" }

dependencies {
    implementation(projects.core.screen)
    implementation(projects.core.designsystem)
    implementation(projects.feature.settings.domain)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)
    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.navigation3.runtime)
    implementation(libs.serialization.core)
}
