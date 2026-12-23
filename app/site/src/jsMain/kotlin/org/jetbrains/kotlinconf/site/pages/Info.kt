package org.jetbrains.kotlinconf.site.pages

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.varabyte.kobweb.compose.css.JustifyContent
import com.varabyte.kobweb.compose.css.Overflow
import com.varabyte.kobweb.compose.css.autoLength
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.core.Page
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.kotlinconf.URLs
import org.jetbrains.kotlinconf.screens.*
import org.jetbrains.kotlinconf.site.components.*
import org.jetbrains.kotlinconf.site.navigation.SiteRoutes
import org.jetbrains.kotlinconf.site.navigation.pageViewModel
import org.jetbrains.kotlinconf.site.resources.IconData
import org.jetbrains.kotlinconf.site.resources.Icons
import org.jetbrains.kotlinconf.site.resources.Strings
import org.jetbrains.kotlinconf.site.theme.*

val ConferenceLogoStyle = CssStyle.base {
    Modifier.display(DisplayStyle.Block).width(100.percent).maxWidth(360.px).margin(leftRight = autoLength)
}

@Page("/info")
@Composable
fun InfoPage() {
    val viewModel = pageViewModel<InfoViewModel>()
    val venueAddress by viewModel.venueAddress.collectAsState()
    val images by viewModel.images.collectAsState()
    val logoUrl = if (isDarkTheme()) images?.kotlinConfDark else images?.kotlinConfLight

    DocumentTitle(Strings.infoTitle)
    PageHeader { Div(HeaderBarStyle.toModifier().toAttrs()) { TitleBar(Strings.infoTitle) } }
    Column(Modifier.gap(8.px).padding(12.px)) {
        if (logoUrl != null) Div(Modifier.width(100.percent).padding(24.px).toAttrs()) { NetworkImage(logoUrl, ConferenceLogoStyle.toModifier()) }
        PageMenuItem(Strings.infoLinkAboutConf, SiteRoutes.ABOUT_CONFERENCE)
        venueAddress?.let { PageMenuItem(Strings.infoLinkHowToFindVenue, venueUrl(it)) }
        PageMenuItem(Strings.infoLinkAboutApp, SiteRoutes.ABOUT_APP)
        PageMenuItem(Strings.infoLinkSettings, SiteRoutes.SETTINGS)
        PageMenuItem(Strings.infoLinkPartners, SiteRoutes.PARTNERS)
        PageMenuItem(Strings.infoLinkCodeOfConduct, SiteRoutes.CODE_OF_CONDUCT)
        Row(Modifier.gap(8.px).fillMaxWidth()) {
            SocialLink(Icons.Twitter, Strings.infoLinkDescriptionTwitter, URLs.TWITTER)
            SocialLink(Icons.Slack, Strings.infoLinkDescriptionSlack, URLs.SLACK)
            SocialLink(Icons.Bluesky, Strings.infoLinkDescriptionBluesky, URLs.BLUESKY)
        }
    }
}

val SocialLinkStyle = CssStyle.base(extraModifier = { RippleStyle.toModifier() }) {
    Modifier.flex(1, 1, 0.px).display(DisplayStyle.Flex).justifyContent(JustifyContent.Center)
        .padding(topBottom = 32.px).borderRadius(16.px)
        .backgroundColor(Palette.TileBackground.value()).color(Palette.PrimaryText.value())
}

@Composable
private fun SocialLink(icon: IconData, name: String, url: String) {
    ExternalLink(url, SocialLinkStyle.toModifier().ariaLabel(name)) { Icon(icon, size = 64.px) }
}

@Page("/about-conference")
@Composable
fun AboutConferencePage() {
    val viewModel = pageViewModel<AboutConferenceViewModel>()
    val info by viewModel.conferenceInfo.collectAsState()
    val events by viewModel.events.collectAsState()

    SimplePage(Strings.aboutConferenceTitle, SiteRoutes.INFO) {
        info?.let {
            Column(Modifier.gap(24.px).padding(topBottom = 24.px)) {
                Text(it.aboutHeader, Modifier.preserveLines(), H1Style, tag = "h2")
                Text(it.aboutDescription, Modifier.preserveLines())
            }
        }
        Column(Modifier.gap(48.px).margin(top = 24.px, bottom = 64.px)) { events.forEach { EventCard(it) } }
        val images = info?.images
        val logoUrl = if (isDarkTheme()) images?.kotlinConfDark else images?.kotlinConfLight
        if (logoUrl != null) {
            NetworkImage(logoUrl, ConferenceLogoStyle.toModifier().margin(bottom = 64.px), Strings.kotlinconfByJetbrainsDescription)
        }
        Column(Modifier.gap(12.px).padding(bottom = 24.px)) {
            PageMenuItem(Strings.aboutConferencePrivacyNoticeLink, SiteRoutes.VISITOR_PRIVACY_NOTICE)
            PageMenuItem(Strings.aboutConferenceGeneralTermsLink, SiteRoutes.VISITOR_TERMS)
            PageMenuItem(Strings.aboutConferenceWebsiteLink, URLs.KOTLINCONF_HOMEPAGE)
        }
    }
}

@Composable
private fun EventCard(event: AboutConferenceEvent) {
    Div(
        Modifier.width(100.percent).borderRadius(16.px).overflow(Overflow.Hidden).position(Position.Relative)
            .boxShadow(com.varabyte.kobweb.compose.css.BoxShadow.of(0.px, 0.px, 0.px, 1.px, Palette.StrokePale.value(), inset = true)).toAttrs(),
    ) {
        DayHeader(event.month, event.day, event.title1, event.title2)
        event.description?.takeIf { it.isNotEmpty() }?.let {
            Text(it, Modifier.preserveLines().margin(topBottom = 16.px, leftRight = 12.px))
        }
        event.speakers?.takeIf { it.isNotEmpty() }?.let { speakers ->
            Div(Modifier.display(DisplayStyle.Grid).gap(16.px).padding(topBottom = 16.px, leftRight = 12.px).toAttrs()) {
                speakers.forEach { SpeakerCard(it) }
            }
        }
        event.sessionCard?.let { session ->
            Row(
                Modifier.fillMaxWidth().padding(16.px).justifyContent(JustifyContent.SpaceBetween)
                    .borderTop(1.px, LineStyle.Solid, Palette.StrokePale.value()),
            ) {
                Text(session.locationLine, style = Text2Style)
                Text(session.shortTimeline, style = Text2Style)
            }
        }
    }
}
