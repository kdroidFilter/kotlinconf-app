package org.jetbrains.kotlinconf

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import org.jetbrains.compose.resources.getString
import org.jetbrains.kotlinconf.generated.resources.Res
import org.jetbrains.kotlinconf.generated.resources.notification_session_already_started
import org.jetbrains.kotlinconf.generated.resources.notification_session_finished
import org.jetbrains.kotlinconf.generated.resources.notification_session_how_was_it
import org.jetbrains.kotlinconf.generated.resources.notification_session_starting_soon
import org.jetbrains.kotlinconf.generated.resources.notification_session_starts_in_5_min

@ContributesBinding(AppScope::class)
class ResourceSessionNotificationTexts : SessionNotificationTexts {
    override suspend fun startsInFiveMinutes(room: String): String =
        getString(Res.string.notification_session_starts_in_5_min, room)

    override suspend fun startingSoon(room: String): String =
        getString(Res.string.notification_session_starting_soon, room)

    override suspend fun alreadyStarted(room: String): String =
        getString(Res.string.notification_session_already_started, room)

    override suspend fun finished(title: String): String =
        getString(Res.string.notification_session_finished, title)

    override suspend fun howWasIt(): String = getString(Res.string.notification_session_how_was_it)
}
