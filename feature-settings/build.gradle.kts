plugins {
    alias(libs.plugins.ritmotu.android.library)
    alias(libs.plugins.ritmotu.android.compose)
}

android {
    namespace = "com.ritmotu.feature.settings"
}

dependencies {
    implementation(projects.coreUi)
    implementation(projects.coreData)
}
