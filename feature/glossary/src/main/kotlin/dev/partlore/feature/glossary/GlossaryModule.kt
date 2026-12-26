package dev.partlore.feature.glossary

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val glossaryModule =
    module {
        viewModel { GlossaryViewModel(get()) }
    }
