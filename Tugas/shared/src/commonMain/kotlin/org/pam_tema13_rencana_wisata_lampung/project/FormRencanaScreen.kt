package org.pam_tema13_rencana_wisata_lampung.project

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.pam_tema13_rencana_wisata_lampung.project.data.DummyData
import org.pam_tema13_rencana_wisata_lampung.project.viewmodel.FormRencanaViewModel

@Composable
fun FormRencanaScreen(viewModel: FormRencanaViewModel, onSelesai: () -> Unit) {
    val state by viewModel.uiState.collectAsState()
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Tambah Rencana Wisata", style = MaterialTheme.typography.headlineMedium)
        KolomTeks("Judul rencana", state.judul, viewModel::ubahJudul, placeholder = "Contoh: Liburan ke Pahawang")
        KolomTeks("Tanggal", state.tanggal, viewModel::ubahTanggal, placeholder = "YYYY-MM-DD")
        Text("Pilih destinasi", style = MaterialTheme.typography.titleMedium)
        DummyData.daftarDestinasi.forEach { destinasi ->
            Row(modifier = Modifier.fillMaxWidth()) {
                RadioButton(selected = state.destinasiId == destinasi.id, onClick = { viewModel.ubahDestinasi(destinasi.id) })
                Text(destinasi.namaLokasi, modifier = Modifier.padding(top = 12.dp))
            }
        }
        KolomTeks("Catatan (opsional)", state.catatan, viewModel::ubahCatatan)
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        if (state.berhasilDisimpan) {
            Text("Rencana berhasil disimpan.", color = MaterialTheme.colorScheme.primary)
            Button(onClick = onSelesai) { Text("Kembali ke daftar") }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = viewModel::simpan) { Text("Simpan") }
                OutlinedButton(onClick = onSelesai) { Text("Batal") }
            }
        }
    }
}
