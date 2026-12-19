plugins {
    alias(libs.plugins.reanime.android.library)
}

android { namespace = "com.reanime.core.screen" }

dependencies {
    api(libs.lifecycle.viewmodel.core)
    api(libs.coroutines.core)
}
