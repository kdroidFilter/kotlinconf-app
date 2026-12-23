package org.jetbrains.kotlinconf.site.navigation

import com.varabyte.kobweb.browser.uri.encodeURIComponent
import org.jetbrains.kotlinconf.AwardCategoryId
import org.jetbrains.kotlinconf.NomineeId
import org.jetbrains.kotlinconf.PartnerId
import org.jetbrains.kotlinconf.SessionId
import org.jetbrains.kotlinconf.SpeakerId
import org.jetbrains.kotlinconf.site.resources.IconData
import org.jetbrains.kotlinconf.site.resources.Icons
import org.jetbrains.kotlinconf.site.resources.Strings

/** The address of each screen. */
object SiteRoutes {
    const val SCHEDULE = "/"
    const val SPEAKERS = "/speakers"
    const val GOLDEN_KODEE = "/golden-kodee"
    const val MAP = "/map"
    const val INFO = "/info"
    const val ABOUT_APP = "/about-app"
    const val ABOUT_CONFERENCE = "/about-conference"
    const val SETTINGS = "/settings"
    const val PARTNERS = "/partners"
    const val LICENSES = "/licenses"
    const val CODE_OF_CONDUCT = "/code-of-conduct"
    const val APP_PRIVACY_NOTICE = "/app-privacy-notice"
    const val APP_TERMS = "/app-terms"
    const val VISITOR_PRIVACY_NOTICE = "/privacy-notice"
    const val VISITOR_TERMS = "/terms"
    const val PRIVACY_PROMPT = "/privacy-consent"
    const val WELCOME = "/welcome"
    const val WELCOME_NOTIFICATIONS = "/welcome/notifications"
    const val DEVELOPER_MENU = "/developer-menu"

    fun session(id: SessionId) = "/sessions/${encodeURIComponent(id.id)}"
    fun speaker(id: SpeakerId) = "/speakers/${encodeURIComponent(id.id)}"
    fun partner(id: PartnerId) = "/partners/${encodeURIComponent(id.id)}"
    fun license(name: String) = "/licenses/${encodeURIComponent(name)}"
    fun mapRoom(name: String) = "$MAP/${encodeURIComponent(name)}"
    fun nominee(category: AwardCategoryId, nominee: NomineeId) =
        "$GOLDEN_KODEE/${encodeURIComponent(category.id)}/${encodeURIComponent(nominee.id)}"
}

/** The sections of the navigation; a page belongs to the one its address starts with, or else to [INFO]. */
enum class Section(val route: String, val icon: IconData, val iconSelected: IconData, private vararg val prefixes: String) {
    SCHEDULE(SiteRoutes.SCHEDULE, Icons.Clock28, Icons.Clock28Fill, "/sessions/", SiteRoutes.PRIVACY_PROMPT),
    SPEAKERS(SiteRoutes.SPEAKERS, Icons.Team28, Icons.Team28Fill, "/speakers/"),
    GOLDEN_KODEE(SiteRoutes.GOLDEN_KODEE, Icons.Award28, Icons.Award28Fill, "/golden-kodee/"),
    MAP(SiteRoutes.MAP, Icons.Location28, Icons.Location28Fill, "/map/"),
    INFO(SiteRoutes.INFO, Icons.Info28, Icons.Info28Fill);

    val label: String
        get() = when (this) {
            SCHEDULE -> Strings.navDestinationSchedule
            SPEAKERS -> Strings.navDestinationSpeakers
            GOLDEN_KODEE -> Strings.navDestinationGoldenKodee
            MAP -> Strings.navDestinationMap
            INFO -> Strings.navDestinationInfo
        }

    companion object {
        /** The section of a page; none during the welcome. */
        fun of(path: String): Section? = when {
            path.startsWith(SiteRoutes.WELCOME) -> null
            else -> entries.find { section -> path == section.route || section.prefixes.any(path::startsWith) } ?: INFO
        }
    }
}
