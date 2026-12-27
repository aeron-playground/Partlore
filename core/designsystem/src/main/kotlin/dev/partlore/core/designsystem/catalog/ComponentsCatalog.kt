package dev.partlore.core.designsystem.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import dev.partlore.core.designsystem.components.PlActionChip
import dev.partlore.core.designsystem.components.PlButton
import dev.partlore.core.designsystem.components.PlCalculatorField
import dev.partlore.core.designsystem.components.PlCard
import dev.partlore.core.designsystem.components.PlChip
import dev.partlore.core.designsystem.components.PlChoiceRow
import dev.partlore.core.designsystem.components.PlEmptyState
import dev.partlore.core.designsystem.components.PlIcons
import dev.partlore.core.designsystem.components.PlPrefillChip
import dev.partlore.core.designsystem.components.PlProgressDots
import dev.partlore.core.designsystem.components.PlResult
import dev.partlore.core.designsystem.components.PlSaveButton
import dev.partlore.core.designsystem.components.PlSegmented
import dev.partlore.core.designsystem.components.PlShareButton
import dev.partlore.core.designsystem.components.PlSwitchRow
import dev.partlore.core.designsystem.components.PlTextButton
import dev.partlore.core.designsystem.components.PlTopBar
import dev.partlore.core.designsystem.theme.PartloreTheme

@Composable
fun ComponentsCatalog(modifier: Modifier = Modifier) {
    val spacing = PartloreTheme.spacing
    Column(modifier.fillMaxWidth().background(PartloreTheme.colors.bg)) {
        TopBarSamples()
        Column(Modifier.padding(spacing.space16), verticalArrangement = Arrangement.spacedBy(spacing.space12)) {
            PlCard(Modifier.fillMaxWidth()) {
                Text("ESP32 DevKitC", style = PartloreTheme.typography.title, color = PartloreTheme.colors.textPrimary)
                Text(
                    "Card with e1 elevation",
                    style = PartloreTheme.typography.caption,
                    color = PartloreTheme.colors.textSecondary,
                )
            }
            PlSegmented(listOf("System", "Light", "Dark", "Bench"), selectedIndex = 1, onSelect = {})
            PlSwitchRow(title = "Haptics", checked = true, onCheckedChange = {})
            PlSwitchRow(title = "Sounds", subtitle = "Off by default", checked = false, onCheckedChange = {})
            ChoiceSamples()
            FlowRow(horizontalArrangement = Arrangement.spacedBy(spacing.space8)) {
                PlChip("ESP32", selected = true, onClick = {})
                PlChip("Arduino", selected = false, onClick = {})
                PlChip("Pico", selected = true, onClick = {})
                PlActionChip("LED resistor", onClick = {})
            }
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.space8)) {
                PlButton("Continue", onClick = {})
                PlTextButton("Skip", onClick = {})
            }
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.space16)) {
                val icons =
                    listOf(
                        PlIcons.Library,
                        PlIcons.Search,
                        PlIcons.Tools,
                        PlIcons.Bench,
                        PlIcons.Settings,
                        PlIcons.Back,
                        PlIcons.Close,
                        PlIcons.Star,
                        PlIcons.StarFilled,
                    )
                icons.forEach {
                    Icon(painterResource(it), contentDescription = null, tint = PartloreTheme.colors.textPrimary)
                }
            }
            CalculatorSamples()
            PlEmptyState(
                message = "Nothing saved yet. Tap ★ on any part.",
                icon = PlIcons.Bench,
                actionLabel = "Browse the library",
                onAction = {},
            )
        }
    }
}

@Composable
private fun TopBarSamples() = Column {
    PlTopBar(title = "Library", large = true)
    PlTopBar(title = "Settings", onBack = {})
    PlTopBar(title = "ESP32 DevKitC", onBack = {}) {
        PlShareButton(onClick = {})
        PlSaveButton(saved = false, onToggle = {})
        PlSaveButton(saved = true, onToggle = {})
    }
}

// Progress dots and radio rows, as the board picker shows them.
@Composable
private fun ChoiceSamples() {
    PlProgressDots(count = 4, current = 1)
    Column(Modifier.selectableGroup()) {
        PlChoiceRow("No", selected = false, onClick = {})
        PlChoiceRow("Wi-Fi", selected = true, onClick = {})
        PlChoiceRow("Bluetooth", selected = false, onClick = {})
    }
}

@Composable
private fun CalculatorSamples() {
    PlCalculatorField(label = "Supply voltage", value = "3.3", onValueChange = {}, unit = "V")
    PlCalculatorField(label = "LED current", value = "0", onValueChange = {
    }, unit = "mA", error = "Enter a value above 0.")
    PlResult(value = "330 Ω", label = "Resistor (E12)")
    PlPrefillChip("Prefilled from Arduino Uno R3", removeLabel = "Remove prefill", onRemove = {})
}
