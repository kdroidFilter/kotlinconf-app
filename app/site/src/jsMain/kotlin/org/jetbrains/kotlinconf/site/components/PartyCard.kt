package org.jetbrains.kotlinconf.site.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import com.varabyte.kobweb.compose.css.Transition
import com.varabyte.kobweb.compose.css.TransitionTimingFunction
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.thenIf
import com.varabyte.kobweb.compose.ui.toAttrs
import kotlin.time.Duration.Companion.milliseconds
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Canvas
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.kotlinconf.screens.*
import org.jetbrains.kotlinconf.site.theme.*
import org.w3c.dom.HTMLCanvasElement

/** While the party is on, the card opens on an animation, which each click on it warms up. */
@Composable
fun PartyCard(active: Boolean, content: @Composable () -> Unit) {
    val stage = remember { PartyStage() }
    Div(
        Modifier.position(Position.Relative)
            .thenIf(active) { Modifier.onClick { stage.onTap() } }
            .toAttrs(),
    ) {
        AnimatedVisibility(
            visible = active,
            Modifier.position(Position.Absolute).inset(0.px),
            enter = arrayOf(Transition.of("opacity", 300.ms)),
            exit = arrayOf(Transition.of("opacity", 300.ms)),
            exitDuration = 300.milliseconds,
        ) {
            val dark = isDarkTheme()
            var canvas by remember { mutableStateOf<HTMLCanvasElement?>(null) }
            Canvas(Modifier.size(100.percent).display(DisplayStyle.Block).ariaHidden().toAttrs {
                ref {
                    canvas = it
                    onDispose { canvas = null }
                }
            })
            LaunchedEffect(canvas, dark) {
                val target = canvas ?: return@LaunchedEffect
                while (true) withFrameMillis { stage.draw(target, it.toDouble(), dark) }
            }
        }
        Div(Modifier.position(Position.Relative).toAttrs()) {
            content()
            AnimatedVisibility(
                visible = active,
                enter = arrayOf(
                    Transition.of("grid-template-rows", 3200.ms, TransitionTimingFunction.cubicBezier(0.16, 1.0, 0.3, 1.0)),
                ),
                exit = arrayOf(
                    Transition.of("grid-template-rows", 1600.ms, TransitionTimingFunction.cubicBezier(0.7, 0.0, 0.84, 0.0)),
                ),
                exitDuration = 1600.milliseconds,
                expand = true,
            ) { Div(Modifier.height(140.px).toAttrs()) }
        }
    }
}
