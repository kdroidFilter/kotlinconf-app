package org.jetbrains.kotlinconf.ui.components

import kotlin.random.Random

/** What the party animation is made of; each app draws it its own way. */
object PartyScene {
    /** 0xAARRGGBB */
    val palette = listOf(0xFF8F00E7, 0xFFC202D7, 0xFFE00189, 0xFFFF5A13, 0xFFFFD12E, 0xFF00D1FF)

    const val LIGHTS_LOOP_MS = 9000
    const val KODEES_LOOP_MS = 1600
    const val CONFETTI_LOOP_MS = 6000
    const val CANNON_MS = 2200
    const val CANNON_COOLDOWN_MS = 10_000L

    val lights = listOf(
        LightSpot(0.18f, 0.32f, 0.16f, 1, 0.0f, 0.55f, 0.12f, 0.0f),
        LightSpot(0.52f, 0.72f, 0.22f, 1, 1.1f, 0.60f, 0.14f, 0.35f),
        LightSpot(0.82f, 0.28f, 0.14f, 2, 2.0f, 0.50f, 0.16f, 0.70f),
        LightSpot(0.28f, 0.82f, 0.20f, 1, 3.0f, 0.55f, 0.12f, 1.15f),
        LightSpot(0.70f, 0.50f, 0.12f, 2, 3.9f, 0.45f, 0.15f, 1.60f),
        LightSpot(0.08f, 0.58f, 0.18f, 1, 4.7f, 0.50f, 0.13f, 2.10f),
        LightSpot(0.92f, 0.68f, 0.16f, 2, 5.4f, 0.55f, 0.14f, 2.55f),
        LightSpot(0.50f, 0.18f, 0.14f, 1, 0.6f, 0.50f, 0.12f, 3.00f),
    )

    val kodees = listOf(
        KodeeSpec(0.08f, 0.68f, 54, KodeeStyle.Bouncer, 0f, false),
        KodeeSpec(0.26f, 0.50f, 44, KodeeStyle.Dancer, 0.8f, true),
        KodeeSpec(0.48f, 0.65f, 58, KodeeStyle.Bouncer, 1.7f, false),
        KodeeSpec(0.72f, 0.52f, 46, KodeeStyle.Dancer, 2.5f, false),
        KodeeSpec(0.90f, 0.68f, 50, KodeeStyle.Bouncer, 3.3f, true),
    )

    const val CONFETTI_START = 0.2f
    const val CONFETTI_DEFAULT_INTENSITY = 0.3f
    const val CONFETTI_REVEAL_BAND = 0.18f

    /** Sorted by [ConfettiParticle.revealThreshold]. */
    val confetti: List<ConfettiParticle> = run {
        val rng = Random(1337)
        val shapes = ConfettiShape.entries
        val count = 56
        List(count) { index ->
            ConfettiParticle(
                xF = rng.nextFloat(),
                sizeDp = 5f + rng.nextFloat() * 7f,
                rotSpeed = (rng.nextFloat() * 2f - 1f) * 3.2f,
                rotStart = rng.nextFloat() * 360f,
                colorIndex = rng.nextInt(palette.size),
                phase = rng.nextFloat(),
                driftDp = 8f + rng.nextFloat() * 18f,
                driftFreq = 0.7f + rng.nextFloat() * 1.3f,
                shape = shapes[rng.nextInt(shapes.size)],
                cyclesPerLoop = 1 + rng.nextInt(3),
                aspect = 0.35f + rng.nextFloat() * 0.55f,
                revealThreshold = CONFETTI_START + (1f - CONFETTI_START) * (index.toFloat() / count),
            )
        }
    }

    val cannon: List<CannonParticle> = run {
        val rng = Random(4242)
        val count = 32
        val leftBase = -1.309f
        val rightBase = -1.833f
        val spread = 0.9f
        List(count) { index ->
            val fromLeft = index % 2 == 0
            val base = if (fromLeft) leftBase else rightBase
            CannonParticle(
                fromLeft = fromLeft,
                angle = base + (rng.nextFloat() - 0.5f) * spread,
                speed = 0.6f + rng.nextFloat() * 0.45f,
                sizeDp = 14f + rng.nextFloat() * 8f,
                rotStart = rng.nextFloat() * 360f,
                rotSpeed = (rng.nextFloat() * 2f - 1f) * 540f,
                launchDelay = rng.nextFloat() * 0.1f,
            )
        }
    }
}

data class LightSpot(
    val centerXF: Float,
    val centerYF: Float,
    val orbitRadiusF: Float,
    val orbitCycles: Int,
    val orbitPhase: Float,
    val pulseBase: Float,
    val pulseAmp: Float,
    val colorPhase: Float,
)

enum class KodeeStyle { Bouncer, Dancer }

data class KodeeSpec(
    val xF: Float,
    val yF: Float,
    val sizeDp: Int,
    val style: KodeeStyle,
    val phase: Float,
    val flipped: Boolean,
)

enum class ConfettiShape { Rectangle, Circle, Triangle, Strip }

data class ConfettiParticle(
    val xF: Float,
    val sizeDp: Float,
    val rotSpeed: Float,
    val rotStart: Float,
    val colorIndex: Int,
    val phase: Float,
    val driftDp: Float,
    val driftFreq: Float,
    val shape: ConfettiShape,
    val cyclesPerLoop: Int,
    val aspect: Float,
    val revealThreshold: Float,
)

data class CannonParticle(
    val fromLeft: Boolean,
    val angle: Float,
    val speed: Float,
    val sizeDp: Float,
    val rotStart: Float,
    val rotSpeed: Float,
    val launchDelay: Float,
)

/** The taps on the party: each one warms it up, and enough of them at the top fire the cannon. */
class PartyTaps {
    private var tapsAtMax = 0

    class Reaction(val intensity: Float, val coolDownMs: Int, val firesCannon: Boolean)

    fun onTap(intensity: Float, cannonReady: Boolean): Reaction {
        val target = (intensity + 0.35f).coerceAtMost(1f)
        if (intensity < RESET_INTENSITY) tapsAtMax = 0
        if (target >= 1f) tapsAtMax++
        val fires = tapsAtMax >= MIN_TAPS_AT_MAX && cannonReady
        if (fires) tapsAtMax = 0
        return Reaction(target, (12000 + target * 18000).toInt(), fires)
    }

    private companion object {
        const val MIN_TAPS_AT_MAX = 4
        const val RESET_INTENSITY = 0.5f
    }
}
