package org.jetbrains.kotlinconf.site.components

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.thenIf
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.selectors.after
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.css.Color
import org.jetbrains.compose.web.dom.Span
import org.jetbrains.kotlinconf.NotificationSettings
import org.jetbrains.kotlinconf.screens.*
import org.jetbrains.kotlinconf.site.resources.Strings
import org.jetbrains.kotlinconf.site.theme.*

val SettingsItemStyle = CssStyle.base(extraModifier = { RippleStyle.toModifier() }) {
    Modifier.display(DisplayStyle.Flex).alignItems(AlignItems.Center).gap(12.px).width(100.percent)
        .padding(16.px).borderRadius(16.px).backgroundColor(Palette.TileBackground.value())
}

@Composable
fun SettingsItem(title: String, enabled: Boolean, onToggle: (Boolean) -> Unit, note: String? = null) {
    PlainButton(
        onClick = { onToggle(!enabled) },
        SettingsItemStyle.toModifier().role("switch").ariaChecked(enabled).ariaLabel(title),
    ) {
        Column(Modifier.gap(4.px).flex(1, 1, 0.px)) {
            Text(title, style = H3Style, tag = "span")
            if (note != null) Text(note, Modifier.color(Palette.SecondaryText.value()), Text2Style, tag = "span")
        }
        Span(ToggleStyle.toModifier().thenIf(enabled) { Modifier.classNames("on") }.toAttrs())
    }
}

/** The track, and its thumb: a ring a little larger than it. */
val ToggleStyle = CssStyle {
    base {
        Modifier.display(DisplayStyle.Block).position(Position.Relative).flexShrink(0)
            .width(28.px).height(16.px).margin(topBottom = 1.px).borderRadius(8.px)
            .backgroundColor(Palette.ToggleOff.value()).color(Palette.ToggleOff.value())
            .transition(*Motion.Default.on("background-color", "color"))
    }
    cssRule(".on") { Modifier.backgroundColor(Palette.ToggleOn.value()).color(Palette.ToggleOn.value()) }
    after {
        Modifier.content("").position(Position.Absolute).size(18.px).top((-1).px).left((-2).px).borderRadius(50.percent)
            .border(2.px, LineStyle.Solid, Color.currentColor).backgroundColor(Palette.MainBackground.value())
            .transition(*Motion.Default.on("translate"))
    }
    cssRule(".on::after") { Modifier.translateX(14.px) }
}

@Composable
fun NotificationSettingsItems(settings: NotificationSettings, onChange: (NotificationSettings) -> Unit) {
    Column(Modifier.gap(8.px)) {
        SettingsItem(
            Strings.notificationsSessionRemindersTitle, settings.sessionReminders,
            onToggle = { onChange(settings.copy(sessionReminders = it)) }, Strings.notificationsSessionRemindersDescription,
        )
        SettingsItem(
            Strings.notificationsScheduleUpdateTitle, settings.scheduleUpdates,
            onToggle = { onChange(settings.copy(scheduleUpdates = it)) }, Strings.notificationsScheduleUpdateDescription,
        )
    }
}
