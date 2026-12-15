package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.FocusScreen
import com.example.ui.screens.NotesScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.ScheduleScreen
import com.example.ui.screens.StudyTrackerScreen
import com.example.ui.screens.TasksScreen
import com.example.ui.theme.MahasiswaKuTheme
import com.example.viewmodel.MahasiswaKuViewModel

object Routes {
    const val DASHBOARD = "dashboard"
    const val SCHEDULE = "schedule"
    const val TASKS = "tasks"
    const val NOTES = "notes"
    const val STUDY_TRACKER = "study_tracker"
    const val FOCUS = "focus"
    const val CALENDAR = "calendar"
    const val PROGRESS = "progress"
    const val PROFILE = "profile"
}

private data class BottomNavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val bottomTabs = listOf(
    BottomNavTab(Routes.DASHBOARD, "Beranda", Icons.Rounded.Home, Icons.Outlined.Home, "nav_dashboard"),
    BottomNavTab(Routes.SCHEDULE, "Jadwal", Icons.Rounded.CalendarToday, Icons.Outlined.CalendarToday, "nav_schedule"),
    BottomNavTab(Routes.TASKS, "Tugas", Icons.Rounded.Assignment, Icons.Outlined.Assignment, "nav_tasks"),
    BottomNavTab(Routes.NOTES, "Catatan", Icons.Rounded.Description, Icons.Outlined.Description, "nav_notes"),
    BottomNavTab(Routes.STUDY_TRACKER, "Belajar", Icons.Rounded.Timer, Icons.Outlined.Timer, "nav_study"),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MahasiswaKuViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val pomodoroState by viewModel.pomodoroState.collectAsStateWithLifecycle()
            val isDark = uiState.profile.darkModeEnabled

            MahasiswaKuTheme(darkTheme = isDark) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    if (uiState.isLoading) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    } else {
                        MahasiswaKuApp(
                            viewModel = viewModel,
                            uiState = uiState,
                            pomodoroState = pomodoroState,
                            isDark = isDark,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MahasiswaKuApp(
    viewModel: MahasiswaKuViewModel,
    uiState: com.example.viewmodel.MainUiState,
    pomodoroState: com.example.viewmodel.PomodoroState,
    isDark: Boolean,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Routes.DASHBOARD
    val showTopLevelNav = bottomTabs.any { it.route == currentRoute }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        if (useNavRail && showTopLevelNav) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing),
            ) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface,
                ) {
                    bottomTabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationRailItem(
                            selected = selected,
                            onClick = { navigateTab(navController, tab.route) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label,
                                )
                            },
                            label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.testTag(tab.testTag),
                        )
                    }
                }
                Box(
                    modifier = Modifier.weight(1f).fillMaxSize(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    AppNavHost(
                        navController = navController,
                        viewModel = viewModel,
                        uiState = uiState,
                        pomodoroState = pomodoroState,
                        isDark = isDark,
                        modifier = Modifier.widthIn(max = 840.dp).fillMaxSize(),
                    )
                }
            }
        } else {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    if (showTopLevelNav) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp,
                            windowInsets = WindowInsets.navigationBars,
                        ) {
                            bottomTabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTab(navController, tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label,
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    ),
                                    modifier = Modifier.testTag(tab.testTag),
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                AppNavHost(
                    navController = navController,
                    viewModel = viewModel,
                    uiState = uiState,
                    pomodoroState = pomodoroState,
                    isDark = isDark,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                )
            }
        }
    }
}

private fun navigateTab(navController: NavHostController, route: String) {
    navController.navigate(route) {
        popUpTo(navController.graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
private fun AppNavHost(
    navController: NavHostController,
    viewModel: MahasiswaKuViewModel,
    uiState: com.example.viewmodel.MainUiState,
    pomodoroState: com.example.viewmodel.PomodoroState,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = Routes.DASHBOARD,
        modifier = modifier,
    ) {
        composable(Routes.DASHBOARD) {
            DashboardScreen(
                uiState = uiState,
                isDark = isDark,
                onNavigateToSchedule = { navigateTab(navController, Routes.SCHEDULE) },
                onNavigateToTasks = { navigateTab(navController, Routes.TASKS) },
                onNavigateToNotes = { navigateTab(navController, Routes.NOTES) },
                onNavigateToStudyTracker = { navigateTab(navController, Routes.STUDY_TRACKER) },
                onNavigateToFocus = { navController.navigate(Routes.FOCUS) },
                onNavigateToCalendar = { navController.navigate(Routes.CALENDAR) },
                onNavigateToProgress = { navController.navigate(Routes.PROGRESS) },
                onNavigateToProfile = { navController.navigate(Routes.PROFILE) },
                onCycleTaskStatus = viewModel::cycleTaskStatus,
            )
        }
        composable(Routes.SCHEDULE) {
            ScheduleScreen(
                schedules = uiState.schedules,
                onAddSchedule = viewModel::addSchedule,
                onUpdateSchedule = viewModel::updateSchedule,
                onDeleteSchedule = viewModel::deleteSchedule,
            )
        }
        composable(Routes.TASKS) {
            TasksScreen(
                tasks = uiState.tasks,
                subjectSuggestions = uiState.subjectOptions,
                isDark = isDark,
                onAddTask = viewModel::addTask,
                onUpdateTask = viewModel::updateTask,
                onDeleteTask = viewModel::deleteTask,
                onCycleStatus = viewModel::cycleTaskStatus,
            )
        }
        composable(Routes.NOTES) {
            NotesScreen(
                notes = uiState.notes,
                subjectSuggestions = uiState.subjectOptions,
                onAddNote = viewModel::addNote,
                onUpdateNote = viewModel::updateNote,
                onDeleteNote = viewModel::deleteNote,
            )
        }
        composable(Routes.STUDY_TRACKER) {
            StudyTrackerScreen(
                uiState = uiState,
                onAddSession = { subject, duration, notes ->
                    viewModel.addStudySession(subject, duration, notes)
                },
                onDeleteSession = viewModel::deleteStudySession,
                onOpenFocusMode = { navController.navigate(Routes.FOCUS) },
            )
        }
        composable(Routes.FOCUS) {
            FocusScreen(
                pomodoroState = pomodoroState,
                subjectOptions = uiState.subjectOptions,
                onBack = { navController.popBackStack() },
                onSelectPhase = viewModel::selectPomodoroPhase,
                onSelectSubject = viewModel::selectPomodoroSubject,
                onToggleTimer = viewModel::togglePomodoro,
                onResetTimer = viewModel::resetPomodoro,
                onDismissMessage = viewModel::clearPomodoroMessage,
            )
        }
        composable(Routes.CALENDAR) {
            CalendarScreen(
                events = uiState.academicEvents,
                isDark = isDark,
                onBack = { navController.popBackStack() },
                onAddEvent = viewModel::addEvent,
                onUpdateEvent = viewModel::updateEvent,
                onDeleteEvent = viewModel::deleteEvent,
            )
        }
        composable(Routes.PROGRESS) {
            ProgressScreen(
                uiState = uiState,
                onBack = { navController.popBackStack() },
                onAddGoal = viewModel::addGoal,
                onIncrementGoal = viewModel::incrementGoal,
                onDeleteGoal = viewModel::deleteGoal,
            )
        }
        composable(Routes.PROFILE) {
            ProfileScreen(
                profile = uiState.profile,
                onBack = { navController.popBackStack() },
                onUpdateProfile = viewModel::updateProfile,
                onToggleDarkMode = viewModel::toggleDarkMode,
                onOpenCalendar = { navController.navigate(Routes.CALENDAR) },
                onOpenProgress = { navController.navigate(Routes.PROGRESS) },
                onOpenFocus = { navController.navigate(Routes.FOCUS) },
            )
        }
    }
}
