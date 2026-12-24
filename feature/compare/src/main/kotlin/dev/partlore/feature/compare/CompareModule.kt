package dev.partlore.feature.compare

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val compareModule =
    module {
        viewModel { params -> CompareViewModel(params.getOrNull(), get(), get()) }
    }
