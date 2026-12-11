package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.*
import com.example.data.repository.DateUtils
import com.example.domain.DraftChapter
import com.example.domain.DraftUnit
import com.example.domain.ParsedSyllabusDraft
import com.example.ui.theme.*

@Composable
internal fun SubjectEditorDialog(
    existing: SubjectEntity?,
    defaultColorHex: String,
    onDismiss: () -> Unit,
    onSave: (String, String, SubjectPriority, String, String) -> Unit
) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var code by remember { mutableStateOf(existing?.code ?: "") }
    var priority by remember { mutableStateOf(SubjectPriority.fromRaw(existing?.priority)) }
    var colorHex by remember { mutableStateOf(existing?.colorHex ?: defaultColorHex) }
    var examDate by remember { mutableStateOf(existing?.examDate ?: "") }

    val (previewStart, previewEnd) = remember(colorHex) { subjectGradientFor(colorHex) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "Add Subject" else "Edit Subject") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Live gradient preview banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.linearGradient(listOf(previewStart, previewEnd)))
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = name.trim().ifBlank { "Your Colorful Subject" },
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            maxLines = 1
                        )
                        if (code.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color.White.copy(alpha = 0.22f)
                            ) {
                                Text(
                                    text = code.trim().uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Subject Name *") },
                    placeholder = { Text("e.g., Physics, Data Structures") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("subject_name_input")
                )
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it },
                    label = { Text("Subject Code (optional)") },
                    placeholder = { Text("e.g., CS201") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = examDate,
                    onValueChange = { examDate = it },
                    label = { Text("Exam Date (optional, YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Priority", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SubjectPriority.entries.forEach { p ->
                        FilterChip(
                            selected = priority == p,
                            onClick = { priority = p },
                            label = { Text(p.label) }
                        )
                    }
                }

                Text("Subject Gradient Theme", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(SubjectColorThemes, key = { it.idHex }) { theme ->
                        val selected = colorHex.equals(theme.idHex, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(theme.start, theme.end)))
                                .border(
                                    width = if (selected) 3.dp else 1.dp,
                                    color = if (selected) Color.White else Color.White.copy(alpha = 0.25f),
                                    shape = CircleShape
                                )
                                .clickable { colorHex = theme.idHex }
                                .testTag("subject_color_${theme.idHex}"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(
                                    Icons.Rounded.Check,
                                    contentDescription = "Selected ${theme.name}",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, code, priority, colorHex, examDate) },
                enabled = name.isNotBlank(),
                modifier = Modifier.testTag("save_subject_button")
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
internal fun UnitTitleDialog(
    title: String,
    initialValue: String,
    placeholder: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var text by remember { mutableStateOf(initialValue) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("Unit Name *") },
                placeholder = { Text(placeholder) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("unit_title_input")
            )
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(text) },
                enabled = text.isNotBlank(),
                modifier = Modifier.testTag("save_unit_button")
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
internal fun LectureEditorDialog(
    existing: LectureEntity?,
    suggestedTitle: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit,
    onDelete: (() -> Unit)? = null,
    onMoveUp: (() -> Unit)? = null,
    onMoveDown: (() -> Unit)? = null
) {
    var title by remember { mutableStateOf(existing?.title ?: suggestedTitle) }
    var description by remember { mutableStateOf(existing?.description ?: "") }
    var durationLabel by remember { mutableStateOf(existing?.durationLabel ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "Add Unit Lecture" else "Edit Lecture") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Lecture Title *") },
                    placeholder = { Text(suggestedTitle) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("lecture_title_input")
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Topic / Notes (optional)") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = durationLabel,
                    onValueChange = { durationLabel = it },
                    label = { Text("Reference Video Length (optional)") },
                    placeholder = { Text("e.g., 45m (info only)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (existing != null && (onMoveUp != null || onMoveDown != null)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (onMoveUp != null) {
                            OutlinedButton(onClick = onMoveUp, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Rounded.ArrowUpward, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Move Up")
                            }
                        }
                        if (onMoveDown != null) {
                            OutlinedButton(onClick = onMoveDown, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Rounded.ArrowDownward, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Move Down")
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (onDelete != null) {
                    TextButton(
                        onClick = onDelete,
                        colors = ButtonDefaults.textButtonColors(contentColor = CoralDanger)
                    ) { Text("Delete") }
                }
                Button(
                    onClick = { onSave(title, description, durationLabel) },
                    enabled = title.isNotBlank(),
                    modifier = Modifier.testTag("save_lecture_button")
                ) { Text("Save") }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
internal fun BulkAddLecturesDialog(
    unitTitle: String,
    existingCount: Int,
    accentStart: Color,
    accentEnd: Color,
    onDismiss: () -> Unit,
    onConfirm: (count: Int, prefix: String) -> Unit
) {
    var countText by remember { mutableStateOf("5") }
    var prefix by remember { mutableStateOf("Lecture") }
    val count = (countText.toIntOrNull() ?: 0).coerceIn(0, 50)
    val startNum = existingCount + 1
    val endNum = existingCount + count
    val cleanPrefix = prefix.trim().ifBlank { "Lecture" }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Bulk Add Lectures") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Add multiple auto-numbered lectures into $unitTitle in one tap.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = "Quick Count",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(3, 5, 10, 15, 20).forEach { preset ->
                        val isSelected = count == preset
                        Surface(
                            onClick = { countText = preset.toString() },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) accentStart.copy(alpha = 0.24f) else LocalStudyFlowColors.current.cardElevated,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) accentStart else LocalStudyFlowColors.current.cardBorder
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 42.dp)
                                .testTag("bulk_preset_$preset")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "+$preset",
                                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily),
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = countText,
                        onValueChange = { countText = it.filter(Char::isDigit).take(2) },
                        label = { Text("Count (1–50)") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(0.9f)
                            .testTag("bulk_count_input")
                    )
                    OutlinedTextField(
                        value = prefix,
                        onValueChange = { prefix = it },
                        label = { Text("Label Prefix") },
                        placeholder = { Text("Lecture") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1.3f)
                            .testTag("bulk_prefix_input")
                    )
                }

                if (count > 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Brush.horizontalGradient(listOf(accentStart.copy(alpha = 0.22f), accentEnd.copy(alpha = 0.16f))))
                            .border(1.dp, accentStart.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        val previewText = when {
                            count == 1 -> "Will create: $cleanPrefix $startNum"
                            count == 2 -> "Will create: $cleanPrefix $startNum, $cleanPrefix $endNum"
                            else -> "Will create: $cleanPrefix $startNum, $cleanPrefix ${startNum + 1} … $cleanPrefix $endNum"
                        }
                        Text(
                            text = previewText,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(count.coerceIn(1, 50), cleanPrefix) },
                enabled = count in 1..50,
                modifier = Modifier.testTag("confirm_bulk_add_button")
            ) { Text("Add $count Lectures") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
internal fun ScheduleRevisionDialog(
    lecture: LectureEntity,
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    val today = DateUtils.todayIso()
    var date by remember { mutableStateOf(DateUtils.addDays(today, 2)) }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Schedule Manual Revision") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Lecture: ${lecture.title}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text("Revision Date (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Tomorrow" to 1, "+3d" to 3, "+7d" to 7).forEach { (lbl, days) ->
                        AssistChip(
                            onClick = { date = DateUtils.addDays(today, days) },
                            label = { Text(lbl) }
                        )
                    }
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Revision Focus Notes (optional)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(date, notes) }) { Text("Schedule") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
internal fun PdfSyllabusReviewDialog(
    draft: ParsedSyllabusDraft,
    onDismiss: () -> Unit,
    onConfirm: (ParsedSyllabusDraft, SubjectPriority) -> Unit
) {
    var subjectName by remember { mutableStateOf(draft.subjectName) }
    var subjectCode by remember { mutableStateOf(draft.subjectCode) }
    var priority by remember { mutableStateOf(SubjectPriority.MEDIUM) }
    val unitsState = remember {
        mutableStateListOf<Pair<String, List<String>>>().apply {
            draft.units.forEach { du ->
                val flattened = du.chapters.flatMap { it.lectures }.map { it.trim() }.filter { it.isNotBlank() }
                add(du.title to flattened)
            }
        }
    }
    val totalLectures = unitsState.sumOf { it.second.size }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Review Imported Syllabus") },
        text = {
            LazyColumn(
                modifier = Modifier.heightIn(max = 390.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Text(
                        "Extracted ${unitsState.size} units and $totalLectures lectures ready to import.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                item {
                    OutlinedTextField(
                        value = subjectName,
                        onValueChange = { subjectName = it },
                        label = { Text("Subject Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    OutlinedTextField(
                        value = subjectCode,
                        onValueChange = { subjectCode = it },
                        label = { Text("Subject Code") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SubjectPriority.entries.forEach { p ->
                            FilterChip(selected = priority == p, onClick = { priority = p }, label = { Text(p.label) })
                        }
                    }
                }
                items(unitsState.indices.toList()) { idx ->
                    val (uTitle, lecs) = unitsState[idx]
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = LocalStudyFlowColors.current.cardElevated
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(uTitle, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.secondary)
                            Text(
                                "${lecs.size} lectures: ${lecs.take(3).joinToString(", ")}${if (lecs.size > 3) "…" else ""}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val rebuilt = draft.copy(
                        subjectName = subjectName,
                        subjectCode = subjectCode,
                        units = unitsState.map { (uTitle, lecs) ->
                            DraftUnit(
                                title = uTitle,
                                chapters = listOf(DraftChapter(title = uTitle, lectures = lecs.toMutableList()))
                            )
                        }
                    )
                    onConfirm(rebuilt, priority)
                },
                enabled = subjectName.isNotBlank()
            ) { Text("Import Syllabus") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
