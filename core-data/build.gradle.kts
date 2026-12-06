plugins {
    alias(libs.plugins.ritmotu.android.library)
}

android {
    namespace = "com.ritmotu.core.data"
}

dependencies {
    api(libs.kotlinx.coroutines.core)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
