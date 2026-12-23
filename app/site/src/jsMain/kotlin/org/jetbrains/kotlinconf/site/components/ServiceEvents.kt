package org.jetbrains.kotlinconf.site.components

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.Overflow
import com.varabyte.kobweb.compose.css.WhiteSpace
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.foundation.layout.Spacer
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.thenIf
import com.varabyte.kobweb.compose.ui.toAttrs
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.kotlinconf.SessionCardView
import org.jetbrains.kotlinconf.SessionState
import org.jetbrains.kotlinconf.screens.*
import org.jetbrains.kotlinconf.site.resources.Strings
import org.jetbrains.kotlinconf.site.theme.*

/** The breaks, the meals, the party… of a time slot. */
@Composable
fun ServiceEvents(events: List<SessionCardView>, showTime: Boolean, modifier: Modifier = Modifier) {
    Div(
        Modifier.borderRadius(16.px).overflow(Overflow.Hidden).backgroundColor(Palette.TileBackground.value())
            .then(modifier).toAttrs(),
    ) {
        events.forEachIndexed { index, event ->
            Div(Modifier.thenIf(index > 0) { Modifier.borderTop(1.px, LineStyle.Solid, Palette.StrokePale.value()) }.toAttrs()) {
                if (event.title.contains("Party", ignoreCase = true)) {
                    PartyCard(active = event.state == SessionState.Live) { ServiceEventRow(event, showTime) }
                } else {
                    ServiceEventRow(event, showTime)
                }
            }
        }
    }
}

@Composable
private fun ServiceEventRow(event: SessionCardView, showTime: Boolean) {
    Row(Modifier.gap(12.px).padding(16.px), verticalAlignment = Alignment.CenterVertically) {
        Text(event.title, style = H3Style, tag = "h4")
        Spacer()
        FadingVisibility(event.state == SessionState.Live) { NowLabel() }
        event.startsInMinutes?.let {
            Text(Strings.scheduleInXMinutes(it), Modifier.color(Palette.NoteText.value()).maxLines(1), Text2Style)
        }
        if (showTime) Text(event.shortTimeline, Modifier.whiteSpace(WhiteSpace.NoWrap), Text2Style)
    }
}
