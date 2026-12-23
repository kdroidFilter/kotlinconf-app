package org.jetbrains.kotlinconf.site.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.varabyte.kobweb.compose.css.JustifyContent
import com.varabyte.kobweb.compose.css.Overflow
import com.varabyte.kobweb.compose.css.Resize
import com.varabyte.kobweb.compose.css.TextAlign
import com.varabyte.kobweb.compose.css.autoLength
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.graphics.Colors
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.styleModifier
import com.varabyte.kobweb.compose.ui.thenIf
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.core.rememberPageContext
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.selectors.after
import com.varabyte.kobweb.silk.style.selectors.placeholder
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.TextArea
import org.jetbrains.kotlinconf.SessionId
import com.varabyte.kobweb.compose.dom.ref
import kotlinx.coroutines.delay
import org.w3c.dom.HTMLElement
import kotlin.time.Duration.Companion.milliseconds
import org.jetbrains.kotlinconf.screens.*
import org.jetbrains.kotlinconf.site.navigation.SiteRoutes
import org.jetbrains.kotlinconf.site.navigation.pageViewModel
import org.jetbrains.kotlinconf.site.resources.Icons
import org.jetbrains.kotlinconf.site.resources.Strings
import org.jetbrains.kotlinconf.site.theme.*
import org.jetbrains.kotlinconf.ui.components.Emotion
import org.jetbrains.kotlinconf.utils.LocalNotificationBar

private val Emotion.label
    get() = when (this) {
        Emotion.Negative -> Strings.actionRateNegative
        Emotion.Neutral -> Strings.actionRateNeutral
        Emotion.Positive -> Strings.actionRatePositive
    }

private val Emotion.imageName get() = name.lowercase()

/** The vote in the card of a session. */
@Composable
fun FeedbackBlock(sessionId: SessionId, tags: Set<String>, past: Boolean) {
    val viewModel = feedbackViewModel(sessionId)
    val emotion by viewModel.selectedEmotion.collectAsState()
    Row(Modifier.gap(8.px).padding(left = 16.px), verticalAlignment = Alignment.CenterVertically) {
        FeedbackQuestion(emotion != null, tags, Modifier.flex(1, 1, 0.px).minWidth(0.px))
        EmotionSelector(viewModel, emotion) { it, selected ->
            LocalImage("kodee_small_${it.imageName}_${if (selected) "filled" else "outline"}.svg", Modifier.size(24.px).margin(12.px))
        }
    }
    FeedbackFormSection(viewModel, emotion, past)
}

/** The vote in the page of a session. */
@Composable
fun FeedbackPanel(sessionId: SessionId, tags: Set<String>, modifier: Modifier = Modifier) {
    val viewModel = feedbackViewModel(sessionId)
    val emotion by viewModel.selectedEmotion.collectAsState()
    val theme = if (isDarkTheme()) "dark" else "light"
    Div(
        Modifier.border(1.px, LineStyle.Solid, Palette.StrokePale.value()).borderRadius(16.px).overflow(Overflow.Hidden)
            .backgroundColor(Palette.CardBackgroundPast.value()).then(modifier).toAttrs(),
    ) {
        Column(Modifier.gap(16.px).padding(topBottom = 15.px, leftRight = 23.px), horizontalAlignment = Alignment.CenterHorizontally) {
            FeedbackQuestion(emotion != null, tags, Modifier.textAlign(TextAlign.Center))
            EmotionSelector(
                viewModel, emotion,
                Modifier.fillMaxWidth().justifyContent(JustifyContent.SpaceEvenly),
            ) { it, selected ->
                LocalImage(
                    "kodee_large_${it.imageName}_${if (selected) "selected" else theme}.svg",
                    Modifier.width(64.px).height(55.px),
                )
            }
        }
        FeedbackFormSection(viewModel, emotion, past = true, Modifier.padding(bottom = 16.px))
    }
}

@Composable
private fun feedbackViewModel(sessionId: SessionId): FeedbackViewModel {
    val router = rememberPageContext().router
    val viewModel = pageViewModel<FeedbackViewModel, FeedbackViewModel.Factory>("feedback-${sessionId.id}") { create(sessionId) }
    val needsPrivacyNotice by viewModel.navigateToPrivacyNotice.collectAsState()
    LaunchedEffect(needsPrivacyNotice) {
        if (needsPrivacyNotice) {
            viewModel.onNavigatedToPrivacyNotice()
            router.navigateTo(SiteRoutes.PRIVACY_PROMPT)
        }
    }
    LaunchedEffect(viewModel) { viewModel.onReturnedFromPrivacyNotice() }
    return viewModel
}

@Composable
private fun FeedbackQuestion(answered: Boolean, tags: Set<String>, modifier: Modifier) {
    AnimatedContent(answered, modifier.color(Palette.PrimaryText.value()), animation = FadeThrough) {
        when {
            it -> Text(Strings.feedbackThanksForRating, style = H4Style)
            "Workshop" in tags -> Text(Strings.feedbackHowWasTheWorkshop, Modifier.maxLines(1), Text2Style)
            else -> Text(Strings.feedbackHowWasTheTalk, Modifier.maxLines(1), Text2Style)
        }
    }
}

@Composable
private fun EmotionSelector(
    viewModel: FeedbackViewModel,
    selectedEmotion: Emotion?,
    modifier: Modifier = Modifier,
    image: @Composable (Emotion, selected: Boolean) -> Unit,
) {
    Row(Modifier.role("group").then(modifier)) {
        Emotion.entries.forEach { emotion ->
            val selected = emotion == selectedEmotion
            PlainButton(
                onClick = { viewModel.selectEmotion(emotion) },
                Modifier.ariaLabel(emotion.label).ariaPressed(selected),
            ) { image(emotion, selected) }
        }
    }
}

@Composable
private fun FeedbackFormSection(viewModel: FeedbackViewModel, emotion: Emotion?, past: Boolean, modifier: Modifier = Modifier) {
    val expanded by viewModel.feedbackExpanded.collectAsState()
    val sent by viewModel.feedbackSent.collectAsState()
    val notificationBar = LocalNotificationBar.current
    LaunchedEffect(sent) {
        if (sent) {
            notificationBar.show(Strings.sessionFeedbackSent)
            viewModel.onFeedbackSentHandled()
        }
    }
    if (expanded && emotion != null) {
        FeedbackForm(emotion, past, onSubmit = viewModel::submitFeedbackWithComment, onSkip = viewModel::skipComment, modifier)
    }
}

val CommentFieldStyle = CssStyle {
    base {
        Modifier
            .display(DisplayStyle.Block).width(100.percent).minHeight(132.px).padding(15.px).borderRadius(0.px)
            .border(1.px, LineStyle.Solid, Colors.Transparent)
            .borderTop { color(Palette.StrokePale.value()) }.borderBottom { color(Palette.StrokePale.value()) }
            .backgroundColor(Palette.TileBackground.value()).color(Palette.PrimaryText.value())
            .fontSize(16.sp).lineHeight(24.sp).resize(Resize.None)
            .styleModifier { property("field-sizing", "content") } // no type: the field grows with its text
            .transition(*Motion.Default.on("border-color"))
    }
    cssRule(".past") { Modifier.backgroundColor(Palette.MainBackground.value()) }
    cssRule(":focus") {
        Modifier.border { color(Palette.StrokeInputFocus.value()) }.outline(0.px, LineStyle.None, Palette.StrokePale.value())
    }
    placeholder { Modifier.color(Palette.PlaceholderText.value()).opacity(1) }
}

/** Scrolling to the actions leaves them in the middle of the window, clear of the keyboard of a phone. */
val FormActionsStyle = CssStyle.base {
    Modifier.scrollMargin(top = 120.px, bottom = 50.vh - 48.px)
}

@Composable
private fun FeedbackForm(
    emotion: Emotion,
    past: Boolean,
    onSubmit: (String) -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier,
) {
    var comment by rememberSaveable { mutableStateOf("") }
    var actions: HTMLElement? = null
    LaunchedEffect(Unit) {
        val options = js("({ block: 'nearest', behavior: 'smooth' })")
        actions.asDynamic().scrollIntoView(options)
        // A page too short to go there before the form is open
        delay(200.milliseconds)
        actions.asDynamic().scrollIntoView(options)
    }
    Div(modifier.toAttrs()) {
        TextArea(comment, CommentFieldStyle.toModifier().thenIf(past) { Modifier.classNames("past") }
            .ariaLabel(Strings.feedbackFormTypeSomething)
            .toAttrs {
                attr("placeholder", Strings.feedbackFormTypeSomething)
                onInput { comment = it.value }
                ref {
                    it.asDynamic().focus(js("({ preventScroll: true })"))
                    onDispose { }
                }
            })
        Row(
            FormActionsStyle.toModifier().fillMaxWidth().padding(topBottom = 12.px, leftRight = 16.px)
                .justifyContent(JustifyContent.SpaceBetween),
            ref = ref { actions = it },
        ) {
            Action(Strings.feedbackFormSkipComment, Icons.Close24, onSkip)
            Action(Strings.feedbackFormSend, Icons.ArrowRight24, { onSubmit(comment) }, enabled = comment.isNotEmpty())
        }
        KodeeAdvice(emotion)
    }
}

val AdviceBubbleStyle = CssStyle {
    base {
        Modifier.position(Position.Relative).flex(1, 1, 0.px).margin(right = 19.px)
            .padding(topBottom = 8.px, leftRight = 12.px).borderRadius(8.px).backgroundColor(BubbleColor)
    }
    after {
        Modifier.content("").position(Position.Absolute).left(100.percent).top(50.percent).translateY((-50).percent)
            .width(11.px).height(22.px).backgroundColor(BubbleColor)
            .styleModifier { property("clip-path", "polygon(0 0, 100% 50%, 0 100%)") } // no type for clip-path
    }
}
private val BubbleColor = Brand.Purple.copyf(alpha = 0.2f)

@Composable
private fun KodeeAdvice(emotion: Emotion) {
    Row(
        Modifier.maxWidth(400.px).margin(leftRight = autoLength).padding(leftRight = 16.px, bottom = 12.px),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Div(AdviceBubbleStyle.toModifier().toAttrs()) {
            AnimatedContent(emotion) {
                Text(
                    when (it) {
                        Emotion.Positive -> Strings.feedbackFormPositive
                        Emotion.Neutral -> Strings.feedbackFormNeutral
                        Emotion.Negative -> Strings.feedbackFormNegative
                    },
                    style = Text2Style,
                )
            }
        }
        AnimatedContent(emotion, Modifier.flexShrink(0), animation = FadeThrough) {
            LocalImage("kodee_emotion_${it.imageName}.svg", Modifier.size(72.px))
        }
    }
}
