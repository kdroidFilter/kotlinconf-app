package org.jetbrains.kotlinconf.screens.licenses

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import org.jetbrains.kotlinconf.generated.resources.Res

@ContributesBinding(AppScope::class)
class ResourceLibraryDefinitions : LibraryDefinitions {
    override suspend fun readJson(): String = Res.readBytes("files/aboutlibraries.json").decodeToString()
}
