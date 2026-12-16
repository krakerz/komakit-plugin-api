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
    }
}

rootProject.name = "komakit-plugin-api"

// The project name is the same in KomaKit's build, so library/ can refer to it in both
include(":plugin-contract")
project(":plugin-contract").projectDir = file("contract")
include(":library")
include(":template")
