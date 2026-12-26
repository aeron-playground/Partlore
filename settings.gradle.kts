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
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "Partlore"

include(":app")
include(":core:designsystem")
include(":core:model")
include(":core:calc")
include(":core:content")
include(":core:packformat")
include(":core:testing")
include(":core:userdata")
include(":feature:bench")
include(":feature:compare")
include(":feature:picker")
include(":feature:calculators")
include(":feature:glossary")
include(":feature:library")
include(":feature:onboarding")
include(":feature:part")
include(":feature:pinout")
include(":feature:search")
include(":feature:settings")
include(":tools:detekt-rules")
include(":tools:importer")
include(":tools:packer")
include(":tools:validator")
