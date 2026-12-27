package dev.partlore.app.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable data object LibraryHomeKey : NavKey

/** A new [visit] is a new, empty search page. */
@Serializable data class SearchHomeKey(val visit: Int = 0) : NavKey

@Serializable data object ToolsHomeKey : NavKey

@Serializable data object BenchHomeKey : NavKey

@Serializable data object SettingsKey : NavKey

@Serializable data class CategoryKey(val id: String) : NavKey

// depth is set by openPart(onTop = true), so the key never matches the same part further down.
@Serializable data class PartKey(val id: String, val gotchas: Boolean = false, val depth: Int? = null) : NavKey

@Serializable data class PinoutKey(val partId: String, val pinId: String? = null) : NavKey

@Serializable data class LedResistorKey(val partId: String? = null) : NavKey

@Serializable data object DividerKey : NavKey

@Serializable data class CompareKey(val partId: String? = null) : NavKey

@Serializable data object PickerKey : NavKey

@Serializable data object GlossaryKey : NavKey
