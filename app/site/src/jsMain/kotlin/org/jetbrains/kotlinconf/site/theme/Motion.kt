package org.jetbrains.kotlinconf.site.theme

import com.varabyte.kobweb.compose.css.CSSTimeNumericValue
import com.varabyte.kobweb.compose.css.Transition
import com.varabyte.kobweb.compose.css.TransitionTimingFunction
import com.varabyte.kobweb.silk.style.animation.Keyframes
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.opacity
import com.varabyte.kobweb.compose.ui.modifiers.scale
import org.jetbrains.compose.web.css.ms
import kotlin.math.exp
import kotlin.math.sqrt

/**
 * A Compose spring without bounce, as a transition: `linear()` takes the points of its curve,
 * 1 - (1 + ωt)·e^(-ωt), until less than 1/1000 is left.
 */
class Spring(stiffness: Double) {
    private val omega = sqrt(stiffness)
    private val end = 9.2 / omega

    val milliseconds = end * 1000
    val duration: CSSTimeNumericValue = milliseconds.ms
    val easing: TransitionTimingFunction = (0..STEPS).joinToString(", ", "linear(", ")") { step ->
        val x = omega * end * step / STEPS
        (1 - (1 + x) * exp(-x)).asDynamic().toFixed(3) as String
    }.unsafeCast<TransitionTimingFunction>()

    private companion object {
        const val STEPS = 24
    }
}

object Motion {
    /** The default of `animate*AsState`. */
    val Default = Spring(1500.0)
    val MediumLow = Spring(400.0)
    val Low = Spring(200.0)

    /** `EaseOut` and the like, CSS has the same. */
    val EaseOutCubic = TransitionTimingFunction.cubicBezier(0.33, 1.0, 0.68, 1.0)
}

/** `animate*AsState` on these properties. */
fun Spring.on(vararg properties: String): Array<Transition.Listable> =
    properties.map { Transition.of(it, duration, easing) }.toTypedArray()

val FadeInKeyframes = Keyframes {
    from { Modifier.opacity(0) }
}
val GrowInKeyframes = Keyframes {
    from { Modifier.opacity(0).scale(0.92) }
}
val FadeOutKeyframes = Keyframes {
    to { Modifier.opacity(0) }
}
