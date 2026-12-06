import com.android.build.api.dsl.ApplicationExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("com.android.application")
            pluginManager.apply("ritmotu.quality")
            extensions.configure<ApplicationExtension> {
                compileSdk = catalogInt("compileSdk")
                defaultConfig {
                    minSdk = catalogInt("minSdk")
                    targetSdk = catalogInt("targetSdk")
                    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
                }
                buildTypes.getByName("release") {
                    isMinifyEnabled = true
                    isShrinkResources = true
                    proguardFiles(
                        getDefaultProguardFile("proguard-android-optimize.txt"),
                        "proguard-rules.pro",
                    )
                }
                configureKotlinAndroid(compileOptions)
                configureLint(lint)
            }
        }
    }
}
