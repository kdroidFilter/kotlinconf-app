package org.jetbrains.kotlinconf.ui.components

enum class FilterItemType {
    Category, Level, Format,
}

data class FilterItem(
    val type: FilterItemType,
    val value: String,
    val isSelected: Boolean,
)
