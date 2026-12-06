plugins {
    alias(libs.plugins.ritmotu.android.library)
}

android {
    namespace = "com.ritmotu.core.discovery"
}

dependencies {
    api(projects.coreData)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
