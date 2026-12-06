plugins {
    alias(libs.plugins.ritmotu.android.library)
}

android {
    namespace = "com.ritmotu.core.protocol.adb"
}

dependencies {
    implementation(projects.coreData)
}
