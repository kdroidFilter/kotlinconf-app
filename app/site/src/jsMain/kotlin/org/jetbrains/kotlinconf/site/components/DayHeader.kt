package org.jetbrains.kotlinconf.site.components

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.AlignItems
import com.varabyte.kobweb.compose.css.FontWeight
import com.varabyte.kobweb.compose.css.TextAlign
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.attrsModifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.kotlinconf.screens.*
import org.jetbrains.kotlinconf.site.theme.*

val DayNumberStyle = CssStyle.base { textStyle(58, 70, FontWeight.Bold).textAlign(TextAlign.Center).minWidth(72.px) }
val DayTitleStyle = CssStyle.base { textStyle(22, 27, FontWeight.SemiBold) }

val DayHeaderStyle = CssStyle.base {
    Modifier
        .display(DisplayStyle.Flex).alignItems(AlignItems.Center).gap(16.px).width(100.percent)
        .padding(topBottom = 12.px, leftRight = 16.px)
        .backgroundImage(Brand.Gradient).color(Brand.White)
}

@Composable
fun DayHeader(month: String, day: String, line1: String, line2: String, modifier: Modifier = Modifier) {
    Div(DayHeaderStyle.toModifier().role("heading").attrsModifier { attr("aria-level", "2") }.then(modifier).toAttrs()) {
        // An empty line under the day answers to the month
        Column(Modifier.padding(bottom = 6.px).flexShrink(0), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(month, Modifier.opacity(0.6), Text2Style, tag = "span")
            Text(day, Modifier.margin(top = (-10).px), DayNumberStyle, tag = "span")
        }
        Div {
            Text(line1, style = DayTitleStyle, tag = "span")
            Text(line2, style = DayTitleStyle, tag = "span")
        }
    }
}
