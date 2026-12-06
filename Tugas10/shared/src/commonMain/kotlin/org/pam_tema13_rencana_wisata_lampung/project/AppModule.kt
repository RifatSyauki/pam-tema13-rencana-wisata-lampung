package org.pam_tema13_rencana_wisata_lampung.project

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import org.pam_tema13_rencana_wisata_lampung.project.ai.GeminiSuggestionRepository
import org.pam_tema13_rencana_wisata_lampung.project.ai.GeminiSuggestionViewModel
import org.pam_tema13_rencana_wisata_lampung.project.data.DestinasiRepository
import org.pam_tema13_rencana_wisata_lampung.project.data.KtorDestinasiRepository
import org.pam_tema13_rencana_wisata_lampung.project.database.PlanStorage

val dataModule = module {
    single<DestinasiRepository> { KtorDestinasiRepository() }
    single { GeminiSuggestionRepository() }
    single { PlanStorage() }
}

val uiModule = module {
    viewModel { PlanViewModel(get()) }
    viewModel { DestinasiViewModel(get()) }
    viewModel { GeminiSuggestionViewModel(get()) }
}

val appModule = listOf(dataModule, uiModule)
