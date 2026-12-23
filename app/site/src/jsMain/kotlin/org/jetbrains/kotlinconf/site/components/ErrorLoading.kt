package org.jetbrains.kotlinconf.site.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.AnimationIterationCount
import com.varabyte.kobweb.compose.css.JustifyContent
import com.varabyte.kobweb.compose.css.TextAlign
import com.varabyte.kobweb.compose.css.animation
import com.varabyte.kobweb.compose.dom.svg.Circle
import com.varabyte.kobweb.compose.dom.svg.Svg
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.animation.Keyframes
import com.varabyte.kobweb.silk.style.animation.toAnimation
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.toAttrs
import com.varabyte.kobweb.silk.style.toModifier
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.kotlinconf.screens.*
import org.jetbrains.kotlinconf.site.resources.Strings
import org.jetbrains.kotlinconf.site.theme.*
import org.jetbrains.kotlinconf.utils.ErrorLoadingState
import org.w3c.dom.svg.SVGElement

/** The [content] of a screen, or what comes instead of it. */
@Composable
fun <T : Any> ErrorLoadingContent(
    state: ErrorLoadingState<T>,
    errorMessage: String,
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    content: @Composable (T) -> Unit,
) {
    // A short wait doesn't show
    val delayedState by produceState(state.takeIf { it is ErrorLoadingState.Content }, state) {
        if (state !is ErrorLoadingState.Content) delay(100.milliseconds)
        value = state
    }
    AnimatedContent(
        delayedState ?: return,
        modifier,
        contentKey = { it is ErrorLoadingState.Content },
    ) { shown ->
        when (shown) {
            is ErrorLoadingState.Content -> content(shown.data)
            else -> ErrorWithLoading(errorMessage, loading = shown is ErrorLoadingState.Loading, onRetry)
        }
    }
}

val FullPageMessageStyle = CssStyle.base {
    Modifier.display(DisplayStyle.Flex).flexDirection(FlexDirection.Column)
        .alignItems(AlignItems.Center).justifyContent(JustifyContent.Center)
        .minHeight(100.vh - HeaderHeight - 1.px).gap(16.px).textAlign(TextAlign.Center)
}

@Composable
private fun ErrorWithLoading(message: String, loading: Boolean, onRetry: (() -> Unit)?) {
    Div(FullPageMessageStyle.toAttrs()) {
        LoadingKodee(loading)
        AnimatedContent(loading, Modifier.role("status")) {
            if (it) {
                ErrorText(Strings.loading)
            } else {
                Column(Modifier.gap(12.px), horizontalAlignment = Alignment.CenterHorizontally) {
                    ErrorText(message)
                    if (onRetry != null) Button(Strings.actionErrorReload, onRetry)
                }
            }
        }
    }
}

@Composable
private fun ErrorText(message: String) =
    Text(message, Modifier.color(Palette.SecondaryText.value()).maxWidth(220.px).preserveLines())

/** What there is not, with a lost Kodee. */
@Composable
fun MajorError(message: String) {
    Div(FullPageMessageStyle.toModifier().role("alert").toAttrs()) {
        LocalImage("kodee_error_lost.svg")
        ErrorText(message)
    }
}

val EyeDotKeyframes = Keyframes {
    from { Modifier.opacity(0.2) }
    to { Modifier.opacity(1) }
}

/** Kodee, whose eyes turn while it loads and slow down to a stop after. */
@Composable
private fun LoadingKodee(loading: Boolean) {
    Div(Modifier.position(Position.Relative).width(95.px).height(80.px).ariaHidden().toAttrs()) {
        LocalImage(if (isDarkTheme()) "kodee_error_loading_anim_bg-dark.svg" else "kodee_error_loading_anim_bg.svg", Modifier.size(100.percent))
        var eyes by remember { mutableStateOf<SVGElement?>(null) }
        Svg(Modifier.position(Position.Absolute).inset(0.px).toAttrs {
            viewBox(0, 0, 95, 80)
            ref {
                eyes = it
                onDispose { eyes = null }
            }
        }) {
            for (eyeX in listOf(12.0, 50.5)) {
                repeat(6) { dot ->
                    val angle = PI / 3 * dot + PI / 6
                    // The opacity follows (sin(t - angle) + 1) / 2, t making a turn per second
                    val blink = EyeDotKeyframes.toAnimation(
                        duration = 500.ms,
                        timingFunction = AnimationTimingFunction.cubicBezier(0.37, 0.0, 0.63, 1.0),
                        delay = ((angle + PI / 2) / (2 * PI) * 1000 - 2000).ms,
                        iterationCount = AnimationIterationCount.Infinite,
                        direction = AnimationDirection.Alternate,
                    )
                    Circle {
                        cx(eyeX + 16.3 + 12 * cos(angle))
                        cy(34 + 16.3 + 12 * sin(angle))
                        r(4.3)
                        style {
                            animation(blink)
                            property("fill", Brand.White)
                        }
                    }
                }
            }
        }
        LaunchedEffect(eyes, loading) {
            val animations = eyes?.asDynamic()?.getAnimations(js("({ subtree: true })")).unsafeCast<Array<dynamic>?>() ?: return@LaunchedEffect
            if (loading) {
                animations.forEach { it.play() }
            } else {
                val from = animations.map { (it.currentTime as Number).toDouble() }
                animations.forEach { it.pause() }
                val start = withFrameMillis { it }
                do {
                    val progress = withFrameMillis { ((it - start) / 800.0).coerceAtMost(1.0) }
                    val eased = 1 - (1 - progress).pow(3)
                    animations.forEachIndexed { index, animation -> animation.currentTime = from[index] + 625 * eased }
                } while (progress < 1)
            }
        }
    }
}
