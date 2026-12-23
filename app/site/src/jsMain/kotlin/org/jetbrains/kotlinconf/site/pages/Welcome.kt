package org.jetbrains.kotlinconf.site.pages

import kotlinx.coroutines.launch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.core.Page
import com.varabyte.kobweb.core.PageContext
import com.varabyte.kobweb.navigation.UpdateHistoryMode
import com.varabyte.kobweb.silk.style.toModifier
import kotlinx.browser.document
import kotlinx.browser.window
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.kotlinconf.flags.LocalFlags
import org.jetbrains.kotlinconf.screens.*
import org.jetbrains.kotlinconf.site.components.*
import org.jetbrains.kotlinconf.site.di.LocalAppGraph
import org.jetbrains.kotlinconf.site.navigation.SiteRoutes
import org.jetbrains.kotlinconf.site.navigation.pageViewModel
import org.jetbrains.kotlinconf.site.resources.Icons
import org.jetbrains.kotlinconf.site.resources.Strings
import org.jetbrains.kotlinconf.site.theme.*

@Page("/welcome")
@Composable
fun WelcomePage(ctx: PageContext) {
    val next = if (LocalFlags.current.supportsNotifications) SiteRoutes.WELCOME_NOTIFICATIONS else SiteRoutes.SCHEDULE
    val service = LocalAppGraph.current.conferenceService
    val scope = rememberCoroutineScope()
    val leave: () -> Unit = {
        scope.launch {
            if (next == SiteRoutes.SCHEDULE) service.completeOnboarding()
            ctx.router.navigateTo(next, UpdateHistoryMode.REPLACE)
        }
    }
    PrivacyPrompt(onReject = leave, onAccepted = leave, confirmationRequired = false)
}

@Page("/privacy-consent")
@Composable
fun PrivacyConsentPage() {
    val leave = { window.history.back() }
    PrivacyPrompt(onReject = leave, onAccepted = leave, confirmationRequired = true)
}

/** The text of a step of the welcome, over its buttons, which stay at the bottom of the window. */
@Composable
private fun WelcomeStep(buttons: @Composable () -> Unit, header: @Composable () -> Unit = {}, content: @Composable () -> Unit) {
    Div(Modifier.minHeight(100.vh).display(DisplayStyle.Flex).flexDirection(FlexDirection.Column).toAttrs()) {
        header()
        Div(Modifier.flexGrow(1).toAttrs()) { content() }
        Div(
            Modifier.position(Position.Sticky).bottom(0.px).display(DisplayStyle.Flex).gap(16.px)
                .padding(topBottom = 16.px, leftRight = 12.px).backgroundColor(Palette.MainBackground.value()).toAttrs(),
        ) { buttons() }
    }
}

private val introduction = Modifier.display(DisplayStyle.Grid).gap(24.px).padding(topBottom = 16.px, leftRight = 12.px)

@Composable
private fun PrivacyPrompt(onReject: () -> Unit, onAccepted: () -> Unit, confirmationRequired: Boolean) {
    val viewModel = pageViewModel<PrivacyNoticeViewModel>()
    val state by viewModel.state.collectAsState()
    val document by viewModel.documentState.collectAsState()
    var reading by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(state) { if (state is PrivacyNoticeState.Done) onAccepted() }

    DocumentTitle(Strings.privacyNoticeTitle)
    WelcomeStep(
        buttons = {
            val enabled = state !is PrivacyNoticeState.Loading
            Button(Strings.privacyNoticeReject, onReject, enabled = enabled)
            Button(
                Strings.privacyNoticeAccept, { viewModel.acceptPrivacyNotice(confirmationRequired) },
                Modifier.flexGrow(1), primary = true, enabled = enabled,
            )
        },
        header = {
            if (reading) {
                PageHeader {
                    Div(HeaderBarStyle.toModifier().toAttrs()) {
                        TitleBar(Strings.privacyNoticeTitle, start = {
                            MenuButton(Icons.ArrowLeft24, Strings.privacyNoticeBack, onClick = { reading = false })
                        })
                    }
                }
            }
        },
    ) {
        AnimatedContent(reading) { details ->
            if (details) {
                ErrorLoadingContent(document, Strings.documentErrorNoData, viewModel::refreshDocument) {
                    MarkdownView(it, Modifier.padding(leftRight = 12.px))
                }
            } else {
                Div(introduction.toAttrs()) {
                    LocalImage("kodee_privacy.svg", Modifier.width(100.percent).height(160.px))
                    Text(Strings.privacyNoticeTitle, style = H1Style, tag = "h1")
                    Text(Strings.privacyNoticeDescription, Modifier.color(Palette.LongText.value()).preserveLines())
                    Action(Strings.privacyNoticeReadAction, Icons.ArrowRight24, onClick = { reading = true })
                }
            }
        }
    }
}

@Page("/welcome/notifications")
@Composable
fun WelcomeNotificationsPage(ctx: PageContext) {
    val viewModel = pageViewModel<StartNotificationsViewModel>()
    val service = LocalAppGraph.current.conferenceService
    val settings by viewModel.notificationSettings.collectAsState()
    LaunchedEffect(Unit) {
        viewModel.permissionHandlingDone.collect { done ->
            if (done) {
                service.completeOnboarding()
                ctx.router.navigateTo(SiteRoutes.SCHEDULE, UpdateHistoryMode.REPLACE)
            }
        }
    }

    DocumentTitle(Strings.notificationsTitle)
    WelcomeStep(buttons = {
        Button(Strings.notificationsLetsGetStarted, viewModel::requestNotificationPermissions, Modifier.flexGrow(1), primary = true)
    }) {
        Div(introduction.toAttrs()) {
            LocalImage("kodee_notifications.svg", Modifier.width(100.percent).height(160.px))
            Text(Strings.notificationsTitle, style = H1Style, tag = "h1")
            Text(Strings.notificationsDescription, Modifier.color(Palette.LongText.value()).preserveLines())
            settings?.let { NotificationSettingsItems(it, viewModel::setNotificationSettings) }
        }
    }
}
