import io.gitlab.arturbosch.detekt.Detekt
import io.gitlab.arturbosch.detekt.extensions.DetektExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.withType
import org.jlleitschuh.gradle.ktlint.KtlintExtension
import org.jlleitschuh.gradle.ktlint.reporter.ReporterType
import java.io.File

/** ktlint + detekt (zero warnings, shared config) and Kover for every module. */
class QualityConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("io.gitlab.arturbosch.detekt")
            pluginManager.apply("org.jlleitschuh.gradle.ktlint")
            pluginManager.apply("org.jetbrains.kotlinx.kover")

            extensions.configure<DetektExtension> {
                config.setFrom(rootProject.file("config/detekt.yml"))
                buildUponDefaultConfig = true
                parallel = true
                source.setFrom("src")
            }
            tasks.withType<Detekt>().configureEach {
                jvmTarget = catalogVersion("jvmTarget")
                reports {
                    sarif.required.set(true)
                    html.required.set(false)
                    xml.required.set(false)
                    txt.required.set(false)
                    md.required.set(false)
                }
            }
            // detekt runs on its own embedded compiler; keep the Kotlin plugin from upgrading it.
            val detektKotlin = catalogVersion("detektKotlin")
            configurations.matching { it.name == "detekt" }.configureEach {
                resolutionStrategy.eachDependency {
                    if (requested.group == "org.jetbrains.kotlin") useVersion(detektKotlin)
                }
            }

            extensions.configure<KtlintExtension> {
                version.set(catalogVersion("ktlint"))
                ignoreFailures.set(false)
                reporters {
                    reporter(ReporterType.PLAIN)
                    reporter(ReporterType.SARIF)
                }
                filter {
                    exclude { it.file.path.contains("${File.separator}build${File.separator}") }
                }
            }
        }
    }
}
