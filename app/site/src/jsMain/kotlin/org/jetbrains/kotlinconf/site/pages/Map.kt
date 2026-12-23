package org.jetbrains.kotlinconf.site.pages

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.core.Page
import com.varabyte.kobweb.core.PageContext
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.kotlinconf.screens.*
import org.jetbrains.kotlinconf.site.components.*
import org.jetbrains.kotlinconf.site.navigation.SiteRoutes
import org.jetbrains.kotlinconf.site.navigation.pageViewModel
import org.jetbrains.kotlinconf.site.resources.Strings
import org.jetbrains.kotlinconf.site.theme.*

@Page("/map")
@Composable
fun MapPage() = MapOfRoom(null)

@Page("/map/{room}")
@Composable
fun RoomPage(ctx: PageContext) = MapOfRoom(ctx.route.params.getValue("room"))

@Composable
private fun MapOfRoom(roomName: String?) {
    val viewModel = pageViewModel<MapViewModel>()
    val state by viewModel.state.collectAsState()

    DocumentTitle(roomName ?: Strings.mapTitle)
    if (roomName != null) {
        BackHeader(Strings.mapTitle, SiteRoutes.MAP)
    } else {
        PageHeader { Div(HeaderBarStyle.toModifier().toAttrs()) { TitleBar(Strings.mapTitle) } }
    }
    ErrorLoadingContent(state, Strings.mapErrorNoData, viewModel::refresh) { content ->
        FloorMap(content, roomName, onVenueUrl = content.mapData.venueAddress?.takeIf { roomName == null }?.let(::venueUrl))
    }
}
