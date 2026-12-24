package dev.partlore.app.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable data object LibraryHomeKey : NavKey

@Serializable data object SearchHomeKey : NavKey

@Serializable data object ToolsHomeKey : NavKey

@Serializable data object BenchHomeKey : NavKey

@Serializable data object SettingsKey : NavKey

@Serializable data class CategoryKey(val id: String) : NavKey

@Serializable data class PartKey(val id: String, val gotchas: Boolean = false) : NavKey

@Serializable data class PinoutKey(val partId: String, val pinId: String? = null) : NavKey

@Serializable data class LedResistorKey(val partId: String? = null) : NavKey

@Serializable data object DividerKey : NavKey

@Serializable data class CompareKey(val partId: String? = null) : NavKey
