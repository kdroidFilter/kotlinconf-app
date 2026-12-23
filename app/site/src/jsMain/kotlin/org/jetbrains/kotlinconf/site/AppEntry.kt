package org.jetbrains.kotlinconf.site

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.varabyte.kobweb.compose.KobwebComposeStyles
import com.varabyte.kobweb.compose.css.BoxSizing
import com.varabyte.kobweb.compose.css.Cursor
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.core.App
import com.varabyte.kobweb.silk.ColorModeAware
import com.varabyte.kobweb.silk.SilkFoundationStyles
import com.varabyte.kobweb.silk.init.InitSilk
import com.varabyte.kobweb.silk.init.InitSilkContext
import com.varabyte.kobweb.silk.init.layer
import com.varabyte.kobweb.silk.init.registerStyleBase
import com.varabyte.kobweb.silk.style.layer.SilkLayer
import com.varabyte.kobweb.silk.theme.colors.ColorMode
import kotlinx.browser.document
import kotlinx.browser.window
import org.jetbrains.compose.web.css.LineStyle
import org.jetbrains.compose.web.css.px
import org.jetbrains.compose.web.css.percent
import org.jetbrains.kotlinconf.Theme
import org.jetbrains.kotlinconf.flags.LocalFlags
import org.jetbrains.kotlinconf.site.components.installRipples
import org.jetbrains.kotlinconf.site.di.LocalAppGraph
import org.jetbrains.kotlinconf.site.di.siteAppGraph
import org.jetbrains.kotlinconf.site.navigation.SiteRoutes
import org.jetbrains.kotlinconf.site.theme.DarkPalette
import org.jetbrains.kotlinconf.site.theme.LightPalette
import org.jetbrains.kotlinconf.site.theme.Palette
import org.jetbrains.kotlinconf.site.theme.rememberMediaQuery
import org.jetbrains.kotlinconf.site.theme.sp
import org.jetbrains.kotlinconf.site.theme.switchThemeWithTransition
import org.jetbrains.kotlinconf.utils.LocalNotificationBar
import org.jetbrains.kotlinconf.utils.rememberNotificationBarState

@InitSilk
fun initSiteStyles(ctx: InitSilkContext) {
    // The class is already there, set by the script of the head
    ctx.config.initialColorMode =
        if (document.documentElement!!.classList.contains("silk-dark")) ColorMode.DARK else ColorMode.LIGHT

    ctx.stylesheet.layer(SilkLayer.RESET) {
        registerStyleBase("*, ::before, ::after") { Modifier.boxSizing(BoxSizing.BorderBox) }
        registerStyleBase("body, h1, h2, h3, h4, h5, h6, p, ul, ol, figure") { Modifier.margin(0.px) }
        registerStyleBase("h1, h2, h3, h4, h5, h6") {
            Modifier.styleModifier { property("font", "inherit") } // no type for `font: inherit`
        }
        registerStyleBase("button, input, textarea") {
            Modifier.styleModifier { property("font", "inherit") }
        }
        registerStyleBase("button:enabled, a") { Modifier.cursor(Cursor.Pointer) }
    }
    ctx.stylesheet.layer(SilkLayer.BASE) {
        registerStyleBase(":root") { LightPalette.styleModifier { property("color-scheme", "light") } }
        registerStyleBase(":root.silk-dark") { DarkPalette.styleModifier { property("color-scheme", "dark") } }
        // As a list of Compose: what opens above its first item pushes it down
        registerStyleBase(":root") { Modifier.styleModifier { property("overflow-anchor", "none") } } // no type
        registerStyleBase("body") {
            Modifier
                .fontFamily("JetBrains Sans", "system-ui", "sans-serif")
                .fontSize(100.percent)
                .lineHeight(24.sp)
                .color(Palette.PrimaryText.value())
                .backgroundColor(Palette.MainBackground.value())
                .styleModifier {
                    // Skia, which draws the text of the Compose app, smooths it in gray
                    property("-webkit-font-smoothing", "antialiased")
                    property("-webkit-tap-highlight-color", "transparent")
                }
        }
        registerStyleBase(":focus-visible") {
            Modifier.outline(2.px, LineStyle.Solid, Palette.StrokeAccent.value()).outlineOffset((-2).px)
        }
    }
}

@App
@Composable
fun AppEntry(content: @Composable () -> Unit) {
    val graph = remember { siteAppGraph }
    val flags by graph.flagsManager.flags.collectAsState()
    remember { installRipples { graph.flagsManager.flags.value.rippleEnabled } }

    SilkFoundationStyles()
    KobwebComposeStyles()
    ColorModeAware()

    CompositionLocalProvider(
        LocalAppGraph provides graph,
        LocalFlags provides flags,
        LocalNotificationBar provides rememberNotificationBarState(),
    ) {
        FollowTheme()
        content()
    }
}

/** Keeps the colors on the theme chosen in the settings, or on the system's. */
@Composable
private fun FollowTheme() {
    val service = LocalAppGraph.current.conferenceService
    val theme by remember { service.getTheme() }.collectAsState(null)
    val systemDark by rememberMediaQuery("(prefers-color-scheme: dark)")
    var colorMode by ColorMode.currentState

    val target = when (theme) {
        null -> colorMode
        Theme.SYSTEM -> if (systemDark) ColorMode.DARK else ColorMode.LIGHT
        Theme.LIGHT -> ColorMode.LIGHT
        Theme.DARK -> ColorMode.DARK
    }
    LaunchedEffect(target) {
        if (target != colorMode) {
            if (window.location.pathname.endsWith(SiteRoutes.SETTINGS)) switchThemeWithTransition(target)
            colorMode = target
        }
    }
}
