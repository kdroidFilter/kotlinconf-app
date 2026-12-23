package org.jetbrains.kotlinconf.site.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import com.varabyte.kobweb.compose.css.Animation
import com.varabyte.kobweb.compose.css.Overflow
import com.varabyte.kobweb.compose.css.Transition
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.thenIf
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.animation.toAnimation
import kotlinx.coroutines.delay
import org.jetbrains.compose.web.css.AnimationFillMode
import org.jetbrains.compose.web.css.AnimationTimingFunction
import org.jetbrains.compose.web.css.DisplayStyle
import org.jetbrains.compose.web.css.fr
import org.jetbrains.compose.web.css.ms
import org.jetbrains.compose.web.css.px
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.kotlinconf.site.theme.FadeInKeyframes
import org.jetbrains.kotlinconf.site.theme.FadeOutKeyframes
import org.jetbrains.kotlinconf.site.theme.GrowInKeyframes
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

/** The entrance of what comes and the exit of what goes, for [AnimatedContent]. */
class ContentAnimation(
    val enter: @Composable () -> Animation,
    val exit: @Composable () -> Animation,
    val exitDuration: Duration,
)

/** `FadingAnimationSpec` of the app. */
val Fading = ContentAnimation(
    enter = {
        FadeInKeyframes.toAnimation(
            duration = 220.ms, delay = 90.ms, timingFunction = FastOutSlowIn, fillMode = AnimationFillMode.Backwards,
        )
    },
    exit = {
        FadeOutKeyframes.toAnimation(duration = 90.ms, timingFunction = FastOutSlowIn, fillMode = AnimationFillMode.Forwards)
    },
    exitDuration = 90.milliseconds,
)

/** The default of Compose's `AnimatedContent`: what comes grows a little. */
val FadeThrough = ContentAnimation(
    enter = {
        GrowInKeyframes.toAnimation(
            duration = 220.ms, delay = 90.ms, timingFunction = FastOutSlowIn, fillMode = AnimationFillMode.Backwards,
        )
    },
    exit = Fading.exit,
    exitDuration = Fading.exitDuration,
)

private val FastOutSlowIn = AnimationTimingFunction.cubicBezier(0.4, 0.0, 0.2, 1.0)

/**
 * Shows [content] for [state], and lets the previous one leave under it when [contentKey] changes. The first content
 * comes without animation.
 */
@Composable
fun <T> AnimatedContent(
    state: T,
    modifier: Modifier = Modifier,
    contentModifier: Modifier = Modifier,
    contentKey: (T) -> Any? = { it },
    animation: ContentAnimation = Fading,
    content: @Composable (T) -> Unit,
) {
    class Layer(val key: Any?, state: T, val animated: Boolean) {
        var state by mutableStateOf(state)
        var leaving by mutableStateOf(false)
    }

    val key = contentKey(state)
    val layers = remember { mutableStateListOf(Layer(key, state, animated = false)) }
    val shown = layers.last()
    if (shown.key == key) {
        shown.state = state
    } else {
        layers.forEach { it.leaving = true }
        layers += Layer(key, state, animated = true)
    }

    LaunchedEffect(key) {
        delay(animation.exitDuration)
        layers.removeAll { it.leaving }
    }
    Div(Modifier.display(DisplayStyle.Grid).gridTemplateColumns { minmax(0.px, 1.fr) }.then(modifier).toAttrs()) {
        layers.toList().forEach { layer ->
            key(layer) {
                val motion = when {
                    layer.leaving -> Modifier.animation(animation.exit()).pointerEvents(com.varabyte.kobweb.compose.css.PointerEvents.None)
                    layer.animated -> Modifier.animation(animation.enter())
                    else -> Modifier
                }
                Div(Modifier.gridArea("1", "1").then(contentModifier).then(motion).toAttrs()) { content(layer.state) }
            }
        }
    }
}

/**
 * Compose's `AnimatedVisibility`: [content] stays while it leaves. The size follows when [expand] is set; what is
 * visible from the start comes without animation.
 */
@Composable
fun AnimatedVisibility(
    visible: Boolean,
    modifier: Modifier = Modifier,
    enter: Array<Transition.Listable>,
    exit: Array<Transition.Listable>,
    exitDuration: Duration,
    expand: Boolean = false,
    placeAtOnce: Boolean = false,
    content: @Composable () -> Unit,
) {
    var composed by remember { mutableStateOf(visible) }
    var shown by remember { mutableStateOf(visible) }
    LaunchedEffect(visible) {
        if (visible) {
            composed = true
            // Two frames: the first one draws the start
            repeat(2) { withFrameMillis { } }
            shown = true
        } else {
            shown = false
            delay(exitDuration)
            composed = false
        }
    }
    if (!composed && !(visible && placeAtOnce)) return

    Div(
        modifier
            .opacity(if (shown) 1 else 0)
            .transition(*if (visible) enter else exit)
            .thenIf(expand) {
                Modifier.display(DisplayStyle.Grid)
                    .gridTemplateColumns { minmax(0.px, 1.fr) }
                    .gridTemplateRows { size(if (shown || visible && placeAtOnce) 1.fr else 0.fr) }
            }
            .toAttrs(),
    ) {
        if (expand) {
            Div(Modifier.minHeight(0.px).thenIf(!shown || !visible) { Modifier.overflow(Overflow.Hidden) }.toAttrs()) { content() }
        } else {
            content()
        }
    }
}
