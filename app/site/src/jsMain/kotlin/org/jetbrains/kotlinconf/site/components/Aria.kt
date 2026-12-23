package org.jetbrains.kotlinconf.site.components

import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.attrsModifier

// The ARIA attributes Kobweb has no modifier for

fun Modifier.ariaPressed(value: Boolean) = aria("pressed", value)
fun Modifier.ariaSelected(value: Boolean) = aria("selected", value)
fun Modifier.ariaChecked(value: Boolean) = aria("checked", value)
fun Modifier.ariaExpanded(value: Boolean) = aria("expanded", value)
fun Modifier.ariaControls(id: String) = aria("controls", id)
fun Modifier.ariaCurrent(value: String) = aria("current", value)

private fun Modifier.aria(name: String, value: Any) = attrsModifier { attr("aria-$name", value.toString()) }
