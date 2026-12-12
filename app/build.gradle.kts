plugins {
    alias(libs.plugins.ritmotu.android.application)
    alias(libs.plugins.ritmotu.android.compose)
    alias(libs.plugins.ritmotu.android.hilt)
}

android {
    namespace = "com.ritmotu.app"
    defaultConfig {
        applicationId = "com.ritmotu.tvremote"
        versionCode = 1
        versionName = "0.0.1"
    }
}

dependencies {
    implementation(projects.coreUi)
    implementation(projects.coreData)
    implementation(projects.coreDiscovery)
    implementation(projects.coreProtocolAtv)
    implementation(projects.coreProtocolAdb)
    implementation(projects.featureDevices)
    implementation(projects.featureRemote)
    implementation(projects.featureSettings)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)

    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
