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
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "QazoTracker"
include(":app")
include(":core:model")
include(":core:database")
include(":core:network")
include(":core:designsystem")
include(":feature:onboarding")
include(":feature:dashboard")
include(":feature:statistics")
include(":feature:calendar")
include(":feature:education")
include(":core:network")
include(":core:work")
