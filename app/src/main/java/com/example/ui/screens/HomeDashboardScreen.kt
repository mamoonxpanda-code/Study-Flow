package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.SubjectEntity
import com.example.data.local.TaskEntity
import com.example.data.repository.DateUtils
import com.example.domain.MotivationalQuotes
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.StudyFlowUiState
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun HomeDashboardScreen(
    state: StudyFlowUiState,
    onNavigateTab: (Int) -> Unit,
    onOpenSubject: (String) -> Unit,
    onOpenRevisions: () -> Unit,
    onOpenAnalytics: () -> Unit,
    onOpenNotes: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleTask: (TaskEntity, Boolean) -> Unit,
    onGeneratePlan: () -> Unit,
    modifier: Modifier = Modifier
) {
    val todayQuote = remember(state.todayIso) { MotivationalQuotes.quoteForToday(state.todayIso) }

    val weeklyPoints = remember(state.snapshots, state.completedLectures, state.todayIso) {
        val snapMap = state.snapshots.associateBy { it.snapshotDate }
        val dayFmt = SimpleDateFormat("EEE", Locale.US)
        (6 downTo 0).map { back ->
            val date = DateUtils.addDays(state.todayIso, -back)
            val label = dayFmt.format(DateUtils.parseCalendar(date).time)
            val value = if (date == state.todayIso) {
                state.todayPlannedLectures.count { it.completed }.coerceAtLeast(
                    snapMap[date]?.completedLectures?.let { todayTotal ->
                        val prevTotal = snapMap[DateUtils.addDays(date, -1)]?.completedLectures ?: 0
                        (todayTotal - prevTotal).coerceAtLeast(0)
                    } ?: 0
                )
            } else {
                val cur = snapMap[date]?.completedLectures ?: 0
                val prev = snapMap[DateUtils.addDays(date, -1)]?.completedLectures ?: 0
                (cur - prev).coerceAtLeast(0)
            }
            WeeklyBarPoint(dayLabel = label, value = value)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("home_dashboard_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Redesigned Studio Header
        item {
            StaggeredEntrance(0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OfflineStatusPill(label = "OFFLINE")
                            Text(
                                text = state.viewingSemester?.name ?: "StudyFlow",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Hi, ${state.userProfile?.displayName?.substringBefore(" ") ?: "Scholar"}",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Streak Flame Pill
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = AmberWarning.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Rounded.LocalFireDepartment,
                                    contentDescription = "Study streak",
                                    tint = AmberWarning,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "${state.userProfile?.streakDays ?: 0}d",
                                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily),
                                    color = AmberWarning
                                )
                            }
                        }

                        Surface(
                            onClick = onOpenSettings,
                            shape = CircleShape,
                            color = LocalStudyFlowColors.current.cardSurface,
                            border = BorderStroke(1.dp, LocalStudyFlowColors.current.cardBorder),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("home_settings_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Rounded.Tune,
                                    contentDescription = "Open settings",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Archived semester alert banner
        if (state.isViewingArchived) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = AmberWarning.copy(alpha = 0.13f),
                    border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.42f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Inventory2, contentDescription = null, tint = AmberWarning)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Viewing archived semester (${state.viewingSemester?.name}). Open Semester Manager in Studio to switch back.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }
        }

        // Hero Command Center Card
        item {
            StaggeredEntrance(1) {
                StudyFlowGlassCard(
                    glowAccent = true,
                    cornerRadius = 26.dp,
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        AsyncImage(
                            model = R.drawable.img_studyflow_hero_1796795747713,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .matchParentSize()
                                .alpha(0.14f)
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AnimatedCircularProgressRing(
                                    progressPercent = state.todayProgressPercent,
                                    size = 132.dp,
                                    strokeWidth = 12.dp,
                                    centerLabel = if (state.todayPlannedLectures.isNotEmpty()) "Today" else "Syllabus"
                                )
                                Spacer(Modifier.width(16.dp))
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "Daily Momentum",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    val doneToday = state.todayPlannedLectures.count { it.completed }
                                    val totalToday = state.todayPlannedLectures.size
                                    Text(
                                        text = if (totalToday > 0) {
                                            "$doneToday of $totalToday planned lectures done today"
                                        } else {
                                            "${state.completedLectures} of ${state.totalLectures} syllabus lectures finished"
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    FilledTonalButton(
                                        onClick = {
                                            onGeneratePlan()
                                            onNavigateTab(2)
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                        modifier = Modifier
                                            .heightIn(min = 42.dp)
                                            .testTag("home_open_plan_button")
                                    ) {
                                        Text(
                                            text = if (totalToday > 0) "View Today's Plan" else "Generate Plan",
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Icon(
                                            Icons.AutoMirrored.Rounded.ArrowForward,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "OVERALL SYLLABUS COMPLETION",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "${state.overallProgressPercent}% (${state.completedLectures}/${state.totalLectures})",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                                AnimatedGlowProgressBar(
                                    progress = state.overallProgressPercent / 100f,
                                    height = 8.dp
                                )
                            }
                        }
                    }
                }
            }
        }

        // Exam Countdown Banner (only when user set an exam date)
        val examDays = state.examCountdownDays
        if (examDays != null) {
            item {
                StaggeredEntrance(2) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = CoralDanger.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, CoralDanger.copy(alpha = 0.42f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("exam_countdown_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(CoralDanger.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.Flag, contentDescription = "Exam countdown", tint = CoralDanger)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = state.userProfile?.examTitle?.ifBlank { "Upcoming Exam" } ?: "Upcoming Exam",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Text(
                                        text = DateUtils.shortLabel(state.effectiveExamDate),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = CoralDanger.copy(alpha = 0.22f)
                            ) {
                                Text(
                                    text = when {
                                        examDays > 0 -> "${examDays}d left"
                                        examDays == 0 -> "Today!"
                                        else -> "Done"
                                    },
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily),
                                    color = CoralDanger,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Vibrant Subject-Wise Progress Cards
        item {
            StaggeredEntrance(2) {
                val unitsBySub = remember(state.units) { state.units.groupBy { it.subjectId } }
                val lecsBySub = remember(state.lectures) { state.lectures.groupBy { it.subjectId } }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "Subject Progress",
                        actionLabel = "All Subjects",
                        onAction = { onNavigateTab(1) }
                    )
                    if (state.subjects.isEmpty()) {
                        Surface(
                            onClick = { onNavigateTab(1) },
                            shape = RoundedCornerShape(22.dp),
                            color = Color.Transparent,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("home_add_first_subject_card")
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.linearGradient(
                                            listOf(SubjectColorThemes[0].start, SubjectColorThemes[0].end)
                                        )
                                    )
                                    .padding(18.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Add Your First Subject",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = Color.White
                                        )
                                        Spacer(Modifier.height(3.dp))
                                        Text(
                                            text = "Create colorful subjects with units and auto-numbered lectures",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.88f)
                                        )
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.24f)) {
                                        Icon(
                                            Icons.Rounded.Add,
                                            contentDescription = "Add subject",
                                            tint = Color.White,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("home_subject_progress_row")
                        ) {
                            items(state.subjects, key = { it.id }) { subject ->
                                val subUnits = unitsBySub[subject.id].orEmpty().size
                                val subLecs = lecsBySub[subject.id].orEmpty()
                                val done = subLecs.count { it.completed }
                                val total = subLecs.size
                                val pct = if (total == 0) 0 else ((done * 100f) / total).toInt().coerceIn(0, 100)

                                HomeSubjectProgressCard(
                                    subject = subject,
                                    unitCount = subUnits,
                                    completedLectures = done,
                                    totalLectures = total,
                                    progressPercent = pct,
                                    onClick = { onOpenSubject(subject.id) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Bento Quick Actions Grid (2x2)
        item {
            StaggeredEntrance(3) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = "Quick Workspace")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        BentoActionTile(
                            title = "Subjects & Units",
                            subtitle = "${state.totalSubjects} subjects • ${state.totalLectures} lectures",
                            icon = Icons.Rounded.MenuBook,
                            accent = MaterialTheme.colorScheme.primary,
                            testTag = "home_quick_syllabus",
                            onClick = { onNavigateTab(1) },
                            modifier = Modifier.weight(1f)
                        )
                        BentoActionTile(
                            title = "Revisions",
                            subtitle = "${state.pendingRevisions.size} due • ${state.completedRevisions.size} done",
                            icon = Icons.Rounded.HistoryEdu,
                            accent = IndigoAccent,
                            testTag = "home_quick_revisions",
                            onClick = onOpenRevisions,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        BentoActionTile(
                            title = "Analytics",
                            subtitle = "Reports & PDF export",
                            icon = Icons.Rounded.BarChart,
                            accent = MaterialTheme.colorScheme.secondary,
                            testTag = "home_quick_analytics",
                            onClick = onOpenAnalytics,
                            modifier = Modifier.weight(1f)
                        )
                        BentoActionTile(
                            title = "Notes Vault",
                            subtitle = "${state.notes.size} notes • ${state.bookmarks.size} pins",
                            icon = Icons.Rounded.Description,
                            accent = AmberWarning,
                            testTag = "home_quick_notes",
                            onClick = onOpenNotes,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Asymmetric Bento Syllabus Metrics
        item {
            StaggeredEntrance(3) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = "Progress Snapshot", actionLabel = "Manage", onAction = { onNavigateTab(1) })
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        BentoMetricCard(
                            label = "Completed",
                            value = state.completedLectures,
                            icon = Icons.Rounded.CheckCircle,
                            accent = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.weight(1f)
                        )
                        BentoMetricCard(
                            label = "Pending",
                            value = state.pendingLectures,
                            icon = Icons.Rounded.PendingActions,
                            accent = AmberWarning,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CompactChipMetric("Subjects", state.totalSubjects, MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                        CompactChipMetric("Units", state.totalUnits, MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
                        CompactChipMetric("Lectures", state.totalLectures, IndigoAccent, Modifier.weight(1f))
                    }
                }
            }
        }

        // Weekly Activity Chart
        item {
            StaggeredEntrance(4) {
                StudyFlowGlassCard {
                    SectionHeader(title = "7-Day Momentum", actionLabel = "Analytics", onAction = onOpenAnalytics)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Lectures completed each day over the past week",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(14.dp))
                    AnimatedWeeklyProgressChart(points = weeklyPoints)
                }
            }
        }

        // Today's Tasks
        item {
            StaggeredEntrance(5) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = "Today's Tasks", actionLabel = "Calendar", onAction = { onNavigateTab(3) })
                    if (state.todayTasks.isEmpty()) {
                        StudyFlowGlassCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.TaskAlt, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    "Clear task list for today. Focus on your planned lectures!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        state.todayTasks.take(5).forEach { task ->
                            StudyFlowGlassCard(contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AnimatedLectureCheckbox(
                                        checked = task.completed,
                                        onCheckedChange = { onToggleTask(task, it) },
                                        testTag = "home_task_check_${task.id}"
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(task.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onBackground)
                                        Text(
                                            text = "Due ${DateUtils.shortLabel(task.dueDate)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    PriorityBadge(task.priority)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Upcoming Deadlines
        item {
            StaggeredEntrance(6) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(title = "Upcoming Deadlines", actionLabel = "Add", onAction = { onNavigateTab(3) })
                    if (state.upcomingDeadlines.isEmpty()) {
                        StudyFlowGlassCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.EventAvailable, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    "No upcoming exams or deadlines yet. Add milestones in Calendar.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        state.upcomingDeadlines.take(4).forEach { deadline ->
                            val daysLeft = DateUtils.daysBetween(state.todayIso, deadline.dueDate)
                            StudyFlowGlassCard(contentPadding = PaddingValues(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(deadline.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onBackground)
                                        Text(
                                            text = "${deadline.taskType} • ${DateUtils.shortLabel(deadline.dueDate)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (daysLeft <= 2) CoralDanger.copy(alpha = 0.18f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                                    ) {
                                        Text(
                                            text = if (daysLeft == 0) "Today" else "${daysLeft}d left",
                                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                                            color = if (daysLeft <= 2) CoralDanger else MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Daily Focus Quote
        item {
            StaggeredEntrance(7) {
                StudyFlowGlassCard {
                    Row(verticalAlignment = Alignment.Top) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.FormatQuote,
                                contentDescription = "Daily quote",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "DAILY FOCUS QUOTE",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "\"$todayQuote\"",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(18.dp)) }
    }
}

@Composable
private fun BentoActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    StudyFlowGlassCard(
        onClick = onClick,
        cornerRadius = 20.dp,
        contentPadding = PaddingValues(14.dp),
        modifier = modifier.testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(accent.copy(alpha = 0.18f))
                .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(21.dp))
        }
        Spacer(Modifier.height(12.dp))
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
private fun BentoMetricCard(
    label: String,
    value: Int,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    StudyFlowGlassCard(
        modifier = modifier,
        cornerRadius = 20.dp,
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                AnimatedCounterText(
                    targetValue = value,
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(22.dp))
            }
        }
    }
}

@Composable
private fun CompactChipMetric(
    label: String,
    value: Int,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = LocalStudyFlowColors.current.cardSurface,
        border = BorderStroke(1.dp, LocalStudyFlowColors.current.cardBorder)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedCounterText(
                targetValue = value,
                style = MaterialTheme.typography.titleLarge,
                color = accent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun HomeSubjectProgressCard(
    subject: SubjectEntity,
    unitCount: Int,
    completedLectures: Int,
    totalLectures: Int,
    progressPercent: Int,
    onClick: () -> Unit
) {
    val (gradStart, gradEnd) = remember(subject.colorHex) { subjectGradientFor(subject.colorHex) }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = Color.Transparent,
        shadowElevation = 6.dp,
        modifier = Modifier
            .width(214.dp)
            .testTag("home_subject_card_${subject.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(gradStart, gradEnd),
                        start = Offset(0f, 0f),
                        end = Offset(520f, 360f)
                    )
                )
                .border(
                    1.dp,
                    Color.White.copy(alpha = 0.34f),
                    RoundedCornerShape(22.dp)
                )
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color.White.copy(alpha = 0.20f), Color.Transparent),
                            center = Offset(420f, 40f),
                            radius = 280f
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(15.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.Black.copy(alpha = 0.24f)
                    ) {
                        Text(
                            text = subject.code.ifBlank { "${unitCount}U" }.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = "$progressPercent%",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color.White
                    )
                }

                Text(
                    text = subject.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.Black.copy(alpha = 0.22f))
                ) {
                    if (progressPercent > 0) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth((progressPercent / 100f).coerceIn(0.06f, 1f))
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
                        text = "$completedLectures/$totalLectures lectures",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White.copy(alpha = 0.92f)
                    )
                    Text(
                        text = "$unitCount ${if (unitCount == 1) "unit" else "units"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.84f)
                    )
                }
            }
        }
    }
}

