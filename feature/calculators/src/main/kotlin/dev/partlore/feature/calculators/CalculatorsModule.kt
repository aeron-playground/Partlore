package dev.partlore.feature.calculators

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val calculatorsModule =
    module {
        viewModel { params -> LedResistorViewModel(params.getOrNull(), get()) }
        viewModel { DividerViewModel() }
    }
