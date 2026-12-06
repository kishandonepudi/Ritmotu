import com.android.build.api.dsl.LibraryExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

class AndroidLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("com.android.library")
            pluginManager.apply("ritmotu.quality")
            extensions.configure<LibraryExtension> {
                compileSdk = catalogInt("compileSdk")
                defaultConfig {
                    minSdk = catalogInt("minSdk")
                    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
                }
                configureKotlinAndroid(compileOptions)
                configureLint(lint)
            }
        }
    }
}
