package org.jetbrains.kotlinconf.site.pages

import kotlinx.coroutines.launch
import com.varabyte.kobweb.core.AppGlobals
import com.varabyte.kobweb.core.isExporting
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.thenUnless
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.core.Page
import com.varabyte.kobweb.core.PageContext
import com.varabyte.kobweb.navigation.UpdateHistoryMode
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.kotlinconf.DayInfo
import org.jetbrains.kotlinconf.SessionId
import org.jetbrains.kotlinconf.screens.*
import org.jetbrains.kotlinconf.site.components.*
import org.jetbrains.kotlinconf.site.di.LocalAppGraph
import org.jetbrains.kotlinconf.site.navigation.LocalPageEntry
import org.jetbrains.kotlinconf.site.navigation.SiteRoutes
import org.jetbrains.kotlinconf.site.navigation.pageViewModel
import org.jetbrains.kotlinconf.site.resources.Icons
import org.jetbrains.kotlinconf.site.resources.Strings
import org.jetbrains.kotlinconf.site.theme.*
import org.jetbrains.kotlinconf.ui.components.NowButtonState
import org.jetbrains.kotlinconf.utils.DateTimeFormatting
import org.jetbrains.kotlinconf.utils.ErrorLoadingState

@Page
@Composable
fun SchedulePage(ctx: PageContext) {
    val service = LocalAppGraph.current.conferenceService
    val onboardingComplete by remember { service.isOnboardingComplete() }.collectAsState(null)
    LaunchedEffect(onboardingComplete) {
        // The exported page is the schedule: a new visitor goes to the welcome from there
        if (onboardingComplete == false && !AppGlobals.isExporting) {
            ctx.router.navigateTo(SiteRoutes.WELCOME, UpdateHistoryMode.REPLACE)
        }
    }
    if (onboardingComplete == true || AppGlobals.isExporting) Schedule()
}

@Composable
private fun Schedule() {
    val viewModel = pageViewModel<ScheduleViewModel>()
    val search = rememberPageSearch(SiteRoutes.SCHEDULE)
    var bookmarkedOnly by rememberSaveable { mutableStateOf(false) }
    val params = ScheduleSearchParams(search.text, search.isOpen, bookmarkedOnly)
    LaunchedEffect(params) { viewModel.setSearchParams(params) }

    val state by viewModel.uiState.collectAsState()
    val filters by viewModel.filterItems.collectAsState()
    val content = (state as? ErrorLoadingState.Content)?.data
    val scroll = rememberItemsScroll()
    val scope = rememberCoroutineScope()

    DocumentTitle(Strings.navDestinationSchedule)
    ScrollToNow(content, scroll, search.isOpen)
    LaunchedEffect(search.isOpen, search.text) { if (search.isOpen) scroll.toTop() }

    SearchableHeader(
        searching = search.isOpen,
        title = {
            TitleBar(
                Strings.navDestinationSchedule,
                start = { if (content != null) NowButton(content, scroll) },
                end = {
                    MenuButton(
                        Icons.Bookmark24, Strings.scheduleActionFilterBookmarked,
                        onClick = { bookmarkedOnly = !bookmarkedOnly }, pressed = bookmarkedOnly,
                    )
                    MenuButton(Icons.Search24, Strings.scheduleActionSearch, onClick = search.open)
                },
            )
        },
        search = {
            SearchBar(
                search.text, search.onText,
                onClose = {
                    viewModel.resetFilters()
                    search.close()
                },
                clearable = search.text.isNotEmpty() || filters.any { it.isSelected },
                onClear = viewModel::resetFilters,
            )
        },
        below = {
            if (content != null) AnimatedVisibility(
                visible = !search.isOpen,
                enter = Motion.MediumLow.on("opacity", "grid-template-rows"),
                exit = Motion.MediumLow.on("opacity", "grid-template-rows"),
                exitDuration = 460.milliseconds,
                expand = true,
            ) { DaySwitcher(content, scroll) }
        },
    )

    ErrorLoadingContent(state, Strings.scheduleErrorNoData, viewModel::refresh) { shown ->
        var filtersOpen by rememberSaveable(search.isOpen) { mutableStateOf(false) }
        if (search.isOpen) {
            Filters(
                filters, filtersOpen, { filtersOpen = it }, viewModel::toggleFilter,
                Modifier.margin(topBottom = 16.px, leftRight = 12.px),
            )
            ResultCount(
                Strings.scheduleNumberOfResults(shown.items.size),
                Modifier.margin(left = 12.px, right = 12.px, bottom = 4.px),
            )
        }
        val motion = remember { ItemsMotion() }
        motion.Changes(remember(shown.items) { shown.items.map { it.key } }, keepFirst = !search.isOpen, layout = filtersOpen)
        val dayInfos by viewModel.dayInfoMap.collectAsState()
        val scrollY = LocalPageEntry.current.scrollY
        val drawing = remember {
            ItemsDrawing(itemHeights).apply { start(shown.items, { it.key }, { it.estimatedHeight }, scrollY, shown.firstActiveIndex) }
        }
        LaunchedEffect(shown.items) { drawing.finish(shown.items.map { it.key }) { scroll.container } }
        Div({
            ref {
                scroll.container = it
                motion.container = it
                onDispose {
                    scroll.container = null
                    motion.container = null
                }
            }
        }) {
            shown.items.forEach { item ->
                key(item.key) {
                    ItemPlace(item, drawing) {
                        ScheduleItem(item, dayInfos, search.isOpen) { id, on -> viewModel.onBookmark(id, on) }
                    }
                }
            }
        }
        LaunchedEffect(shown.items) { scroll.update() }
    }

    val reselections = LocalReselections.current
    LaunchedEffect(content) {
        reselections.collect { scope.launch { scroll.scrollTo(content?.firstActiveIndex?.coerceAtLeast(0) ?: 0, smooth = true) } }
    }
}

/** Opens the page, or leaves the search, on the sessions of now. */
@Composable
private fun ScrollToNow(content: ScheduleContent?, scroll: ItemsScroll, searching: Boolean) {
    var done by rememberSaveable(searching) { mutableStateOf(false) }
    LaunchedEffect(content, searching) {
        if (!done && !searching && content != null && content.firstActiveIndex != -1) {
            withFrameMillis { }
            scroll.scrollTo(content.firstActiveIndex, smooth = false)
            done = true
        }
    }
}

@Composable
private fun NowButton(content: ScheduleContent, scroll: ItemsScroll) {
    val scope = rememberCoroutineScope()
    var scrolling by remember { mutableStateOf(false) }
    val state = with(scroll.visible) { content.nowButtonState(first, firstOffset, last) } ?: return
    NowButton(if (scrolling) NowButtonState.Current else state) {
        scope.launch {
            scrolling = true
            scroll.scrollTo(content.firstActiveIndex, smooth = true)
            scrolling = false
        }
    }
}

@Composable
private fun DaySwitcher(content: ScheduleContent, scroll: ItemsScroll) {
    val scope = rememberCoroutineScope()
    // The chosen day is selected at once, before the scroll reaches it
    var target by remember { mutableStateOf<Int?>(null) }
    Switcher(
        remember(content.days) { content.days.map { DateTimeFormatting.date(it.date) } },
        target ?: content.dayIndexAt(scroll.visible.first),
        onSelect = { index ->
            scope.launch {
                target = index
                scroll.scrollTo(content.items.indexOf(DayHeaderItem(content.days[index])), smooth = true)
                target = null
            }
        },
        Modifier.padding(topBottom = 8.px, leftRight = 12.px),
    )
}

private val ScheduleListItem.key: Any
    get() = when (this) {
        is DaySeparatorItem -> id
        is DayHeaderItem -> value.date.toString()
        is ServiceEventGroupItem -> value.joinToString { it.id.id }
        is ServiceEventItem -> value.id.id
        is SessionItem -> value.id.id
        is TimeSlotTitleItem -> value.startsAt.toString()
        is NoBookmarksItem -> id
    }

private val itemHeights = mutableMapOf<Any, Double>()

private val ScheduleListItem.estimatedHeight: Double
    get() = when (this) {
        is DaySeparatorItem -> 48.0
        is DayHeaderItem -> 135.0
        is TimeSlotTitleItem -> 58.0
        is SessionItem -> if (WindowSize.isCompact) 250.0 else 228.0
        is ServiceEventItem -> 67.0
        is ServiceEventGroupItem -> 15.0 + 52 * value.size
        is NoBookmarksItem -> 48.0
    }

/** An item, or the room it will take. */
@Composable
private fun ItemPlace(item: ScheduleListItem, drawing: ItemsDrawing, content: @Composable () -> Unit) {
    val drawn = drawing.isDrawn(item.key)
    Div(Modifier.thenUnless(drawn) { Modifier.height(drawing.height(item.key, item.estimatedHeight).px) }.toAttrs()) {
        if (drawn) content()
    }
}

private val cardMargin = Modifier.margin(topBottom = 8.px, leftRight = 12.px)

@Composable
private fun ScheduleItem(
    item: ScheduleListItem,
    dayInfos: Map<LocalDate, DayInfo>,
    searching: Boolean,
    onBookmark: (SessionId, Boolean) -> Unit,
) {
    // Margins would come out of the items, whose positions tell what is on screen
    Div(Modifier.display(DisplayStyle.FlowRoot).toAttrs()) {
        when (item) {
            is DaySeparatorItem -> Div(Modifier.height(48.px).toAttrs())
            is DayHeaderItem -> {
                val date = item.value.date
                val info = dayInfos[date]
                DayHeader(
                    DateTimeFormatting.month(date).uppercase(), date.day.toString(),
                    info?.line1.orEmpty(), info?.line2.orEmpty(),
                    Modifier.margin(topBottom = 16.px),
                )
            }
            is TimeSlotTitleItem -> Text(
                item.value.title, Modifier.margin(top = 24.px, bottom = 8.px, left = 12.px, right = 12.px), H2Style, tag = "h3",
            )
            is SessionItem -> TalkCard(
                item.value, onBookmark = { onBookmark(item.value.id, it) }, cardMargin,
                showDay = searching, feedback = !searching,
                titleHighlights = item.titleHighlights, speakerHighlights = item.speakerHighlights, selectedTags = item.tagMatches,
            )
            is ServiceEventItem -> ServiceEvents(listOf(item.value), showTime = false, cardMargin)
            is ServiceEventGroupItem -> ServiceEvents(item.value, showTime = true, cardMargin)
            is NoBookmarksItem -> Text(
                Strings.scheduleLabelNoBookmarks, Modifier.color(Palette.NoteText.value()).margin(12.px),
            )
        }
    }
}
