package org.jetbrains.kotlinconf.screens.licenses

/** The list of open source libraries written by the AboutLibraries plugin, which each app bundles its own way. */
interface LibraryDefinitions {
    suspend fun readJson(): String
}
