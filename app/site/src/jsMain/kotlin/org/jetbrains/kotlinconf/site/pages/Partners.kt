package org.jetbrains.kotlinconf.site.pages

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.thenIf
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.core.Page
import com.varabyte.kobweb.core.PageContext
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.toModifier
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Section
import org.jetbrains.kotlinconf.PartnerId
import org.jetbrains.kotlinconf.screens.*
import org.jetbrains.kotlinconf.site.components.*
import org.jetbrains.kotlinconf.site.navigation.SiteRoutes
import org.jetbrains.kotlinconf.site.navigation.pageViewModel
import org.jetbrains.kotlinconf.site.resources.Strings
import org.jetbrains.kotlinconf.site.theme.*

@Page("/partners")
@Composable
fun PartnersPage() {
    val viewModel = pageViewModel<PartnersViewModel>()
    val groups by viewModel.partnerGroups.collectAsState()
    val dark = isDarkTheme()

    DocumentTitle(Strings.partnersTitle)
    BackHeader(Strings.partnersTitle, SiteRoutes.INFO)
    AnimatedContent(groups.isNotEmpty()) { hasPartners ->
        if (!hasPartners) {
            MajorError(Strings.partnersError)
        } else {
            Div(Modifier.padding(12.px).toAttrs()) {
                groups.forEachIndexed { index, group ->
                    Section(Modifier.display(DisplayStyle.Grid).gap(16.px).thenIf(index > 0) { Modifier.margin(top = 16.px) }.toAttrs()) {
                        Text(H1Style, PartnerLevelStyle.toModifier(), "h2") { HighlightedText(group.level, emptyList()) }
                        group.partners.forEach { partner ->
                            SiteLink(SiteRoutes.partner(partner.id), PartnerCardStyle.toModifier()) {
                                NetworkImage(
                                    if (dark) partner.logoUrlDark else partner.logoUrlLight,
                                    Modifier.size(100.percent).minHeight(0.px), partner.name,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** The level stays under the header while its partners pass. */
val PartnerLevelStyle = CssStyle.base {
    Modifier.position(Position.Sticky).top(HeaderHeight + 1.px).zIndex(1)
        .padding(topBottom = 12.px).backgroundColor(Palette.MainBackground.value())
}
val PartnerCardStyle = CssStyle.base(extraModifier = { RippleStyle.toModifier() }) {
    Modifier.height(180.px).padding(36.px).borderRadius(16.px).backgroundColor(Palette.TileBackground.value())
}

@Page("/partners/{id}")
@Composable
fun PartnerPage(ctx: PageContext) {
    val id = PartnerId(ctx.route.params.getValue("id"))
    val viewModel = pageViewModel<PartnerDetailViewModel, PartnerDetailViewModel.Factory>(id.id) { create(id) }
    val state by viewModel.partner.collectAsState()

    SimplePage(Strings.partnerDetailTitle, SiteRoutes.PARTNERS) {
        ErrorLoadingContent(state, Strings.partnersError) { partner ->
            NetworkImage(
                if (isDarkTheme()) partner.logoUrlDark else partner.logoUrlLight,
                Modifier.width(100.percent).height(180.px).padding(topBottom = 16.px, leftRight = 32.px), partner.name,
            )
            Text(partner.name, Modifier.margin(topBottom = 16.px).margin(bottom = 8.px), H1Style, "h2")
            Text(partner.description, Modifier.color(Palette.LongText.value()).preserveLines().margin(bottom = 16.px))
        }
    }
}
