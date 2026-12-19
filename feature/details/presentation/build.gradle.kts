plugins {
    alias(libs.plugins.reanime.android.library)
    alias(libs.plugins.reanime.android.compose)
    alias(libs.plugins.reanime.android.compose.di)
    alias(libs.plugins.reanime.android.testing)
    alias(libs.plugins.kotlin.serialization)
}

android { namespace = "com.reanime.feature.details.presentation" }

dependencies {
    api(projects.core.screen)
    implementation(projects.core.designsystem)
    implementation(projects.feature.details.domain)
    implementation(libs.navigation3.runtime)
    implementation(libs.serialization.core)
    implementation(libs.compose.animation.core)
    implementation(libs.compose.material3)
    implementation(libs.compose.foundation)
    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.coroutines.core)
    implementation(libs.coil.compose)
}
