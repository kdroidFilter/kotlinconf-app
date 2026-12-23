package org.jetbrains.kotlinconf.site.components

import org.jetbrains.compose.web.css.CSSColorValue
import com.varabyte.kobweb.compose.css.CSSLengthNumericValue
import com.varabyte.kobweb.compose.css.BoxShadow
import com.varabyte.kobweb.silk.style.CssLayer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.varabyte.kobweb.compose.css.Transition
import com.varabyte.kobweb.compose.css.TransitionTimingFunction
import com.varabyte.kobweb.compose.css.VerticalAlign
import com.varabyte.kobweb.compose.css.WhiteSpace
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.foundation.layout.Spacer
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.thenIf
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.selectors.after
import com.varabyte.kobweb.silk.style.selectors.focusVisible
import com.varabyte.kobweb.silk.style.toModifier
import kotlin.time.Duration.Companion.milliseconds
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Article
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.kotlinconf.SessionCardView
import org.jetbrains.kotlinconf.SessionState
import org.jetbrains.kotlinconf.screens.*
import org.jetbrains.kotlinconf.site.navigation.SiteRoutes
import org.jetbrains.kotlinconf.site.resources.Icons
import org.jetbrains.kotlinconf.site.resources.Strings
import org.jetbrains.kotlinconf.site.theme.*

/** A card whose main link covers it whole: the rest of the card stays clickable by itself above it. */
@CssLayer("component-styles")
val LinkedCardStyle = CssStyle(extraModifier = { RippleStyle.toModifier() }) {
    base { Modifier.borderRadius(16.px).transition(*cardTransition("background-color", "box-shadow", "color")) }
    cssRule(":has(.card-link:focus-visible)") {
        Modifier.outline(2.px, LineStyle.Solid, Palette.StrokeAccent.value())
    }
}
val CardLinkStyle = CssStyle {
    base { Modifier.display(DisplayStyle.Inline) }
    after { Modifier.content("").position(Position.Absolute).inset(0.px) }
    focusVisible { Modifier.outline(0.px, LineStyle.None, Palette.StrokeAccent.value()) }
}

private fun cardTransition(vararg properties: String) =
    properties.map { Transition.of(it, 1000.ms, TransitionTimingFunction.cubicBezier(0.4, 0.0, 0.2, 1.0)) }.toTypedArray()

/** Compose draws a border inside the box, without a place of its own in the layout. */
fun Modifier.innerBorder(color: CSSColorValue, width: CSSLengthNumericValue = 1.px) =
    boxShadow(BoxShadow.of(0.px, 0.px, 0.px, width, color, inset = true))

val TalkCardStyle = CssStyle(extraModifier = { LinkedCardStyle.toModifier() }) {
    base { Modifier.innerBorder(Palette.StrokePale.value()) }
    cssRule(".past") { Modifier.backgroundColor(Palette.CardBackgroundPast.value()).color(Palette.SecondaryText.value()) }
    cssRule(".bookmarked") { Modifier.innerBorder(Palette.StrokeHalf.value()) }
}

/**
 * A session in a list. [showDay] writes the day before the time; [feedback] shows the vote of a session that started;
 * [state] is another one than the session's where it doesn't matter.
 */
@Composable
fun TalkCard(
    session: SessionCardView,
    onBookmark: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    state: SessionState = session.state,
    showDay: Boolean = false,
    feedback: Boolean = false,
    titleHighlights: List<IntRange> = emptyList(),
    speakerHighlights: List<IntRange> = emptyList(),
    selectedTags: List<String> = emptyList(),
) {
    Article(
        TalkCardStyle.toModifier()
            .thenIf(state == SessionState.Past) { Modifier.classNames("past") }
            .thenIf(session.isFavorite) { Modifier.classNames("bookmarked") }
            .then(modifier)
            .toAttrs(),
    ) {
        Column(Modifier.gap(12.px).padding(16.px)) {
            Row(Modifier.gap(8.px).fillMaxWidth()) {
                // Chrome forgets `text-box` at the end of a clamped text that is itself the flexible item
                Div(Modifier.flex(1, 1, 0.px).minWidth(0.px).toAttrs()) {
                    Text(H3Style, Modifier.maxLines(2), tag = "h4") {
                        SiteLink(SiteRoutes.session(session.id), CardLinkStyle.toModifier()) {
                            SessionTypeIcon(session.tags, past = state == SessionState.Past, large = false)
                            HighlightedText(session.title, titleHighlights)
                        }
                    }
                }
                BookmarkButton(session, onBookmark)
            }
            TagList(session.tags, selectedTags)
            Text(
                session.speakerLine,
                Modifier.color(Palette.SecondaryText.value()).maxLines(1).maxWidth(100.percent),
                Text2Style, highlights = speakerHighlights,
            )
        }
        Row(
            Modifier.gap(8.px).padding(16.px).borderTop(1.px, LineStyle.Solid, Palette.StrokePale.value()),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(session.locationLine, style = Text2Style)
            Spacer()
            session.startsInMinutes?.let {
                Text(Strings.scheduleInXMinutes(it), Modifier.color(Palette.NoteText.value()).maxLines(1), Text2Style)
            }
            FadingVisibility(state == SessionState.Live) { NowLabel() }
            if (session.isLightning) {
                Icon(Icons.Lightning16Fill, Modifier.color(Palette.OrangeText.value()), 16.px, Strings.lightningTalk)
            }
            Text(if (showDay) session.fullTimeline else session.shortTimeline, Modifier.whiteSpace(WhiteSpace.NoWrap), Text2Style)
        }
        AnimatedVisibility(
            visible = feedback && state != SessionState.Upcoming,
            Modifier.position(Position.Relative).zIndex(1).noRipple(),
            enter = arrayOf(
                Transition.of("opacity", 300.ms, TransitionTimingFunction.EaseOut, 70.ms),
                Transition.of("grid-template-rows", 150.ms, TransitionTimingFunction.EaseOut),
            ),
            exit = arrayOf(
                Transition.of("opacity", 300.ms, TransitionTimingFunction.EaseOut, 70.ms),
                Transition.of("grid-template-rows", 150.ms, TransitionTimingFunction.EaseOut),
            ),
            exitDuration = 370.milliseconds,
            expand = true,
        ) {
            Div(Modifier.borderTop(1.px, LineStyle.Solid, Palette.StrokePale.value()).toAttrs()) {
                FeedbackBlock(session.id, session.tags, past = state == SessionState.Past)
            }
        }
    }
}

/** A codelab or an education session has its icon before its title. */
@Composable
fun SessionTypeIcon(tags: Set<String>, past: Boolean, large: Boolean) {
    val (icon, label) = when {
        "Education" in tags -> Icons.SessionEducation to Strings.talkCardIconDescEducation
        "Codelab" in tags -> Icons.SessionCodelab to Strings.talkCardIconDescCodelab
        else -> return
    }
    val size = if (large) 0.9 else 1.5
    Icon(
        icon,
        Modifier.display(DisplayStyle.InlineBlock)
            .margin(right = (if (large) 0.2 else 0.3).em)
            // Its middle on the middle of the letters' line, 0.35em over their foot
            .verticalAlign((0.35 - size / 2).em)
            .color((if (past) Palette.SecondaryText else Palette.AccentText).value()),
        size.em,
        label,
    )
}

val BookmarkButtonStyle = CssStyle {
    base {
        Modifier.position(Position.Relative).zIndex(1).flexShrink(0).size(24.px)
            .transition(*Motion.Default.on("color"))
    }
    // A finger needs more than the icon
    after { Modifier.content("").position(Position.Absolute).inset((-12).px) }
    cssRule("[aria-pressed=true]") { Modifier.color(Palette.OrangeText.value()) }
}

@Composable
fun BookmarkButton(session: SessionCardView, onBookmark: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    val bookmarked = session.isFavorite
    PlainButton(
        onClick = { onBookmark(!bookmarked) },
        BookmarkButtonStyle.toModifier().noRipple().ariaPressed(bookmarked)
            .ariaLabel(Strings.actionBookmarkSession(session.title)).then(modifier),
    ) { Icon(if (bookmarked) Icons.Bookmark24Fill else Icons.Bookmark24) }
}
