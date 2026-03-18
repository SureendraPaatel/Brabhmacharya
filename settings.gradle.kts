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
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") } // For charts library

    }
}

rootProject.name = "Brabhmacharya"
include(":app")
include(":data")  // Data Layer
include(":domain")  // Domain Layer
include(":presentation")  // UI Layer
include(":di")    // Dependency Injection
include(":core")   // Core Layer
include(":core:common")
include(":core:database")
include(":core:datastore")
include(":core:security")
include(":core:database")
include(":core:designsystem")
