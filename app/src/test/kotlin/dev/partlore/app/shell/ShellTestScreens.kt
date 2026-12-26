package dev.partlore.app.shell

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import dev.partlore.app.navigation.DividerKey
import dev.partlore.app.navigation.GlossaryKey
import dev.partlore.app.navigation.PickerKey
import dev.partlore.core.designsystem.components.PlButton
import dev.partlore.core.model.ContentResult
import dev.partlore.core.testing.SampleContent
import dev.partlore.feature.bench.BenchHomeScreen
import dev.partlore.feature.bench.BenchState
import dev.partlore.feature.library.CategoryScreen
import dev.partlore.feature.library.CategoryState
import dev.partlore.feature.library.LibraryHomeScreen
import dev.partlore.feature.part.PartScreen
import dev.partlore.feature.pinout.PinoutScreen

/** Stand-in pages that say which page is open and offer a button to move on. */
internal fun fakeScreens(settings: @Composable (ShellNav) -> Unit = { Text("Settings page") }) = ShellScreens(
    library = LibraryScreens(
        home = { nav -> PlButton("Open boards", onClick = { nav.openCategory("boards") }) },
        category = { id, nav ->
            Column {
                Text("Category $id")
                PlButton("Open the dev board", onClick = { nav.openPart("example/devboard-v1") })
            }
        },
    ),
    part = { id, openGotchas, nav ->
        Column {
            Text("Part $id" + if (openGotchas) " at its gotchas" else "")
            PlButton("Go back", onClick = nav::back)
            PlButton("Open pinout", onClick = { nav.openPinout(id, null) })
            PlButton("Compare this part", onClick = { nav.openCompare(id) })
        }
    },
    pinout = { id, pin, nav ->
        Column {
            Text("Pinout $id" + pin?.let { " on $it" }.orEmpty())
            PlButton("Close pinout", onClick = nav::back)
        }
    },
    search = { nav ->
        Column {
            Text("Search page")
            PlButton("Open a found pin", onClick = { nav.openPinout("example/devboard-v1", "io21") })
            PlButton("Open a found gotcha", onClick = { nav.openGotchas("example/devboard-v1") })
        }
    },
    bench = BenchScreens(
        home = { nav ->
            BenchHomeScreen(ContentResult.Ok(BenchState(emptyList(), emptyList())), nav::openPart, nav::openSettings)
        },
        settings = settings,
    ),
    tools = fakeTools(),
)

/** The real screens with sample content, for screenshots. */
internal fun sampleScreens() = ShellScreens(
    library = LibraryScreens(
        home = { nav ->
            LibraryHomeScreen(
                ContentResult.Ok(SampleContent.library),
                nav::openCategory,
                nav::openPart,
                nav::openSearch,
            )
        },
        category = { _, nav ->
            CategoryScreen(ContentResult.Ok(CategoryState(SampleContent.boards)), nav::back, nav::openPart, onAction = {
            })
        },
    ),
    part = { _, _, nav ->
        PartScreen(ContentResult.Ok(SampleContent.devBoard), nav::back, nav::openPart, onOpenPinout = {
            nav.openPinout(it, null)
        })
    },
    pinout = { _, _, nav -> PinoutScreen(ContentResult.NotFound, onBack = nav::back, onAction = {}) },
    search = {},
    bench = BenchScreens(
        home = { nav ->
            val bench = BenchState(saved = listOf(SampleContent.devCard), recent = listOf(SampleContent.classicCard))
            BenchHomeScreen(ContentResult.Ok(bench), nav::openPart, nav::openSettings)
        },
        settings = {},
    ),
    tools = ToolsScreens(home = {
    }, ledResistor = { _, _ -> }, divider = {}, compare = { _, _ -> }, picker = {}, glossary = {}),
)

private fun fakeTools() = ToolsScreens(
    home = { nav ->
        Column {
            Text("Tools page")
            PlButton("Open LED resistor", onClick = { nav.openLedResistor(null) })
            PlButton("Open divider", onClick = { nav.openTool(DividerKey) })
            PlButton("Open compare", onClick = { nav.openCompare(null) })
            PlButton("Open picker", onClick = { nav.openTool(PickerKey) })
            PlButton("Open glossary", onClick = { nav.openTool(GlossaryKey) })
        }
    },
    ledResistor = { partId, nav ->
        Column {
            Text("LED resistor" + partId?.let { " for $it" }.orEmpty())
            PlButton("Close calculator", onClick = nav::back)
        }
    },
    divider = { nav ->
        Column {
            Text("Divider page")
            PlButton("Close calculator", onClick = nav::back)
        }
    },
    compare = { partId, nav ->
        Column {
            Text("Compare page" + partId?.let { " with $it" }.orEmpty())
            partId?.let { PlButton("Open $it from compare", onClick = { nav.openPart(it, onTop = true) }) }
            PlButton("Close compare", onClick = nav::back)
        }
    },
    picker = { nav ->
        Column {
            Text("Picker page")
            PlButton("Close picker", onClick = nav::back)
        }
    },
    glossary = { nav ->
        Column {
            Text("Glossary page")
            PlButton("Close glossary", onClick = nav::back)
        }
    },
)
