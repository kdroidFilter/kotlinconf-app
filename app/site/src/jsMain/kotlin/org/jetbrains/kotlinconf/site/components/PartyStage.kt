package org.jetbrains.kotlinconf.site.components

import com.varabyte.kobweb.navigation.BasePath
import kotlinx.browser.document
import kotlinx.browser.window
import org.jetbrains.kotlinconf.ui.components.ConfettiShape
import org.jetbrains.kotlinconf.ui.components.KodeeStyle
import org.jetbrains.kotlinconf.ui.components.PartyScene
import org.jetbrains.kotlinconf.ui.components.PartyTaps
import org.w3c.dom.CanvasRenderingContext2D
import org.w3c.dom.HTMLCanvasElement
import org.w3c.dom.HTMLImageElement
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

private const val TURN = 2 * PI

private class Rgb(val r: Double, val g: Double, val b: Double) {
    fun mix(other: Rgb, t: Double) = Rgb(r + (other.r - r) * t, g + (other.g - g) * t, b + (other.b - b) * t)
    fun css(alpha: Double = 1.0) = "rgba(${r.toInt()},${g.toInt()},${b.toInt()},$alpha)"
}

private val white = Rgb(255.0, 255.0, 255.0)
private val palette = PartyScene.palette.map {
    Rgb((it shr 16 and 0xFF).toDouble(), (it shr 8 and 0xFF).toDouble(), (it and 0xFF).toDouble())
}

/** Draws [PartyScene] on a canvas: lights, dancing Kodees, confetti, and the cannon. */
class PartyStage {
    private val taps = PartyTaps()
    private val dancer = image("kodee_emotion_positive.svg")
    private val face = image("kodee_small_positive_filled.svg")
    private var now = 0.0

    // The last tap: the intensity goes up in 160 ms, then down to 0
    private var tapTime = Double.NEGATIVE_INFINITY
    private var tapFrom = 0.0
    private var tapTo = 0.0
    private var coolDown = 1.0
    private var cannonTime = Double.NEGATIVE_INFINITY

    private val intensity: Double
        get() {
            val t = now - tapTime
            return if (t < TAP_MS) {
                tapFrom + (tapTo - tapFrom) * (t / TAP_MS)
            } else {
                tapTo * (1 - ((t - TAP_MS) / coolDown).coerceAtMost(1.0)).pow(3)
            }
        }

    fun onTap() {
        val from = intensity
        val reaction = taps.onTap(from.toFloat(), cannonReady = now - cannonTime > PartyScene.CANNON_COOLDOWN_MS)
        tapFrom = from
        tapTo = reaction.intensity.toDouble()
        coolDown = reaction.coolDownMs.toDouble()
        tapTime = now
        if (reaction.firesCannon) cannonTime = now
    }

    fun draw(canvas: HTMLCanvasElement, time: Double, dark: Boolean) {
        now = time
        val width = canvas.clientWidth.toDouble()
        val height = canvas.clientHeight.toDouble()
        val density = window.devicePixelRatio
        val pixelWidth = (width * density).toInt()
        val pixelHeight = (height * density).toInt()
        if (canvas.width != pixelWidth) canvas.width = pixelWidth
        if (canvas.height != pixelHeight) canvas.height = pixelHeight

        with(canvas.getContext("2d") as CanvasRenderingContext2D) {
            setTransform(density, 0.0, 0.0, density, 0.0, 0.0)
            clearRect(0.0, 0.0, width, height)
            val i = intensity
            drawLights(width, height, i, dark)
            drawKodees(width, height, i)
            drawConfetti(width, height, i)
            drawCannon(width, height)
        }
    }

    private fun loop(duration: Int) = now % duration / duration

    private fun colorAt(progress: Double): Rgb {
        val index = floor(progress)
        return palette[index.toInt().mod(palette.size)].mix(palette[(index.toInt() + 1).mod(palette.size)], progress - index)
    }

    private fun CanvasRenderingContext2D.drawLights(width: Double, height: Double, intensity: Double, dark: Boolean) {
        val time = loop(PartyScene.LIGHTS_LOOP_MS)
        val alphaBoost = 1 + intensity * 1.2
        val minSide = min(width, height)
        fun lit(color: Rgb) = if (dark) color else color.mix(white, 0.38)
        fun litAlpha(alpha: Double) = if (dark) alpha else (alpha * 1.08).coerceAtMost(1.0)
        fun scrimAlpha(alpha: Double) = if (dark) 0.0 else (alpha * 0.32).coerceAtMost(0.26)

        PartyScene.lights.forEach { spot ->
            val orbit = time * spot.orbitCycles * TURN + spot.orbitPhase
            val orbitRadius = minSide * spot.orbitRadiusF * (1 + intensity * 0.35)
            val x = spot.centerXF * width + cos(orbit) * orbitRadius
            val y = spot.centerYF * height + sin(orbit) * orbitRadius * 0.75
            val pulseAngle = time * 2 * TURN + spot.orbitPhase * 1.3
            val radius = minSide * (spot.pulseBase + spot.pulseAmp * sin(pulseAngle * 0.5)) * (1 + intensity * 0.18)
            val alpha = ((0.14 + (sin(pulseAngle) + 1) / 2 * 0.42) * alphaBoost).coerceAtMost(1.0)
            val color = lit(colorAt((time * 2 + spot.colorPhase) * palette.size))

            val scrim = scrimAlpha(alpha)
            if (scrim > 0) glow(x, y, radius * 0.88, white, scrim, scrim * 0.55)
            glow(x, y, radius, color, litAlpha(alpha), litAlpha(alpha) * 0.45)
        }

        val x = width * 0.5 + cos(time * TURN) * width * 0.35
        val y = height * 0.5 + sin(time * TURN) * height * 0.35
        val alpha = litAlpha((0.22 * alphaBoost).coerceAtMost(1.0))
        val scrim = scrimAlpha(alpha) * 0.75
        if (scrim > 0) glow(x, y, minSide * 0.9 * 0.72, white, scrim, scrim / 2)
        glow(x, y, minSide * 0.9, lit(colorAt(time * palette.size)), alpha, alpha / 2)
    }

    private fun CanvasRenderingContext2D.glow(x: Double, y: Double, radius: Double, color: Rgb, center: Double, middle: Double) {
        fillStyle = createRadialGradient(x, y, 0.0, x, y, radius).apply {
            addColorStop(0.0, color.css(center))
            addColorStop(0.5, color.css(middle))
            addColorStop(1.0, color.css(0.0))
        }
        disc(x, y, radius)
    }

    private fun CanvasRenderingContext2D.disc(x: Double, y: Double, radius: Double) {
        beginPath()
        arc(x, y, radius, 0.0, TURN)
        fill()
    }

    private fun CanvasRenderingContext2D.drawKodees(width: Double, height: Double, intensity: Double) {
        if (!dancer.isReady) return
        val time = loop(PartyScene.KODEES_LOOP_MS) * TURN
        PartyScene.kodees.forEach { kodee ->
            val phase = time + kodee.phase
            val size = kodee.sizeDp.toDouble()
            var x = width * kodee.xF
            var y = height * kodee.yF + size / 2 // the feet, around which Kodee turns
            var rotation = 0.0
            when (kodee.style) {
                KodeeStyle.Bouncer -> y -= abs(sin(phase)) * (24 + intensity * 24)
                KodeeStyle.Dancer -> {
                    x += cos(phase) * (5 + intensity * 10)
                    y -= abs(sin(phase * 2)) * (6 + intensity * 12)
                    rotation = sin(phase) * (16 + intensity * 18)
                }
            }
            around(x, y, rotation) {
                if (kodee.flipped) scale(-1.0, 1.0)
                drawImage(dancer, -size / 2, -size, size, size)
            }
        }
    }

    private fun CanvasRenderingContext2D.drawConfetti(width: Double, height: Double, tapIntensity: Double) {
        val intensity = tapIntensity.coerceAtLeast(PartyScene.CONFETTI_DEFAULT_INTENSITY.toDouble())
        val progress = loop(PartyScene.CONFETTI_LOOP_MS)
        for (particle in PartyScene.confetti) {
            if (intensity < particle.revealThreshold) break // the next ones ask for more
            globalAlpha = ((intensity - particle.revealThreshold) / PartyScene.CONFETTI_REVEAL_BAND).coerceIn(0.0, 1.0)
            fillStyle = palette[particle.colorIndex].css()

            val t = (progress * particle.cyclesPerLoop + particle.phase).mod(1.0)
            val size = particle.sizeDp * (1 + intensity * 0.45)
            val x = particle.xF * width + sin(t * particle.driftFreq * TURN) * particle.driftDp * (1 + intensity * 0.5)
            val y = -size * 2 + t * (height + size * 4)
            around(x, y, particle.rotStart + particle.rotSpeed * t * 720) {
                when (particle.shape) {
                    ConfettiShape.Rectangle -> rect(size, size * particle.aspect)
                    ConfettiShape.Strip -> rect(size * 1.3, size * 0.22)
                    ConfettiShape.Circle -> disc(0.0, 0.0, size / 2)
                    ConfettiShape.Triangle -> {
                        beginPath()
                        moveTo(0.0, -size / 2)
                        lineTo(-size / 2, size / 2)
                        lineTo(size / 2, size / 2)
                        fill()
                    }
                }
            }
        }
        globalAlpha = 1.0
    }

    private fun CanvasRenderingContext2D.rect(width: Double, height: Double) = fillRect(-width / 2, -height / 2, width, height)

    private fun CanvasRenderingContext2D.drawCannon(width: Double, height: Double) {
        val progress = (now - cannonTime) / PartyScene.CANNON_MS
        if (progress >= 1 || !face.isReady) return
        val minSide = min(width, height)
        PartyScene.cannon.forEach { particle ->
            val t = (progress - particle.launchDelay) / (1 - particle.launchDelay)
            if (t <= 0) return@forEach
            val distance = t * particle.speed * minSide * 2.2
            val x = (if (particle.fromLeft) 0.0 else width) + cos(particle.angle.toDouble()) * distance
            val y = height + sin(particle.angle.toDouble()) * distance + t * t * minSide * 1.2
            globalAlpha = (t / 0.05).coerceIn(0.0, 1.0) * ((1 - t) / 0.25).coerceIn(0.0, 1.0)
            val size = particle.sizeDp.toDouble()
            around(x, y, particle.rotStart + particle.rotSpeed * t) { drawImage(face, -size / 2, -size / 2, size, size) }
        }
        globalAlpha = 1.0
    }

    private fun CanvasRenderingContext2D.around(x: Double, y: Double, degrees: Double, draw: () -> Unit) {
        save()
        translate(x, y)
        rotate(degrees * PI / 180)
        draw()
        restore()
    }

    private companion object {
        const val TAP_MS = 160.0

        fun image(name: String) = (document.createElement("img") as HTMLImageElement).apply {
            src = BasePath.prependTo("/images/$name")
        }

        val HTMLImageElement.isReady get() = complete && naturalWidth > 0
    }
}
