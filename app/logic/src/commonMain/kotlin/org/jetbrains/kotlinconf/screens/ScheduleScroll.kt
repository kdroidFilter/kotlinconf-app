package org.jetbrains.kotlinconf.screens

import org.jetbrains.kotlinconf.ui.components.NowButtonState

/** The day at the top of the list, as an index of [ScheduleContent.days]. */
fun ScheduleContent.dayIndexAt(firstVisibleItem: Int): Int {
    val header = items.asSequence().take(firstVisibleItem + 1).findLast { it is DayHeaderItem } as DayHeaderItem?
    return if (header == null) 0 else days.indexOfFirst { it.date == header.value.date }
}

/** Where the active sessions are from what the list shows; null when there are none, or nothing is shown. */
fun ScheduleContent.nowButtonState(
    firstVisibleItem: Int,
    firstVisibleItemScrollOffset: Int,
    lastVisibleItem: Int,
): NowButtonState? {
    if (firstActiveIndex == -1 || lastActiveIndex == -1) return null
    if (firstVisibleItem == -1 || lastVisibleItem == -1) return null

    val lastFullyVisible = lastVisibleItem - 1
    val firstMostlyVisible = firstVisibleItem + (if (firstVisibleItemScrollOffset > 50) 1 else 0)
    return when {
        lastFullyVisible < firstActiveIndex -> NowButtonState.Before
        firstMostlyVisible > lastActiveIndex -> NowButtonState.After
        else -> NowButtonState.Current
    }
}
