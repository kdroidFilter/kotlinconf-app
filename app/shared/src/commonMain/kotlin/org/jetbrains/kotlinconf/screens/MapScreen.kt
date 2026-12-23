package org.jetbrains.kotlinconf.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.zacsweers.metrox.viewmodel.metroViewModel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.kotlinconf.MapData
import org.jetbrains.kotlinconf.RoomData
import org.jetbrains.kotlinconf.generated.resources.Res
import org.jetbrains.kotlinconf.generated.resources.arrow_left_24
import org.jetbrains.kotlinconf.generated.resources.map_error_no_data
import org.jetbrains.kotlinconf.generated.resources.map_how_to_find_venue
import org.jetbrains.kotlinconf.generated.resources.map_title
import org.jetbrains.kotlinconf.generated.resources.map_zoom_in
import org.jetbrains.kotlinconf.generated.resources.map_zoom_out
import org.jetbrains.kotlinconf.generated.resources.minus_24
import org.jetbrains.kotlinconf.generated.resources.navigate_back
import org.jetbrains.kotlinconf.generated.resources.plus_24
import org.jetbrains.kotlinconf.ui.components.HorizontalDivider
import org.jetbrains.kotlinconf.ui.components.MainHeaderTitleBar
import org.jetbrains.kotlinconf.ui.components.OverlayIconButton
import org.jetbrains.kotlinconf.ui.components.OverlayTextButton
import org.jetbrains.kotlinconf.ui.components.Switcher
import org.jetbrains.kotlinconf.ui.components.TopMenuButton
import org.jetbrains.kotlinconf.ui.generated.resources.UiRes
import org.jetbrains.kotlinconf.ui.generated.resources.arrow_up_right_24
import org.jetbrains.kotlinconf.ui.theme.KotlinConfTheme
import org.jetbrains.kotlinconf.utils.ErrorLoadingContent
import org.jetbrains.kotlinconf.utils.LocalWindowSize
import org.jetbrains.kotlinconf.utils.WindowSize
import org.jetbrains.kotlinconf.utils.bottomInsetPadding
import org.jetbrains.kotlinconf.utils.plus
import org.jetbrains.kotlinconf.utils.topInsetPadding
import kotlin.math.sqrt

@Composable
fun NestedMapScreen(
    roomName: String,
    onBack: (() -> Unit),
    viewModel: MapViewModel = metroViewModel(),
) {
    MapScreenImpl(
        roomName = roomName,
        onBack = onBack,
        viewModel = viewModel,
        onHowToFindVenue = null, // Don't show this feature in the nested screen
        modifier = Modifier.padding(topInsetPadding()),
    )
}

@Composable
fun MapScreen(
    onHowToFindVenue: (String) -> Unit,
    viewModel: MapViewModel = metroViewModel(),
) {
    MapScreenImpl(
        roomName = null,
        onBack = null,
        onHowToFindVenue = onHowToFindVenue,
        viewModel = viewModel,
        modifier = Modifier.padding(topInsetPadding()),
    )
}

@Composable
private fun MapScreenImpl(
    roomName: String?,
    onBack: (() -> Unit)?,
    viewModel: MapViewModel,
    onHowToFindVenue: ((String) -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val state = viewModel.state.collectAsStateWithLifecycle().value

    Column(modifier.fillMaxSize().background(color = KotlinConfTheme.colors.mainBackground)) {
        MainHeaderTitleBar(
            title = stringResource(Res.string.map_title),
            startContent = {
                if (onBack != null) {
                    TopMenuButton(
                        icon = Res.drawable.arrow_left_24,
                        contentDescription = stringResource(Res.string.navigate_back),
                        onClick = onBack,
                    )
                }
            }
        )
        HorizontalDivider(thickness = 1.dp, color = KotlinConfTheme.colors.strokePale)

        ErrorLoadingContent(
            state = state,
            errorMessage = stringResource(Res.string.map_error_no_data),
            onRetry = { viewModel.refresh() },
            modifier = Modifier.fillMaxSize(),
        ) { content ->
            val mapData = content.mapData
            val room = roomName?.let { mapData.rooms[it] }
            val initialFloorIndex = room?.floorIndex ?: mapData.defaultFloorIndex

            var floorIndex by rememberSaveable { mutableStateOf(initialFloorIndex) }
            val floor = mapData.floors.getOrNull(floorIndex) ?: return@ErrorLoadingContent

            val svgPath =
                if (KotlinConfTheme.colors.isDark) floor.svgPathDark else floor.svgPathLight
            val svgData = content.svgsByPath[svgPath] ?: return@ErrorLoadingContent

            Column(Modifier.fillMaxSize()) {
                Switcher(
                    items = mapData.floors.map { it.name },
                    shortItems = mapData.floors.map { it.shortName },
                    selectedIndex = floorIndex,
                    onSelect = { index -> floorIndex = index },
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                )

                val svg = remember(svgData) { Svg(svgData) }
                val containerSize = LocalWindowInfo.current.containerSize
                val scaleAdjustment =
                    remember { sqrt(containerSize.width / svg.width * (containerSize.height / svg.height)) }

                val navigator = remember(svg) {
                    MapNavigator(
                        width = svg.width,
                        height = svg.height,
                        zoomRange = (mapData.minZoom * scaleAdjustment)..(mapData.maxZoom * scaleAdjustment),
                    )
                }
                val venueAddress = mapData.venueAddress
                MapWithControls(
                    svg = svg,
                    navigator = navigator,
                    initial = navigator.initial(mapData, room, mapData.initialZoom * scaleAdjustment),
                    onHowToFindVenue = if (onHowToFindVenue != null && venueAddress != null) {
                        { onHowToFindVenue(venueAddress) }
                    } else {
                        null
                    },
                )
            }
        }
    }
}

@Composable
fun StaticMap(
    modifier: Modifier = Modifier,
    mapData: MapData,
    room: RoomData,
    svgsByPath: Map<String, String>,
) {
    val floorIndex = room.floorIndex
    val floor = mapData.floors[floorIndex]
    val svgData =
        svgsByPath[if (KotlinConfTheme.colors.isDark) floor.svgPathDark else floor.svgPathLight]
            ?: return
    val svg = remember(svgData) { Svg(svgData) }

    BoxWithConstraints {
        val containerSize = constraints
        val scaleAdjustment = containerSize.maxWidth / svg.width
        val initialZoom = scaleAdjustment * mapData.initialZoom * 1.5f

        val navigator = remember(svg) { MapNavigator(svg.width, svg.height, initialZoom..initialZoom) }

        Map(
            svg = svg,
            state = rememberMapState(navigator.initial(mapData, room, initialZoom)),
            modifier = modifier,
        )
    }
}

private class MapState(initial: MapViewport) {
    val scale = Animatable(initial.scale)
    val offsetX = Animatable(initial.offsetX)
    val offsetY = Animatable(initial.offsetY)

    val viewport get() = MapViewport(scale.value, offsetX.value, offsetY.value)

    suspend fun snapTo(target: MapViewport) {
        scale.snapTo(target.scale)
        offsetX.snapTo(target.offsetX)
        offsetY.snapTo(target.offsetY)
    }

    suspend fun animateTo(target: MapViewport) = coroutineScope {
        val spec = tween<Float>(500, easing = EaseOutCubic)
        launch { scale.animateTo(target.scale, spec) }
        launch { offsetX.animateTo(target.offsetX, spec) }
        launch { offsetY.animateTo(target.offsetY, spec) }
    }
}

private val mapStateSaver = Saver<MapState, List<Float>>(
    save = { listOf(it.scale.value, it.offsetX.value, it.offsetY.value) },
    restore = { (scale, offsetX, offsetY) -> MapState(MapViewport(scale, offsetX, offsetY)) },
)

@Composable
private fun rememberMapState(initial: MapViewport): MapState =
    rememberSaveable(saver = mapStateSaver) { MapState(initial) }

@Composable
private fun MapWithControls(
    svg: Svg,
    navigator: MapNavigator,
    initial: MapViewport,
    onHowToFindVenue: (() -> Unit)?,
) {
    val state = rememberMapState(initial)
    val scope = rememberCoroutineScope()

    Box(Modifier.fillMaxSize()) {
        Map(
            svg = svg,
            state = state,
            navigator = navigator,
        )

        val buttonEdgePadding = 12.dp

        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = buttonEdgePadding),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OverlayIconButton(
                icon = Res.drawable.plus_24,
                enabled = navigator.canZoomIn(state.viewport),
                onClick = { scope.launch { state.animateTo(navigator.zoomIn(state.viewport)) } },
                contentDescription = stringResource(Res.string.map_zoom_in),
            )
            OverlayIconButton(
                icon = Res.drawable.minus_24,
                enabled = navigator.canZoomOut(state.viewport),
                onClick = { scope.launch { state.animateTo(navigator.zoomOut(state.viewport)) } },
                contentDescription = stringResource(Res.string.map_zoom_out),
            )
        }

        if (onHowToFindVenue != null) {
            val isLargeScreen = LocalWindowSize.current != WindowSize.Compact
            val extraPadding = if (isLargeScreen) bottomInsetPadding() else PaddingValues(0.dp)
            OverlayTextButton(
                label = stringResource(Res.string.map_how_to_find_venue),
                icon = UiRes.drawable.arrow_up_right_24,
                onClick = onHowToFindVenue,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(PaddingValues(bottom = buttonEdgePadding) + extraPadding)
            )
        }
    }
}

@Composable
private fun Map(
    svg: Svg,
    state: MapState,
    modifier: Modifier = Modifier,
    navigator: MapNavigator? = null, // Null for a map that doesn't move
) {
    val scope = rememberCoroutineScope()

    val interactiveModifiers = if (navigator == null) {
        Modifier
    } else {
        Modifier
            .transformable(rememberTransformableState { _, zoomChange, panChange, _ ->
                scope.launch {
                    state.snapTo(navigator.transform(state.viewport, zoomChange, panChange.x, panChange.y))
                }
            })
            .pointerInput(navigator) {
                detectTapGestures(
                    onDoubleTap = { tapOffset ->
                        val target = navigator.doubleTap(
                            viewport = state.viewport,
                            tapX = tapOffset.x - size.width / 2,
                            tapY = tapOffset.y - size.height / 2,
                        )
                        scope.launch { state.animateTo(target) }
                    }
                )
            }
    }

    Canvas(
        modifier
            .fillMaxSize()
            .clipToBounds()
            .then(interactiveModifiers)
    ) {
        translate(
            left = state.offsetX.value + (size.width - svg.width) / 2,
            top = state.offsetY.value + (size.height - svg.height) / 2,
        ) {
            scale(
                scale = state.scale.value,
                pivot = Offset(
                    svg.width / 2 - state.offsetX.value,
                    svg.height / 2 - state.offsetY.value
                ),
            ) {
                svg.renderTo(this)
            }
        }
    }
}

expect class Svg(svgString: String) {
    val width: Float
    val height: Float

    fun renderTo(scope: DrawScope)
}
