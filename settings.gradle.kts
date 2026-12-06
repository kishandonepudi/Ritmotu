pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            content {
                includeGroupByRegex("com[.]android.*")
                includeGroupByRegex("com[.]google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal {
            content {
                // Only ktlint-gradle resolves from the Plugin Portal; everything else is on Google/Maven Central.
                includeGroupByRegex("org[.]jlleitschuh[.]gradle.*")
            }
        }
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google {
            content {
                includeGroupByRegex("com[.]android.*")
                includeGroupByRegex("com[.]google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
    }
}

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

rootProject.name = "Ritmotu"

include(
    ":app",
    ":core-ui",
    ":core-data",
    ":core-discovery",
    ":core-protocol-atv",
    ":core-protocol-adb",
    ":feature-devices",
    ":feature-remote",
    ":feature-settings",
)
