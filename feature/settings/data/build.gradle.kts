plugins {
    alias(libs.plugins.reanime.android.library)
}

android { namespace = "com.reanime.feature.settings.data" }

dependencies {
    implementation(projects.feature.settings.domain)
    implementation(libs.datastore.preferences)
    implementation(libs.koin.android)
}
