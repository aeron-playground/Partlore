package dev.partlore.feature.compare

/** What the Compare page can ask for. Grouped so the screen keeps a short parameter list. */
class CompareActions(
    val onBack: () -> Unit = {},
    val onOpenPart: (String) -> Unit = {},
    val onAdd: (String) -> Unit = {},
    val onRemove: (String) -> Unit = {},
    val onOnlyDifferences: (Boolean) -> Unit = {},
    val onPickerQuery: (String) -> Unit = {},
)
