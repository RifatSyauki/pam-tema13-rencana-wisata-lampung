package org.pam_tema13_rencana_wisata_lampung.project.database

import org.pam_tema13_rencana_wisata_lampung.project.model.DestinasiWisata
import org.pam_tema13_rencana_wisata_lampung.project.model.RencanaWisata
import org.pam_tema13_rencana_wisata_lampung.project.model.StatusRencana

data class SavedPlanDraft(
    val title: String,
    val date: String,
    val destination: String,
    val note: String,
)

class PlanStorage(database: AppDatabase = AppDatabase(createSqlDriver())) {
    private val queries = database.planQueries

    fun loadPlans(): List<RencanaWisata> = queries.selectAllPlans().executeAsList().map { row ->
        RencanaWisata(
            id = row.id.toInt(),
            judul = row.title,
            tanggal = row.date,
            destinasi = DestinasiWisata(
                id = row.destinationId.toInt(),
                namaLokasi = row.destinationName,
                deskripsi = row.destinationDescription,
            ),
            catatan = row.note,
            status = when (row.status) {
                "Berlangsung" -> StatusRencana.Berlangsung
                "Selesai" -> StatusRencana.Selesai
                else -> StatusRencana.Direncanakan
            },
        )
    }

    fun savePlan(plan: RencanaWisata) {
        queries.replacePlan(
            id = plan.id.toLong(),
            title = plan.judul,
            date = plan.tanggal,
            destinationId = plan.destinasi.id.toLong(),
            destinationName = plan.destinasi.namaLokasi,
            destinationDescription = plan.destinasi.deskripsi,
            note = plan.catatan,
            status = when (plan.status) {
                StatusRencana.Direncanakan -> "Direncanakan"
                StatusRencana.Berlangsung -> "Berlangsung"
                StatusRencana.Selesai -> "Selesai"
            },
        )
    }

    fun saveDraft(draft: SavedPlanDraft) {
        queries.saveDraft(draft.title, draft.date, draft.destination, draft.note)
    }

    fun loadDraft(): SavedPlanDraft? = queries.selectDraft().executeAsOneOrNull()?.let { row ->
        SavedPlanDraft(row.title, row.date, row.destination, row.note)
    }

    fun clearDraft() = queries.clearDraft()

    fun close() = database.close()
}
