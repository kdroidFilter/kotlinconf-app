@file:OptIn(ExperimentalKotlinGradlePluginApi::class)

import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Everything of the app that draws nothing: data, view models, storage, network, routes and their bindings.
// The Compose apps draw it with :app:shared, the website with :app:site.
plugins {
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.metro)
}

kotlin {
    compilerOptions {
        freeCompilerArgs.add("-Xexpect-actual-classes")
    }

    android {
        namespace = "org.jetbrains.kotlinconf.logic"
        compileSdk {
            version = release(libs.versions.android.compileSdk.get().toInt()) {
                minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt()
            }
        }
        minSdk = libs.versions.android.minSdk.get().toInt()
        compilerOptions.jvmTarget = JvmTarget.JVM_11
    }

    jvm()

    wasmJs { browser() }
    js { browser() }

    iosArm64()
    iosSimulatorArm64()

    applyDefaultHierarchyTemplate()

    sourceSets {
        commonMain.dependencies {
            api(project(":core"))

            api(libs.compose.runtime)
            api(libs.metrox.viewmodel)

            api(libs.ktor.client.logging)
            api(libs.ktor.serialization.kotlinx.json)
            api(libs.ktor.client.content.negotiation)
            api(libs.ktor.utils)
            implementation(libs.ktor.client.core)

            implementation(libs.kotlinx.datetime)

            api(libs.aboutlibraries.core)

            // Multiplatform Settings
            api(libs.settings)
            implementation(libs.settings.serialization)
            implementation(libs.settings.observable)
            implementation(libs.settings.coroutines)

            api(libs.kmpnotifier.local)
            api(libs.kmpnotifier.push.firebase)

            implementation(libs.doistx.normalize)
        }

        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.settings.test)
            implementation(libs.kotlinx.coroutines.test)
        }

        val nonWebMain = create("nonWebMain") {
            dependsOn(commonMain.get())
            dependencies {
                implementation(libs.okio)
            }
        }
        configure(listOf(androidMain, iosMain, jvmMain)) {
            get().dependsOn(nonWebMain)
        }

        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
            implementation(libs.androidx.preference)
            implementation(libs.ktor.client.okhttp)
            implementation(libs.metrox.android)
        }

        iosMain.dependencies {
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.ktor.client.darwin)
        }

        jvmMain.dependencies {
            implementation(libs.ktor.client.okhttp)
            implementation(libs.slf4j.nop)
        }

        webMain.dependencies {
            implementation(libs.ktor.client.js)
            implementation(npm("@js-joda/timezone", "3.2.1"))
            implementation(libs.kotlin.browser)
        }
    }

    jvmToolchain(21)
}
