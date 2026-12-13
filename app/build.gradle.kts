plugins {
    alias(libs.plugins.ritmotu.android.application)
    alias(libs.plugins.ritmotu.android.compose)
    alias(libs.plugins.ritmotu.android.hilt)
}

// Upload signing comes from CI env (release.yml, Environment `release`) only. Without all four
// variables the release build stays unsigned.
val uploadSigning = listOf(
    "RITMOTU_UPLOAD_STORE_FILE",
    "RITMOTU_UPLOAD_STORE_PASSWORD",
    "RITMOTU_UPLOAD_KEY_ALIAS",
    "RITMOTU_UPLOAD_KEY_PASSWORD"
).map { providers.environmentVariable(it).orNull?.takeIf(String::isNotBlank) }

android {
    namespace = "com.ritmotu.app"
    defaultConfig {
        applicationId = "com.ritmotu.tvremote"
        versionCode = 3
        versionName = "0.3.0"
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

// Play wants the privacy policy and licence notices inside the app (B1, B3). Copying them at
// build time keeps the docs in the repo as the only copy to edit.
abstract class CopyLegalDocs : DefaultTask() {
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val privacyPolicy: RegularFileProperty

    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val notices: RegularFileProperty

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @TaskAction
    fun copy() {
        val dir = outputDir.get().asFile.resolve("legal")
        dir.deleteRecursively()
        dir.mkdirs()
        privacyPolicy.get().asFile.copyTo(dir.resolve("privacy_policy.md"))
        notices.get().asFile.copyTo(dir.resolve("third_party_notices.md"))
    }
}

val copyLegalDocs = tasks.register<CopyLegalDocs>("copyLegalDocs") {
    privacyPolicy.set(rootProject.layout.projectDirectory.file("docs/legal/privacy-policy-public.md"))
    notices.set(rootProject.layout.projectDirectory.file("docs/legal/third-party-notices-public.md"))
    outputDir.set(layout.buildDirectory.dir("generated/legalAssets"))
}

androidComponents {
    onVariants { variant ->
        variant.sources.assets?.addGeneratedSourceDirectory(copyLegalDocs, CopyLegalDocs::outputDir)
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
    androidTestImplementation(libs.androidx.compose.ui.test.junit4.accessibility)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
