package dev.partlore.feature.picker

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val pickerModule =
    module {
        viewModel { PickerViewModel(get()) }
    }
