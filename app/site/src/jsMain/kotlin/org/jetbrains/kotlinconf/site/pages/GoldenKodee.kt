package org.jetbrains.kotlinconf.site.pages

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.AnimationIterationCount
import com.varabyte.kobweb.compose.css.BackgroundPosition
import com.varabyte.kobweb.compose.css.BackgroundSize
import com.varabyte.kobweb.compose.css.CSSPosition
import com.varabyte.kobweb.compose.css.JustifyContent
import com.varabyte.kobweb.compose.css.MaxWidth
import com.varabyte.kobweb.compose.css.Overflow
import com.varabyte.kobweb.compose.css.TextAlign
import com.varabyte.kobweb.compose.css.autoLength
import com.varabyte.kobweb.compose.css.functions.min
import com.varabyte.kobweb.compose.css.functions.url
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.graphics.Color
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.modifiers.rotate
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.core.Page
import com.varabyte.kobweb.core.PageContext
import com.varabyte.kobweb.navigation.BasePath
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.animation.Keyframes
import com.varabyte.kobweb.silk.style.animation.toAnimation
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.toModifier
import kotlinx.browser.window
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Section
import org.jetbrains.kotlinconf.AwardCategoryId
import org.jetbrains.kotlinconf.Nominee
import org.jetbrains.kotlinconf.NomineeId
import org.jetbrains.kotlinconf.screens.*
import org.jetbrains.kotlinconf.site.components.*
import org.jetbrains.kotlinconf.site.navigation.SiteRoutes
import org.jetbrains.kotlinconf.site.navigation.pageViewModel
import org.jetbrains.kotlinconf.site.resources.Strings
import org.jetbrains.kotlinconf.site.theme.*
import org.w3c.dom.HTMLElement

val AwardCardColor = Color.rgb(0x59017B)

@Page("/golden-kodee")
@Composable
fun GoldenKodeePage() {
    val categories by pageViewModel<GoldenKodeeViewModel>().categories.collectAsState()

    DocumentTitle(Strings.goldenKodeeTitle)
    Div(GoldenKodeeStyle.toModifier().toAttrs()) {
        Div(BackdropAreaStyle.toModifier().ariaHidden().toAttrs()) {
            LocalImage("golden_kodee_backdrop.png", BackdropStyle.toModifier())
        }
        Div(AwardsStyle.toModifier().toAttrs()) {
            Text(H1Style, Modifier.padding(topBottom = 16.px, leftRight = 12.px), "h1") {
                LocalImage("golden_kodee_banner.png", Modifier.devicePixels("golden_kodee_banner.png").maxWidth(100.percent).margin(leftRight = autoLength), Strings.goldenKodeeTitle)
            }
            categories.forEach { category ->
                Section(Modifier.display(DisplayStyle.Grid).gap(16.px).toAttrs()) {
                    Text(category.title, Modifier.margin(top = 16.px), H2Style, "h2")
                    Masonry(category.nominees.sortedByDescending { it.winner }) { NomineeCard(category.id, it) }
                }
            }
        }
    }
}

val GoldenKodeeStyle = CssStyle.base { Modifier.position(Position.Relative).minHeight(100.vh) }
val AwardsStyle = CssStyle.base {
    Modifier.position(Position.Relative).display(DisplayStyle.Grid).gridTemplateColumns { minmax(0.px, 1.fr) }.gap(16.px)
        .maxWidth(1124.px).margin(leftRight = autoLength).padding(topBottom = 16.px, leftRight = 12.px)
}

val BackdropKeyframes = Keyframes { to { Modifier.rotate(360.deg) } }

/** The rays stay in the window while the nominees pass over them. */
val BackdropAreaStyle = CssStyle.base {
    Modifier.position(Position.Sticky).top(0.px).height(100.vh).margin(bottom = (-100).vh).overflow(Overflow.Hidden)
        .animation(FadeInKeyframes.toAnimation(duration = 3.s, timingFunction = AnimationTimingFunction.cubicBezier(0.4, 0.0, 0.2, 1.0)))
}
private val BackdropCenter = (50 - 100 / 1.9).percent

val BackdropStyle = CssStyle.base {
    // Twice the longest side of the window, turning around a point just out of the corner
    Modifier.position(Position.Absolute).left(BackdropCenter).top(BackdropCenter).size(200.vmax).maxWidth(MaxWidth.None)
        .margin(left = (-100).vmax, top = (-100).vmax)
        .animation(BackdropKeyframes.toAnimation(160.s, AnimationTimingFunction.Linear, iterationCount = AnimationIterationCount.Infinite))
}

/** Cards of different heights in columns, each one where the shortest is. */
@Composable
private fun <T> Masonry(items: List<T>, content: @Composable (T) -> Unit) {
    Div(MasonryStyle.toModifier().toAttrs {
        ref { grid ->
            val cards = grid.children
            val observer = NativeResizeObserver {
                for (index in 0 until cards.length) {
                    val card = cards.item(index) as HTMLElement
                    val height = (card.firstElementChild as HTMLElement).offsetHeight
                    card.style.setProperty("grid-row-end", "span ${height + 16}")
                }
            }
            for (index in 0 until cards.length) observer.observe(cards.item(index)!!.firstElementChild!!)
            onDispose { observer.disconnect() }
        }
    }) {
        items.forEach { Div { content(it) } }
    }
}

val MasonryStyle = CssStyle.base {
    // A row of 1 px: a card spans as many as its height, and the gap under it
    Modifier.display(DisplayStyle.Grid).columnGap(16.px).margin(bottom = (-16).px)
        .gridTemplateColumns { repeat(autoFill) { minmax(min(340.px, 100.percent), 1.fr) } }
        .gridAutoRows { size(1.px) }
}

val NomineeCardStyle = CssStyle.base(extraModifier = { RippleStyle.toModifier() }) {
    Modifier.padding(11.px).borderRadius(16.px).backgroundColor(AwardCardColor).color(Brand.White)
        .border(1.px, LineStyle.Solid, Color.argb(0x4DC969FF))
}

@Composable
private fun NomineeCard(category: AwardCategoryId, nominee: Nominee) {
    SiteLink(SiteRoutes.nominee(category, nominee.id), NomineeCardStyle.toModifier()) {
        Row(Modifier.gap(12.px), verticalAlignment = Alignment.CenterVertically) {
            SpeakerAvatar(nominee.photoUrl, Modifier.size(96.px))
            Column(Modifier.gap(4.px)) {
                Text(nominee.name, style = H3Style, tag = "h3")
                AwardTag(nominee)
            }
        }
        Text(nominee.bio, Modifier.color(Palette.SecondaryText.value()).preserveLines().margin(top = 16.px), Text2Style)
    }
}

@Composable
private fun AwardTag(nominee: Nominee) =
    CardTag(if (nominee.winner) Strings.goldenKodeeWinner else Strings.goldenKodeeFinalist, nominee.winner, large = true)

@Page("/golden-kodee/{category}/{nominee}")
@Composable
fun NomineePage(ctx: PageContext) {
    val category = AwardCategoryId(ctx.route.params.getValue("category"))
    val id = NomineeId(ctx.route.params.getValue("nominee"))
    val viewModel = pageViewModel<GoldenKodeeFinalistViewModel, GoldenKodeeFinalistViewModel.Factory>("${category.id}/${id.id}") {
        create(category, id)
    }
    val year by viewModel.year.collectAsState()
    val nominee = viewModel.nominee.collectAsState().value ?: return

    DocumentTitle(nominee.name)
    BackHeader(Strings.goldenKodeeTitle, SiteRoutes.GOLDEN_KODEE, heading = false)
    Div(Modifier.maxWidth(604.px).margin(leftRight = autoLength).padding(topBottom = 16.px, leftRight = 12.px).toAttrs()) {
        Row(Modifier.gap(8.px), verticalAlignment = Alignment.CenterVertically) {
            Text(nominee.name, style = H2Style, tag = "h1")
            AwardTag(nominee)
        }
        SpeakerAvatar(nominee.photoUrl, Modifier.width(100.percent).maxWidth(400.px).aspectRatio(1).margin(topBottom = 16.px))
        Text(nominee.bio, Modifier.color(Palette.LongText.value()).preserveLines().margin(topBottom = 24.px))
        if (nominee.winner) WinnerBanner(year)
        MarkdownView(nominee.description)
    }
}

val WinnerBannerStyle = CssStyle {
    base {
        Modifier.position(Position.Relative).margin(bottom = 24.px).minHeight(190.px)
            .display(DisplayStyle.Flex).flexDirection(FlexDirection.Column).justifyContent(JustifyContent.FlexEnd)
    }
}
val WinnerBannerTextStyle = CssStyle {
    base {
        Modifier.minHeight(135.px).padding(left = 12.px, right = 180.px, top = 12.px, bottom = 12.px).borderRadius(16.px)
            .display(DisplayStyle.Flex).alignItems(AlignItems.Center).color(Brand.White).backgroundColor(AwardCardColor)
            .background { size(BackgroundSize.Cover); position(BackgroundPosition.of(CSSPosition.Center)) }
    }
    cssRule(narrow, "") { Modifier.padding(top = 12.px, left = 24.px, right = 24.px, bottom = 202.px).textAlign(TextAlign.Center) }
}
val WinnerPictureStyle = CssStyle {
    base { Modifier.position(Position.Absolute).bottom(0.px).right((-10).px).size(190.px) }
    cssRule(narrow, "") { Modifier.right(50.percent).translateX(50.percent) }
}
private val narrow = CSSMediaQuery.Raw("(max-width: 400px)")

@Composable
private fun WinnerBanner(year: String) {
    Div(WinnerBannerStyle.toModifier().toAttrs()) {
        Div(
            WinnerBannerTextStyle.toModifier()
                .backgroundImage(url(BasePath.prependTo("/images/golden_kodee_winner_background.png"))).toAttrs(),
        ) { Text(Strings.goldenKodeeWinnerBannerTitle(year), style = H2Style, tag = "span") }
        LocalImage("golden_kodee_winner.png", WinnerPictureStyle.toModifier())
    }
}
