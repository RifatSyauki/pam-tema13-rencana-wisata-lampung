package org.pam_tema13_rencana_wisata_lampung.project.data

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.pam_tema13_rencana_wisata_lampung.project.model.DestinasiWisata

interface DestinasiRepository {
    suspend fun getDestinations(): List<DestinasiWisata>
}

class KtorDestinasiRepository : DestinasiRepository {
    private val client = HttpClient(MockEngine { request ->
        if (request.url.encodedPath != "/destinations") {
            respond("Not found", HttpStatusCode.NotFound)
        } else {
            respond(
                content = MOCK_DESTINATIONS_JSON,
                status = HttpStatusCode.OK,
                headers = headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }
    })

    override suspend fun getDestinations(): List<DestinasiWisata> {
        val response = client.get("https://mock.lampung.local/destinations")
        if (response.status != HttpStatusCode.OK) {
            error("Server mengembalikan status ${response.status.value}")
        }

        return Json.parseToJsonElement(response.bodyAsText()).jsonArray.map { item ->
            val fields = item.jsonObject
            DestinasiWisata(
                id = fields.getValue("id").jsonPrimitive.content.toInt(),
                namaLokasi = fields.getValue("nama").jsonPrimitive.content,
                deskripsi = fields.getValue("deskripsi").jsonPrimitive.content,
            )
        }
    }

    private companion object {
        const val MOCK_DESTINATIONS_JSON = """
            [
              {"id":1,"nama":"Pantai Tanjung Setia","deskripsi":"Pantai dengan ombak besar yang terkenal sebagai destinasi surfing di Lampung Barat."},
              {"id":2,"nama":"Pulau Pahawang","deskripsi":"Pulau dengan keindahan bawah laut, terumbu karang, dan aktivitas snorkeling."},
              {"id":3,"nama":"Taman Nasional Way Kambas","deskripsi":"Kawasan konservasi gajah Sumatera dan berbagai satwa liar lainnya."}
            ]
        """
    }
}
