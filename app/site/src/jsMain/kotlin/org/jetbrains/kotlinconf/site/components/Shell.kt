package org.jetbrains.kotlinconf.site.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.CompositionLocalProvider
import com.varabyte.kobweb.core.rememberPageContext
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.autoLength
import com.varabyte.kobweb.compose.css.JustifyContent
import com.varabyte.kobweb.compose.css.Overflow
import com.varabyte.kobweb.compose.css.TextAlign
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.thenIf
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.core.PageContext
import com.varabyte.kobweb.core.layout.Layout
import com.varabyte.kobweb.navigation.BasePath
import com.varabyte.kobweb.navigation.remove
import com.varabyte.kobweb.silk.init.InitSilk
import com.varabyte.kobweb.silk.init.InitSilkContext
import com.varabyte.kobweb.silk.init.layer
import com.varabyte.kobweb.silk.init.registerStyleBase
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.layer.SilkLayer
import com.varabyte.kobweb.silk.style.toAttrs
import com.varabyte.kobweb.silk.style.toModifier
import com.varabyte.kobweb.silk.theme.colors.ColorMode
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Main
import org.jetbrains.compose.web.dom.Nav
import org.jetbrains.compose.web.dom.Text as DomText
import org.jetbrains.kotlinconf.TimeProvider
import org.jetbrains.kotlinconf.URLs
import org.jetbrains.kotlinconf.flags.LocalFlags
import org.jetbrains.kotlinconf.navigation.SessionScreen
import org.jetbrains.kotlinconf.navigation.notificationNavRequests
import org.jetbrains.kotlinconf.site.di.LocalAppGraph
import org.jetbrains.kotlinconf.site.navigation.PageEntryScope
import org.jetbrains.kotlinconf.site.navigation.Section
import org.jetbrains.kotlinconf.site.navigation.SiteRoutes
import org.jetbrains.kotlinconf.site.theme.GoldenKodeePalette
import org.jetbrains.kotlinconf.site.theme.Motion
import org.jetbrains.kotlinconf.site.theme.Palette
import org.jetbrains.kotlinconf.site.theme.Text2Style
import org.jetbrains.kotlinconf.site.theme.large
import org.jetbrains.kotlinconf.site.theme.mediumUp
import org.jetbrains.kotlinconf.site.theme.on
import org.jetbrains.kotlinconf.utils.DateTimeFormatting
import org.jetbrains.kotlinconf.utils.LocalNotificationBar
import kotlin.time.Duration.Companion.milliseconds

/** A section chosen again while its first page is shown: its page goes back to what matters. */
val LocalReselections = staticCompositionLocalOf { MutableSharedFlow<Section>(extraBufferCapacity = 1) }

/** Golden Kodee is dark whatever the theme. */
private val LocalAlwaysDark = staticCompositionLocalOf { false }

@Composable
fun isDarkTheme(): Boolean = LocalAlwaysDark.current || ColorMode.current.isDark

val BottomBarHeight = 48.px

val ShellStyle = CssStyle {
    base { Modifier.minHeight(100.vh).backgroundColor(Palette.MainBackground.value()).color(Palette.PrimaryText.value()) }
    mediumUp { Modifier.display(DisplayStyle.Flex) }
}

@InitSilk
fun initShell(ctx: InitSilkContext) {
    ctx.stylesheet.layer(SilkLayer.BASE) {
        registerStyleBase(".golden-kodee-theme, :root:has(.golden-kodee-theme)") { GoldenKodeePalette }
    }
}

val PageAreaStyle = CssStyle {
    base { Modifier.minWidth(0.px).flexGrow(1) }
    cssRule(CSSMediaQuery.Raw("not ((min-width: 600.02px) and (min-height: 480px))"), ":not(.nested)") {
        Modifier.padding(bottom = BottomBarHeight + 1.px)
    }
}

/** The navigation of every page, and around it what lasts from one page to the next. */
@Layout
@Composable
fun PageLayout(ctx: PageContext, content: @Composable () -> Unit) {
    val path = BasePath.remove(ctx.route.path)
    val section = Section.of(path)
    val golden = section == Section.GOLDEN_KODEE
    val nested = section == null || path != section.route

    OpenNotifiedSessions(ctx)
    CompositionLocalProvider(LocalAlwaysDark provides golden) {
        Div(ShellStyle.toModifier().thenIf(golden) { Modifier.classNames("golden-kodee-theme") }.toAttrs()) {
            if (section != null) Navigation(section, path, nested)
            Div(PageAreaStyle.toModifier().thenIf(nested) { Modifier.classNames("nested") }.toAttrs()) {
                Main { PageEntryScope(content) }
                NotificationBar(nested)
            }
            TestingMarker()
        }
    }
}

@Composable
private fun OpenNotifiedSessions(ctx: PageContext) {
    LaunchedEffect(Unit) {
        for (request in notificationNavRequests) {
            val target = request.targetRoute
            if (target is SessionScreen) ctx.router.navigateTo(SiteRoutes.session(target.sessionId))
        }
    }
}

val NavigationStyle = CssStyle {
    // At the bottom of a phone
    base {
        Modifier
            .position(Position.Fixed).bottom(0.px).left(0.px).right(0.px).zIndex(10)
            .display(DisplayStyle.Flex).justifyContent(JustifyContent.Center).gap(8.px)
            .padding(leftRight = 4.px)
            .backgroundColor(Palette.MainBackground.value())
            .borderTop(1.px, LineStyle.Solid, Palette.StrokePale.value())
    }
    cssRule(".nested") { Modifier.display(DisplayStyle.None) }
    mediumUp {
        Modifier
            .position(Position.Sticky).top(0.px).height(100.vh).flexShrink(0).width(141.px)
            .flexDirection(FlexDirection.Column).justifyContent(JustifyContent.FlexStart).gap(16.px)
            .padding(12.px).overflow { y(Overflow.Auto) }
            .borderTop(0.px, LineStyle.None, Palette.StrokePale.value())
            .borderRight(1.px, LineStyle.Solid, Palette.StrokePale.value())
            .transition(*Motion.Low.on("width"))
    }
    cssRule(org.jetbrains.kotlinconf.site.theme.WindowSize.MediumUp, ".nested") { Modifier.display(DisplayStyle.Flex) }
    large { Modifier.width(221.px) }
}

val NavigationItemStyle = CssStyle(extraModifier = { RippleStyle.toModifier() }) {
    base {
        Modifier
            .flex(1, 1, 0.px).maxWidth(150.px).height(BottomBarHeight).borderRadius(16.px)
            .display(DisplayStyle.Flex).alignItems(AlignItems.Center).justifyContent(JustifyContent.Center)
            .color(Palette.SecondaryText.value())
            .transition(*Motion.Default.on("color"))
    }
    cssRule("[aria-current]") { Modifier.color(Palette.PrimaryText.value()) }
    mediumUp {
        Modifier.flex(0, 0, autoLength).maxWidth(100.percent).height(autoLength).padding(12.px)
            .flexDirection(FlexDirection.Column).gap(8.px)
    }
    large { Modifier.flexDirection(FlexDirection.Row).justifyContent(JustifyContent.FlexStart) }
}

/** The name of a section; on a phone the icon stands alone, and the name is only read aloud. */
val NavigationLabelStyle = CssStyle {
    base { Modifier.position(Position.Absolute).size(1.px).overflow(Overflow.Hidden).opacity(0) }
    mediumUp { Modifier.position(Position.Static).width(autoLength).height(autoLength).overflow(Overflow.Visible).opacity(1) }
}

@Composable
private fun Navigation(current: Section, path: String, nested: Boolean) {
    val service = LocalAppGraph.current.conferenceService
    val showGoldenKodee by remember { service.goldenKodeeData.map { it != null } }.collectAsState(false)
    val reselections = LocalReselections.current
    val router = rememberPageContext().router
    Nav(NavigationStyle.toModifier().thenIf(nested) { Modifier.classNames("nested") }.toAttrs()) {
        Section.entries.filter { it != Section.GOLDEN_KODEE || showGoldenKodee || current == it }.forEach { section ->
            key(section) {
                val selected = section == current
                val modifier = NavigationItemStyle.toModifier().thenIf(selected) { Modifier.ariaCurrent("page") }
                // One element whatever the page: another one would lose the focus, and its color would not fade
                ActionLink(
                    section.route,
                    onClick = { if (path == section.route) reselections.tryEmit(section) else router.navigateTo(section.route) },
                    modifier,
                ) {
                    Icon(if (selected) section.iconSelected else section.icon, size = 28.px)
                    Text(section.label, NavigationLabelStyle.toModifier(), Text2Style, tag = "span")
                }
            }
        }
    }
}

val NotificationBarStyle = CssStyle {
    base { Modifier.position(Position.Sticky).bottom(BottomBarHeight + 1.px).zIndex(9) }
    cssRule(".nested") { Modifier.bottom(0.px) }
    mediumUp { Modifier.bottom(0.px) }
}

@Composable
private fun NotificationBar(nested: Boolean) {
    val message = LocalNotificationBar.current.message
    val last = remember { arrayOf("") }
    if (message != null) last[0] = message
    Div(NotificationBarStyle.toModifier().thenIf(nested) { Modifier.classNames("nested") }.role("status").toAttrs()) {
        AnimatedVisibility(
            visible = message != null,
            enter = Motion.MediumLow.on("opacity", "grid-template-rows"),
            exit = Motion.MediumLow.on("opacity", "grid-template-rows"),
            exitDuration = 460.milliseconds,
            expand = true,
        ) {
            Div(
                Modifier.backgroundColor(Palette.MainBackgroundInverted.value()).color(Palette.MainBackground.value())
                    .padding(topBottom = 16.px, leftRight = 10.px).toAttrs(),
            ) { Text(last[0], Modifier.textAlign(TextAlign.Center), Text2Style) }
        }
    }
}

/** Reminds that the app doesn't run as the visitors have it. */
@Composable
private fun TestingMarker() {
    val graph = LocalAppGraph.current
    val flags = LocalFlags.current
    if (graph.baseUrl == URLs.PRODUCTION_URL && flags == graph.flagsManager.platformFlags) return

    SiteLink(
        SiteRoutes.ABOUT_APP,
        RippleStyle.toModifier().position(Position.Fixed).top(0.px).left(50.percent).translateX((-50).percent).zIndex(20)
            .display(DisplayStyle.Flex).alignItems(AlignItems.Center).gap(4.px).padding(8.px).borderRadius(16.px)
            .color(Palette.OrangeText.value()),
    ) {
        Dot(Palette.OrangeText.value())
        Text("Testing", style = Text2Style)
        if (flags.useFakeTime) {
            val time by graph.timeProvider.time.collectAsState()
            Text("Fake time: ${DateTimeFormatting.dateAndTime(time)}", Modifier.maxLines(1), Text2Style)
        }
    }
}

/** A disc of 10 px, before a text. */
@Composable
fun Dot(color: CSSColorValue) {
    Div(Modifier.size(10.px).borderRadius(50.percent).flexShrink(0).backgroundColor(color).toAttrs())
}
