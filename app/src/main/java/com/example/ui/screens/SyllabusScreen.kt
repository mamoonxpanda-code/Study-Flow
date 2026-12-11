package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.*
import com.example.domain.ParsedSyllabusDraft
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.StudyFlowUiState
import com.example.ui.viewmodel.StudyFlowViewModel
import kotlinx.coroutines.launch

private enum class LectureFilter(val label: String) {
    ALL("All"),
    PENDING("Pending"),
    COMPLETED("Completed")
}

@Composable
fun SyllabusScreen(
    state: StudyFlowUiState,
    viewModel: StudyFlowViewModel,
    selectedSubjectId: String? = null,
    onSelectSubject: (String?) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var searchQuery by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(LectureFilter.ALL) }

    // Dialog states
    var showAddSubjectDialog by remember { mutableStateOf(false) }
    var editingSubject by remember { mutableStateOf<SubjectEntity?>(null) }
    var addUnitForSubject by remember { mutableStateOf<SubjectEntity?>(null) }
    var editingUnit by remember { mutableStateOf<UnitEntity?>(null) }
    var addLectureForUnit by remember { mutableStateOf<UnitEntity?>(null) }
    var bulkAddForUnit by remember { mutableStateOf<UnitEntity?>(null) }
    var editingLecture by remember { mutableStateOf<LectureEntity?>(null) }
    var scheduleRevisionLecture by remember { mutableStateOf<LectureEntity?>(null) }
    var confirmDeleteSubject by remember { mutableStateOf<SubjectEntity?>(null) }
    var confirmDeleteUnit by remember { mutableStateOf<UnitEntity?>(null) }
    var parsedDraft by remember { mutableStateOf<ParsedSyllabusDraft?>(null) }
    var isParsingPdf by remember { mutableStateOf(false) }

    val pdfLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            isParsingPdf = true
            scope.launch {
                runCatching { viewModel.extractPdfDraft(context, uri) }
                    .onSuccess { draft -> parsedDraft = draft }
                isParsingPdf = false
            }
        }
    }

    val activeSubject = remember(state.subjects, selectedSubjectId) {
        if (selectedSubjectId == null) null else state.subjects.firstOrNull { it.id == selectedSubjectId }
    }

    // Clear invalid selection if the subject was deleted
    LaunchedEffect(selectedSubjectId, activeSubject) {
        if (selectedSubjectId != null && activeSubject == null) {
            onSelectSubject(null)
        }
    }

    BackHandler(enabled = activeSubject != null) {
        onSelectSubject(null)
    }

    AnimatedContent(
        targetState = activeSubject,
        transitionSpec = {
            if (targetState != null) {
                (fadeIn(tween(220)) + slideInHorizontally(tween(240)) { it / 6 }) togetherWith
                    (fadeOut(tween(180)) + slideOutHorizontally(tween(200)) { -it / 8 })
            } else {
                (fadeIn(tween(220)) + slideInHorizontally(tween(240)) { -it / 6 }) togetherWith
                    (fadeOut(tween(180)) + slideOutHorizontally(tween(200)) { it / 8 })
            }
        },
        label = "syllabus_subject_detail_transition",
        modifier = modifier.fillMaxSize()
    ) { openedSubject ->
        if (openedSubject == null) {
            SubjectsOverviewArea(
                state = state,
                searchQuery = searchQuery,
                onSearchChange = { searchQuery = it },
                filter = filter,
                onFilterChange = { filter = it },
                isParsingPdf = isParsingPdf,
                onAddSubject = { showAddSubjectDialog = true },
                onImportPdf = { pdfLauncher.launch(arrayOf("application/pdf", "text/plain")) },
                onOpenSubject = { onSelectSubject(it.id) },
                onEditSubject = { editingSubject = it },
                onDeleteSubject = { confirmDeleteSubject = it },
                onMoveSubject = { id, dir -> viewModel.moveSubject(id, dir) }
            )
        } else {
            SubjectDetailWorkspace(
                subject = openedSubject,
                state = state,
                searchQuery = searchQuery,
                onSearchChange = { searchQuery = it },
                filter = filter,
                onFilterChange = { filter = it },
                onBack = { onSelectSubject(null) },
                onEditSubject = { editingSubject = openedSubject },
                onAddUnit = { addUnitForSubject = openedSubject },
                onEditUnit = { editingUnit = it },
                onDeleteUnit = { confirmDeleteUnit = it },
                onAddLecture = { addLectureForUnit = it },
                onBulkAddLectures = { bulkAddForUnit = it },
                onEditLecture = { editingLecture = it },
                onToggleLecture = { lec, done -> viewModel.toggleLectureCompleted(lec, done) },
                onToggleBookmark = { lec -> viewModel.toggleBookmark(lec) },
                onScheduleRevision = { lec -> scheduleRevisionLecture = lec }
            )
        }
    }

    // --- DIALOGS ---

    if (showAddSubjectDialog || editingSubject != null) {
        SubjectEditorDialog(
            existing = editingSubject,
            defaultColorHex = SubjectPalette[state.subjects.size % SubjectPalette.size],
            onDismiss = { showAddSubjectDialog = false; editingSubject = null },
            onSave = { name, code, priority, colorHex, examDate ->
                viewModel.addOrUpdateSubject(editingSubject, name, code, priority, colorHex, examDate)
                showAddSubjectDialog = false
                editingSubject = null
            }
        )
    }

    addUnitForSubject?.let { sub ->
        val nextUnitNum = state.units.count { it.subjectId == sub.id } + 1
        UnitTitleDialog(
            title = "Add Unit to ${sub.name}",
            initialValue = "Unit $nextUnitNum",
            placeholder = "e.g., Unit $nextUnitNum: Mechanics",
            onDismiss = { addUnitForSubject = null },
            onConfirm = { title ->
                viewModel.addOrUpdateUnit(subjectId = sub.id, title = title)
                addUnitForSubject = null
            }
        )
    }

    editingUnit?.let { unit ->
        UnitTitleDialog(
            title = "Rename Unit",
            initialValue = unit.title,
            placeholder = "Unit name",
            onDismiss = { editingUnit = null },
            onConfirm = { title ->
                viewModel.addOrUpdateUnit(existing = unit, subjectId = unit.subjectId, title = title)
                editingUnit = null
            }
        )
    }

    addLectureForUnit?.let { unit ->
        val nextLecNum = state.lectures.count { it.unitId == unit.id } + 1
        LectureEditorDialog(
            existing = null,
            suggestedTitle = "Lecture $nextLecNum",
            onDismiss = { addLectureForUnit = null },
            onSave = { title, desc, dur ->
                viewModel.addOrUpdateUnitLecture(
                    existing = null,
                    subjectId = unit.subjectId,
                    unitId = unit.id,
                    title = title,
                    description = desc,
                    durationLabel = dur
                )
                addLectureForUnit = null
            }
        )
    }

    bulkAddForUnit?.let { unit ->
        val parentSub = state.subjects.firstOrNull { it.id == unit.subjectId }
        val (gradStart, gradEnd) = subjectGradientFor(parentSub?.colorHex ?: SubjectPalette.first())
        val existingCount = state.lectures.count { it.unitId == unit.id }
        BulkAddLecturesDialog(
            unitTitle = unit.title,
            existingCount = existingCount,
            accentStart = gradStart,
            accentEnd = gradEnd,
            onDismiss = { bulkAddForUnit = null },
            onConfirm = { count, prefix ->
                viewModel.bulkAddUnitLectures(
                    subjectId = unit.subjectId,
                    unitId = unit.id,
                    count = count,
                    prefix = prefix
                )
                bulkAddForUnit = null
            }
        )
    }

    editingLecture?.let { lec ->
        LectureEditorDialog(
            existing = lec,
            suggestedTitle = lec.title,
            onDismiss = { editingLecture = null },
            onSave = { title, desc, dur ->
                viewModel.addOrUpdateUnitLecture(
                    existing = lec,
                    subjectId = lec.subjectId,
                    unitId = lec.unitId,
                    title = title,
                    description = desc,
                    durationLabel = dur
                )
                editingLecture = null
            },
            onDelete = {
                viewModel.deleteLecture(lec)
                editingLecture = null
            },
            onMoveUp = {
                viewModel.moveUnitLecture(lec.unitId, lec.id, -1)
                editingLecture = null
            },
            onMoveDown = {
                viewModel.moveUnitLecture(lec.unitId, lec.id, 1)
                editingLecture = null
            }
        )
    }

    scheduleRevisionLecture?.let { lec ->
        ScheduleRevisionDialog(
            lecture = lec,
            onDismiss = { scheduleRevisionLecture = null },
            onConfirm = { date, notes ->
                viewModel.scheduleRevision(lecture = lec, scheduledDate = date, notes = notes)
                scheduleRevisionLecture = null
            }
        )
    }

    confirmDeleteSubject?.let { sub ->
        AlertDialog(
            onDismissRequest = { confirmDeleteSubject = null },
            title = { Text("Delete Subject") },
            text = { Text("Remove '${sub.name}' along with all its units and lectures?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteSubject(sub)
                        if (selectedSubjectId == sub.id) onSelectSubject(null)
                        confirmDeleteSubject = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralDanger)
                ) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { confirmDeleteSubject = null }) { Text("Cancel") } }
        )
    }

    confirmDeleteUnit?.let { unit ->
        AlertDialog(
            onDismissRequest = { confirmDeleteUnit = null },
            title = { Text("Delete Unit") },
            text = { Text("Remove '${unit.title}' and all its lectures?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteUnit(unit)
                        confirmDeleteUnit = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralDanger)
                ) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { confirmDeleteUnit = null }) { Text("Cancel") } }
        )
    }

    parsedDraft?.let { draft ->
        PdfSyllabusReviewDialog(
            draft = draft,
            onDismiss = { parsedDraft = null },
            onConfirm = { editedDraft, prio ->
                viewModel.confirmImportSyllabusDraft(editedDraft, prio)
                parsedDraft = null
            }
        )
    }
}

@Composable
private fun SubjectsOverviewArea(
    state: StudyFlowUiState,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    filter: LectureFilter,
    onFilterChange: (LectureFilter) -> Unit,
    isParsingPdf: Boolean,
    onAddSubject: () -> Unit,
    onImportPdf: () -> Unit,
    onOpenSubject: (SubjectEntity) -> Unit,
    onEditSubject: (SubjectEntity) -> Unit,
    onDeleteSubject: (SubjectEntity) -> Unit,
    onMoveSubject: (String, Int) -> Unit
) {
    val unitsBySubject = remember(state.units) { state.units.groupBy { it.subjectId } }
    val lecturesBySubject = remember(state.lectures) { state.lectures.groupBy { it.subjectId } }

    val queryLower = searchQuery.trim().lowercase()
    val filteredSubjects = remember(state.subjects, unitsBySubject, lecturesBySubject, queryLower, filter) {
        state.subjects.filter { sub ->
            val subUnits = unitsBySubject[sub.id].orEmpty()
            val subLectures = lecturesBySubject[sub.id].orEmpty()
            val matchesQuery = queryLower.isBlank() ||
                sub.name.lowercase().contains(queryLower) ||
                sub.code.lowercase().contains(queryLower) ||
                subUnits.any { it.title.lowercase().contains(queryLower) } ||
                subLectures.any { it.title.lowercase().contains(queryLower) }
            val matchesFilter = when (filter) {
                LectureFilter.ALL -> true
                LectureFilter.PENDING -> subLectures.isEmpty() || subLectures.any { !it.completed }
                LectureFilter.COMPLETED -> subLectures.isNotEmpty() && subLectures.all { it.completed }
            }
            matchesQuery && matchesFilter
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("syllabus_screen_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header & Actions
        item {
            StudyFlowGlassCard(glowAccent = true, cornerRadius = 24.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Subjects & Syllabus",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "${state.totalSubjects} Subjects • ${state.totalUnits} Units • ${state.completedLectures}/${state.totalLectures} Lectures",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = "${state.overallProgressPercent}%",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onAddSubject,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("add_subject_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Add Subject")
                    }
                    OutlinedButton(
                        onClick = onImportPdf,
                        enabled = !isParsingPdf,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("import_pdf_button")
                    ) {
                        if (isParsingPdf) {
                            CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(6.dp))
                            Text("Parsing...")
                        } else {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Import PDF")
                        }
                    }
                }
            }
        }

        // Search + Filter
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("Search subjects, units, lectures...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search syllabus") },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("syllabus_search_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LectureFilter.entries.forEach { f ->
                        FilterChip(
                            selected = filter == f,
                            onClick = { onFilterChange(f) },
                            label = { Text(f.label) },
                            modifier = Modifier.testTag("filter_${f.name.lowercase()}")
                        )
                    }
                }
            }
        }

        if (filteredSubjects.isEmpty()) {
            item {
                StudyFlowEmptyState(
                    icon = Icons.Rounded.AutoStories,
                    title = if (state.subjects.isEmpty()) "Create Your First Subject" else "No Matching Subjects",
                    subtitle = if (state.subjects.isEmpty()) {
                        "Add a colorful subject card, then organize it cleanly into Units and auto-numbered Unit Lectures."
                    } else {
                        "Try clearing your search or switching the filter."
                    },
                    actionLabel = if (state.subjects.isEmpty()) "Add First Subject" else null,
                    onAction = if (state.subjects.isEmpty()) onAddSubject else null
                )
            }
        } else {
            itemsIndexed(filteredSubjects, key = { _, s -> s.id }) { idx, subject ->
                val subUnits = unitsBySubject[subject.id].orEmpty()
                val subLectures = lecturesBySubject[subject.id].orEmpty()
                val done = subLectures.count { it.completed }
                val total = subLectures.size
                val pct = if (total == 0) 0 else ((done * 100f) / total).toInt().coerceIn(0, 100)

                StaggeredEntrance(idx) {
                    VibrantSubjectCard(
                        subject = subject,
                        unitCount = subUnits.size,
                        completedLectures = done,
                        totalLectures = total,
                        progressPercent = pct,
                        canMoveUp = idx > 0,
                        canMoveDown = idx < filteredSubjects.lastIndex,
                        onOpen = { onOpenSubject(subject) },
                        onEdit = { onEditSubject(subject) },
                        onDelete = { onDeleteSubject(subject) },
                        onMoveUp = { onMoveSubject(subject.id, -1) },
                        onMoveDown = { onMoveSubject(subject.id, 1) }
                    )
                }
            }
        }
    }
}

@Composable
private fun VibrantSubjectCard(
    subject: SubjectEntity,
    unitCount: Int,
    completedLectures: Int,
    totalLectures: Int,
    progressPercent: Int,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onOpen: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit
) {
    val (gradStart, gradEnd) = remember(subject.colorHex) { subjectGradientFor(subject.colorHex) }
    var menuExpanded by remember { mutableStateOf(false) }

    Surface(
        onClick = onOpen,
        shape = RoundedCornerShape(24.dp),
        color = Color.Transparent,
        shadowElevation = 8.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("subject_card_${subject.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(gradStart, gradEnd),
                        start = Offset(0f, 0f),
                        end = Offset(900f, 420f)
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        listOf(Color.White.copy(alpha = 0.42f), Color.White.copy(alpha = 0.08f))
                    ),
                    shape = RoundedCornerShape(24.dp)
                )
        ) {
            // Subtle glossy radial highlight in top-right
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color.White.copy(alpha = 0.18f), Color.Transparent),
                            center = Offset(720f, 60f),
                            radius = 480f
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (subject.code.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color.Black.copy(alpha = 0.24f)
                                ) {
                                    Text(
                                        text = subject.code.uppercase(),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = MonoFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color.White.copy(alpha = 0.20f)
                            ) {
                                Text(
                                    text = SubjectPriority.fromRaw(subject.priority).label.uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = MonoFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = subject.name,
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.Black.copy(alpha = 0.26f)
                        ) {
                            Text(
                                text = "$progressPercent%",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = MonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                        Box {
                            IconButton(
                                onClick = { menuExpanded = true },
                                modifier = Modifier
                                    .size(40.dp)
                                    .testTag("subject_menu_${subject.id}")
                            ) {
                                Icon(Icons.Rounded.MoreVert, contentDescription = "Subject options", tint = Color.White)
                            }
                            DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                                DropdownMenuItem(
                                    text = { Text("Edit Subject & Color") },
                                    leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null) },
                                    onClick = { menuExpanded = false; onEdit() }
                                )
                                if (canMoveUp) {
                                    DropdownMenuItem(
                                        text = { Text("Move Up") },
                                        leadingIcon = { Icon(Icons.Rounded.ArrowUpward, contentDescription = null) },
                                        onClick = { menuExpanded = false; onMoveUp() }
                                    )
                                }
                                if (canMoveDown) {
                                    DropdownMenuItem(
                                        text = { Text("Move Down") },
                                        leadingIcon = { Icon(Icons.Rounded.ArrowDownward, contentDescription = null) },
                                        onClick = { menuExpanded = false; onMoveDown() }
                                    )
                                }
                                DropdownMenuItem(
                                    text = { Text("Delete Subject", color = CoralDanger) },
                                    leadingIcon = { Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = CoralDanger) },
                                    onClick = { menuExpanded = false; onDelete() }
                                )
                            }
                        }
                    }
                }

                // White translucent progress bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.Black.copy(alpha = 0.22f))
                ) {
                    if (progressPercent > 0) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth((progressPercent / 100f).coerceIn(0.04f, 1f))
                                .clip(RoundedCornerShape(50))
                                .background(Color.White)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$unitCount ${if (unitCount == 1) "Unit" else "Units"} • $completedLectures/$totalLectures Lectures",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White.copy(alpha = 0.94f)
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Open",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Icon(
                            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Open ${subject.name}",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SubjectDetailWorkspace(
    subject: SubjectEntity,
    state: StudyFlowUiState,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    filter: LectureFilter,
    onFilterChange: (LectureFilter) -> Unit,
    onBack: () -> Unit,
    onEditSubject: () -> Unit,
    onAddUnit: () -> Unit,
    onEditUnit: (UnitEntity) -> Unit,
    onDeleteUnit: (UnitEntity) -> Unit,
    onAddLecture: (UnitEntity) -> Unit,
    onBulkAddLectures: (UnitEntity) -> Unit,
    onEditLecture: (LectureEntity) -> Unit,
    onToggleLecture: (LectureEntity, Boolean) -> Unit,
    onToggleBookmark: (LectureEntity) -> Unit,
    onScheduleRevision: (LectureEntity) -> Unit
) {
    val (gradStart, gradEnd) = remember(subject.colorHex) { subjectGradientFor(subject.colorHex) }
    val expandedUnits = remember(subject.id) { mutableStateMapOf<String, Boolean>() }
    val bookmarkedLectureIds = remember(state.bookmarks) { state.bookmarks.map { it.lectureId }.toSet() }

    val subjectUnits = remember(state.units, subject.id) {
        state.units.filter { it.subjectId == subject.id }.sortedWith(compareBy<UnitEntity> { it.sortOrder }.thenBy { it.createdAt })
    }
    val subjectLectures = remember(state.lectures, subject.id) {
        state.lectures.filter { it.subjectId == subject.id }
    }
    val lecturesByUnit = remember(subjectLectures) {
        subjectLectures
            .sortedWith(compareBy<LectureEntity> { it.sortOrder }.thenBy { it.createdAt })
            .groupBy { it.unitId }
    }

    val totalDone = subjectLectures.count { it.completed }
    val totalCount = subjectLectures.size
    val subjectPct = if (totalCount == 0) 0 else ((totalDone * 100f) / totalCount).toInt().coerceIn(0, 100)
    val queryLower = searchQuery.trim().lowercase()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("subject_detail_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Full-Color Gradient Subject Header
        item {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = Color.Transparent,
                shadowElevation = 10.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("subject_gradient_header")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(gradStart, gradEnd),
                                start = Offset(0f, 0f),
                                end = Offset(920f, 520f)
                            )
                        )
                        .border(
                            1.dp,
                            Color.White.copy(alpha = 0.35f),
                            RoundedCornerShape(26.dp)
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(Color.White.copy(alpha = 0.22f), Color.Transparent),
                                    center = Offset(780f, 80f),
                                    radius = 520f
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                onClick = onBack,
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.26f),
                                modifier = Modifier
                                    .size(44.dp)
                                    .testTag("subject_detail_back_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = "Back to subjects",
                                        tint = Color.White
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                if (subject.code.isNotBlank()) {
                                    Surface(shape = RoundedCornerShape(10.dp), color = Color.Black.copy(alpha = 0.24f)) {
                                        Text(
                                            text = subject.code.uppercase(),
                                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                                Surface(
                                    onClick = onEditSubject,
                                    shape = CircleShape,
                                    color = Color.Black.copy(alpha = 0.26f),
                                    modifier = Modifier
                                        .size(44.dp)
                                        .testTag("edit_opened_subject_button")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            Icons.Rounded.Palette,
                                            contentDescription = "Edit subject and color",
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = subject.name,
                                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Text(
                                text = buildString {
                                    append("${subjectUnits.size} ${if (subjectUnits.size == 1) "Unit" else "Units"}")
                                    append(" • $totalDone/$totalCount Lectures ($subjectPct%)")
                                    if (subject.examDate.isNotBlank()) append(" • Exam ${subject.examDate}")
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.92f)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(9.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color.Black.copy(alpha = 0.24f))
                        ) {
                            if (subjectPct > 0) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth((subjectPct / 100f).coerceIn(0.04f, 1f))
                                        .clip(RoundedCornerShape(50))
                                        .background(Color.White)
                                )
                            }
                        }

                        Button(
                            onClick = onAddUnit,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = gradStart
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("add_unit_header_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Add Unit",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }
        }

        // In-Subject Search & Filter
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("Filter units or lectures in ${subject.name}...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Filter lectures") },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear filter")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LectureFilter.entries.forEach { f ->
                        FilterChip(
                            selected = filter == f,
                            onClick = { onFilterChange(f) },
                            label = { Text(f.label) }
                        )
                    }
                }
            }
        }

        if (subjectUnits.isEmpty()) {
            item {
                StudyFlowEmptyState(
                    icon = Icons.Rounded.Layers,
                    title = "No Units in ${subject.name}",
                    subtitle = "Add your first unit (e.g., Unit 1), then add single or bulk auto-numbered lectures directly inside it.",
                    actionLabel = "Add Unit 1",
                    onAction = onAddUnit
                )
            }
        } else {
            itemsIndexed(subjectUnits, key = { _, u -> u.id }) { unitIdx, unit ->
                val allUnitLectures = lecturesByUnit[unit.id].orEmpty()
                val unitMatchesQuery = queryLower.isNotBlank() && unit.title.lowercase().contains(queryLower)
                val visibleLectures = allUnitLectures.filter { lec ->
                    val matchFilter = when (filter) {
                        LectureFilter.ALL -> true
                        LectureFilter.PENDING -> !lec.completed
                        LectureFilter.COMPLETED -> lec.completed
                    }
                    val matchQ = queryLower.isBlank() || unitMatchesQuery || lec.title.lowercase().contains(queryLower)
                    matchFilter && matchQ
                }
                val unitDone = allUnitLectures.count { it.completed }
                val unitTotal = allUnitLectures.size
                val unitPct = if (unitTotal == 0) 0 else ((unitDone * 100f) / unitTotal).toInt().coerceIn(0, 100)
                val isExpanded = expandedUnits[unit.id] ?: true

                if (queryLower.isBlank() || unitMatchesQuery || visibleLectures.isNotEmpty()) {
                    SubjectTintedUnitCard(
                        unitNumber = unitIdx + 1,
                        unit = unit,
                        gradStart = gradStart,
                        gradEnd = gradEnd,
                        allUnitLectures = allUnitLectures,
                        visibleLectures = visibleLectures,
                        doneCount = unitDone,
                        totalCount = unitTotal,
                        progressPercent = unitPct,
                        isExpanded = isExpanded,
                        bookmarkedLectureIds = bookmarkedLectureIds,
                        onToggleExpand = { expandedUnits[unit.id] = !isExpanded },
                        onEditUnit = { onEditUnit(unit) },
                        onDeleteUnit = { onDeleteUnit(unit) },
                        onAddLecture = { onAddLecture(unit) },
                        onBulkAddLectures = { onBulkAddLectures(unit) },
                        onToggleLecture = onToggleLecture,
                        onToggleBookmark = onToggleBookmark,
                        onScheduleRevision = onScheduleRevision,
                        onEditLecture = onEditLecture
                    )
                }
            }
        }
    }
}

@Composable
private fun SubjectTintedUnitCard(
    unitNumber: Int,
    unit: UnitEntity,
    gradStart: Color,
    gradEnd: Color,
    allUnitLectures: List<LectureEntity>,
    visibleLectures: List<LectureEntity>,
    doneCount: Int,
    totalCount: Int,
    progressPercent: Int,
    isExpanded: Boolean,
    bookmarkedLectureIds: Set<String>,
    onToggleExpand: () -> Unit,
    onEditUnit: () -> Unit,
    onDeleteUnit: () -> Unit,
    onAddLecture: () -> Unit,
    onBulkAddLectures: () -> Unit,
    onToggleLecture: (LectureEntity, Boolean) -> Unit,
    onToggleBookmark: (LectureEntity) -> Unit,
    onScheduleRevision: (LectureEntity) -> Unit,
    onEditLecture: (LectureEntity) -> Unit
) {
    val ext = LocalStudyFlowColors.current
    val indexLookup = remember(allUnitLectures) {
        allUnitLectures.mapIndexed { idx, lec -> lec.id to (idx + 1) }.toMap()
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = ext.cardSurface,
        border = BorderStroke(
            width = 1.2.dp,
            brush = Brush.linearGradient(listOf(gradStart.copy(alpha = 0.65f), gradEnd.copy(alpha = 0.35f)))
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("unit_card_${unit.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Vibrant top gradient accent strip
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .background(Brush.horizontalGradient(listOf(gradStart, gradEnd)))
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(gradStart.copy(alpha = 0.14f), Color.Transparent)
                        )
                    )
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Unit header row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onToggleExpand),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(Brush.linearGradient(listOf(gradStart, gradEnd))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "U$unitNumber",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = unit.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "$doneCount/$totalCount lectures completed ($progressPercent%)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onEditUnit, modifier = Modifier.size(40.dp)) {
                        Icon(
                            Icons.Rounded.Edit,
                            contentDescription = "Edit unit",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = onDeleteUnit, modifier = Modifier.size(40.dp)) {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete unit",
                            tint = CoralDanger,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Icon(
                        imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (isExpanded) "Collapse unit" else "Expand unit",
                        tint = gradEnd
                    )
                }

                // Unit progress bar in subject gradient
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50))
                        .background(ext.cardBorder.copy(alpha = 0.55f))
                ) {
                    if (progressPercent > 0) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth((progressPercent / 100f).coerceIn(0.04f, 1f))
                                .clip(RoundedCornerShape(50))
                                .background(Brush.horizontalGradient(listOf(gradStart, gradEnd)))
                        )
                    }
                }

                // Prominent Direct Action Row: + Lecture & + Bulk Add
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        onClick = onAddLecture,
                        shape = RoundedCornerShape(12.dp),
                        color = gradStart.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, gradStart.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 44.dp)
                            .testTag("unit_add_lecture_${unit.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "Add Lecture",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White,
                                maxLines = 1
                            )
                        }
                    }

                    Surface(
                        onClick = onBulkAddLectures,
                        shape = RoundedCornerShape(12.dp),
                        color = gradEnd.copy(alpha = 0.20f),
                        border = BorderStroke(1.dp, gradEnd.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 44.dp)
                            .testTag("unit_bulk_add_${unit.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.LibraryAdd, contentDescription = null, tint = Color.White, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "Bulk Add",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White,
                                maxLines = 1
                            )
                        }
                    }
                }

                // Auto-Numbered Unit Lectures List
                AnimatedVisibility(visible = isExpanded) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (visibleLectures.isEmpty()) {
                            Text(
                                text = if (totalCount == 0) {
                                    "No lectures yet. Tap 'Add Lecture' or 'Bulk Add' above."
                                } else {
                                    "No lectures match the active filter."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 6.dp)
                            )
                        } else {
                            visibleLectures.forEach { lec ->
                                val number = indexLookup[lec.id] ?: 1
                                val isBookmarked = lec.id in bookmarkedLectureIds
                                UnitLectureRow(
                                    lectureNumber = number,
                                    lecture = lec,
                                    gradStart = gradStart,
                                    gradEnd = gradEnd,
                                    isBookmarked = isBookmarked,
                                    onToggleComplete = { onToggleLecture(lec, it) },
                                    onToggleBookmark = { onToggleBookmark(lec) },
                                    onScheduleRevision = { onScheduleRevision(lec) },
                                    onEdit = { onEditLecture(lec) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UnitLectureRow(
    lectureNumber: Int,
    lecture: LectureEntity,
    gradStart: Color,
    gradEnd: Color,
    isBookmarked: Boolean,
    onToggleComplete: (Boolean) -> Unit,
    onToggleBookmark: () -> Unit,
    onScheduleRevision: () -> Unit,
    onEdit: () -> Unit
) {
    val ext = LocalStudyFlowColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (lecture.completed) ext.cardElevated.copy(alpha = 0.55f) else ext.cardElevated,
        border = BorderStroke(
            1.dp,
            if (lecture.completed) EmeraldSuccess.copy(alpha = 0.35f) else ext.cardBorder.copy(alpha = 0.7f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("lecture_row_${lecture.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 6.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AnimatedLectureCheckbox(
                checked = lecture.completed,
                onCheckedChange = onToggleComplete,
                testTag = "syllabus_lecture_check_${lecture.id}"
            )

            // Auto-number badge in subject gradient
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(
                        if (lecture.completed) {
                            Brush.linearGradient(listOf(EmeraldSuccess, EmeraldSuccess))
                        } else {
                            Brush.linearGradient(listOf(gradStart, gradEnd))
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "$lectureNumber",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    ),
                    color = if (lecture.completed) Color(0xFF002018) else Color.White
                )
            }

            Spacer(Modifier.width(10.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onEdit)
                    .padding(vertical = 6.dp)
            ) {
                Text(
                    text = lecture.title,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        textDecoration = if (lecture.completed) TextDecoration.LineThrough else TextDecoration.None
                    ),
                    color = if (lecture.completed) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onBackground,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (lecture.durationLabel.isNotBlank() || lecture.description.isNotBlank()) {
                    Text(
                        text = listOfNotNull(
                            lecture.durationLabel.takeIf { it.isNotBlank() }?.let { "Ref $it" },
                            lecture.description.takeIf { it.isNotBlank() }
                        ).joinToString(" • "),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            IconButton(onClick = onToggleBookmark, modifier = Modifier.size(38.dp)) {
                Icon(
                    imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                    contentDescription = "Bookmark lecture",
                    tint = if (isBookmarked) AmberWarning else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
            IconButton(onClick = onScheduleRevision, modifier = Modifier.size(38.dp)) {
                Icon(
                    imageVector = Icons.Rounded.HistoryEdu,
                    contentDescription = "Schedule revision",
                    tint = gradEnd,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
