package org.jetbrains.kotlinconf.site.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.ObjectFit
import com.varabyte.kobweb.compose.css.Overflow
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.kotlinconf.Speaker
import org.jetbrains.kotlinconf.screens.*
import org.jetbrains.kotlinconf.site.navigation.SiteRoutes
import org.jetbrains.kotlinconf.site.theme.*

val SpeakerCardStyle = CssStyle.base(extraModifier = { RippleStyle.toModifier() }) {
    Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).gap(12.px).borderRadius(16.px)
}

@Composable
fun SpeakerCard(
    speaker: Speaker,
    modifier: Modifier = Modifier,
    nameHighlights: List<IntRange> = emptyList(),
    titleHighlights: List<IntRange> = emptyList(),
) {
    SiteLink(SiteRoutes.speaker(speaker.id), SpeakerCardStyle.toModifier().then(modifier)) {
        SpeakerAvatar(speaker.photoUrl, Modifier.size(96.px))
        Column(Modifier.gap(6.px).minWidth(0.px)) {
            Text(speaker.name, style = H3Style, tag = "h3", highlights = nameHighlights)
            Text(speaker.position, Modifier.color(Palette.SecondaryText.value()), Text2Style, highlights = titleHighlights)
        }
    }
}

val SpeakerAvatarStyle = CssStyle.base {
    Modifier.flexShrink(0).borderRadius(16.px).overflow(Overflow.Hidden).backgroundColor(Palette.TileBackground.value())
}

/** The photo of a speaker, or Kodee when it is missing. */
@Composable
fun SpeakerAvatar(photoUrl: String, modifier: Modifier = Modifier) {
    var failed by remember(photoUrl) { mutableStateOf(photoUrl.isEmpty()) }
    val style = SpeakerAvatarStyle.toModifier().then(modifier)
    if (failed) {
        LocalImage("kodee_emotion_neutral.svg", style.objectFit(ObjectFit.Cover))
    } else {
        // Its background waits for the picture, which fades in over it
        Div(style.toAttrs()) {
            NetworkImage(photoUrl, Modifier.size(100.percent), fit = ObjectFit.Cover, fadeIn = true, onError = { failed = true })
        }
    }
}
