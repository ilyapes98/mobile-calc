pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
        google()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "0.10.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        // Firebase / Play Services: use Google Maven. No third-party mirrors (they can be blocked / unknown host).
        google()
        mavenCentral()
    }
}
rootProject.name = "Task1Calculator"
include(":app")
