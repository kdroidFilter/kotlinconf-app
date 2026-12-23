package org.jetbrains.kotlinconf.site.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.JustifyContent
import com.varabyte.kobweb.compose.css.Overflow
import com.varabyte.kobweb.compose.foundation.layout.Box
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.graphics.Colors
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.toModifier
import kotlin.time.Duration.Companion.milliseconds
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.kotlinconf.screens.*
import org.jetbrains.kotlinconf.site.resources.Icons
import org.jetbrains.kotlinconf.site.resources.Strings
import org.jetbrains.kotlinconf.site.theme.*
import org.jetbrains.kotlinconf.ui.components.FilterItem
import org.jetbrains.kotlinconf.ui.components.FilterItemType

val FilterTagStyle = CssStyle(extraModifier = { RippleStyle.toModifier() }) {
    base {
        Modifier.padding(topBottom = 9.px, leftRight = 11.px).borderRadius(6.px)
            .border(1.px, LineStyle.Solid, Palette.PrimaryText.value())
            .backgroundColor(Palette.MainBackground.value()).color(Palette.PrimaryText.value())
            .transition(*Motion.Default.on("background-color", "border-color", "color"))
    }
    cssRule("[aria-checked=true]") {
        Modifier.backgroundColor(Brand.Primary).color(Brand.White).border { color(Colors.Transparent) }
    }
}

val FiltersStyle = CssStyle.base {
    Modifier.borderRadius(16.px).overflow(Overflow.Hidden).backgroundColor(Palette.TileBackground.value())
}

@Composable
fun Filters(
    tags: List<FilterItem>,
    expanded: Boolean,
    onExpand: (Boolean) -> Unit,
    onToggle: (FilterItem, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val count = tags.count { it.isSelected }
    Div(FiltersStyle.toModifier().then(modifier).toAttrs()) {
        PlainButton(
            onClick = { onExpand(!expanded) },
            Modifier.width(100.percent).minHeight(46.px).padding(topBottom = 11.px)
                .display(DisplayStyle.Flex).alignItems(AlignItems.Center).justifyContent(JustifyContent.Center)
                .ariaExpanded(expanded),
        ) {
            ActionContent(Strings.filterByTags, Icons.Up24, large = false, iconRotation = if (expanded) 0 else 180)
            AnimatedVisibility(
                visible = !expanded && count > 0,
                enter = Motion.MediumLow.on("opacity"),
                exit = Motion.MediumLow.on("opacity"),
                exitDuration = 300.milliseconds,
            ) {
                Box(
                    Modifier.size(24.px).margin(left = 8.px).borderRadius(50.percent)
                        .backgroundColor(Brand.Primary).color(Brand.White).ariaLabel(Strings.filterByTagsTagCount(count)),
                    contentAlignment = Alignment.Center,
                ) { Text(count.toString(), style = Text2Style, tag = "span") }
            }
        }
        AnimatedVisibility(
            visible = expanded,
            enter = Motion.Low.on("opacity"),
            exit = Motion.MediumLow.on("opacity", "grid-template-rows"),
            exitDuration = 460.milliseconds,
            expand = true,
            placeAtOnce = true,
        ) {
            Column(Modifier.gap(8.px).padding(12.px)) {
                FilterGroup(Strings.filterLabelCategory, tags.filter { it.type == FilterItemType.Category }, onToggle, exclusive = false)
                FilterGroup(Strings.filterLabelLevel, tags.filter { it.type == FilterItemType.Level }, onToggle, exclusive = true)
                FilterGroup(Strings.filterLabelSessionFormat, tags.filter { it.type == FilterItemType.Format }, onToggle, exclusive = true)
            }
        }
    }
}

@Composable
private fun FilterGroup(title: String, items: List<FilterItem>, onToggle: (FilterItem, Boolean) -> Unit, exclusive: Boolean) {
    Column(Modifier.gap(8.px)) {
        Text(title, Modifier.color(Palette.NoteText.value()), Text2Style, tag = "h2")
        Row(Modifier.flexWrap(FlexWrap.Wrap).gap(8.px).role(if (exclusive) "radiogroup" else "group").ariaLabel(title)) {
            items.forEach { item ->
                PlainButton(
                    onClick = { onToggle(item, !item.isSelected) },
                    FilterTagStyle.toModifier().role(if (exclusive) "radio" else "checkbox").ariaChecked(item.isSelected),
                ) { Text(item.value, tag = "span") }
            }
        }
    }
}
