package org.jetbrains.kotlinconf.site.pages

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.BoxShadow
import com.varabyte.kobweb.compose.css.Overflow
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
import org.jetbrains.kotlinconf.flags.LocalFlags
import org.jetbrains.kotlinconf.screens.*
import org.jetbrains.kotlinconf.site.components.*
import org.jetbrains.kotlinconf.site.navigation.SiteRoutes
import org.jetbrains.kotlinconf.site.navigation.pageViewModel
import org.jetbrains.kotlinconf.site.resources.Strings
import org.jetbrains.kotlinconf.site.theme.*
import org.jetbrains.kotlinconf.Theme

@Page("/settings")
@Composable
fun SettingsPage() {
    val viewModel = pageViewModel<SettingsViewModel>()
    val theme by viewModel.theme.collectAsState()
    val notifications by viewModel.notificationSettings.collectAsState()

    SimplePage(Strings.settingsTitle, SiteRoutes.INFO) {
        SectionHeading(Strings.settingsThemeTitle)
        Row(Modifier.gap(8.px).margin(bottom = 24.px).role("radiogroup").ariaLabel(Strings.settingsThemeTitle)) {
            ThemeChoice(Theme.SYSTEM, Strings.settingsThemeSystem, theme, viewModel::setTheme)
            ThemeChoice(Theme.DARK, Strings.settingsThemeDark, theme, viewModel::setTheme)
            ThemeChoice(Theme.LIGHT, Strings.settingsThemeLight, theme, viewModel::setTheme)
        }
        val settings = notifications
        if (LocalFlags.current.supportsNotifications && settings != null) {
            SectionHeading(Strings.settingsNotificationsTitle)
            NotificationSettingsItems(settings, viewModel::setNotificationSettings)
        }
    }
}

@Composable
private fun SectionHeading(text: String) = Text(text, Modifier.margin(top = 16.px, bottom = 12.px), H2Style, "h2")

val ThemeChoiceStyle = CssStyle {
    base {
        Modifier.display(DisplayStyle.Flex).flexDirection(FlexDirection.Column).alignItems(AlignItems.Center)
            .flex(1, 1, 0.px).gap(8.px)
    }
    cssRule("[aria-checked=true] > .theme-picture") {
        Modifier.boxShadow(BoxShadow.of(0.px, 0.px, 0.px, 2.px, Brand.Primary, inset = true))
    }
}
val ThemePictureStyle = CssStyle.base {
    Modifier.width(100.percent).maxWidth(124.px).padding(6.px).borderRadius(20.px)
}

@Composable
private fun ThemeChoice(theme: Theme, label: String, selected: Theme, onSelect: (Theme) -> Unit) {
    PlainButton(
        onClick = { onSelect(theme) },
        ThemeChoiceStyle.toModifier().role("radio").ariaChecked(theme == selected),
    ) {
        Div(ThemePictureStyle.toModifier().toAttrs()) {
            Div(Modifier.position(Position.Relative).borderRadius(16.px).overflow(Overflow.Hidden).aspectRatio(1).toAttrs()) {
                LocalImage("theme_${theme.name.lowercase()}.svg", Modifier.size(100.percent))
                Div(Modifier.position(Position.Absolute).inset(0.px).borderRadius(16.px)
                    .border(2.px, LineStyle.Solid, Palette.StrokePale.value()).toAttrs())
            }
        }
        Text(label, style = Text2Style, tag = "span")
    }
}
