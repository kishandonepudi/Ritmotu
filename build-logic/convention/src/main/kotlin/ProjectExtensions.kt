import com.android.build.api.dsl.CompileOptions
import com.android.build.api.dsl.Lint
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.getByType
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension

internal val Project.libs: VersionCatalog
    get() = extensions.getByType<VersionCatalogsExtension>().named("libs")

internal fun Project.catalogVersion(alias: String): String = libs.findVersion(alias).get().requiredVersion

internal fun Project.catalogInt(alias: String): Int = catalogVersion(alias).toInt()

/** JDK 17 toolchain and zero-warning Kotlin compilation for every Android module. */
internal fun Project.configureKotlinAndroid(compileOptions: CompileOptions) {
    val jvm = catalogInt("jvmTarget")
    compileOptions.sourceCompatibility = JavaVersion.toVersion(jvm)
    compileOptions.targetCompatibility = JavaVersion.toVersion(jvm)
    extensions.configure<KotlinAndroidProjectExtension> {
        jvmToolchain(jvm)
        compilerOptions.allWarningsAsErrors.set(true)
    }
}

/** Android Lint: warnings are errors (ADR-0001). AGP always writes the SARIF report CI uploads (ADR-0003). */
internal fun Project.configureLint(lint: Lint) {
    lint.warningsAsErrors = true
    lint.abortOnError = true
    lint.checkDependencies = false
    lint.lintConfig = rootProject.file("config/lint.xml")
}
