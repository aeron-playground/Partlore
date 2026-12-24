package dev.partlore.feature.picker

/** What the picker page can ask for. Every default does nothing, so a test passes only what it checks. */
class PickerActions(
    val onBack: () -> Unit = {},
    val onOpenPart: (String) -> Unit = {},
    val onAnswer: (PickerAnswers) -> Unit = {},
    val onNext: () -> Unit = {},
    val onStartOver: () -> Unit = {},
)
