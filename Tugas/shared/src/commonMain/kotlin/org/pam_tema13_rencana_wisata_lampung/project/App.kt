package org.pam_tema13_rencana_wisata_lampung.project

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.pam_tema13_rencana_wisata_lampung.project.data.DummyData
import org.pam_tema13_rencana_wisata_lampung.project.data.SumberRencanaWisataPalsu
import org.pam_tema13_rencana_wisata_lampung.project.model.RencanaWisata
import org.pam_tema13_rencana_wisata_lampung.project.model.StatusRencana
import org.pam_tema13_rencana_wisata_lampung.project.viewmodel.FormRencanaViewModel

@Composable
fun App() {
    val sumber = remember { SumberRencanaWisataPalsu(jedaMillis = 0) }
    val viewModel = remember { FormRencanaViewModel(sumber) }
    var tampilkanForm by remember { mutableStateOf(false) }
    val daftarTersimpan by sumber.amatiRencana().collectAsState(initial = DummyData.daftarRencana)

    MaterialTheme {
        if (tampilkanForm) {
            FormRencanaScreen(viewModel) { tampilkanForm = false }
        } else {
            DaftarRencanaScreen(
                rencana = daftarTersimpan,
                onTambah = { tampilkanForm = true },
                onRencanaBaru = { rencana -> sumber.tambah(rencana) },
            )
        }
    }
}

@Composable
fun DaftarRencanaScreen(
    rencana: List<RencanaWisata> = DummyData.daftarRencana,
    onTambah: () -> Unit = {},
    onRencanaBaru: (RencanaWisata) -> Unit = {},
) {
    val daftarTampil = remember { mutableStateListOf<RencanaWisata>().apply { addAll(rencana) } }
    LaunchedEffect(rencana) {
        daftarTampil.clear()
        daftarTampil.addAll(rencana)
    }
    // Format tanggal ISO yyyy-MM-dd membuat pengurutan string sama dengan kronologi.
    val terbaruDulu = daftarTampil.sortedByDescending { it.tanggal }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = {
                val rencanaBaru = RencanaWisata(
                    id = (rencana.maxOfOrNull { it.id } ?: 0) + 1,
                    judul = "Rencana baru ke Pulau Pahawang",
                    tanggal = "2026-12-20",
                    destinasi = DummyData.daftarDestinasi[1],
                    catatan = "Ditambahkan dari tombol minggu 3.",
                    status = StatusRencana.Direncanakan,
                )
                onRencanaBaru(rencanaBaru)
                daftarTampil.add(rencanaBaru)
                onTambah()
            }) {
                Text("+", style = MaterialTheme.typography.headlineSmall)
            }
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "RENCANA PERJALANAN",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "Rencana Wisata Lampung",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Jelajahi keindahan Lampung dan rencanakan perjalananmu.",
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.secondaryContainer,
                    ) {
                        Text(
                            text = "Platform: ${getPlatform().name}",
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                    Text("Daftar rencana", style = MaterialTheme.typography.titleLarge)
                }
            }
            items(terbaruDulu, key = { it.id }) { item ->
                KartuRencana(item)
            }
            item {
                Text(
                    text = "Tentang · Syuhada Rantisi (122140092) · M. Rif'at Syauki (124140138) · Akhdan Arif Prayoga (122140099) · Muhammad Refah Alfarabi (124140216)",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 8.dp, bottom = 72.dp),
                )
            }
        }
    }
}

@Composable
private fun KartuRencana(rencana: RencanaWisata) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(rencana.judul, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                LabelStatus(rencana.status)
            }
            Text(rencana.destinasi.namaLokasi, style = MaterialTheme.typography.bodyLarge)
            Text("Tanggal: ${rencana.tanggal}", style = MaterialTheme.typography.bodyMedium)
            rencana.catatan?.takeIf { it.isNotBlank() }?.let {
                Text("Catatan: $it", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun LabelStatus(status: StatusRencana) {
    val label = when (status) {
        StatusRencana.Direncanakan -> "Direncanakan"
        StatusRencana.Berlangsung -> "Berlangsung"
        StatusRencana.Selesai -> "Selesai"
    }
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.tertiaryContainer,
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
        )
    }
}
