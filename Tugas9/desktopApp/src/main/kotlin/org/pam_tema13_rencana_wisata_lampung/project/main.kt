package org.pam_tema13_rencana_wisata_lampung.project

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import org.pam_tema13_rencana_wisata_lampung.project.ai.GeminiConfiguration

fun main() = application {
    GeminiConfiguration.apiKey = System.getenv("GEMINI_API_KEY").orEmpty()
    Window(
        onCloseRequest = ::exitApplication,
        title = "Rencana Wisata Lampung",
    ) {
        App()
    }
}
