package org.pam_tema13_rencana_wisata_lampung.project

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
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
import org.koin.compose.KoinApplication
import org.koin.compose.viewmodel.koinViewModel
import androidx.navigation.NavGraph.Companion.findStartDestination

import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute

import kotlinx.serialization.Serializable
import org.pam_tema13_rencana_wisata_lampung.project.ai.GeminiSuggestionState
import org.pam_tema13_rencana_wisata_lampung.project.ai.GeminiSuggestionViewModel
import org.pam_tema13_rencana_wisata_lampung.project.ai.TripSuggestion
import org.pam_tema13_rencana_wisata_lampung.project.platform.requestCurrentLocation
import org.pam_tema13_rencana_wisata_lampung.project.model.DestinasiWisata
import org.pam_tema13_rencana_wisata_lampung.project.model.RencanaWisata
import org.pam_tema13_rencana_wisata_lampung.project.model.StatusRencana

private sealed class AppRoute(val value: String) {
    data object Plans : AppRoute("plans")
    data object Destinations : AppRoute("destinations")
    data object AddPlan : AppRoute("plans/add")
    data object About : AppRoute("about")
}

@Serializable
private data class PlanDetailRoute(val planId: Int)

private enum class FilterStatus(val label: String) {
    Semua("Semua"), Direncanakan("Direncanakan"), Berlangsung("Berlangsung"), Selesai("Selesai")
}

@Composable
fun App() {
    KoinApplication(application = { modules(appModule) }) {
        AppContent()
    }
}

@Composable
private fun AppContent() {
    val planViewModel: PlanViewModel = koinViewModel()
    val state by planViewModel.uiState.collectAsState()
    val destinationsViewModel: DestinasiViewModel = koinViewModel()
    val destinationsState by destinationsViewModel.uiState.collectAsState()
    val aiViewModel: GeminiSuggestionViewModel = koinViewModel()
    val aiState by aiViewModel.state.collectAsState()
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    MaterialTheme {
        Scaffold(
            bottomBar = {
                NavigationBar {
                    listOf(
                        AppRoute.Plans.value to "Rencana",
                        AppRoute.Destinations.value to "Destinasi",
                        AppRoute.About.value to "Tentang",
                    ).forEach { (route, label) ->
                        NavigationBarItem(
                            selected = currentRoute == route,
                            onClick = {
                                navController.navigate(route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Text(label.take(1)) },
                            label = { Text(label) },
                        )
                    }
                }
            },
        ) { padding ->
            NavHost(
                navController = navController,
                startDestination = AppRoute.Plans.value,
                modifier = Modifier.padding(padding),
            ) {
                composable(AppRoute.Plans.value) {
                    PlanListScreen(
                        plans = state.plans,
                        aiState = aiState,
                        onSuggest = aiViewModel::generate,
                        onIgnoreSuggestion = aiViewModel::dismiss,
                        onApplySuggestion = { suggestion ->
                            planViewModel.updateTitle(suggestion.title)
                            planViewModel.updateDate(suggestion.date)
                            planViewModel.updateDestination(suggestion.destination)
                            planViewModel.updateNote(suggestion.note)
                            planViewModel.showForm()
                            aiViewModel.dismiss()
                            navController.navigate(AppRoute.AddPlan.value)
                        },
                        onAdd = {
                            planViewModel.showForm()
                            navController.navigate(AppRoute.AddPlan.value)
                        },
                        onOpen = { navController.navigate(PlanDetailRoute(it)) },
                    )
                }
                composable(AppRoute.Destinations.value) {
                    DestinationsScreen(destinationsState, destinationsViewModel::refresh)
                }
                composable(AppRoute.About.value) { AboutScreen() }
                composable(AppRoute.AddPlan.value) {
                    PlanFormScreen(
                        state = state,
                        onTitleChange = planViewModel::updateTitle,
                        onDateChange = planViewModel::updateDate,
                        onDestinationChange = planViewModel::updateDestination,
                        onNoteChange = planViewModel::updateNote,
                        onSave = { if (planViewModel.addPlan()) navController.popBackStack() },
                        onCancel = {
                            planViewModel.hideForm()
                            navController.popBackStack()
                        },
                    )
                }
                composable<PlanDetailRoute> { entry ->
                    val route = entry.toRoute<PlanDetailRoute>()
                    val plan = state.plans.firstOrNull { it.id == route.planId }
                    PlanDetailScreen(plan = plan, onBack = { navController.popBackStack() })
                }
            }
        }
    }
}

@Composable
private fun PlanListScreen(
    plans: List<RencanaWisata>,
    aiState: GeminiSuggestionState,
    onSuggest: () -> Unit,
    onIgnoreSuggestion: () -> Unit,
    onApplySuggestion: (TripSuggestion) -> Unit,
    onAdd: () -> Unit,
    onOpen: (Int) -> Unit,
) {
    var selectedFilter by remember { mutableStateOf(FilterStatus.Semua) }
    val orderedPlans = plans.sortedByDescending(RencanaWisata::tanggal)
    val visiblePlans = when (selectedFilter) {
        FilterStatus.Semua -> orderedPlans
        FilterStatus.Direncanakan -> orderedPlans.filter { it.status == StatusRencana.Direncanakan }
        FilterStatus.Berlangsung -> orderedPlans.filter { it.status == StatusRencana.Berlangsung }
        FilterStatus.Selesai -> orderedPlans.filter { it.status == StatusRencana.Selesai }
    }

    Scaffold(floatingActionButton = {
        FloatingActionButton(onClick = onAdd) { Text("+") }
    }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp)) {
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
            AiSuggestionPanel(
                state = aiState,
                onSuggest = onSuggest,
                onApply = onApplySuggestion,
                onDismiss = onIgnoreSuggestion,
            )
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(visiblePlans, key = RencanaWisata::id) { plan ->
                    Card(onClick = { onOpen(plan.id) }, modifier = Modifier.fillMaxWidth()) {
                        PlanCardContent(plan)
                    }
                }
            }
        }
    }
}

@Composable
private fun AiSuggestionPanel(
    state: GeminiSuggestionState,
    onSuggest: () -> Unit,
    onApply: (TripSuggestion) -> Unit,
    onDismiss: () -> Unit,
) {
    when (state) {
        GeminiSuggestionState.Idle -> TextButton(onClick = onSuggest) { Text("Buat saran perjalanan dengan AI") }
        GeminiSuggestionState.Loading -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CircularProgressIndicator()
            Text("Gemini sedang membuat saran…")
        }

        is GeminiSuggestionState.Error -> Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(state.message, color = MaterialTheme.colorScheme.error)
            Row {
                TextButton(onClick = onSuggest) { Text("Coba lagi") }
                TextButton(onClick = onDismiss) { Text("Tutup") }
            }
        }

        is GeminiSuggestionState.Success -> {
            var title by remember(state.suggestion) { mutableStateOf(state.suggestion.title) }
            var date by remember(state.suggestion) { mutableStateOf(state.suggestion.date) }
            var destination by remember(state.suggestion) { mutableStateOf(state.suggestion.destination) }
            var note by remember(state.suggestion) { mutableStateOf(state.suggestion.note) }
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Saran AI (dapat diedit)", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        title,
                        { title = it },
                        label = { Text("Judul") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        date,
                        { date = it },
                        label = { Text("Tanggal (YYYY-MM-DD)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        destination,
                        { destination = it },
                        label = { Text("Destinasi") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        note,
                        { note = it },
                        label = { Text("Catatan") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { onApply(TripSuggestion(title, date, destination, note)) }) {
                            Text("Edit dan lanjutkan")
                        }
                        TextButton(onClick = onDismiss) { Text("Abaikan") }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlanCardContent(plan: RencanaWisata) {
    Column(modifier = Modifier.padding(16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(plan.judul, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(statusLabel(plan.status), style = MaterialTheme.typography.labelMedium)
        }
        Text(plan.destinasi.namaLokasi, style = MaterialTheme.typography.bodyLarge)
        Text("Tanggal: ${plan.tanggal}", style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun PlanFormScreen(
    state: PlanUiState,
    onTitleChange: (String) -> Unit,
    onDateChange: (String) -> Unit,
    onDestinationChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Tambah rencana wisata", style = MaterialTheme.typography.headlineSmall)
        OutlinedTextField(
            state.title,
            onTitleChange,
            label = { Text("Judul rencana") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            state.date,
            onDateChange,
            label = { Text("Tanggal (YYYY-MM-DD)") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            state.destination,
            onDestinationChange,
            label = { Text("Destinasi") },
            supportingText = { Text("Pilih: Pantai Tanjung Setia, Pulau Pahawang, atau Taman Nasional Way Kambas") },
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            state.note,
            onNoteChange,
            label = { Text("Catatan (opsional)") },
            modifier = Modifier.fillMaxWidth()
        )
        state.validationMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onSave) { Text("Simpan") }
            TextButton(onClick = onCancel) { Text("Batal") }
        }
    }
}

@Composable
private fun DestinationsScreen(state: DestinasiUiState, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Destinasi Lampung", style = MaterialTheme.typography.headlineMedium)
        when (state) {
            DestinasiUiState.Loading -> {
                CircularProgressIndicator()
                Text("Memuat destinasi…")
            }

            is DestinasiUiState.Error -> {
                Text(state.message, color = MaterialTheme.colorScheme.error)
                Button(onClick = onRetry) { Text("Coba lagi") }
            }

            is DestinasiUiState.Success -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(state.destinations, key = DestinasiWisata::id) { destination ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(destination.namaLokasi, style = MaterialTheme.typography.titleMedium)
                            Text(destination.deskripsi, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlanDetailScreen(plan: RencanaWisata?, onBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TextButton(onClick = onBack) { Text("← Kembali") }
        if (plan == null) {
            Text("Rencana tidak ditemukan", style = MaterialTheme.typography.titleLarge)
        } else {
            Text(plan.judul, style = MaterialTheme.typography.headlineMedium)
            Text(plan.destinasi.namaLokasi, style = MaterialTheme.typography.titleLarge)
            Text(plan.destinasi.deskripsi)
            Text("Tanggal: ${plan.tanggal}")
            Text("Status: ${statusLabel(plan.status)}")
            plan.catatan?.let { Text("Catatan: $it") }
        }
    }
}

@Composable
private fun AboutScreen() {
    var locationMessage by remember { mutableStateOf("Lokasi hanya diminta saat tombol ditekan.") }
    Column(modifier = Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Tentang", style = MaterialTheme.typography.headlineMedium)
        Text("Rencana Wisata Lampung", style = MaterialTheme.typography.titleLarge)
        Text("Platform: ${getPlatform().name}")
        Text("Anggota kelompok: Syuhada Rantisi, M. Rif'at Syauki, Akhdan Arif Prayoga, dan Muhammad Refah Alfarabi")
        Button(onClick = { requestCurrentLocation { locationMessage = it } }) {
            Text("Gunakan lokasi saat ini")
        }
        Text(locationMessage, style = MaterialTheme.typography.bodyMedium)
    }
}

private fun statusLabel(status: StatusRencana): String = when (status) {
    StatusRencana.Direncanakan -> "Direncanakan"
    StatusRencana.Berlangsung -> "Berlangsung"
    StatusRencana.Selesai -> "Selesai"
}
