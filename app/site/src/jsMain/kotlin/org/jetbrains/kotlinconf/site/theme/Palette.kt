package org.jetbrains.kotlinconf.site.theme

import com.varabyte.kobweb.compose.css.StyleVariable
import com.varabyte.kobweb.compose.css.functions.linearGradient
import com.varabyte.kobweb.compose.css.functions.LinearGradient
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.graphics.Color
import com.varabyte.kobweb.compose.ui.modifiers.setVariable
import org.jetbrains.compose.web.css.CSSColorValue
import org.jetbrains.compose.web.css.percent

/** The colors of the theme: variables, so that a theme, or a part of the page, sets them once for all it holds. */
object Palette {
    val MainBackground by StyleVariable<CSSColorValue>()
    val MainBackgroundInverted by StyleVariable<CSSColorValue>()
    val TileBackground by StyleVariable<CSSColorValue>()
    val TooltipBackground by StyleVariable<CSSColorValue>()
    val CardBackgroundPast by StyleVariable<CSSColorValue>()
    val StrokeAccent by StyleVariable<CSSColorValue>()
    val StrokeInputFocus by StyleVariable<CSSColorValue>()
    val StrokeHalf by StyleVariable<CSSColorValue>()
    val StrokePale by StyleVariable<CSSColorValue>()
    val AccentText by StyleVariable<CSSColorValue>()
    val LongText by StyleVariable<CSSColorValue>()
    val NoteText by StyleVariable<CSSColorValue>()
    val PlaceholderText by StyleVariable<CSSColorValue>()
    val PrimaryText by StyleVariable<CSSColorValue>()
    val SecondaryText by StyleVariable<CSSColorValue>()
    val OrangeText by StyleVariable<CSSColorValue>()
    val ToggleOn by StyleVariable<CSSColorValue>()
    val ToggleOff by StyleVariable<CSSColorValue>()
}

object Brand {
    val White = Color.rgb(0xFFFFFF)
    val Black = Color.rgb(0x19191C)
    val Purple = Color.rgb(0x8F00E7)
    val Magenta = Color.rgb(0xC202D7)
    val Gradient = linearGradient(LinearGradient.Direction.ToRight) {
        add(Purple)
        add(Color.rgb(0xE00189), 50.percent)
        add(Color.rgb(0xFF9100))
    }

    /** The background of what is selected, and of the main action. */
    val Primary = Magenta
}

private fun Color.Rgb.alpha(percent: Int) = copyf(alpha = percent / 100f)

val LightPalette = Modifier
    .setVariable(Palette.MainBackground, Brand.White)
    .setVariable(Palette.MainBackgroundInverted, Brand.Black)
    .setVariable(Palette.TileBackground, Brand.Black.alpha(5))
    .setVariable(Palette.TooltipBackground, Color.rgb(0x303033))
    .setVariable(Palette.CardBackgroundPast, Brand.Black.alpha(5))
    .setVariable(Palette.StrokeAccent, Brand.Purple)
    .setVariable(Palette.StrokeInputFocus, Brand.Black.alpha(80))
    .setVariable(Palette.StrokeHalf, Brand.Black.alpha(40))
    .setVariable(Palette.StrokePale, Brand.Black.alpha(15))
    .setVariable(Palette.AccentText, Brand.Magenta)
    .setVariable(Palette.LongText, Brand.Black.alpha(70))
    .setVariable(Palette.NoteText, Brand.Black.alpha(40))
    .setVariable(Palette.PlaceholderText, Brand.Black.alpha(30))
    .setVariable(Palette.PrimaryText, Brand.Black)
    .setVariable(Palette.SecondaryText, Brand.Black.alpha(60))
    .setVariable(Palette.OrangeText, Color.rgb(0xFF5A13))
    .setVariable(Palette.ToggleOn, Brand.Purple)
    .setVariable(Palette.ToggleOff, Color.rgb(0xA3A3A4))

val DarkPalette = Modifier
    .setVariable(Palette.MainBackground, Brand.Black)
    .setVariable(Palette.MainBackgroundInverted, Brand.White)
    .setVariable(Palette.TileBackground, Brand.White.alpha(10))
    .setVariable(Palette.TooltipBackground, Color.rgb(0xE8E8E8))
    .setVariable(Palette.CardBackgroundPast, Brand.White.alpha(5))
    .setVariable(Palette.StrokeAccent, Color.rgb(0xBF56FF))
    .setVariable(Palette.StrokeInputFocus, Brand.White.alpha(80))
    .setVariable(Palette.StrokeHalf, Brand.White.alpha(50))
    .setVariable(Palette.StrokePale, Brand.White.alpha(20))
    .setVariable(Palette.AccentText, Color.rgb(0xED44FF))
    .setVariable(Palette.LongText, Brand.White.alpha(70))
    .setVariable(Palette.NoteText, Brand.White.alpha(50))
    .setVariable(Palette.PlaceholderText, Brand.White.alpha(40))
    .setVariable(Palette.PrimaryText, Brand.White)
    .setVariable(Palette.SecondaryText, Brand.White.alpha(70))
    .setVariable(Palette.OrangeText, Color.rgb(0xFF9100))
    .setVariable(Palette.ToggleOn, Color.rgb(0xBF56FF))
    .setVariable(Palette.ToggleOff, Color.rgb(0x757577))

/** Golden Kodee has its colors in both themes. */
val GoldenKodeePalette = DarkPalette.setVariable(Palette.MainBackground, Color.rgb(0x3A0057))
