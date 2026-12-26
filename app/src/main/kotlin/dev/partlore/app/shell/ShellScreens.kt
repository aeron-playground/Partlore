package dev.partlore.app.shell

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavKey
import dev.partlore.app.navigation.CategoryKey
import dev.partlore.app.navigation.CompareKey
import dev.partlore.app.navigation.LedResistorKey
import dev.partlore.app.navigation.PartKey
import dev.partlore.app.navigation.PinoutKey
import dev.partlore.app.navigation.SettingsKey
import dev.partlore.app.navigation.Tab
import dev.partlore.app.navigation.TabsState

/** What a page may ask the shell to do. Pages never see navigation keys (ADR 0008). */
class ShellNav(private val tabs: TabsState) {
    fun back() {
        tabs.back()
    }

    fun openCategory(id: String) = tabs.navigate(CategoryKey(id))

    /** Opens a part. onTop keeps every page below, even one with the same part: Compare stays under it. */
    fun openPart(id: String, onTop: Boolean = false) =
        tabs.navigate(PartKey(id, depth = if (onTop) tabs.currentStack.size else null))

    fun openSearch() = tabs.select(Tab.Search)

    /** Opens the pinout, with [pinId] selected when given. */
    fun openPinout(partId: String, pinId: String?) = tabs.navigate(PinoutKey(partId, pinId))

    fun openGotchas(partId: String) = tabs.navigate(PartKey(partId, gotchas = true))

    /** Opens the LED calculator, with the supply from [partId] when given. */
    fun openLedResistor(partId: String?) = tabs.navigate(LedResistorKey(partId))

    /** Opens a Tools page that takes no arguments, like the divider or the picker. */
    fun openTool(key: NavKey) = tabs.navigate(key)

    /** Opens Compare, with [partId] already in when given. */
    fun openCompare(partId: String?) = tabs.navigate(CompareKey(partId))

    fun openSettings() = tabs.navigate(SettingsKey)
}

/** The pages the shell shows. The app passes the real routes; tests pass stand-ins. */
class ShellScreens(
    val library: LibraryScreens,
    val part: @Composable (id: String, openGotchas: Boolean, nav: ShellNav) -> Unit,
    val pinout: @Composable (partId: String, pinId: String?, nav: ShellNav) -> Unit,
    val search: @Composable (nav: ShellNav) -> Unit,
    val bench: BenchScreens,
    val tools: ToolsScreens,
)

/** The Library tab's own pages. Parts and pinouts open from every tab, so they stay top level. */
class LibraryScreens(
    val home: @Composable (nav: ShellNav) -> Unit,
    val category: @Composable (id: String, nav: ShellNav) -> Unit,
)

/** The Tools tab's pages. */
class ToolsScreens(
    val home: @Composable (nav: ShellNav) -> Unit,
    val ledResistor: @Composable (partId: String?, nav: ShellNav) -> Unit,
    val divider: @Composable (nav: ShellNav) -> Unit,
    val compare: @Composable (partId: String?, nav: ShellNav) -> Unit,
    val picker: @Composable (nav: ShellNav) -> Unit,
    val glossary: @Composable (nav: ShellNav) -> Unit,
)

/** The Bench tab's pages. Settings opens from the Bench tab. */
class BenchScreens(val home: @Composable (nav: ShellNav) -> Unit, val settings: @Composable (nav: ShellNav) -> Unit)
