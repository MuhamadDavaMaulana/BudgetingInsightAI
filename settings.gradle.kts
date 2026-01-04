pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        // Gunakan sintaks Kotlin DSL (tanda kurung dan tanda kutip ganda)
        maven {
            url = uri("https://jitpack.io")
        }
    }
}

rootProject.name = "BudgetingInsightAI"
include(":app")