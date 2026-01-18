package com.example.crashcourse.ui.checkin

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.crashcourse.db.*
import com.example.crashcourse.utils.showToast
import com.example.crashcourse.viewmodel.CheckInRecordViewModel
import com.example.crashcourse.viewmodel.OptionsViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

/* ─────────────────────────────────────────────── */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckInRecordScreen(
    checkInViewModel: CheckInRecordViewModel = viewModel(),
    optionsViewModel: OptionsViewModel = viewModel()
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()

    /* ───────── Filter state ───────── */

    var nameFilter by remember { mutableStateOf("") }
    var startDate by remember { mutableStateOf<LocalDate?>(null) }
    var endDate by remember { mutableStateOf<LocalDate?>(null) }
    var showFilters by remember { mutableStateOf(false) }

    var selectedClass by remember { mutableStateOf<ClassOption?>(null) }
    var selectedSubClass by remember { mutableStateOf<SubClassOption?>(null) }
    var selectedGrade by remember { mutableStateOf<GradeOption?>(null) }
    var selectedSubGrade by remember { mutableStateOf<SubGradeOption?>(null) }
    var selectedProgram by remember { mutableStateOf<ProgramOption?>(null) }
    var selectedRole by remember { mutableStateOf<RoleOption?>(null) }

    /* ───────── Options ───────── */

    val classOptions by optionsViewModel.classOptions.collectAsStateWithLifecycle(emptyList())
    val subClassOptions by optionsViewModel.subClassOptions.collectAsStateWithLifecycle(emptyList())
    val gradeOptions by optionsViewModel.gradeOptions.collectAsStateWithLifecycle(emptyList())
    val subGradeOptions by optionsViewModel.subGradeOptions.collectAsStateWithLifecycle(emptyList())
    val programOptions by optionsViewModel.programOptions.collectAsStateWithLifecycle(emptyList())
    val roleOptions by optionsViewModel.roleOptions.collectAsStateWithLifecycle(emptyList())

    /* ───────── Records ───────── */

    var isLoading by remember { mutableStateOf(false) }
    var records by remember { mutableStateOf<List<CheckInRecord>>(emptyList()) }

    /* ───────── Search ───────── */

    fun performSearch() {
        scope.launch {
            if (isLoading) return@launch
            isLoading = true

            records = checkInViewModel.getFilteredCheckIns(
                nameFilter = nameFilter,
                startDate = startDate?.format(dateFormatter) ?: "",
                endDate = endDate?.format(dateFormatter) ?: "",
                classId = selectedClass?.id,
                subClassId = selectedSubClass?.id,
                gradeId = selectedGrade?.id,
                subGradeId = selectedSubGrade?.id,
                programId = selectedProgram?.id,
                roleId = selectedRole?.id
            ).first()

            isLoading = false
        }
    }

    /* ───────── Reactive debounce ───────── */

    LaunchedEffect(
        nameFilter,
        startDate,
        endDate,
        selectedClass,
        selectedSubClass,
        selectedGrade,
        selectedSubGrade,
        selectedProgram,
        selectedRole
    ) {
        delay(400)
        performSearch()
    }

    /* ───────── UI ───────── */

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Check-in Records") },
                actions = {
                    IconButton({
                        val file = checkInViewModel.exportToPdf(records)
                        context.showToast("PDF exported: ${file.name}")
                    }) {
                        Icon(Icons.Default.PictureAsPdf, null)
                    }
                    IconButton({
                        val file = checkInViewModel.exportToCsv(records)
                        context.showToast("CSV exported: ${file.name}")
                    }) {
                        Icon(Icons.Default.TableView, null)
                    }
                    IconButton({ showFilters = !showFilters }) {
                        Icon(
                            if (showFilters) Icons.Default.FilterList
                            else Icons.Default.FilterListOff,
                            null
                        )
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {

            OutlinedTextField(
                value = nameFilter,
                onValueChange = { nameFilter = it },
                label = { Text("Search by name") },
                modifier = Modifier.fillMaxWidth(),
                trailingIcon = {
                    if (nameFilter.isNotEmpty()) {
                        IconButton({ nameFilter = "" }) {
                            Icon(Icons.Default.Clear, null)
                        }
                    }
                }
            )

            if (showFilters) {
                Spacer(Modifier.height(12.dp))

                FilterDropdown("Class", classOptions, selectedClass, { selectedClass = it }) { it.name }
                FilterDropdown("Sub Class",
                    subClassOptions.filter { it.parentClassId == selectedClass?.id },
                    selectedSubClass,
                    { selectedSubClass = it }) { it.name }

                FilterDropdown("Grade", gradeOptions, selectedGrade, { selectedGrade = it }) { it.name }
                FilterDropdown("Sub Grade",
                    subGradeOptions.filter { it.parentGradeId == selectedGrade?.id },
                    selectedSubGrade,
                    { selectedSubGrade = it }) { it.name }

                FilterDropdown("Program", programOptions, selectedProgram, { selectedProgram = it }) { it.name }
                FilterDropdown("Role", roleOptions, selectedRole, { selectedRole = it }) { it.name }
            }

            Spacer(Modifier.height(16.dp))

            Box(Modifier.fillMaxSize()) {
                if (isLoading) {
                    CircularProgressIndicator(Modifier.align(Alignment.Center))
                } else if (records.isEmpty()) {
                    Text("No records found", Modifier.align(Alignment.Center))
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(records) { record ->
                            CheckInRecordCard(record)
                        }
                    }
                }
            }
        }
    }
}

/* ─────────────────────────────────────────────── */

@Composable
fun <T> FilterDropdown(
    label: String,
    options: List<T>,
    selected: T?,
    onSelect: (T?) -> Unit,
    labelOf: (T) -> String
) {
    var expanded by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = selected?.let(labelOf) ?: "",
        onValueChange = {},
        readOnly = true,
        label = { Text(label) },
        trailingIcon = {
            IconButton({ expanded = !expanded }) {
                Icon(
                    if (expanded) Icons.Default.ExpandLess
                    else Icons.Default.ExpandMore,
                    null
                )
            }
        },
        modifier = Modifier.fillMaxWidth()
    )

    DropdownMenu(expanded, { expanded = false }) {
        DropdownMenuItem(
            text = { Text("All") },
            onClick = {
                onSelect(null)
                expanded = false
            }
        )
        options.forEach {
            DropdownMenuItem(
                text = { Text(labelOf(it)) },
                onClick = {
                    onSelect(it)
                    expanded = false
                }
            )
        }
    }
}

/* ─────────────────────────────────────────────── */

@Composable
fun CheckInRecordCard(record: CheckInRecord) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(record.name, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(
                record.timestamp.toString(),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
