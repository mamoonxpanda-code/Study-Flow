package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.NotificationPreferenceEntity
import com.example.data.local.StudyDaysMask
import com.example.domain.AnalyticsPdfExporter
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.StudyFlowUiState
import com.example.ui.viewmodel.StudyFlowViewModel
import com.example.worker.NotificationHelper
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class MoreDestination {
    HUB,
    REVISIONS,
    ANALYTICS,
    NOTES,
    SEMESTERS,
    SETTINGS
}

@Composable
fun MoreHubScreen(
    state: StudyFlowUiState,
    onNavigateSub: (MoreDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("more_hub_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Study Studio",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Offline tools, reports, notes & local backups",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Local Student Profile Banner
        item {
            StudyFlowGlassCard(
                glowAccent = true,
                onClick = { onNavigateSub(MoreDestination.SETTINGS) },
                modifier = Modifier.testTag("more_profile_card")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ScholarAvatarBadge(name = state.userProfile?.displayName ?: "S")
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = state.userProfile?.displayName ?: "Scholar",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = state.userProfile?.email?.ifBlank { "Offline Workspace" } ?: "Offline Workspace",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(6.dp))
                        OfflineStatusPill(label = "LOCAL DEVICE STORAGE")
                    }
                    Icon(
                        Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "Edit profile & settings",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 2x2 Bento Studio Grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StudioGridCard(
                    icon = Icons.Rounded.HistoryEdu,
                    accent = IndigoAccent,
                    title = "Revision Center",
                    subtitle = "${state.pendingRevisions.size} due • ${state.completedRevisions.size} done",
                    testTag = "more_revisions_card",
                    onClick = { onNavigateSub(MoreDestination.REVISIONS) },
                    modifier = Modifier.weight(1f)
                )
                StudioGridCard(
                    icon = Icons.Rounded.BarChart,
                    accent = MaterialTheme.colorScheme.secondary,
                    title = "Study Analytics",
                    subtitle = "${state.overallProgressPercent}% done • PDF",
                    testTag = "more_analytics_card",
                    onClick = { onNavigateSub(MoreDestination.ANALYTICS) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StudioGridCard(
                    icon = Icons.Rounded.Description,
                    accent = AmberWarning,
                    title = "Notes Vault",
                    subtitle = "${state.notes.size} notes • ${state.bookmarks.size} pins",
                    testTag = "more_notes_card",
                    onClick = { onNavigateSub(MoreDestination.NOTES) },
                    modifier = Modifier.weight(1f)
                )
                StudioGridCard(
                    icon = Icons.Rounded.School,
                    accent = MaterialTheme.colorScheme.primary,
                    title = "Semesters",
                    subtitle = "${state.semesters.size} saved • Archive",
                    testTag = "more_semesters_card",
                    onClick = { onNavigateSub(MoreDestination.SEMESTERS) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            MoreMenuItem(
                icon = Icons.Rounded.Tune,
                accent = MaterialTheme.colorScheme.primary,
                title = "Settings & Local Backups",
                subtitle = "Themes, notifications, profile, JSON export & restore",
                testTag = "more_settings_card",
                onClick = { onNavigateSub(MoreDestination.SETTINGS) }
            )
        }
    }
}

@Composable
private fun StudioGridCard(
    icon: ImageVector,
    accent: Color,
    title: String,
    subtitle: String,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    StudyFlowGlassCard(
        onClick = onClick,
        cornerRadius = 22.dp,
        contentPadding = PaddingValues(16.dp),
        modifier = modifier.testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(accent.copy(alpha = 0.17f))
                .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(24.dp))
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun MoreMenuItem(
    icon: ImageVector,
    accent: Color,
    title: String,
    subtitle: String,
    testTag: String,
    onClick: () -> Unit
) {
    StudyFlowGlassCard(
        onClick = onClick,
        modifier = Modifier.testTag(testTag)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(
                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ScholarAvatarBadge(name: String) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    Box(
        modifier = Modifier
            .size(56.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.linearGradient(listOf(primary.copy(alpha = 0.32f), secondary.copy(alpha = 0.24f))))
            .border(1.2.dp, Brush.linearGradient(listOf(primary, secondary)), RoundedCornerShape(18.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = name.trim().take(1).uppercase().ifBlank { "S" },
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsProfileScreen(
    state: StudyFlowUiState,
    viewModel: StudyFlowViewModel,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var hasNotifPerm by remember { mutableStateOf(NotificationHelper.hasNotificationPermission(context)) }
    val notifPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPerm = granted
    }

    val jsonImportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.importJsonBackup(context, uri)
        }
    }

    var showProfileDialog by remember { mutableStateOf(false) }
    var showExamDialog by remember { mutableStateOf(false) }

    val prefs = state.notificationPrefs ?: NotificationPreferenceEntity(userId = viewModel.currentUserId)
    val user = state.userProfile
    val studyMask = user?.studyDaysMask ?: StudyDaysMask.DEFAULT_MON_TO_SAT
    val dailyTarget = user?.dailyLectureTarget ?: 4

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Settings & Profile") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Editable Offline Scholar Profile Card
            item {
                StudyFlowGlassCard(glowAccent = true) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ScholarAvatarBadge(name = user?.displayName ?: "S")
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = user?.displayName ?: "Scholar",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = user?.email?.ifBlank { "Offline Workspace" } ?: "Offline Workspace",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(6.dp))
                            OfflineStatusPill(label = "100% ON-DEVICE")
                        }
                        FilledTonalIconButton(
                            onClick = { showProfileDialog = true },
                            modifier = Modifier.testTag("edit_profile_button")
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit local profile")
                        }
                    }
                }
            }

            // Studio Theme Preferences
            item {
                StudyFlowGlassCard {
                    Text("Studio Theme", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Switch between curated dark visual palettes",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StudyFlowThemeVariant.entries.forEach { variant ->
                            val swatchColor = when (variant) {
                                StudyFlowThemeVariant.OBSIDIAN_PRISM -> PrismViolet
                                StudyFlowThemeVariant.EMERALD_CARBON -> Color(0xFF10E8A8)
                                StudyFlowThemeVariant.SOLAR_EMBER -> Color(0xFFFF9F43)
                            }
                            FilterChip(
                                selected = state.themeVariant == variant,
                                onClick = { viewModel.updateThemeVariant(variant) },
                                leadingIcon = {
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .clip(CircleShape)
                                            .background(swatchColor)
                                    )
                                },
                                label = { Text(variant.chipTitle) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Study Target, Weekly Study Days & Exam Countdown
            item {
                StudyFlowGlassCard {
                    Text("Study Schedule & Exam Countdown", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Daily Lecture Target", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilledTonalIconButton(onClick = { viewModel.updateDailyTarget(dailyTarget - 1) }) {
                                Icon(Icons.Rounded.Remove, contentDescription = "Decrease")
                            }
                            Text(
                                text = "$dailyTarget",
                                style = MaterialTheme.typography.titleLarge.copy(fontFamily = MonoFontFamily),
                                color = MaterialTheme.colorScheme.secondary
                            )
                            FilledTonalIconButton(onClick = { viewModel.updateDailyTarget(dailyTarget + 1) }) {
                                Icon(Icons.Rounded.Add, contentDescription = "Increase")
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        StudyDaysMask.orderedDays.forEach { (bit, label) ->
                            val enabled = (studyMask and bit) != 0
                            Surface(
                                onClick = { viewModel.toggleStudyDay(bit) },
                                shape = RoundedCornerShape(10.dp),
                                color = if (enabled) MaterialTheme.colorScheme.primary.copy(alpha = 0.24f) else MaterialTheme.colorScheme.background.copy(alpha = 0.6f),
                                border = BorderStroke(
                                    1.dp,
                                    if (enabled) MaterialTheme.colorScheme.primary else LocalStudyFlowColors.current.cardBorder
                                )
                            ) {
                                Text(
                                    label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (enabled) MaterialTheme.colorScheme.onBackground else LocalStudyFlowColors.current.textMuted,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = { showExamDialog = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Rounded.Flag, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (state.effectiveExamDate.isBlank()) "Set Exam Countdown Date"
                            else "Exam: ${user?.examTitle?.ifBlank { "Exam" }} (${state.effectiveExamDate})"
                        )
                    }
                }
            }

            // Local Offline Notifications & Reminders
            item {
                StudyFlowGlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Offline Notifications", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                        if (!hasNotifPerm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            FilledTonalButton(
                                onClick = { notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }
                            ) { Text("Allow") }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    NotificationToggleRow(
                        title = "Midnight Daily Lecture Plan",
                        subtitle = "Generates next day's plan locally at 12:00 AM",
                        checked = prefs.dailyPlanEnabled,
                        onCheckedChange = { viewModel.updateNotificationPrefs(context, prefs.copy(dailyPlanEnabled = it)) }
                    )
                    NotificationToggleRow(
                        title = "Pending Lecture Reminder",
                        subtitle = "Scheduled at ${prefs.pendingLectureHour}:00 daily",
                        checked = prefs.pendingLectureEnabled,
                        onCheckedChange = { viewModel.updateNotificationPrefs(context, prefs.copy(pendingLectureEnabled = it)) }
                    )
                    NotificationToggleRow(
                        title = "Revision Due Reminder",
                        subtitle = "Alerts at ${prefs.revisionDueHour}:00 when manual revisions are due",
                        checked = prefs.revisionDueEnabled,
                        onCheckedChange = { viewModel.updateNotificationPrefs(context, prefs.copy(revisionDueEnabled = it)) }
                    )
                    NotificationToggleRow(
                        title = "Upcoming Deadline Reminder",
                        subtitle = "Alerts within 48 hours of due dates & exams",
                        checked = prefs.deadlineEnabled,
                        onCheckedChange = { viewModel.updateNotificationPrefs(context, prefs.copy(deadlineEnabled = it)) }
                    )
                    NotificationToggleRow(
                        title = "Daily Progress Summary",
                        subtitle = "Evening recap at ${prefs.dailySummaryHour}:00",
                        checked = prefs.dailySummaryEnabled,
                        onCheckedChange = { viewModel.updateNotificationPrefs(context, prefs.copy(dailySummaryEnabled = it)) }
                    )
                    NotificationToggleRow(
                        title = "Missed Target Reminders (2x/day)",
                        subtitle = "Check-ins at ${prefs.missedTargetFirstHour}:00 & ${prefs.missedTargetSecondHour}:00 if pending",
                        checked = prefs.missedTargetEnabled,
                        onCheckedChange = { viewModel.updateNotificationPrefs(context, prefs.copy(missedTargetEnabled = it)) }
                    )
                }
            }

            // Local JSON Backup & Restore (100% Offline)
            item {
                StudyFlowGlassCard {
                    Text("Local Backup & Restore", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Export all semesters, lectures, notes, and plans to a JSON file or restore anytime without internet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                scope.launch {
                                    viewModel.exportJsonBackup(context).onSuccess { file ->
                                        val uri = AnalyticsPdfExporter.getShareUri(context, file)
                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                            type = "application/json"
                                            putExtra(Intent.EXTRA_STREAM, uri)
                                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        }
                                        runCatching {
                                            context.startActivity(Intent.createChooser(intent, "Save StudyFlow Backup JSON"))
                                        }
                                    }
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("settings_export_json_button")
                        ) {
                            Icon(Icons.Rounded.FileDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Export JSON")
                        }
                        FilledTonalButton(
                            onClick = {
                                jsonImportLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                            },
                            enabled = !state.isImportingBackup,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("settings_import_json_button")
                        ) {
                            if (state.isImportingBackup) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Rounded.FileUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(6.dp))
                            Text("Restore JSON")
                        }
                    }

                    if (state.backups.isNotEmpty()) {
                        Spacer(Modifier.height(12.dp))
                        Text("Backup Activity", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        val fmt = remember { SimpleDateFormat("MMM d, HH:mm", Locale.US) }
                        state.backups.take(4).forEach { b ->
                            Text(
                                "• ${b.label} (${b.recordCount} records) — ${fmt.format(Date(b.backupAt))}",
                                style = MaterialTheme.typography.labelSmall,
                                color = LocalStudyFlowColors.current.textMuted,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            }

            // About StudyFlow Offline Edition
            item {
                StudyFlowGlassCard {
                    Text("About StudyFlow", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "StudyFlow v1.0 • Plan Smart. Study Better.\n100% Offline Android Edition powered by on-device Room SQLite, WorkManager reminders, local PDF syllabus import, and JSON backups. Zero accounts or internet required.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    if (showProfileDialog) {
        var nameInput by remember { mutableStateOf(user?.displayName ?: "Scholar") }
        var programInput by remember { mutableStateOf(user?.email ?: "Offline Workspace") }
        AlertDialog(
            onDismissRequest = { showProfileDialog = false },
            title = { Text("Edit Local Profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Your Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = programInput,
                        onValueChange = { programInput = it },
                        label = { Text("Course / Major (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.updateLocalProfile(nameInput, programInput)
                    showProfileDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showProfileDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showExamDialog) {
        var title by remember { mutableStateOf(user?.examTitle ?: "") }
        var date by remember { mutableStateOf(user?.examDate ?: "") }
        AlertDialog(
            onDismissRequest = { showExamDialog = false },
            title = { Text("Exam Countdown") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Leave date empty to hide the exam countdown from your Home dashboard.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Exam Name (e.g. Finals)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = date,
                        onValueChange = { date = it },
                        label = { Text("Exam Date (YYYY-MM-DD)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.updateExamCountdown(title, date)
                    showExamDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = {
                    viewModel.updateExamCountdown("", "")
                    showExamDialog = false
                }) { Text("Clear") }
            }
        )
    }
}

@Composable
private fun NotificationToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onBackground)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
