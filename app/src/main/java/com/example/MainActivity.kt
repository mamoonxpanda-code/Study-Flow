package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.local.StudyFlowDatabase
import com.example.data.repository.StudyFlowRepository
import com.example.domain.SmartLecturePlannerEngine
import com.example.ui.auth.StudyFlowSplashScreen
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.StudyFlowViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StudyFlowRoot()
        }
    }
}

private data class MainNavTab(
    val index: Int,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val StudyFlowTabs = listOf(
    MainNavTab(0, "Home", Icons.Rounded.SpaceDashboard, Icons.Outlined.SpaceDashboard, "nav_tab_home"),
    MainNavTab(1, "Syllabus", Icons.Rounded.MenuBook, Icons.Outlined.MenuBook, "nav_tab_syllabus"),
    MainNavTab(2, "Planner", Icons.Rounded.AutoGraph, Icons.Outlined.AutoGraph, "nav_tab_planner"),
    MainNavTab(3, "Calendar", Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth, "nav_tab_calendar"),
    MainNavTab(4, "Studio", Icons.Rounded.Widgets, Icons.Outlined.Widgets, "nav_tab_more")
)

@Composable
fun StudyFlowRoot() {
    var showSplash by remember { mutableStateOf(true) }

    val viewModel: StudyFlowViewModel = viewModel(
        key = StudyFlowRepository.LOCAL_USER_ID,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val localDb = StudyFlowDatabase.getInstance(app)
                val repo = StudyFlowRepository(localDb)
                val planner = SmartLecturePlannerEngine(repo)
                StudyFlowViewModel(
                    repository = repo,
                    plannerEngine = planner,
                    currentUserId = StudyFlowRepository.LOCAL_USER_ID
                )
            }
        }
    )

    val state by viewModel.uiState.collectAsStateWithLifecycle()

    StudyFlowTheme(variant = state.themeVariant) {
        Crossfade(
            targetState = showSplash,
            animationSpec = tween(380),
            label = "splash_transition"
        ) { splash ->
            if (splash) {
                StudyFlowSplashScreen(onFinished = { showSplash = false })
            } else {
                StudyFlowOfflineShell(
                    state = state,
                    viewModel = viewModel
                )
            }
        }
    }
}

@Composable
private fun StudyFlowOfflineShell(
    state: com.example.ui.viewmodel.StudyFlowUiState,
    viewModel: StudyFlowViewModel
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.statusMessage, state.errorMessage) {
        val msg = state.errorMessage ?: state.statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
            viewModel.clearMessages()
        }
    }

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var selectedSubjectId by rememberSaveable { mutableStateOf<String?>(null) }
    var moreSubScreen by rememberSaveable { mutableStateOf(MoreDestination.HUB) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val useNavRail = maxWidth >= 680.dp

        if (selectedTab == 4 && moreSubScreen != MoreDestination.HUB) {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets.safeDrawing
            ) { innerPadding ->
                Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                    AnimatedContent(
                        targetState = moreSubScreen,
                        transitionSpec = {
                            (fadeIn(tween(220)) + slideInHorizontally { it / 8 }) togetherWith
                                (fadeOut(tween(180)) + slideOutHorizontally { -it / 8 })
                        },
                        label = "more_sub_transition"
                    ) { dest ->
                        when (dest) {
                            MoreDestination.REVISIONS -> RevisionCenterScreen(
                                state = state,
                                viewModel = viewModel,
                                onBack = { moreSubScreen = MoreDestination.HUB }
                            )
                            MoreDestination.ANALYTICS -> StudyAnalyticsScreen(
                                state = state,
                                viewModel = viewModel,
                                onBack = { moreSubScreen = MoreDestination.HUB }
                            )
                            MoreDestination.NOTES -> NotesBookmarksScreen(
                                state = state,
                                viewModel = viewModel,
                                onBack = { moreSubScreen = MoreDestination.HUB }
                            )
                            MoreDestination.SEMESTERS -> SemesterManagerScreen(
                                state = state,
                                viewModel = viewModel,
                                onOpenAnalytics = { moreSubScreen = MoreDestination.ANALYTICS },
                                onBack = { moreSubScreen = MoreDestination.HUB }
                            )
                            MoreDestination.SETTINGS -> SettingsProfileScreen(
                                state = state,
                                viewModel = viewModel,
                                onBack = { moreSubScreen = MoreDestination.HUB }
                            )
                            MoreDestination.HUB -> Unit
                        }
                    }
                }
            }
        } else if (useNavRail) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                NavigationRail(
                    containerColor = LocalStudyFlowColors.current.navDockSurface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ) {
                    Spacer(Modifier.height(16.dp))
                    StudyFlowTabs.forEach { tab ->
                        val selected = selectedTab == tab.index
                        NavigationRailItem(
                            selected = selected,
                            onClick = {
                                if (tab.index == 1 && selectedTab == 1) selectedSubjectId = null
                                selectedTab = tab.index
                                if (tab.index == 4) moreSubScreen = MoreDestination.HUB
                            },
                            icon = {
                                Icon(
                                    if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label
                                )
                            },
                            label = { Text(tab.label) },
                            modifier = Modifier.testTag(tab.testTag)
                        )
                    }
                }
                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    modifier = Modifier.weight(1f)
                ) { pad ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(pad)
                            .widthIn(max = 760.dp)
                            .align(Alignment.CenterVertically)
                    ) {
                        MainTabBody(
                            selectedTab = selectedTab,
                            selectedSubjectId = selectedSubjectId,
                            state = state,
                            viewModel = viewModel,
                            onSelectTab = { idx ->
                                if (idx == 1 && selectedTab == 1) selectedSubjectId = null
                                selectedTab = idx
                            },
                            onSelectSubject = { selectedSubjectId = it },
                            onOpenSubject = { subjectId ->
                                selectedSubjectId = subjectId
                                selectedTab = 1
                            },
                            onOpenMoreSub = { sub ->
                                selectedTab = 4
                                moreSubScreen = sub
                            }
                        )
                    }
                }
            }
        } else {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    FloatingCapsuleNavBar(
                        selectedTab = selectedTab,
                        onSelectTab = { idx ->
                            if (idx == 1 && selectedTab == 1) selectedSubjectId = null
                            selectedTab = idx
                            if (idx == 4) moreSubScreen = MoreDestination.HUB
                        }
                    )
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    MainTabBody(
                        selectedTab = selectedTab,
                        selectedSubjectId = selectedSubjectId,
                        state = state,
                        viewModel = viewModel,
                        onSelectTab = { idx ->
                            if (idx == 1 && selectedTab == 1) selectedSubjectId = null
                            selectedTab = idx
                        },
                        onSelectSubject = { selectedSubjectId = it },
                        onOpenSubject = { subjectId ->
                            selectedSubjectId = subjectId
                            selectedTab = 1
                        },
                        onOpenMoreSub = { sub ->
                            selectedTab = 4
                            moreSubScreen = sub
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun FloatingCapsuleNavBar(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit
) {
    val ext = LocalStudyFlowColors.current
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = ext.navDockSurface.copy(alpha = 0.96f),
            border = BorderStroke(
                width = 1.dp,
                brush = Brush.horizontalGradient(
                    listOf(
                        primary.copy(alpha = 0.45f),
                        ext.cardBorder,
                        secondary.copy(alpha = 0.35f)
                    )
                )
            ),
            shadowElevation = 14.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StudyFlowTabs.forEach { tab ->
                    val selected = selectedTab == tab.index
                    val scale by animateFloatAsState(
                        targetValue = if (selected) 1.06f else 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "dock_scale_${tab.index}"
                    )
                    val bgBrush = if (selected) {
                        Brush.horizontalGradient(
                            listOf(primary.copy(alpha = 0.28f), secondary.copy(alpha = 0.16f))
                        )
                    } else {
                        Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 52.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(bgBrush)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = primary.copy(alpha = 0.25f)),
                                onClick = { onSelectTab(tab.index) }
                            )
                            .testTag(tab.testTag),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .scale(scale)
                                .padding(vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.label,
                                tint = if (selected) secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (selected) MaterialTheme.colorScheme.onBackground else ext.textMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MainTabBody(
    selectedTab: Int,
    selectedSubjectId: String?,
    state: com.example.ui.viewmodel.StudyFlowUiState,
    viewModel: StudyFlowViewModel,
    onSelectTab: (Int) -> Unit,
    onSelectSubject: (String?) -> Unit,
    onOpenSubject: (String) -> Unit,
    onOpenMoreSub: (MoreDestination) -> Unit
) {
    AnimatedContent(
        targetState = selectedTab,
        transitionSpec = {
            val dir = if (targetState >= initialState) 1 else -1
            (fadeIn(tween(220)) + slideInHorizontally(tween(240)) { dir * it / 14 }) togetherWith
                (fadeOut(tween(180)) + slideOutHorizontally(tween(200)) { -dir * it / 14 })
        },
        label = "main_tab_transition"
    ) { tab ->
        when (tab) {
            0 -> HomeDashboardScreen(
                state = state,
                onNavigateTab = onSelectTab,
                onOpenSubject = onOpenSubject,
                onOpenRevisions = { onOpenMoreSub(MoreDestination.REVISIONS) },
                onOpenAnalytics = { onOpenMoreSub(MoreDestination.ANALYTICS) },
                onOpenNotes = { onOpenMoreSub(MoreDestination.NOTES) },
                onOpenSettings = { onOpenMoreSub(MoreDestination.SETTINGS) },
                onToggleTask = { task, done -> viewModel.toggleTaskCompleted(task, done) },
                onGeneratePlan = { viewModel.generateOrRecalculatePlan(true) }
            )
            1 -> SyllabusScreen(
                state = state,
                viewModel = viewModel,
                selectedSubjectId = selectedSubjectId,
                onSelectSubject = onSelectSubject
            )
            2 -> PlannerScreen(state = state, viewModel = viewModel)
            3 -> CalendarScreen(state = state, viewModel = viewModel)
            else -> MoreHubScreen(
                state = state,
                onNavigateSub = onOpenMoreSub
            )
        }
    }
}

