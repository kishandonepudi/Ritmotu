plugins {
    alias(libs.plugins.ritmotu.android.application)
    alias(libs.plugins.ritmotu.android.compose)
    alias(libs.plugins.ritmotu.android.hilt)
}

// Upload signing comes from CI env (release.yml, Environment `release`) only. Without all four
// variables the release build stays unsigned. Never commit keystores or passwords.
val uploadSigning = listOf(
    "RITMOTU_UPLOAD_STORE_FILE",
    "RITMOTU_UPLOAD_STORE_PASSWORD",
    "RITMOTU_UPLOAD_KEY_ALIAS",
    "RITMOTU_UPLOAD_KEY_PASSWORD",
).map { providers.environmentVariable(it).orNull?.takeIf(String::isNotBlank) }

android {
    namespace = "com.ritmotu.app"
    defaultConfig {
        applicationId = "com.ritmotu.tvremote"
        versionCode = 2
        versionName = "0.2.0"
    }
    buildFeatures {
        buildConfig = true
    }
    if (uploadSigning.all { it != null }) {
        val (storePath, storePass, alias, keyPass) = uploadSigning.map { it!! }
        signingConfigs {
            create("upload") {
                storeFile = file(storePath)
                storePassword = storePass
                keyAlias = alias
                keyPassword = keyPass
            }
        }
        buildTypes.getByName("release").signingConfig = signingConfigs.getByName("upload")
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
