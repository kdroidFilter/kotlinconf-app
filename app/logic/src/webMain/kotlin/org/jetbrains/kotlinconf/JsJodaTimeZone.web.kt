@file:OptIn(ExperimentalStdlibApi::class)

package org.jetbrains.kotlinconf

import kotlin.js.JsModule

// The ten years around now: a tenth of the whole database
@JsModule("@js-joda/timezone/dist/js-joda-timezone-10-year-range.js")
external object JsJodaTimeZoneModule

// Read at startup, or the module is left out as unused and no zone is known
@Suppress("unused")
@EagerInitialization
private val jsJodaTz = JsJodaTimeZoneModule
