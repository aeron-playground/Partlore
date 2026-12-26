package dev.partlore.app

import dev.partlore.app.navigation.DividerKey
import dev.partlore.app.navigation.GlossaryKey
import dev.partlore.app.navigation.PickerKey
import dev.partlore.app.shell.BenchScreens
import dev.partlore.app.shell.LibraryScreens
import dev.partlore.app.shell.ShellScreens
import dev.partlore.app.shell.ToolsScreens
import dev.partlore.feature.bench.BenchHomeRoute
import dev.partlore.feature.calculators.DividerRoute
import dev.partlore.feature.calculators.LedResistorRoute
import dev.partlore.feature.calculators.ToolsHomeRoute
import dev.partlore.feature.compare.CompareRoute
import dev.partlore.feature.glossary.GlossaryRoute
import dev.partlore.feature.library.CategoryRoute
import dev.partlore.feature.library.LibraryHomeRoute
import dev.partlore.feature.part.PartRoute
import dev.partlore.feature.picker.PickerRoute
import dev.partlore.feature.pinout.PinoutRoute
import dev.partlore.feature.search.SearchActions
import dev.partlore.feature.search.SearchRoute
import dev.partlore.feature.settings.SettingsRoute

/** The real pages, each with its ViewModel from Koin. */
internal fun appScreens(versionName: String): ShellScreens = ShellScreens(
    library =
    LibraryScreens(
        home = { nav -> LibraryHomeRoute(nav::openCategory, nav::openPart, nav::openSearch, appVersion = versionName) },
        category = { id, nav -> CategoryRoute(id, nav::back, nav::openPart, appVersion = versionName) },
    ),
    part = { id, openGotchas, nav ->
        PartRoute(
            id,
            nav::back,
            nav::openPart,
            appVersion = versionName,
            onOpenPinout = { nav.openPinout(it, null) },
            openGotchas = openGotchas,
            onOpenLedResistor = nav::openLedResistor,
            onOpenCompare = nav::openCompare,
        )
    },
    pinout = { id, pin, nav -> PinoutRoute(id, nav::back, appVersion = versionName, pinId = pin) },
    search = { nav ->
        SearchRoute(SearchActions(nav::openPart, nav::openPinout, nav::openGotchas), appVersion = versionName)
    },
    bench =
    BenchScreens(
        home = { nav -> BenchHomeRoute(nav::openPart, nav::openSettings, appVersion = versionName) },
        settings = { nav -> SettingsRoute(versionName = versionName, onBack = nav::back) },
    ),
    tools =
    ToolsScreens(
        home = { nav ->
            ToolsHomeRoute(
                onOpenLedResistor = { nav.openLedResistor(null) },
                onOpenDivider = { nav.openTool(DividerKey) },
                onOpenCompare = { nav.openCompare(null) },
                onOpenPicker = { nav.openTool(PickerKey) },
                onOpenGlossary = { nav.openTool(GlossaryKey) },
            )
        },
        ledResistor = { partId, nav -> LedResistorRoute(partId, nav::back) },
        divider = { nav -> DividerRoute(nav::back) },
        compare = { partId, nav ->
            CompareRoute(partId, onBack = nav::back, onOpenPart = { nav.openPart(it, onTop = true) })
        },
        picker = { nav -> PickerRoute(onClose = nav::back, onOpenPart = { nav.openPart(it) }) },
        glossary = { nav -> GlossaryRoute(onClose = nav::back) },
    ),
)
