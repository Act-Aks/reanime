plugins {
    alias(libs.plugins.reanime.android.library)
    alias(libs.plugins.reanime.android.compose)
}

android { namespace = "com.reanime.core.designsystem" }

dependencies {
    api(projects.core.domain)
    implementation(libs.compose.animation.core)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)
}
