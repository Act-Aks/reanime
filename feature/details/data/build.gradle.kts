plugins {
    alias(libs.plugins.reanime.kotlin.library)
}

dependencies {
    implementation(projects.feature.details.domain)
    implementation(projects.source.reanime)
    implementation(libs.koin.core)
}
