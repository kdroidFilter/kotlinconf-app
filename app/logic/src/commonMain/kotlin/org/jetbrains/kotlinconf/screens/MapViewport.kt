package org.jetbrains.kotlinconf.screens

import org.jetbrains.kotlinconf.MapData
import org.jetbrains.kotlinconf.RoomData

/** What is seen of a floor: its scale, and how far its middle is from the middle of the view, in the floor's units. */
data class MapViewport(val scale: Float, val offsetX: Float, val offsetY: Float)

/** Moves over a floor of [width] x [height], without leaving it. */
class MapNavigator(
    private val width: Float,
    private val height: Float,
    val zoomRange: ClosedFloatingPointRange<Float>,
) {
    /** On the [room], or on the middle of the map without one. */
    fun initial(mapData: MapData, room: RoomData?, zoom: Float) = MapViewport(
        scale = zoom,
        offsetX = width / 2 - width * (room?.offsetX ?: mapData.defaultOffsetX),
        offsetY = height / 2 - height * (room?.offsetY ?: mapData.defaultOffsetY),
    )

    fun canZoomIn(viewport: MapViewport) = viewport.scale < zoomRange.endInclusive
    fun canZoomOut(viewport: MapViewport) = viewport.scale > zoomRange.start
    fun zoomIn(viewport: MapViewport) = viewport.copy(scale = (viewport.scale * 2f).coerceIn(zoomRange))
    fun zoomOut(viewport: MapViewport) = viewport.copy(scale = (viewport.scale / 2f).coerceIn(zoomRange))

    /** Follows the fingers: [zoomChange] is a factor, the pan is in pixels. */
    fun transform(viewport: MapViewport, zoomChange: Float, panX: Float, panY: Float): MapViewport {
        val scale = (viewport.scale * zoomChange).coerceIn(zoomRange)
        return viewport.movedTo(scale, viewport.offsetX + panX / scale, viewport.offsetY + panY / scale)
    }

    /** Zooms in towards a double tap, given from the middle of the view in pixels; out when it is at its closest. */
    fun doubleTap(viewport: MapViewport, tapX: Float, tapY: Float): MapViewport =
        if (viewport.scale >= zoomRange.endInclusive - 0.1f) {
            viewport.copy(scale = viewport.scale / 2f)
        } else {
            viewport.movedTo(
                scale = (viewport.scale * 2f).coerceIn(zoomRange),
                x = viewport.offsetX - tapX / 2 / viewport.scale,
                y = viewport.offsetY - tapY / 2 / viewport.scale,
            )
        }

    private fun MapViewport.movedTo(scale: Float, x: Float, y: Float) = MapViewport(
        scale = scale,
        offsetX = x.coerceIn(-width / 2, width / 2),
        offsetY = y.coerceIn(-height / 2, height / 2),
    )
}
