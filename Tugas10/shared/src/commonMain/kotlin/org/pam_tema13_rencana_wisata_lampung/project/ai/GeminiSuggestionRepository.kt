package org.pam_tema13_rencana_wisata_lampung.project.ai

import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import org.pam_tema13_rencana_wisata_lampung.project.data.DummyData

object GeminiConfiguration {
    var apiKey: String = ""
}

data class TripSuggestion(
    val title: String,
    val date: String,
    val destination: String,
    val note: String,
)

class GeminiSuggestionRepository(
    private val client: HttpClient = HttpClient(CIO),
    private val apiKeyProvider: () -> String = { GeminiConfiguration.apiKey },
) {
    suspend fun suggest(): TripSuggestion {
        val apiKey = apiKeyProvider().trim()
        require(apiKey.isNotEmpty()) {
            "Kunci Gemini belum tersedia. Tambahkan GEMINI_API_KEY pada local.properties."
        }

        val destinations = DummyData.daftarDestinasi.joinToString { it.namaLokasi }
        val requestBody = buildJsonObject {
            put(
                "contents",
                buildJsonArray {
                    add(
                        buildJsonObject {
                            put(
                                "parts",
                                buildJsonArray {
                                    add(
                                        buildJsonObject {
                                            put(
                                                "text",
                                                "Buat satu saran rencana wisata Lampung yang realistis. " +
                                                        "Pilih satu destinasi dari daftar berikut: $destinations. " +
                                                        "Tanggal harus format YYYY-MM-DD setelah 2026-12-03. " +
                                                        "Kembalikan JSON saja dengan properti title, date, destination, note.",
                                            )
                                        },
                                    )
                                },
                            )
                        },
                    )
                },
            )
            put(
                "generationConfig",
                buildJsonObject {
                    put("responseMimeType", "application/json")
                    put(
                        "responseSchema",
                        buildJsonObject {
                            put("type", "OBJECT")
                            put(
                                "properties",
                                buildJsonObject {
                                    put("title", buildJsonObject { put("type", "STRING") })
                                    put("date", buildJsonObject { put("type", "STRING") })
                                    put("destination", buildJsonObject { put("type", "STRING") })
                                    put("note", buildJsonObject { put("type", "STRING") })
                                },
                            )
                            put(
                                "required",
                                buildJsonArray {
                                    listOf(
                                        "title",
                                        "date",
                                        "destination",
                                        "note"
                                    ).forEach { add(kotlinx.serialization.json.JsonPrimitive(it)) }
                                })
                        },
                    )
                },
            )
        }

        val response = client.post(
            "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=$apiKey",
        ) {
            contentType(ContentType.Application.Json)
            setBody(requestBody.toString())
        }
        check(response.status.isSuccess()) {
            "Gemini gagal (${response.status.value}): ${response.bodyAsText().take(300)}"
        }

        val responseJson = Json.parseToJsonElement(response.bodyAsText()).jsonObject
        val suggestionText = responseJson.getValue("candidates")
            .jsonArray.first().jsonObject.getValue("content")
            .jsonObject.getValue("parts").jsonArray.first()
            .jsonObject.getValue("text").jsonPrimitive.content
        val suggestion = Json.parseToJsonElement(suggestionText).jsonObject
        return TripSuggestion(
            title = suggestion.getValue("title").jsonPrimitive.content,
            date = suggestion.getValue("date").jsonPrimitive.content,
            destination = suggestion.getValue("destination").jsonPrimitive.content,
            note = suggestion.getValue("note").jsonPrimitive.content,
        )
    }
}
