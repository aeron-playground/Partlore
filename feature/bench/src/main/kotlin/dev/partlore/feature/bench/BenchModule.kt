package dev.partlore.feature.bench

import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val benchModule = module { viewModelOf(::BenchViewModel) }
