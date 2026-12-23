@file:Suppress("UnstableApiUsage")

rootProject.name = "KotlinConfApp"

pluginManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("android")
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")

            }
        }
        gradlePluginPortal()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("android")
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
    }
}

include(":core")

include(":backend")

include(":app:logic")
include(":app:shared")
include(":app:site")
include(":app:ui-components")
include(":app:androidApp")
include(":app:desktopApp")
include(":app:webApp")
include(":app:adminApp")
