package org.jetbrains.kotlinconf.site.components

import com.varabyte.kobweb.browser.uri.encodeURIComponent
import com.varabyte.kobweb.compose.ui.modifiers.*
import org.jetbrains.compose.web.css.*
import org.jetbrains.kotlinconf.screens.*
import org.jetbrains.kotlinconf.site.theme.*

/** The way to the venue, in the maps of the visitor. */
fun venueUrl(address: String) = "https://www.google.com/maps/search/?api=1&query=${encodeURIComponent(address)}"
