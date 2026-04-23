pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "yes-no-anywhere-android"
include(":app")
include(":core:domain")
include(":core:ui:design")
include(":core:ui:pets")
include(":data:approval")
include(":data:server")
include(":data:worker")
include(":data:joke")
include(":feature:approve")
include(":feature:log")
include(":feature:qrcode")
