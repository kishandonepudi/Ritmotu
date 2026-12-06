plugins {
    alias(libs.plugins.ritmotu.android.library)
    alias(libs.plugins.ritmotu.android.compose)
}

android {
    namespace = "com.ritmotu.feature.devices"
}

dependencies {
    implementation(projects.coreUi)
    implementation(projects.coreData)
    implementation(projects.coreDiscovery)
}
