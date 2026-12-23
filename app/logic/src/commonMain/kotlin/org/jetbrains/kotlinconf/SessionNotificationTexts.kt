package org.jetbrains.kotlinconf

/** The texts of the session reminders, which each app takes from its own resources. */
interface SessionNotificationTexts {
    suspend fun startsInFiveMinutes(room: String): String
    suspend fun startingSoon(room: String): String
    suspend fun alreadyStarted(room: String): String
    suspend fun finished(title: String): String
    suspend fun howWasIt(): String
}
