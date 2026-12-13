plugins {
    alias(libs.plugins.ritmotu.android.library)
    alias(libs.plugins.ritmotu.android.compose)
}

android {
    namespace = "com.ritmotu.core.ui"
}

dependencies {
    // RitmotuTheme exposes Material 3 and Compose UI types to every module that uses it.
    api(libs.androidx.compose.ui)
    api(libs.androidx.compose.material3)

    testImplementation(libs.junit)

    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
