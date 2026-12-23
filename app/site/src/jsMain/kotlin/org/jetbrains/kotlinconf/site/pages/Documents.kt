package org.jetbrains.kotlinconf.site.pages

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.varabyte.kobweb.compose.css.autoLength
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.core.Page
import org.jetbrains.compose.web.css.*
import org.jetbrains.kotlinconf.screens.*
import org.jetbrains.kotlinconf.site.components.*
import org.jetbrains.kotlinconf.site.navigation.SiteRoutes
import org.jetbrains.kotlinconf.site.navigation.pageViewModel
import org.jetbrains.kotlinconf.site.resources.Strings
import org.jetbrains.kotlinconf.site.theme.*

@Page("/code-of-conduct")
@Composable
fun CodeOfConductPage() = DocumentPage("code-of-conduct", Strings.codeOfConduct, Strings.codeOfConduct, SiteRoutes.INFO) {
    LocalImage("kodee_code_of_conduct.svg", Modifier.maxWidth(100.percent).margin(leftRight = autoLength, bottom = 12.px))
}

@Page("/app-privacy-notice")
@Composable
fun AppPrivacyNoticePage() =
    DocumentPage("app-privacy-notice", Strings.appPrivacyNoticeTitle, Strings.appPrivacyNoticeHeader, SiteRoutes.ABOUT_APP)

@Page("/app-terms")
@Composable
fun AppTermsPage() = DocumentPage("app-terms", Strings.appTerms, Strings.appTermsHeader, SiteRoutes.ABOUT_APP)

@Page("/privacy-notice")
@Composable
fun VisitorPrivacyNoticePage() = DocumentPage(
    "visitors-privacy-notice", Strings.privacyNoticeForVisitors, Strings.privacyNoticeForVisitorsTitle, SiteRoutes.ABOUT_CONFERENCE,
)

@Page("/terms")
@Composable
fun VisitorTermsPage() =
    DocumentPage("visitors-terms", Strings.generalTerms, Strings.visitorsTermsTitle, SiteRoutes.ABOUT_CONFERENCE)

@Composable
private fun DocumentPage(name: String, title: String, header: String, parent: String, end: @Composable () -> Unit = {}) {
    val viewModel = pageViewModel<DocumentsViewModel, DocumentsViewModel.Factory>(name) { create("documents/$name.md") }
    val state by viewModel.state.collectAsState()
    SimplePage(title, parent) {
        Text(header, Modifier.margin(top = 24.px, bottom = 12.px), H1Style, "h2")
        ErrorLoadingContent(state, Strings.documentErrorNoData, viewModel::refresh) {
            MarkdownView(it, Modifier.padding(topBottom = 12.px))
            end()
        }
    }
}
