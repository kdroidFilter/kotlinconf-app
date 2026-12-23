import com.varabyte.kobweb.gradle.application.util.configAsKobwebApplication
import kotlinx.html.link
import kotlinx.html.meta
import kotlinx.html.script
import kotlinx.html.unsafe

// The app as a website: Compose HTML with Kobweb over the view models of :app:logic.
plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.metro)
    alias(libs.plugins.kobwebApplication)
}

group = "org.jetbrains.kotlinconf.site"

private val siteDescription =
    "KotlinConf is the official Kotlin conference by JetBrains. " +
        "It is a place for the community to gather and discuss all things Kotlin."

kobweb {
    app {
        export {
            // Sessions, speakers… come with the conference's data: a static host answers their addresses with this page
            addExtraRoute("/sessions/0", exportPath = "404.html")
        }
        index {
            lang.set("en")
            description.set(siteDescription)
            faviconPath.set("/images/KotlinConf-icon-360.png")
            head.add {
                meta("theme-color", "#FFFFFF")
                meta("twitter:card", "summary")
                meta("twitter:title", "KotlinConf")
                meta("twitter:description", siteDescription)
                listOf(
                    "og:title" to "KotlinConf",
                    "og:site_name" to "KotlinConf",
                    "og:description" to siteDescription,
                    "og:image" to basePath.prependTo("/images/KotlinConf-icon-360.png"),
                    "og:type" to "website",
                ).forEach { (property, value) ->
                    meta(content = value) { attributes["property"] = property }
                }
                link(rel = "preconnect", href = "https://kotlinconf-app-prod.labs.jb.gg") { attributes["crossorigin"] = "" }
                link(rel = "manifest", href = basePath.prependTo("/manifest.json"))
                link(rel = "apple-touch-icon", href = basePath.prependTo("/images/KotlinConf-icon-maskable-512.png"))
                listOf("regular", "semibold").forEach { weight ->
                    link(rel = "preload", href = basePath.prependTo("/fonts/jetbrains_sans_$weight.ttf")) {
                        attributes["as"] = "font"
                        attributes["crossorigin"] = ""
                    }
                }
                link(rel = "stylesheet", href = basePath.prependTo("/fonts/fonts.css"))
                script { unsafe { raw(file("head.js").readText().replace("/service-worker.js", basePath.prependTo("/service-worker.js"))) } }
            }
        }
    }
}

kotlin {
    configAsKobwebApplication("kotlinconf")

    js {
        compilerOptions {
            target = "es2015"
            // Without it a Long is an object, and each computation on a date makes several
            freeCompilerArgs.add("-Xes-long-as-bigint")
        }
    }
    compilerOptions.optIn.addAll(
        "kotlin.js.ExperimentalWasmJsInterop",
        "kotlin.time.ExperimentalTime",
    )

    sourceSets {
        jsMain.dependencies {
            implementation(project(":app:logic"))
            implementation(libs.compose.html.core)
            implementation(libs.compose.runtime)
            implementation(libs.compose.runtime.saveable)
            implementation(libs.jetbrains.markdown)
            implementation(libs.kobweb.core)
            implementation(libs.kobweb.silk.foundation)
            implementation(libs.kotlinx.datetime)
        }
    }
}
