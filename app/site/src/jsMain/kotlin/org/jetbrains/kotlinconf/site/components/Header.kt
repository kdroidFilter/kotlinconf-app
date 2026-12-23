package org.jetbrains.kotlinconf.site.components

import kotlinx.browser.document
import org.w3c.dom.HTMLElement
import kotlin.math.max
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.CSSPosition
import com.varabyte.kobweb.compose.css.JustifyContent
import com.varabyte.kobweb.compose.css.PointerEvents
import com.varabyte.kobweb.compose.css.TextAlign
import com.varabyte.kobweb.compose.css.Transition
import com.varabyte.kobweb.compose.css.WhiteSpace
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.attrsModifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.thenIf
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.core.rememberPageContext
import com.varabyte.kobweb.silk.init.InitSilk
import com.varabyte.kobweb.silk.init.InitSilkContext
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.animation.Keyframes
import com.varabyte.kobweb.silk.style.animation.toAnimation
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.selectors.focusVisible
import com.varabyte.kobweb.silk.style.selectors.hover
import com.varabyte.kobweb.silk.style.selectors.placeholder
import com.varabyte.kobweb.silk.style.toModifier
import com.varabyte.kobweb.silk.style.toAttrs
import kotlinx.browser.window
import org.jetbrains.compose.web.attributes.InputType
import org.jetbrains.compose.web.attributes.placeholder
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Header
import org.jetbrains.compose.web.dom.Input
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.kotlinconf.site.resources.IconData
import org.jetbrains.kotlinconf.site.resources.Icons
import org.jetbrains.kotlinconf.site.resources.Strings
import org.jetbrains.kotlinconf.site.theme.Brand
import org.jetbrains.kotlinconf.site.theme.FadeInKeyframes
import org.jetbrains.kotlinconf.site.theme.FadeOutKeyframes
import org.jetbrains.kotlinconf.site.theme.H3Style
import org.jetbrains.kotlinconf.site.theme.Motion
import org.jetbrains.kotlinconf.site.theme.Palette
import org.jetbrains.kotlinconf.site.theme.Text2Style
import org.jetbrains.kotlinconf.site.theme.on
import org.jetbrains.kotlinconf.site.theme.sp
import org.w3c.dom.HTMLInputElement
import kotlin.time.Duration.Companion.milliseconds

val HeaderHeight = 48.px

/** The header and its line, over the page that scrolls. */
val PageHeaderStyle = CssStyle.base {
    Modifier
        .position(Position.Sticky).top(0.px).zIndex(10)
        .backgroundColor(Palette.MainBackground.value())
}
val HeaderBarStyle = CssStyle.base {
    Modifier.height(HeaderHeight)
        .borderBottom(1.px, LineStyle.Solid, Palette.StrokePale.value())
        .boxSizing(com.varabyte.kobweb.compose.css.BoxSizing.ContentBox)
}

@Composable
fun PageHeader(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Header(PageHeaderStyle.toModifier().then(modifier).toAttrs()) { content() }
}

val TitleBarStyle = CssStyle.base {
    Modifier.position(Position.Relative).height(HeaderHeight).width(100.percent)
        .display(DisplayStyle.Flex).alignItems(AlignItems.Center).justifyContent(JustifyContent.Center)
}

/** The title in the middle, and buttons at both ends. [heading] when the page has no title of its own below. */
@Composable
fun TitleBar(
    title: String,
    heading: Boolean = true,
    start: @Composable () -> Unit = {},
    end: @Composable () -> Unit = {},
) {
    Div(TitleBarStyle.toAttrs()) {
        Div(Modifier.position(Position.Absolute).left(0.px).display(DisplayStyle.Flex).alignItems(AlignItems.Center).toAttrs()) { start() }
        Text(title, Modifier.maxLines(1), H3Style, tag = if (heading) "h1" else "div")
        Div(Modifier.position(Position.Absolute).right(0.px).display(DisplayStyle.Flex).toAttrs()) { end() }
    }
}

/** A header with a way back, for the pages under a section. */
@Composable
fun BackHeader(title: String, parent: String, heading: Boolean = true, modifier: Modifier = Modifier) {
    PageHeader(modifier) {
        Div(HeaderBarStyle.toAttrs()) {
            TitleBar(title, heading, start = { BackLink(parent) })
        }
    }
}

/** Goes back to the page the visitor comes from, or to [parent] when the site was opened here. */
@Composable
fun BackLink(parent: String, modifier: Modifier = Modifier, large: Boolean = false) {
    val router = rememberPageContext().router
    Tooltip(Strings.mainHeaderBack, modifier) {
        ActionLink(
            href = parent,
            onClick = {
                if (window.asDynamic().navigation?.canGoBack == true) window.history.back() else router.navigateTo(parent)
            },
            modifier = MenuButtonStyle.toModifier()
                .thenIf(large) { Modifier.margin(0.px).size(40.px) }
                .ariaLabel(Strings.mainHeaderBack),
        ) { Icon(Icons.ArrowLeft24, size = if (large) 28.px else 24.px) }
    }
}

val MenuButtonStyle = CssStyle(extraModifier = { RippleStyle.toModifier() }) {
    base {
        Modifier.margin(6.px).size(36.px).padding(6.px).borderRadius(50.percent)
            .color(Palette.PrimaryText.value())
            .transition(*Motion.Default.on("background-color", "color"))
    }
    cssRule("[aria-pressed=true]") { Modifier.backgroundColor(Brand.Primary).color(Brand.White) }
}

/** A round button of the header; [pressed] when it is a switch. */
@Composable
fun MenuButton(
    icon: IconData,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    pressed: Boolean? = null,
) {
    Tooltip(label) {
        PlainButton(
            onClick,
            MenuButtonStyle.toModifier()
                .ariaLabel(label)
                .thenIf(pressed != null) { Modifier.ariaPressed(pressed!!) }
                .then(modifier),
        ) { Icon(icon) }
    }
}

val TooltipStyle = CssStyle.base { Modifier.position(Position.Relative) }
val TooltipTextStyle = CssStyle {
    base {
        Modifier
            .position(Position.Absolute).top(100.percent - 4.px).left(50.percent).zIndex(20)
            .translateX((-50).percent)
            .padding(topBottom = 4.px, leftRight = 8.px).borderRadius(4.px)
            .backgroundColor(Palette.TooltipBackground.value())
            .color(Palette.MainBackground.value())
            .whiteSpace(WhiteSpace.NoWrap).pointerEvents(PointerEvents.None)
            .display(DisplayStyle.None)
    }
}

@InitSilk
fun initTooltip(ctx: InitSilkContext) {
    // At once, as the app's; a tap leaves no hover behind
    ctx.stylesheet.registerStyle(".tooltip:hover > .tooltip-text, .tooltip:has(:focus-visible) > .tooltip-text") {
        cssRule(CSSMediaQuery.Raw("(hover: hover)"), "") { Modifier.display(DisplayStyle.Block) }
    }
}

/** Names what it holds, under it, when the pointer or the keyboard is on it. */
@Composable
fun Tooltip(text: String, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Div(TooltipStyle.toModifier().then(modifier).toAttrs {
        onMouseEnter { (it.currentTarget as HTMLElement).keepLabelInWindow() }
        onFocusIn { (it.currentTarget as HTMLElement).keepLabelInWindow() }
    }) {
        content()
        // The label is already the accessible name of the content
        Div(TooltipTextStyle.toModifier().ariaHidden().toAttrs()) { Text(text, style = Text2Style, tag = "span") }
    }
}

/** Slides the label back when a side of the window would cut it. */
private fun HTMLElement.keepLabelInWindow() {
    val label = lastElementChild as HTMLElement
    label.style.marginLeft = "0"
    val bounds = label.getBoundingClientRect()
    val overRight = max(bounds.right - document.documentElement!!.clientWidth, 0.0)
    label.style.marginLeft = "${max(-bounds.left, 0.0) - overRight}px"
}

val HeaderEnterKeyframes = Keyframes { from { Modifier.translateY((-100).percent) } }
val HeaderExitKeyframes = Keyframes { to { Modifier.translateY((-100).percent) } }

private val HeaderAnimation = ContentAnimation(
    enter = {
        HeaderEnterKeyframes.toAnimation(
            duration = Motion.MediumLow.duration,
            timingFunction = Motion.MediumLow.easing.unsafeCast<AnimationTimingFunction>(),
        )
    },
    exit = { FadeOutKeyframes.toAnimation(duration = 50.ms, fillMode = AnimationFillMode.Forwards) },
    exitDuration = 50.milliseconds,
)

/** A header whose title gives place to a search field. */
@Composable
fun SearchableHeader(
    searching: Boolean,
    title: @Composable () -> Unit,
    search: @Composable () -> Unit,
    below: @Composable () -> Unit = {},
) {
    PageHeader {
        AnimatedContent(searching, HeaderBarStyle.toModifier(), animation = HeaderAnimation) { if (it) search() else title() }
        below()
    }
}

val SearchFieldStyle = CssStyle {
    base {
        Modifier.flexGrow(1).minWidth(0.px).height(100.percent).padding(0.px)
            .border(0.px, LineStyle.None, Palette.PrimaryText.value()).outline(0.px, LineStyle.None, Palette.PrimaryText.value())
            .backgroundColor(com.varabyte.kobweb.compose.ui.graphics.Colors.Transparent)
            .color(Palette.PrimaryText.value()).fontSize(16.sp).lineHeight(24.sp)
    }
    placeholder { Modifier.color(Palette.PlaceholderText.value()).opacity(1) }
    cssRule("::-webkit-search-cancel-button") { Modifier.display(DisplayStyle.None) }
}

@Composable
fun SearchBar(
    text: String,
    onText: (String) -> Unit,
    onClose: () -> Unit,
    clearable: Boolean = text.isNotEmpty(),
    onClear: () -> Unit = {},
) {
    var field by remember { mutableStateOf<HTMLInputElement?>(null) }
    var focusRequested by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(field) {
        if (!focusRequested) field?.focus()
        focusRequested = true
    }
    Div(Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).height(HeaderHeight).role("search").toAttrs()) {
        MenuButton(Icons.ArrowLeft24, Strings.mainHeaderBack, onClose)
        Input(InputType.Search, SearchFieldStyle.toModifier().ariaLabel(Strings.mainHeaderSearchHint).toAttrs {
            value(text)
            placeholder(Strings.mainHeaderSearchHint)
            attr("enterkeyhint", "search")
            onInput { onText(it.value) }
            onKeyDown { if (it.key == "Escape") onClose() }
            ref {
                field = it
                onDispose { field = null }
            }
        })
        AnimatedVisibility(
            clearable,
            enter = arrayOf(Transition.of("opacity", 200.ms)),
            exit = arrayOf(Transition.of("opacity", 100.ms)),
            exitDuration = 100.milliseconds,
        ) {
            MenuButton(Icons.Close24, Strings.mainHeaderSearchClear, onClick = {
                onText("")
                onClear()
                field?.focus()
            })
        }
    }
}
