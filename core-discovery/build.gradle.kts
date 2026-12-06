plugins {
    alias(libs.plugins.ritmotu.android.library)
}

android {
    namespace = "com.ritmotu.core.discovery"
}

dependencies {
    implementation(projects.coreData)
}
