package org.pam_tema13_rencana_wisata_lampung.project

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.pam_tema13_rencana_wisata_lampung.project.data.DummyData
import org.pam_tema13_rencana_wisata_lampung.project.model.RencanaWisata
import org.pam_tema13_rencana_wisata_lampung.project.model.StatusRencana

private enum class FilterStatus(val label: String) {
    Semua("Semua"), Direncanakan("Direncanakan"), Berlangsung("Berlangsung"), Selesai("Selesai")
}

@Composable
fun App() {
    var selectedFilter by remember { mutableStateOf(FilterStatus.Semua) }
    var showAddNotice by remember { mutableStateOf(false) }

    val plans = remember {
        DummyData.daftarRencana.sortedByDescending(RencanaWisata::tanggal)
    }
    val visiblePlans = when (selectedFilter) {
        FilterStatus.Semua -> plans
        FilterStatus.Direncanakan -> plans.filter { it.status == StatusRencana.Direncanakan }
        FilterStatus.Berlangsung -> plans.filter { it.status == StatusRencana.Berlangsung }
        FilterStatus.Selesai -> plans.filter { it.status == StatusRencana.Selesai }
    }

    MaterialTheme {
        Scaffold(
            floatingActionButton = {
                FloatingActionButton(onClick = { showAddNotice = true }) {
                    Text("+")
                }
            },
        ) { contentPadding ->
            Column(
                modifier = Modifier.fillMaxSize().padding(contentPadding).padding(horizontal = 20.dp),
            ) {
                Text(
                    text = "Rencana Wisata Lampung",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 20.dp, bottom = 4.dp),
                )
                Text(
                    text = "Daftar perjalanan",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(bottom = 12.dp),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterStatus.entries.forEach { filter ->
                        FilterChip(
                            selected = selectedFilter == filter,
                            onClick = { selectedFilter = filter },
                            label = { Text(filter.label) },
                        )
                    }
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(visiblePlans, key = RencanaWisata::id) { plan ->
                        PlanCard(plan)
                    }
                }
            }
        }
    }

    if (showAddNotice) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showAddNotice = false },
            title = { Text("Tambah rencana") },
            text = { Text("Form penambahan rencana akan tersedia pada checkpoint berikutnya.") },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = { showAddNotice = false }) {
                    Text("Mengerti")
                }
            },
        )
    }
}

@Composable
private fun PlanCard(plan: RencanaWisata) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = plan.judul,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                Text(statusLabel(plan.status), style = MaterialTheme.typography.labelMedium)
            }
            Text(plan.destinasi.namaLokasi, style = MaterialTheme.typography.bodyLarge)
            Text("Tanggal: ${plan.tanggal}", style = MaterialTheme.typography.bodyMedium)
            plan.catatan?.takeIf(String::isNotBlank)?.let {
                Text(it, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

private fun statusLabel(status: StatusRencana): String = when (status) {
    StatusRencana.Direncanakan -> "Direncanakan"
    StatusRencana.Berlangsung -> "Berlangsung"
    StatusRencana.Selesai -> "Selesai"
}
