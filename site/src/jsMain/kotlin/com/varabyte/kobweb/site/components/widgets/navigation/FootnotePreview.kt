package com.varabyte.kobweb.site.components.widgets.navigation

import androidx.compose.runtime.*
import com.varabyte.kobweb.browser.dom.ElementTarget
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.graphics.Colors
import com.varabyte.kobweb.compose.ui.modifiers.*
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.silk.components.overlay.KeepPopupOpenStrategy
import com.varabyte.kobweb.silk.components.overlay.Popover
import com.varabyte.kobweb.silk.components.overlay.onFocus
import com.varabyte.kobweb.silk.components.overlay.onHover
import com.varabyte.kobweb.silk.components.overlay.plus
import com.varabyte.kobweb.silk.style.extendedBy
import com.varabyte.kobweb.silk.style.toModifier
import com.varabyte.kobweb.silk.style.vars.color.BorderColorVar
import com.varabyte.kobweb.silk.theme.colors.palette.background
import com.varabyte.kobweb.silk.theme.colors.palette.toPalette
import com.varabyte.kobweb.site.components.layouts.ArticleContentStyle
import com.varabyte.kobweb.site.components.style.SiteTextSize
import com.varabyte.kobweb.site.components.style.siteText
import kotlinx.browser.document
import org.jetbrains.compose.web.css.*
import org.jetbrains.compose.web.dom.Div
import org.w3c.dom.Element
import org.w3c.dom.HTMLAnchorElement
import org.w3c.dom.asList

// Popups render outside the article, so they need its content styles applied again
val FootnotePreviewStyle = ArticleContentStyle.extendedBy {
    base {
        Modifier
            .padding(topBottom = 0.5.cssRem, leftRight = 0.75.cssRem)
            .border(1.px, LineStyle.Solid, BorderColorVar.value())
            .borderRadius(0.5.cssRem)
            .backgroundColor(colorMode.toPalette().background)
            .boxShadow(offsetY = 2.px, blurRadius = 8.px, color = Colors.Black.copyf(alpha = 0.2f))
            // Matches the footnotes section at the end of the article
            .fontSize(90.percent)
    }
    // Otherwise paragraph margins would add to the padding at the preview's edges
    cssRule(" > :first-child") {
        Modifier.margin(top = 0.px)
    }
    cssRule(" > :last-child") {
        Modifier.margin(bottom = 0.px)
    }
}

/**
 * A popover that previews a Markdown footnote when hovering over a reference to it.
 *
 * This saves readers from needing to jump to the end of the page and back again, which would interrupt their reading.
 *
 * The footnote's content is copied from its definition at the end of the page, so it doesn't need to be generated
 * twice.
 */
@Composable
fun FootnotePreview(reference: HTMLAnchorElement) {
    val definition = remember(reference) { document.getElementById(reference.hash.removePrefix("#")) } ?: return
    Popover(
        ElementTarget.of(reference),
        Modifier
            .maxWidth(30.cssRem)
            // Popups render outside the article, so they don't inherit its text styles
            .siteText(SiteTextSize.NORMAL),
        // Lets readers move into the preview to use links inside it. The delay gives them time to cross the gap.
        hideDelayMs = 300,
        keepOpenStrategy = remember { KeepPopupOpenStrategy.onHover() + KeepPopupOpenStrategy.onFocus() },
    ) {
        Div(FootnotePreviewStyle.toModifier().toAttrs {
            ref { element ->
                element.append(*definition.cloneWithoutBackReferences().childNodes.asList().toTypedArray())
                onDispose { }
            }
        })
    }
}

/** Clone a footnote definition, minus the links that jump back to its references in the page. */
private fun Element.cloneWithoutBackReferences(): Element {
    val clone = cloneNode(deep = true) as Element
    clone.querySelectorAll("a.footnote-backref").asList().forEach { (it as Element).remove() }
    // A back link may have been the only thing in its paragraph
    clone.querySelectorAll("p").asList().map { it as Element }
        .filter { p -> p.childElementCount == 0 && p.textContent.isNullOrBlank() }
        .forEach { it.remove() }
    return clone
}
