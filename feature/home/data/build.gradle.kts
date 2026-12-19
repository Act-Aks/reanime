plugins {
    alias(libs.plugins.reanime.kotlin.library)
}

dependencies {
    implementation(projects.feature.home.domain)
    implementation(projects.source.reanime)
    implementation(libs.coroutines.core)
    implementation(libs.koin.core)
}
