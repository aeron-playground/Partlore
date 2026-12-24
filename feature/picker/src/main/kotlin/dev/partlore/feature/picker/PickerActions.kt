package dev.partlore.feature.picker

/** The picker page's callbacks, each a no-op by default so tests pass only what they check. */
class PickerActions(
    val onBack: () -> Unit = {},
    val onOpenPart: (String) -> Unit = {},
    val onAnswer: (PickerAnswers) -> Unit = {},
    val onNext: () -> Unit = {},
    val onStartOver: () -> Unit = {},
)
