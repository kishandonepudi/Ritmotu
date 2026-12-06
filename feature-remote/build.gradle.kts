plugins {
    alias(libs.plugins.ritmotu.android.library)
    alias(libs.plugins.ritmotu.android.compose)
}

android {
    namespace = "com.ritmotu.feature.remote"
}

dependencies {
    implementation(projects.coreUi)
    implementation(projects.coreData)
}
