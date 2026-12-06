plugins {
    alias(libs.plugins.ritmotu.android.library)
}

android {
    namespace = "com.ritmotu.core.protocol.adb"
}

dependencies {
    api(projects.coreData)
    implementation(libs.dadb)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
