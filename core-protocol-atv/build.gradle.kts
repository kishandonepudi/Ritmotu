plugins {
    alias(libs.plugins.ritmotu.android.library)
}

android {
    namespace = "com.ritmotu.core.protocol.atv"
}

dependencies {
    implementation(projects.coreData)
}
