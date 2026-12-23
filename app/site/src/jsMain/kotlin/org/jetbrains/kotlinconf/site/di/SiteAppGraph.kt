package org.jetbrains.kotlinconf.site.di

import androidx.compose.runtime.staticCompositionLocalOf
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.createGraphFactory
import kotlinx.browser.window
import org.jetbrains.kotlinconf.di.AppGraph
import org.jetbrains.kotlinconf.flags.Flags
import org.jetbrains.kotlinconf.initApp
import org.jetbrains.kotlinconf.utils.Logger

@DependencyGraph(AppScope::class)
interface SiteAppGraph : AppGraph {
    @DependencyGraph.Factory
    interface Factory {
        fun create(@Provides platformFlags: Flags): SiteAppGraph
    }
}

val LocalAppGraph = staticCompositionLocalOf<AppGraph> { error("No AppGraph provided") }

/** The graph, created at its first use. */
val siteAppGraph: AppGraph by lazy {
    val supportsNotifications = window.asDynamic().supportsNotifications as? Boolean ?: false
    createGraphFactory<SiteAppGraph.Factory>()
        .create(Flags(supportsNotifications = supportsNotifications))
        .also { initApp(it, ConsoleLogger) }
}

private object ConsoleLogger : Logger {
    override fun log(tag: String, lazyMessage: () -> String) = println("[$tag] ${lazyMessage()}")
}
