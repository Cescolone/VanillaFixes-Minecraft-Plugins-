pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        maven {
            name = "papermc"
            url = uri("https://repo.papermc.io/repository/maven-public/")
        }
        maven {
            name = "opencollab"
            url = uri("https://repo.opencollab.dev/main/")
        }
        mavenCentral()
    }
}

rootProject.name = "VanillaFixes"

include(":geyser-extension")
