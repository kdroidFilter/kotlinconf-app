package org.jetbrains.kotlinconf.site.pages

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.varabyte.kobweb.compose.css.FontWeight
import com.varabyte.kobweb.compose.css.autoLength
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.thenIf
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.core.Page
import com.varabyte.kobweb.core.rememberPageContext
import com.varabyte.kobweb.silk.style.toModifier
import kotlinx.browser.window
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.kotlinconf.URLs
import org.jetbrains.kotlinconf.flags.Flags
import org.jetbrains.kotlinconf.flags.LocalFlags
import org.jetbrains.kotlinconf.screens.*
import org.jetbrains.kotlinconf.site.components.*
import org.jetbrains.kotlinconf.site.di.LocalAppGraph
import org.jetbrains.kotlinconf.site.navigation.SiteRoutes
import org.jetbrains.kotlinconf.site.resources.Strings
import org.jetbrains.kotlinconf.site.theme.*

@Page("/about-app")
@Composable
fun AboutAppPage() {
    val router = rememberPageContext().router
    SimplePage(Strings.aboutAppTitle, SiteRoutes.INFO) {
        Column(Modifier.gap(8.px)) {
            Text(Strings.aboutAppDescription, Modifier.color(Palette.LongText.value()).preserveLines().margin(topBottom = 24.px))
            PageMenuItem(Strings.aboutAppLinkGithub, URLs.GITHUB_REPO)
            PageMenuItem(Strings.aboutAppLinkPrivacyNotice, SiteRoutes.APP_PRIVACY_NOTICE)
            PageMenuItem(Strings.aboutAppLinkTermsOfUse, SiteRoutes.APP_TERMS)
            PageMenuItem(Strings.aboutAppLinkLicenses, SiteRoutes.LICENSES)

            var clicks by remember { mutableStateOf(0) }
            PlainButton(
                onClick = {
                    window.navigator.clipboard.writeText(Strings.appVersion)
                    if (++clicks >= 5) router.navigateTo(SiteRoutes.DEVELOPER_MENU)
                },
                RippleStyle.toModifier().margin(top = 16.px, leftRight = autoLength).padding(16.px).borderRadius(16.px),
            ) { Text(Strings.appVersion, style = Text2Style, tag = "span") }
            TestingInfo()
            ExternalLink(
                URLs.JUNIE_LANDING_PAGE,
                RippleStyle.toModifier().margin(leftRight = autoLength).padding(8.px).borderRadius(16.px),
            ) { LocalImage(if (isDarkTheme()) "made_with_junie-dark.svg" else "made_with_junie.svg", alt = Strings.aboutAppMadeWithJunie) }
        }
    }
}

private val warningButton = Modifier.backgroundColor(Palette.OrangeText.value())

/** The server and the flags, when they aren't those of everybody. */
@Composable
private fun TestingInfo() {
    val graph = LocalAppGraph.current
    val router = rememberPageContext().router
    val flags = LocalFlags.current
    val platformFlags = graph.flagsManager.platformFlags
    if (graph.baseUrl == URLs.PRODUCTION_URL && flags == platformFlags) return

    Column(
        Modifier.gap(12.px).padding(11.px).maxWidth(500.px).margin(leftRight = autoLength).borderRadius(16.px)
            .border(1.px, LineStyle.Solid, Palette.StrokeHalf.value()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(Text1Style) {
            val name = when (graph.baseUrl) {
                URLs.PRODUCTION_URL -> "Prod"
                URLs.STAGING_URL -> "Staging"
                URLs.LOCAL_URL -> "Local"
                else -> "Unknown"
            }
            HighlightedText("$name ", emptyList())
            Span(Modifier.color(Palette.OrangeText.value()).toAttrs()) { HighlightedText(graph.baseUrl, emptyList()) }
        }
        Column(Modifier.fillMaxWidth()) {
            flags.entries().zip(platformFlags.entries()).forEach { (current, platform) ->
                val (name, value) = current
                Row(Modifier.fillMaxWidth()) {
                    Text(name, Modifier.flexGrow(1))
                    Text(value, Modifier.thenIf(current != platform) { Modifier.color(Palette.OrangeText.value()).fontWeight(FontWeight.Bold) })
                }
            }
        }
        Row(Modifier.gap(12.px)) {
            Button("Reset Flags", graph.flagsManager::resetFlags, warningButton, primary = true)
            Button("Open Dev Menu", { router.navigateTo("${SiteRoutes.DEVELOPER_MENU}?ready") }, warningButton, primary = true)
        }
    }
}

private fun Flags.entries() = toString().substringAfter('(').substringBefore(')').split(", ")
    .map { it.substringBefore('=') to it.substringAfter('=') }
