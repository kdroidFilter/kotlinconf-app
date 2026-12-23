package org.jetbrains.kotlinconf.site.pages

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.foundation.layout.Spacer
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.thenIf
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.core.Page
import com.varabyte.kobweb.core.PageContext
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.toModifier
import kotlin.time.Duration.Companion.milliseconds
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.kotlinconf.SessionCardView
import org.jetbrains.kotlinconf.SessionId
import org.jetbrains.kotlinconf.SessionState
import org.jetbrains.kotlinconf.Speaker
import org.jetbrains.kotlinconf.screens.*
import org.jetbrains.kotlinconf.site.components.*
import org.jetbrains.kotlinconf.site.navigation.SiteRoutes
import org.jetbrains.kotlinconf.site.navigation.pageViewModel
import org.jetbrains.kotlinconf.site.resources.Icons
import org.jetbrains.kotlinconf.site.resources.Strings
import org.jetbrains.kotlinconf.site.theme.*
import org.jetbrains.kotlinconf.utils.ErrorLoadingState

@Page("/sessions/{id}")
@Composable
fun SessionPage(ctx: PageContext) {
    val id = SessionId(ctx.route.params.getValue("id"))
    val viewModel = pageViewModel<SessionViewModel, SessionViewModel.Factory>(id.id) { create(id) }
    val state by viewModel.session.collectAsState()
    val speakers by viewModel.speakers.collectAsState()

    ErrorLoadingContent(state, Strings.sessionScreenError) { session ->
        val hasDescription = session.description.isNotBlank()
        DocumentTitle(session.title)
        DetailLayout(
            Strings.sessionTitle, SiteRoutes.SCHEDULE,
            title = { SessionTitle(session, viewModel::toggleFavorite) },
            main = {
                if (hasDescription) {
                    DetailPart(5) { Text(session.description, Modifier.preserveLines()) }
                } else {
                    DetailPart(3) { SessionSpeakers(speakers) }
                }
            },
            side = {
                val videoUrl = session.videoUrl
                if (videoUrl != null) {
                    DetailPart(1) { PageMenuItem(Strings.sessionWatchVideo, videoUrl, Modifier.margin(bottom = 12.px), "play_video.svg") }
                }
                if (session.state != SessionState.Upcoming) {
                    DetailPart(2) { FeedbackPanel(session.id, session.tags, Modifier.margin(bottom = 20.px)) }
                }
                if (hasDescription) DetailPart(3) { SessionSpeakers(speakers) }
                DetailPart(4) { SessionRoom(session.locationLine) }
            },
        )
    }
}

val SessionTitleTopStyle = CssStyle {
    base { Modifier.minHeight(24.px) }
    mediumUp { Modifier.minHeight(40.px) }
}
val SessionBookmarkStyle = CssStyle {
    mediumUp { Modifier.margin(8.px) }
}

@Composable
private fun SessionTitle(session: SessionCardView, onBookmark: (Boolean) -> Unit) {
    Column(Modifier.gap(12.px)) {
        Row(SessionTitleTopStyle.toModifier().gap(12.px).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.gap(4.px), verticalAlignment = Alignment.CenterVertically) {
                if (session.isLightning) Icon(Icons.Lightning16Fill, Modifier.color(Palette.OrangeText.value()), 16.px)
                Text(session.fullTimeline, style = H3Style)
            }
            session.startsInMinutes?.let {
                Text(Strings.scheduleInXMinutes(it), Modifier.color(Palette.NoteText.value()).maxLines(1))
            }
            FadingVisibility(session.state == SessionState.Live) { NowLabel(Text1Style) }
            Spacer()
            BookmarkButton(session, onBookmark, SessionBookmarkStyle.toModifier())
        }
        Text(H1Style, Modifier.maxWidth(640.px), "h1") {
            SessionTypeIcon(session.tags, past = false, large = true)
            HighlightedText(session.title, emptyList())
        }
        TagList(session.tags, modifier = Modifier.maxWidth(640.px))
    }
}

@Composable
private fun SessionSpeakers(speakers: List<Speaker>) {
    Column(Modifier.gap(24.px).margin(topBottom = 12.px)) { speakers.forEach { SpeakerCard(it) } }
}

@Composable
private fun SessionRoom(roomName: String) {
    val viewModel = pageViewModel<MapViewModel>()
    val state by viewModel.state.collectAsState()
    val content = (state as? ErrorLoadingState.Content)?.data
    val room = content?.mapData?.rooms?.get(roomName)
    val large = WindowSize.isLarge()
    var expanded by rememberSaveable { mutableStateOf(false) }

    Div(Modifier.padding(topBottom = 16.px).toAttrs()) {
        if (room == null || large) {
            Text(roomName, Modifier.thenIf(room != null) { Modifier.margin(bottom = 8.px) }, H3Style, "h2")
        } else {
            Action(
                roomName, Icons.Down24, onClick = { expanded = !expanded },
                Modifier.width(100.percent).ariaExpanded(expanded), iconRotation = if (expanded) 180 else 0,
            )
        }
        if (room != null) {
            AnimatedVisibility(
                visible = large || expanded,
                enter = Motion.MediumLow.on("opacity", "grid-template-rows"),
                exit = Motion.MediumLow.on("opacity", "grid-template-rows"),
                exitDuration = 460.milliseconds,
                expand = true,
            ) { RoomMapLink(content, roomName, room, Modifier.margin(top = 8.px)) }
        }
    }
}
