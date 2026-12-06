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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import org.pam_tema13_rencana_wisata_lampung.project.model.RencanaWisata
import org.pam_tema13_rencana_wisata_lampung.project.model.StatusRencana

private enum class FilterStatus(val label: String) {
    Semua("Semua"), Direncanakan("Direncanakan"), Berlangsung("Berlangsung"), Selesai("Selesai")
}

@Composable
fun App() {
    val planViewModel: PlanViewModel = viewModel { PlanViewModel() }
    val state by planViewModel.uiState.collectAsState()
    var selectedFilter by remember { mutableStateOf(FilterStatus.Semua) }

    val plans = state.plans.sortedByDescending(RencanaWisata::tanggal)
    val visiblePlans = when (selectedFilter) {
        FilterStatus.Semua -> plans
        FilterStatus.Direncanakan -> plans.filter { it.status == StatusRencana.Direncanakan }
        FilterStatus.Berlangsung -> plans.filter { it.status == StatusRencana.Berlangsung }
        FilterStatus.Selesai -> plans.filter { it.status == StatusRencana.Selesai }
    }

    MaterialTheme {
        Scaffold(
            floatingActionButton = {
                FloatingActionButton(onClick = planViewModel::showForm) { Text("+") }
            },
        ) { contentPadding ->
            Column(modifier = Modifier.fillMaxSize().padding(contentPadding).padding(horizontal = 20.dp)) {
                Text(
                    text = "Rencana Wisata Lampung",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 20.dp, bottom = 4.dp),
                )
                Text("Daftar perjalanan", style = MaterialTheme.typography.bodyLarge)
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
                    items(visiblePlans, key = RencanaWisata::id) { plan -> PlanCard(plan) }
                }
            }
        }
    }

    if (state.formVisible) {
        AlertDialog(
            onDismissRequest = planViewModel::hideForm,
            title = { Text("Tambah rencana wisata") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = state.title,
                        onValueChange = planViewModel::updateTitle,
                        label = { Text("Judul rencana") },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = state.date,
                        onValueChange = planViewModel::updateDate,
                        label = { Text("Tanggal (YYYY-MM-DD)") },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = state.destination,
                        onValueChange = planViewModel::updateDestination,
                        label = { Text("Destinasi") },
                        supportingText = { Text("Contoh: Pulau Pahawang") },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = state.note,
                        onValueChange = planViewModel::updateNote,
                        label = { Text("Catatan (opsional)") },
                    )
                    state.validationMessage?.let {
                        Text(it, color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = { Button(onClick = planViewModel::addPlan) { Text("Simpan") } },
            dismissButton = { TextButton(onClick = planViewModel::hideForm) { Text("Batal") } },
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
            plan.catatan?.takeIf(String::isNotBlank)?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
        }
    }
}

private fun statusLabel(status: StatusRencana): String = when (status) {
    StatusRencana.Direncanakan -> "Direncanakan"
    StatusRencana.Berlangsung -> "Berlangsung"
    StatusRencana.Selesai -> "Selesai"
}
