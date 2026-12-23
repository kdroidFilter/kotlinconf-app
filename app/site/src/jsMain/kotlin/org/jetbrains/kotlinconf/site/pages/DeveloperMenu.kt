package org.jetbrains.kotlinconf.site.pages

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.varabyte.kobweb.compose.css.AlignContent
import com.varabyte.kobweb.compose.css.TextAlign
import com.varabyte.kobweb.compose.css.autoLength
import com.varabyte.kobweb.compose.foundation.layout.Arrangement
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.core.Page
import com.varabyte.kobweb.core.PageContext
import kotlin.time.Duration.Companion.seconds
import kotlinx.browser.window
import kotlinx.coroutines.delay
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.kotlinconf.flags.Flags
import org.jetbrains.kotlinconf.flags.LocalFlags
import org.jetbrains.kotlinconf.screens.*
import org.jetbrains.kotlinconf.site.components.*
import org.jetbrains.kotlinconf.site.di.LocalAppGraph
import org.jetbrains.kotlinconf.site.navigation.SiteRoutes
import org.jetbrains.kotlinconf.site.theme.*
import org.jetbrains.kotlinconf.utils.LogExporter

@Page("/developer-menu")
@Composable
fun DeveloperMenuPage(ctx: PageContext) {
    var warned by remember { mutableStateOf(false) }
    val leave = { window.history.back() }

    DocumentTitle("Developer Menu")
    if (warned) DeveloperMenu(leave) else Warning(ready = "ready" in ctx.route.queryParams, onProceed = { warned = true }, leave)
}

@Composable
private fun Warning(ready: Boolean, onProceed: () -> Unit, onLeave: () -> Unit) {
    val enabled by produceState(ready) {
        delay(3.seconds)
        value = true
    }
    Column(
        Modifier.minHeight(100.vh).padding(24.px).gap(24.px).textAlign(TextAlign.Center),
        Arrangement.Center, Alignment.CenterHorizontally,
    ) {
        LocalImage("kodee_frightened.png", Modifier.devicePixels("kodee_frightened.png").maxWidth(300.px).maxHeight(300.px).margin(bottom = 12.px))
        Text("Warning!", style = H2Style, tag = "h1")
        Text(
            "DO NOT USE THIS MENU while you're trying to use the app at the conference. The Developer Menu is available only " +
                "for testing purposes. Changing settings here may lead to data loss, unpredictable behavior, bugs, and making Kodee sad. ",
            Modifier.maxWidth(440.px),
        )
        Column(Modifier.gap(8.px)) {
            Button("Proceed", onProceed, Modifier.width(200.px), primary = true, enabled = enabled)
            Button("Go back", onLeave, Modifier.width(200.px), enabled = enabled)
        }
    }
}

private class FlagItem(val title: String, val note: String, val get: (Flags) -> Boolean, val set: Flags.(Boolean) -> Flags)

private val flagItems = listOf(
    FlagItem(
        "Supports notifications", "Whether this device should display notification settings",
        Flags::supportsNotifications, { copy(supportsNotifications = it) },
    ),
    FlagItem("Ripple enabled", "Show ripple animations on tapped elements", Flags::rippleEnabled, { copy(rippleEnabled = it) }),
    FlagItem(
        "Use fake Golden Kodee data",
        "Show hardcoded Golden Kodee award data with sample links instead of data from the server.",
        Flags::useFakeGoldenKodeeData, { copy(useFakeGoldenKodeeData = it) },
    ),
    FlagItem(
        "Use fake time (requires restart)",
        "Simulate a date and time in the middle of the conference. Useful for testing voting and feedback features which are only " +
            "available for sessions that already started. Fake time passes at 20x speed, so you'll see how the schedule changes and " +
            "receive reminder notifications much quicker. Fake time restarts from the same point on every app start.",
        Flags::useFakeTime, { copy(useFakeTime = it) },
    ),
    FlagItem(
        "Enable debug logging (requires restart)",
        "Store logs in memory for debugging purposes. Logs can be copied to clipboard.",
        Flags::debugLogging, { copy(debugLogging = it) },
    ),
)

@Composable
private fun DeveloperMenu(onLeave: () -> Unit) {
    val graph = LocalAppGraph.current
    val savedFlags = LocalFlags.current
    var flags by remember { mutableStateOf(savedFlags) }

    Div(Modifier.minHeight(100.vh).display(DisplayStyle.Flex).flexDirection(FlexDirection.Column).toAttrs()) {
        BackHeader("Developer Menu", SiteRoutes.ABOUT_APP)
        Div(Modifier.flexGrow(1).alignContent(AlignContent.Start).display(DisplayStyle.Grid).gap(12.px).padding(12.px).toAttrs()) {
            Text("Modifying any of these settings will move you from the production backend to the staging backend automatically.")
            flagItems.forEach { item -> SettingsItem(item.title, item.get(flags), { flags = item.set(flags, it) }, item.note) }
            val logs = graph.logger as? LogExporter
            Button(
                "Copy logs to clipboard", { logs?.getAllLogs()?.let { window.navigator.clipboard.writeText(it) } },
                Modifier.margin(leftRight = autoLength), primary = true, enabled = flags.debugLogging && logs != null,
            )
        }
        Row(
            Modifier.fillMaxWidth().position(Position.Sticky).bottom(0.px).gap(16.px).padding(16.px)
                .backgroundColor(Palette.MainBackground.value()).borderTop(1.px, LineStyle.Solid, Palette.StrokePale.value()),
        ) {
            Button("Reset all", {
                graph.flagsManager.resetFlags()
                onLeave()
            }, Modifier.flex(1, 1, 0.px))
            Button("Save changes", {
                graph.flagsManager.updateFlags(flags)
                onLeave()
            }, Modifier.flex(1, 1, 0.px), primary = true, enabled = flags != savedFlags)
        }
    }
}
