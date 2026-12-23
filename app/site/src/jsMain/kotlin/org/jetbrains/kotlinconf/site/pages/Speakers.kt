package org.jetbrains.kotlinconf.site.pages

import androidx.compose.runtime.remember
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.setValue
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.core.Page
import com.varabyte.kobweb.core.PageContext
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.kotlinconf.SessionState
import org.jetbrains.kotlinconf.SpeakerId
import org.jetbrains.kotlinconf.screens.*
import org.jetbrains.kotlinconf.site.components.*
import org.jetbrains.kotlinconf.site.navigation.SiteRoutes
import org.jetbrains.kotlinconf.site.navigation.pageViewModel
import org.jetbrains.kotlinconf.site.resources.Icons
import org.jetbrains.kotlinconf.site.resources.Strings
import org.jetbrains.kotlinconf.site.theme.*

val SpeakerGridStyle = CssStyle.base {
    Modifier.display(DisplayStyle.Grid).gridTemplateColumns { repeat(autoFill) { minmax(300.px, 1.fr) } }
}

@Page("/speakers")
@Composable
fun SpeakersPage() {
    val viewModel = pageViewModel<SpeakersViewModel>()
    val search = rememberPageSearch(SiteRoutes.SPEAKERS)
    val state by viewModel.speakers.collectAsState()
    LaunchedEffect(search.text) { viewModel.setSearchText(search.text) }

    DocumentTitle(Strings.speakersTitle)
    SearchableHeader(
        searching = search.isOpen,
        title = {
            TitleBar(Strings.speakersTitle, end = { MenuButton(Icons.Search24, Strings.mainHeaderSearchHint, onClick = search.open) })
        },
        search = { SearchBar(search.text, search.onText, search.close) },
    )
    ErrorLoadingContent(state, Strings.speakersErrorNoData, viewModel::refresh) { speakers ->
        if (search.isOpen) {
            ResultCount(Strings.speakersNumberOfResults(speakers.size), Modifier.margin(top = 12.px, bottom = 4.px, left = 12.px, right = 12.px))
        }
        val motion = remember { ItemsMotion() }
        motion.Changes(remember(speakers) { speakers.map { it.speaker.id } }, keepFirst = false)
        Div(SpeakerGridStyle.toModifier().toAttrs(motion.ref)) {
            speakers.forEach {
                key(it.speaker.id.id) {
                    SpeakerCard(it.speaker, Modifier.margin(12.px), it.nameHighlights, it.titleHighlights)
                }
            }
        }
    }
}

@Page("/speakers/{id}")
@Composable
fun SpeakerPage(ctx: PageContext) {
    val id = SpeakerId(ctx.route.params.getValue("id"))
    val viewModel = pageViewModel<SpeakerDetailViewModel, SpeakerDetailViewModel.Factory>(id.id) { create(id) }
    val state by viewModel.speaker.collectAsState()
    val sessions by viewModel.sessions.collectAsState()

    ErrorLoadingContent(state, Strings.speakerDetailErrorNotFound) { speaker ->
        DocumentTitle(speaker.name)
        DetailLayout(
            Strings.speakerDetailTitle, SiteRoutes.SPEAKERS,
            title = {
                Column(SpeakerNameStyle.toModifier().gap(4.px)) {
                    Text(speaker.name, style = H2Style, tag = "h1")
                    Text(speaker.position, Modifier.color(Palette.SecondaryText.value()), Text2Style)
                }
            },
            main = {
                DetailPart(1) {
                    SpeakerAvatar(speaker.photoUrl, Modifier.width(100.percent).maxWidth(300.px).aspectRatio(1))
                    Text(speaker.description, Modifier.margin(top = 24.px).color(Palette.LongText.value()).preserveLines(), Text2Style)
                }
            },
            side = {
                DetailPart(2, SpeakerTalksStyle.toModifier()) {
                    sessions.forEach { session ->
                        key(session.id.id) {
                            TalkCard(
                                session, onBookmark = { viewModel.onBookmark(session.id, it) }, Modifier.margin(topBottom = 8.px),
                                state = SessionState.Upcoming, showDay = true,
                            )
                        }
                    }
                }
            },
        )
    }
}

val SpeakerNameStyle = CssStyle {
    mediumUp { Modifier.padding(top = 6.px) }
}
val SpeakerTalksStyle = CssStyle {
    base { Modifier.padding(top = 16.px) }
    large { Modifier.padding(top = 0.px) }
}
