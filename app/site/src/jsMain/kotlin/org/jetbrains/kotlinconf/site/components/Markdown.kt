package org.jetbrains.kotlinconf.site.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.varabyte.kobweb.compose.css.ListStyleType
import com.varabyte.kobweb.compose.css.OverflowWrap
import com.varabyte.kobweb.compose.css.TextDecorationLine
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.thenIf
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.GeneralKind
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.toModifier
import org.intellij.markdown.MarkdownElementTypes
import org.intellij.markdown.MarkdownTokenTypes
import org.intellij.markdown.ast.ASTNode
import org.intellij.markdown.ast.getTextInNode
import org.intellij.markdown.flavours.gfm.GFMFlavourDescriptor
import org.intellij.markdown.flavours.gfm.GFMTokenTypes
import org.intellij.markdown.parser.MarkdownParser
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.B
import org.jetbrains.compose.web.dom.Br
import org.jetbrains.compose.web.dom.Div
import org.jetbrains.compose.web.dom.Em
import org.jetbrains.compose.web.dom.Li
import org.jetbrains.compose.web.dom.Ol
import org.jetbrains.compose.web.dom.Ul
import org.jetbrains.compose.web.dom.Text as DomText
import org.jetbrains.kotlinconf.screens.*
import org.jetbrains.kotlinconf.site.navigation.SiteRoutes
import org.jetbrains.kotlinconf.site.theme.*

private val parser = MarkdownParser(GFMFlavourDescriptor())

/** Addresses the documents give to each other. */
private val documentRoutes = mapOf(
    "app-terms.md" to SiteRoutes.APP_TERMS,
    "app-privacy-notice.md" to SiteRoutes.APP_PRIVACY_NOTICE,
    "code-of-conduct.md" to SiteRoutes.CODE_OF_CONDUCT,
    "visitors-privacy-notice.md" to SiteRoutes.VISITOR_PRIVACY_NOTICE,
)

val MarkdownLinkStyle = CssStyle.base {
    Modifier.display(DisplayStyle.Inline).color(Palette.PrimaryText.value()).textDecorationLine(TextDecorationLine.Underline)
}

@Composable
fun MarkdownView(text: String, modifier: Modifier = Modifier) {
    val root = remember(text) { parser.buildMarkdownTreeFromString(text) }
    Div(Modifier.color(Palette.LongText.value()).overflowWrap(OverflowWrap.BreakWord).then(modifier).toAttrs()) {
        Blocks(root.children, text)
    }
}

/** The space above each node, the ends of lines being nodes too: two paragraphs are three spaces apart. */
private val NodeSpace = 6.px

@Composable
private fun Blocks(nodes: List<ASTNode>, text: String) {
    var lineEnds = 0
    nodes.forEach { node ->
        if (node.type == MarkdownTokenTypes.EOL) {
            lineEnds++
        } else {
            Block(node, text, Modifier.padding(top = NodeSpace * (lineEnds + 1)))
            lineEnds = 0
        }
    }
    if (lineEnds > 0) Div(Modifier.height(NodeSpace * lineEnds).toAttrs())
}

@Composable
private fun Block(node: ASTNode, text: String, modifier: Modifier = Modifier) {
    when (node.type) {
        MarkdownElementTypes.ATX_1 -> Heading(node, text, H1Style, "h2", modifier)
        MarkdownElementTypes.ATX_2 -> Heading(node, text, H2Style, "h2", modifier)
        MarkdownElementTypes.ATX_3 -> Heading(node, text, H3Style, "h3", modifier)
        MarkdownElementTypes.ATX_4, MarkdownElementTypes.ATX_5, MarkdownElementTypes.ATX_6 -> Heading(node, text, H4Style, "h4", modifier)
        MarkdownElementTypes.PARAGRAPH -> Text(Text1Style, modifier, "p") { Inline(node.children, text) }
        MarkdownElementTypes.UNORDERED_LIST, MarkdownElementTypes.ORDERED_LIST -> Div(modifier.toAttrs()) { ItemList(node, text) }
        else -> Div(modifier.toAttrs()) { Blocks(node.children, text) }
    }
}

@Composable
private fun Heading(node: ASTNode, text: String, style: CssStyle<GeneralKind>, tag: String, modifier: Modifier) {
    val content = node.children.find { it.type == MarkdownTokenTypes.ATX_CONTENT } ?: return
    Text(style, modifier, tag) { Inline(content.children.dropWhile { it.type == MarkdownTokenTypes.WHITE_SPACE }, text) }
}

val MarkdownListStyle = CssStyle.base {
    Modifier.margin(0.px).padding(topBottom = 4.px, leftRight = 0.px).listStyle(ListStyleType.None)
}

@Composable
private fun ItemList(node: ASTNode, text: String, depth: Int = 0) {
    val ordered = node.type == MarkdownElementTypes.ORDERED_LIST
    val attrs = MarkdownListStyle.toModifier().thenIf(depth > 0) { Modifier.margin(left = 8.px * depth) }
    val items: @Composable () -> Unit = {
        node.children.filter { it.type == MarkdownElementTypes.LIST_ITEM }.forEachIndexed { index, item ->
            Li(Modifier.display(DisplayStyle.Flex).padding(topBottom = 4.px).toAttrs()) {
                Text(if (ordered) "${index + 1}. " else "\u2022 ", Modifier.preserveLines().flexShrink(0).ariaHidden(), tag = "span")
                Div(Modifier.flexGrow(1).minWidth(0.px).toAttrs()) {
                    item.children.forEach {
                        when (it.type) {
                            MarkdownElementTypes.UNORDERED_LIST, MarkdownElementTypes.ORDERED_LIST -> ItemList(it, text, depth + 1)
                            MarkdownElementTypes.PARAGRAPH -> Block(it, text)
                        }
                    }
                }
            }
        }
    }
    if (ordered) Ol(attrs.toAttrs()) { items() } else Ul(attrs.toAttrs()) { items() }
}

@Composable
private fun Inline(nodes: List<ASTNode>, text: String) {
    nodes.forEach { node ->
        when (node.type) {
            MarkdownElementTypes.STRONG -> B { Inline(node.children.filter { it.type != MarkdownTokenTypes.EMPH }, text) }
            MarkdownElementTypes.EMPH -> Em { Inline(node.children.filter { it.type != MarkdownTokenTypes.EMPH }, text) }
            MarkdownElementTypes.INLINE_LINK -> {
                val label = node.children.first { it.type == MarkdownElementTypes.LINK_TEXT }.children.drop(1).dropLast(1)
                val target = node.children.find { it.type == MarkdownElementTypes.LINK_DESTINATION }?.textIn(text).orEmpty()
                Link(target) { Inline(label, text) }
            }
            GFMTokenTypes.GFM_AUTOLINK -> node.textIn(text).let { url ->
                Link(if ("://" in url) url else "https://$url") { DomText(url) }
            }
            MarkdownTokenTypes.HARD_LINE_BREAK -> Br()
            else -> if (node.children.isEmpty()) DomText(node.textIn(text).unescaped()) else Inline(node.children, text)
        }
    }
}

@Composable
private fun Link(target: String, label: @Composable () -> Unit) {
    val route = documentRoutes[target]
    if (route != null) {
        SiteLink(route, MarkdownLinkStyle.toModifier()) { label() }
    } else {
        ExternalLink(target, MarkdownLinkStyle.toModifier()) { label() }
    }
}

private fun ASTNode.textIn(text: String) = getTextInNode(text).toString()

private val escape = Regex("""\\([!-/:-@\[-`{-~])""")
private fun String.unescaped() = replace(escape, "$1")
