plugins {
    alias(libs.plugins.ritmotu.android.library)
}

android {
    namespace = "com.ritmotu.core.protocol.adb"
}

dependencies {
    api(projects.coreData)
    implementation(libs.dadb)
    implementation(libs.tink.android)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.runner)
}
