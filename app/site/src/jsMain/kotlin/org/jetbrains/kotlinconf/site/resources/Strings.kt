// Generated from composeResources by resources.mjs
package org.jetbrains.kotlinconf.site.resources

import kotlinx.browser.window

/** The browser's Intl, of which Kotlin has no declaration. */
private external object Intl {
    class PluralRules(language: String) {
        fun select(count: Int): String
    }
}

/** The app's texts, in the browser's language when there is a translation. */
object Strings {
    private val languages = listOf("en", "de")
    val language: String = window.navigator.languages.map { it.substringBefore('-') }.firstOrNull { it in languages } ?: languages.first()
    private val index = languages.indexOf(language)

    private fun <T> pick(vararg values: T): T = values[index]

    private val rules = Intl.PluralRules(language)

    private fun plural(
        count: Int,
        zero: String? = null,
        one: String? = null,
        two: String? = null,
        few: String? = null,
        many: String? = null,
        other: String,
    ): String = when (rules.select(count)) {
        "zero" -> zero
        "one" -> one
        "two" -> two
        "few" -> few
        "many" -> many
        else -> other
    } ?: other

    val aboutAppDescription: String get() = pick("The KotlinConf application is developed by the JetBrains team using Kotlin Multiplatform for shared logic and Compose Multiplatform for UI across Android, iOS, Desktop, and Web platforms.\n\nFor the source code and more technical details, visit the GitHub repository.", "Die KotlinConf-Anwendung wird vom JetBrains-Team mit Kotlin Multiplatform für geteilte Logik und Compose Multiplatform für die Benutzeroberfläche auf Android-, iOS-, Desktop- und Web-Plattformen entwickelt.\n\nFür den Quellcode und weitere technische Details besuchen Sie das GitHub-Repository.")
    val aboutAppLinkGithub: String get() = pick("GitHub repository", "GitHub-Repository")
    val aboutAppLinkLicenses: String get() = pick("Licenses", "Lizenzen")
    val aboutAppLinkPrivacyNotice: String get() = pick("App privacy notice", "Datenschutzhinweis der App")
    val aboutAppLinkRate: String get() = pick("Rate the app", "App bewerten")
    val aboutAppLinkTermsOfUse: String get() = pick("App terms of use", "Nutzungsbedingungen der App")
    val aboutAppMadeWithJunie: String get() = pick("Made with Junie", "Erstellt mit Junie")
    val aboutAppTitle: String get() = pick("About the app", "Über die App")
    val aboutConferenceGeneralTermsLink: String get() = pick("General terms and conditions", "Allgemeine Geschäftsbedingungen")
    val aboutConferencePrivacyNoticeLink: String get() = pick("Privacy notice for visitors", "Datenschutzhinweis für Besucher")
    val aboutConferenceTitle: String get() = pick("About the conference", "Über die Konferenz")
    val aboutConferenceWebsiteLink: String get() = "kotlinconf.com"
    val actionBookmark: String get() = pick("Bookmark", "Lesezeichen")
    fun actionBookmarkSession(value: String): String = pick("Bookmark $value", "$value als Lesezeichen speichern")
    val actionErrorReload: String get() = pick("Reload", "Neu laden")
    val actionRateNegative: String get() = pick("Vote negative", "Negativ bewerten")
    val actionRateNeutral: String get() = pick("Vote neutral", "Neutral bewerten")
    val actionRatePositive: String get() = pick("Vote positive", "Positiv bewerten")
    fun actionRemoveSessionFromBookmarks(value: String): String = pick("Remove $value from bookmarks", "$value aus Lesezeichen entfernen")
    val actionStateDescriptionBookmarked: String get() = pick("Bookmarked", "Als Lesezeichen gespeichert")
    val actionStateDescriptionCollapsed: String get() = pick("Collapsed", "Eingeklappt")
    val actionStateDescriptionExpanded: String get() = pick("Expanded", "Erweitert")
    val actionStateDescriptionNotBookmarked: String get() = pick("Not bookmarked", "Nicht als Lesezeichen gespeichert")
    val appPrivacyNoticeHeader: String get() = pick("KotlinConf App Privacy Notice", "KotlinConf App Datenschutzhinweis")
    val appPrivacyNoticeTitle: String get() = pick("Privacy Notice", "Datenschutzhinweis")
    val appTerms: String get() = pick("Terms of Use", "Nutzungsbedingungen")
    val appTermsHeader: String get() = pick("KotlinConf App Terms of Use", "KotlinConf App Nutzungsbedingungen")
    val appVersion: String get() = "40.0.5 (73)"
    val codeOfConduct: String get() = pick("Code of Conduct", "Verhaltenskodex")
    val documentErrorNoData: String get() = pick("This document is not available at the moment.", "Dieses Dokument ist derzeit nicht verfügbar.")
    val feedbackFormNegative: String get() = pick("Sorry you didn’t like this session. Please help us improve with a constructive and respectful comment.", "Schade, dass Ihnen die Session nicht gefallen hat. Bitte helfen Sie uns, uns mit einem konstruktiven und respektvollen Kommentar zu verbessern.")
    val feedbackFormNeutral: String get() = pick("What did you enjoy in this session? What could have made it even better?", "Was hat Ihnen an dieser Session gefallen? Was hätte sie noch besser machen können?")
    val feedbackFormPositive: String get() = pick("Glad you enjoyed the session! What was your favorite part?", "Schön, dass Ihnen die Session gefallen hat! Was war Ihr Lieblingsteil?")
    val feedbackFormSend: String get() = pick("Send", "Senden")
    val feedbackFormSkipComment: String get() = pick("Skip comment", "Überspringen")
    val feedbackFormTypeSomething: String get() = pick("Type something", "Schreiben Sie etwas")
    val feedbackHowWasTheTalk: String get() = pick("How was the talk?", "Wie war der Vortrag?")
    val feedbackHowWasTheWorkshop: String get() = pick("How was the workshop?", "Wie war der Workshop?")
    val feedbackThanksForRating: String get() = pick("Thanks for your rating!", "Danke für Ihre Bewertung!")
    val filterByTags: String get() = pick("Filter by tags", "Nach Tags filtern")
    fun filterByTagsTagCount(count: Int): String =
        pick(plural(count, one = "$count tag selected", other = "$count tags selected"), plural(count, one = "$count Tag ausgewählt", other = "$count Tags ausgewählt"))
    val filterLabelCategory: String get() = pick("Category", "Kategorie")
    val filterLabelLevel: String get() = pick("Level", "Niveau")
    val filterLabelSessionFormat: String get() = pick("Session format", "Sitzungsformat")
    val generalTerms: String get() = pick("General Terms and Conditions", "Allgemeine Geschäftsbedingungen")
    val goldenKodeeFinalist: String get() = "Finalist"
    val goldenKodeeTitle: String get() = "Golden Kodee"
    val goldenKodeeWinner: String get() = pick("Winner", "Gewinner")
    fun goldenKodeeWinnerBannerTitle(value: String): String = pick("Golden Kodee Awards $value Winner", "Golden Kodee Awards $value Gewinner")
    val infoLinkAboutApp: String get() = pick("About the app", "Über die App")
    val infoLinkAboutConf: String get() = pick("About the conference", "Über die Konferenz")
    val infoLinkCodeOfConduct: String get() = pick("Code of conduct", "Verhaltenskodex")
    val infoLinkDescriptionBluesky: String get() = "Bluesky"
    val infoLinkDescriptionSlack: String get() = "Slack"
    val infoLinkDescriptionTwitter: String get() = "Twitter"
    val infoLinkHowToFindVenue: String get() = pick("How to find the venue", "Anfahrt")
    val infoLinkPartners: String get() = pick("Our partners", "Unsere Partner")
    val infoLinkSettings: String get() = pick("Settings", "Einstellungen")
    val infoTitle: String get() = "Info"
    val kotlinconfByJetbrainsDescription: String get() = "KotlinConf by JetBrains 2025"
    fun licensesNumberOfResults(count: Int): String =
        pick(plural(count, one = "$count library found", other = "$count libraries found"), plural(count, one = "$count Bibliothek gefunden", other = "$count Bibliotheken gefunden"))
    val licensesTitle: String get() = pick("Licenses", "Lizenzen")
    val lightningTalk: String get() = pick("Lightning talk", "Kurzvortrag")
    val loading: String get() = pick("Loading…", "Wird geladen…")
    val mainHeaderBack: String get() = pick("Back", "Zurück")
    val mainHeaderSearchClear: String get() = pick("Clear", "Löschen")
    val mainHeaderSearchHint: String get() = pick("Type to search", "Tippen zum Suchen")
    val mapErrorNoData: String get() = pick("The map is taking a detour.\nPlease try again.", "Die Karte macht einen Umweg.\nBitte versuchen Sie es erneut.")
    val mapHowToFindVenue: String get() = pick("How to find the venue", "Anfahrt")
    val mapTitle: String get() = pick("Map", "Karte")
    val mapZoomIn: String get() = pick("Zoom in", "Hineinzoomen")
    val mapZoomOut: String get() = pick("Zoom out", "Herauszoomen")
    val navDestinationGoldenKodee: String get() = "Golden Kodee"
    val navDestinationInfo: String get() = "Info"
    val navDestinationMap: String get() = pick("Map", "Karte")
    val navDestinationSchedule: String get() = pick("Schedule", "Programm")
    val navDestinationSpeakers: String get() = pick("Speakers", "Sprecher")
    val navigateBack: String get() = pick("Back", "Zurück")
    fun notificationSessionAlreadyStarted(value: String): String = pick("$value · Already started!", "$value · Bereits gestartet!")
    fun notificationSessionFinished(value: String): String = pick("$value finished", "$value beendet")
    val notificationSessionHowWasIt: String get() = pick("How was the talk?", "Wie war der Vortrag?")
    fun notificationSessionStartingSoon(value: String): String = pick("$value · Starting soon", "$value · Beginnt gleich")
    fun notificationSessionStartsIn5Min(value: String): String = pick("$value · In 5 minutes", "$value · In 5 Minuten")
    val notificationsDescription: String get() = pick("Customize your preferences to ensure you receive only the notifications that matter to you, avoiding unnecessary disruptions.", "Passen Sie Ihre Einstellungen an, um sicherzustellen, dass Sie nur die Benachrichtigungen erhalten, die für Sie wichtig sind, und vermeiden Sie unnötige Störungen.")
    val notificationsLetsGetStarted: String get() = pick("Let’s get started!", "Lass uns anfangen!")
    val notificationsScheduleUpdateDescription: String get() = pick("Stay informed about crucial changes! Get an alert if there's a significant update to the event schedule.", "Bleiben Sie über wichtige Änderungen informiert! Erhalten Sie eine Benachrichtigung, wenn es eine bedeutende Aktualisierung des Veranstaltungszeitplans gibt.")
    val notificationsScheduleUpdateTitle: String get() = pick("Schedule updates", "Zeitplan-Updates")
    val notificationsSessionRemindersDescription: String get() = pick("Get reminders for sessions that you’ve bookmarked in the schedule to make sure you don’t miss them.", "Erhalten Sie Erinnerungen für Sitzungen, die Sie im Zeitplan mit einem Lesezeichen versehen haben, damit Sie sie nicht verpassen.")
    val notificationsSessionRemindersTitle: String get() = pick("Session reminders", "Sitzungserinnerungen")
    val notificationsTitle: String get() = pick("Notifications", "Benachrichtigungen")
    val now: String get() = pick("Now", "Jetzt")
    val partnerDetailTitle: String get() = "Partner"
    val partnersError: String get() = pick("Partner information is not available.", "Partnerinformationen sind nicht verfügbar.")
    val partnersTitle: String get() = pick("Partners", "Partner")
    val privacyNoticeAccept: String get() = pick("Accept", "Akzeptieren")
    val privacyNoticeBack: String get() = pick("Back", "Zurück")
    val privacyNoticeDescription: String get() = pick("For you to maximize the benefits of this app, we need your consent to access and use your device ID so you can provide and we can collect and track your feedback about talks.\n\nWe will process your data in accordance with the App Privacy Notice. You can adjust or withdraw your consent at any time by sending a request to privacy@jetbrains.com, but doing so may affect how this app functions.", "Damit Sie die Vorteile dieser App optimal nutzen können, benötigen wir Ihre Zustimmung, auf Ihre Geräte-ID zuzugreifen und diese zu verwenden, damit Sie Feedback zu Vorträgen geben können und wir dieses sammeln und verfolgen können.\n\nWir verarbeiten Ihre Daten gemäß dem Datenschutzhinweis der App. Sie können Ihre Einwilligung jederzeit anpassen oder widerrufen, indem Sie eine Anfrage an privacy@jetbrains.com senden, dies kann jedoch die Funktionsweise dieser App beeinträchtigen.")
    val privacyNoticeForVisitors: String get() = pick("Privacy Notice", "Datenschutzhinweis")
    val privacyNoticeForVisitorsTitle: String get() = pick("KotlinConf 2025 Privacy Notice for Visitors", "KotlinConf 2025 Datenschutzhinweis für Besucher")
    val privacyNoticeReadAction: String get() = pick("Read the app privacy notice", "Datenschutzhinweis der App lesen")
    val privacyNoticeReject: String get() = pick("Reject", "Ablehnen")
    val privacyNoticeTitle: String get() = pick("Privacy notice", "Datenschutzhinweis")
    val scheduleActionFilterBookmarked: String get() = pick("Filter bookmarked", "Lesezeichen filtern")
    val scheduleActionSearch: String get() = pick("Search", "Suchen")
    val scheduleErrorNoData: String get() = pick("Our schedule seems to be stuck in traffic.\nPlease try again.\n    ", "Unser Zeitplan steckt wohl im Verkehr fest.\nBitte versuchen Sie es erneut.\n    ")
    fun scheduleInXMinutes(value: Int): String = pick("in $value min", "in $value Min")
    val scheduleLabelNoBookmarks: String get() = pick("No bookmarks added here", "Keine Lesezeichen hinzugefügt")
    fun scheduleNumberOfResults(count: Int): String =
        pick(plural(count, one = "$count session found", other = "$count sessions found"), plural(count, one = "$count Sitzung gefunden", other = "$count Sitzungen gefunden"))
    val sessionFeedbackSent: String get() = pick("Your comment has been sent.", "Ihr Kommentar wurde gesendet.")
    val sessionRoomStateDescriptionCollapsed: String get() = pick("Collapsed", "Eingeklappt")
    val sessionRoomStateDescriptionExpanded: String get() = pick("Expanded", "Erweitert")
    val sessionScreenError: String get() = pick("The details of this session are not available at the moment.", "Die Details dieser Sitzung sind derzeit nicht verfügbar.")
    val sessionTitle: String get() = pick("Session", "Sitzung")
    val sessionWatchVideo: String get() = pick("Watch the recording", "Aufzeichnung ansehen")
    val settingsNotificationsTitle: String get() = pick("Notifications", "Benachrichtigungen")
    val settingsThemeDark: String get() = pick("Dark", "Dunkel")
    val settingsThemeLight: String get() = pick("Light", "Hell")
    val settingsThemeSystem: String get() = "System"
    val settingsThemeTitle: String get() = pick("Color theme", "Farbschema")
    val settingsTitle: String get() = pick("Settings", "Einstellungen")
    val speakerDetailErrorNotFound: String get() = pick("Sorry, we can’t find the details for that speaker.", "Entschuldigung, wir können die Details für diesen Sprecher nicht finden.")
    val speakerDetailTitle: String get() = pick("Speaker", "Sprecher")
    val speakersErrorNoData: String get() = pick("Our speakers are playing hide and seek.\nPlease try again.", "Unsere Sprecher spielen Verstecken.\nBitte versuchen Sie es erneut.")
    fun speakersNumberOfResults(count: Int): String =
        pick(plural(count, one = "$count speaker found", other = "$count speakers found"), plural(count, one = "$count Sprecher gefunden", other = "$count Sprecher gefunden"))
    val speakersTitle: String get() = pick("Speakers", "Sprecher")
    val talkCardIconDescCodelab: String get() = "Codelab"
    val talkCardIconDescEducation: String get() = pick("Education", "Bildung")
    val visitorsTermsTitle: String get() = pick("KotlinConf 2025 General Terms and Conditions for Visitors", "KotlinConf 2025 Allgemeine Geschäftsbedingungen für Besucher")
}
