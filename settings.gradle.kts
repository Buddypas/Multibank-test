rootProject.name = "MultiBank"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    includeBuild("build-logic")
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

include(":app")
include(":core:mvi")
include(":core:network")
include(":core:preferences:domain")
include(":core:preferences:data")
include(":core:kotlin")

include(":feature:stocks:presentation")
include(":feature:stocks:domain")
include(":feature:stocks:data")

include(":feature:settings:domain")
include(":feature:settings:data")