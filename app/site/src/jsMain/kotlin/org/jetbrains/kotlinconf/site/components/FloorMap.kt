package org.jetbrains.kotlinconf.site.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.varabyte.kobweb.browser.uri.encodeURIComponent
import com.varabyte.kobweb.compose.css.Overflow
import com.varabyte.kobweb.compose.css.PointerEvents
import com.varabyte.kobweb.compose.css.TouchAction
import com.varabyte.kobweb.compose.css.TransformOrigin
import com.varabyte.kobweb.compose.css.Transition
import com.varabyte.kobweb.compose.css.UserSelect
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.thenIf
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.selectors.after
import com.varabyte.kobweb.silk.style.toModifier
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.sqrt
import kotlinx.browser.window
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Img
import org.jetbrains.kotlinconf.RoomData
import org.jetbrains.kotlinconf.screens.*
import org.jetbrains.kotlinconf.site.navigation.SiteRoutes
import org.jetbrains.kotlinconf.site.resources.Icons
import org.jetbrains.kotlinconf.site.resources.Strings
import org.jetbrains.kotlinconf.site.theme.*
import org.w3c.dom.Element
import org.w3c.dom.HTMLElement
import org.w3c.dom.events.Event
import org.w3c.dom.events.MouseEvent
import org.w3c.dom.events.WheelEvent
import org.w3c.dom.pointerevents.PointerEvent

private class FloorPicture(val url: String, val width: Float, val height: Float)

private val viewBox = Regex("""viewBox="\s*[-\d.]+[ ,]+[-\d.]+[ ,]+([\d.]+)[ ,]+([\d.]+)""")

/** The drawing as a picture of its own: nothing in it can reach the page. */
private fun floorPicture(svg: String): FloorPicture {
    val (width, height) = viewBox.find(svg)!!.destructured
    return FloorPicture("data:image/svg+xml,${encodeURIComponent(svg)}", width.toFloat(), height.toFloat())
}

@Composable
private fun MapContent.pictureOf(floorIndex: Int): FloorPicture? {
    val floor = mapData.floors.getOrNull(floorIndex) ?: return null
    val svg = svgsByPath[if (isDarkTheme()) floor.svgPathDark else floor.svgPathLight] ?: return null
    return remember(svg) { floorPicture(svg) }
}

/** A room in the middle of its floor, which leads to the map. */
@Composable
fun RoomMapLink(content: MapContent, roomName: String, room: RoomData, modifier: Modifier = Modifier) {
    val picture = content.pictureOf(room.floorIndex) ?: return
    SiteLink(
        SiteRoutes.mapRoom(roomName),
        RippleStyle.toModifier().height(400.px).borderRadius(16.px).backgroundColor(Palette.TileBackground.value())
            .ariaLabel("${Strings.mapTitle}: $roomName").then(modifier),
    ) {
        Img(picture.url, "", Modifier
            .position(Position.Absolute).left(50.percent).top(50.percent)
            .width(content.mapData.initialZoom.toDouble().times(150).percent).maxWidth(com.varabyte.kobweb.compose.css.MaxWidth.None)
            .translate((-100 * room.offsetX).percent, (-100 * room.offsetY).percent)
            .toAttrs())
    }
}

val MapAreaStyle = CssStyle {
    base {
        Modifier.position(Position.Relative).overflow(Overflow.Hidden).touchAction(TouchAction.None).userSelect(UserSelect.None)
            .height(100.vh - HeaderHeight - 1.px - 56.px - BottomBarHeight - 1.px)
    }
    cssRule(".room") { Modifier.height(100.vh - HeaderHeight - 1.px - 56.px) }
    mediumUp { Modifier.height(100.vh - HeaderHeight - 1.px - 56.px) }
}

val VenueLinkStyle = CssStyle {
    base { Modifier.position(Position.Absolute).bottom(12.px).left(50.percent).translateX((-50).percent) }
}

/** The floors, to move over with the pointer, the fingers or the keyboard. */
@Composable
fun FloorMap(content: MapContent, roomName: String?, onVenueUrl: String?) {
    val mapData = content.mapData
    val room = roomName?.let { mapData.rooms[it] }
    var floorIndex by rememberSaveable { mutableStateOf(room?.floorIndex ?: mapData.defaultFloorIndex) }
    val picture = content.pictureOf(floorIndex) ?: return

    Switcher(
        mapData.floors.map { it.name },
        floorIndex,
        onSelect = { floorIndex = it },
        Modifier.padding(topBottom = 8.px, leftRight = 12.px),
        shortItems = mapData.floors.map { it.shortName },
    )

    val scaleAdjustment = remember {
        sqrt(window.innerWidth / picture.width * (window.innerHeight / picture.height))
    }
    val navigator = remember(picture.width, picture.height) {
        MapNavigator(
            picture.width, picture.height,
            zoomRange = (mapData.minZoom * scaleAdjustment)..(mapData.maxZoom * scaleAdjustment),
        )
    }
    var viewport by rememberSaveable(stateSaver = viewportSaver) {
        mutableStateOf(navigator.initial(mapData, room, mapData.initialZoom * scaleAdjustment))
    }
    var animated by remember { mutableStateOf(false) }
    fun moveTo(target: MapViewport, animate: Boolean) {
        animated = animate
        viewport = target
    }

    Div(
        MapAreaStyle.toModifier().thenIf(roomName != null) { Modifier.classNames("room") }
            .tabIndex(0).role("group").ariaLabel(mapData.floors[floorIndex].name)
            .onKeyDown { event ->
                val step = 80f
                val target = when (event.key) {
                    "ArrowLeft" -> navigator.transform(viewport, 1f, step, 0f)
                    "ArrowRight" -> navigator.transform(viewport, 1f, -step, 0f)
                    "ArrowUp" -> navigator.transform(viewport, 1f, 0f, step)
                    "ArrowDown" -> navigator.transform(viewport, 1f, 0f, -step)
                    "+", "=" -> navigator.zoomIn(viewport)
                    "-" -> navigator.zoomOut(viewport)
                    else -> return@onKeyDown
                }
                event.preventDefault()
                moveTo(target, animate = true)
            }
            .toAttrs {
                ref { area ->
                    val gestures = MapGestures(
                        area,
                        onTransform = { zoom, x, y -> moveTo(navigator.transform(viewport, zoom, x, y), animate = false) },
                        onDoubleTap = { x, y -> moveTo(navigator.doubleTap(viewport, x, y), animate = true) },
                    )
                    onDispose { gestures.dispose() }
                }
            },
    ) {
        Img(picture.url, "", Modifier
            .position(Position.Absolute).left(50.percent).top(50.percent)
            .width(picture.width.px).height(picture.height.px).maxWidth(com.varabyte.kobweb.compose.css.MaxWidth.None)
            .pointerEvents(PointerEvents.None)
            .transformOrigin(TransformOrigin.of(0.px, 0.px))
            .transform {
                scale(viewport.scale)
                translate((viewport.offsetX - picture.width / 2).px, (viewport.offsetY - picture.height / 2).px)
            }
            .thenIf(animated) { Modifier.transition(Transition.of("transform", 500.ms, Motion.EaseOutCubic)) }
            .toAttrs())
        Column(
            Modifier.position(Position.Absolute).right(12.px).top(50.percent).translateY((-50).percent).gap(16.px),
        ) {
            OverlayIconButton(Icons.Plus24, Strings.mapZoomIn, navigator.canZoomIn(viewport)) {
                moveTo(navigator.zoomIn(viewport), animate = true)
            }
            OverlayIconButton(Icons.Minus24, Strings.mapZoomOut, navigator.canZoomOut(viewport)) {
                moveTo(navigator.zoomOut(viewport), animate = true)
            }
        }
        if (onVenueUrl != null) {
            // The button has a position of its own, for its ripple
            Div(VenueLinkStyle.toModifier().toAttrs()) {
                ExternalLink(onVenueUrl, OverlayButtonStyle.toModifier().padding(left = 23.px, right = 15.px)) {
                    ActionContent(Strings.mapHowToFindVenue, Icons.ArrowUpRight24, large = true)
                }
            }
        }
    }
}

private val viewportSaver = listSaver<MapViewport, Float>(
    save = { listOf(it.scale, it.offsetX, it.offsetY) },
    restore = { (scale, x, y) -> MapViewport(scale, x, y) },
)

/** Drags, pinches (with two fingers, or on a trackpad) and double taps on [area], from its middle. */
private class MapGestures(
    private val area: HTMLElement,
    private val onTransform: (zoom: Float, panX: Float, panY: Float) -> Unit,
    private val onDoubleTap: (x: Float, y: Float) -> Unit,
) {
    private val pointers = linkedMapOf<Int, Pair<Double, Double>>()

    private val listeners = mapOf<String, (Event) -> Unit>(
        "pointerdown" to { event ->
            event as PointerEvent
            if (!event.isOnControl()) {
                pointers[event.pointerId] = event.position
                area.setPointerCapture(event.pointerId)
            }
        },
        "pointermove" to { event ->
            event as PointerEvent
            if (event.pointerId in pointers) {
                val before = pointers.values.toList()
                pointers[event.pointerId] = event.position
                val after = pointers.values.toList()
                val zoom = if (after.size > 1) distance(after) / distance(before) else 1.0
                onTransform(
                    zoom.toFloat(),
                    (after.sumOf { it.first } - before.sumOf { it.first }).toFloat() / after.size,
                    (after.sumOf { it.second } - before.sumOf { it.second }).toFloat() / after.size,
                )
            }
        },
        "pointerup" to { pointers.remove((it as PointerEvent).pointerId) },
        "pointercancel" to { pointers.remove((it as PointerEvent).pointerId) },
        "dblclick" to { event ->
            event as MouseEvent
            if (!event.isOnControl()) {
                val bounds = area.getBoundingClientRect()
                onDoubleTap(
                    (event.clientX - bounds.left - bounds.width / 2).toFloat(),
                    (event.clientY - bounds.top - bounds.height / 2).toFloat(),
                )
            }
        },
        "wheel" to { event ->
            event as WheelEvent
            // A pinch on a trackpad comes as a wheel with Ctrl
            if (event.ctrlKey) {
                event.preventDefault()
                onTransform(exp(-event.deltaY / 200).toFloat(), 0f, 0f)
            }
        },
    )

    init {
        listeners.forEach { (type, listener) -> area.addEventListener(type, listener, js("({ passive: false })")) }
    }

    fun dispose() = listeners.forEach { (type, listener) -> area.removeEventListener(type, listener) }

    private val PointerEvent.position get() = clientX.toDouble() to clientY.toDouble()

    private fun Event.isOnControl() = (target as? Element)?.closest("button, a") != null

    private fun distance(points: List<Pair<Double, Double>>) =
        hypot(points[0].first - points[1].first, points[0].second - points[1].second).coerceAtLeast(1.0)
}
