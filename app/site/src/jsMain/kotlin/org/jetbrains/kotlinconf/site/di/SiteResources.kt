package org.jetbrains.kotlinconf.site.di

import com.varabyte.kobweb.navigation.BasePath
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import kotlinx.browser.window
import kotlinx.coroutines.await
import org.jetbrains.kotlinconf.SessionNotificationTexts
import org.jetbrains.kotlinconf.screens.licenses.LibraryDefinitions
import org.jetbrains.kotlinconf.site.resources.Strings

@ContributesBinding(AppScope::class)
class SiteSessionNotificationTexts : SessionNotificationTexts {
    override suspend fun startsInFiveMinutes(room: String) = Strings.notificationSessionStartsIn5Min(room)
    override suspend fun startingSoon(room: String) = Strings.notificationSessionStartingSoon(room)
    override suspend fun alreadyStarted(room: String) = Strings.notificationSessionAlreadyStarted(room)
    override suspend fun finished(title: String) = Strings.notificationSessionFinished(title)
    override suspend fun howWasIt() = Strings.notificationSessionHowWasIt
}

@ContributesBinding(AppScope::class)
class SiteLibraryDefinitions : LibraryDefinitions {
    override suspend fun readJson(): String =
        window.fetch(BasePath.prependTo("/aboutlibraries.json")).await().text().await()
}
