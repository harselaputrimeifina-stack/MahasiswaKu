package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.rounded.AssignmentTurnedIn
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CourseScheduleEntity
import com.example.data.TaskEntity
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.EventTypeBadge
import com.example.ui.components.MahasiswaCard
import com.example.ui.components.PriorityBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.StudyProgressRing
import com.example.ui.theme.CourseColors
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.Navy900
import com.example.ui.theme.PriorityLowFg
import com.example.ui.theme.RoyalBlue600
import com.example.ui.theme.SoftBlue100
import com.example.util.DateUtils
import com.example.viewmodel.MainUiState

@Composable
fun DashboardScreen(
    uiState: MainUiState,
    isDark: Boolean,
    onNavigateToSchedule: () -> Unit,
    onNavigateToTasks: () -> Unit,
    onNavigateToNotes: () -> Unit,
    onNavigateToStudyTracker: () -> Unit,
    onNavigateToFocus: () -> Unit,
    onNavigateToCalendar: () -> Unit,
    onNavigateToProgress: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onCycleTaskStatus: (TaskEntity) -> Unit,
) {
    val firstName = uiState.profile.name.substringBefore(" ").ifBlank { "Mahasiswa" }
    val dailyTarget = uiState.profile.dailyTargetMinutes.coerceAtLeast(1)
    val dailyProgress = (uiState.todayStudyMinutes.toFloat() / dailyTarget).coerceIn(0f, 1f)
    val dailyPercent = (dailyProgress * 100).toInt()
    val upcomingTasks = uiState.activeTasks.take(3)
    val nextEvents = uiState.upcomingEvents.take(2)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // Brand Top Row + Calendar + Avatar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(
                        text = "MahasiswaKu",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = DateUtils.formatFullDateToday(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = CircleShape,
                        shadowElevation = 0.dp,
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        IconButton(
                            onClick = onNavigateToCalendar,
                            modifier = Modifier.testTag("dashboard_calendar_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CalendarMonth,
                                contentDescription = "Kalender Akademik",
                                tint = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                    Image(
                        painter = painterResource(id = R.drawable.img_student_avatar),
                        contentDescription = "Profil Mahasiswa",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .border(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f), CircleShape)
                            .clickable(onClick = onNavigateToProfile)
                            .testTag("dashboard_profile_avatar"),
                    )
                }
            }
        }

        // Welcome Hero Banner with generated abstract artwork
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp)),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_dashboard_banner),
                    contentDescription = "Latar sambutan akademik",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize(),
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Navy900.copy(alpha = 0.90f),
                                    Navy900.copy(alpha = 0.55f),
                                    Color.Transparent,
                                )
                            )
                        ),
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                ) {
                    Surface(
                        color = Color.White.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(20.dp),
                    ) {
                        Text(
                            text = "${uiState.profile.studyProgram} • Semester ${uiState.profile.semester}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = SoftBlue100,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "${DateUtils.getGreetingIndonesian()}, $firstName!",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (uiState.activeTasks.isNotEmpty()) {
                            "Kamu punya ${uiState.todaySchedules.size} kelas hari ini & ${uiState.activeTasks.size} tugas aktif."
                        } else {
                            "Semua tugas selesai! Tetap jaga konsistensi belajar."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.88f),
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        HeroMiniChip(
                            label = "Mulai Fokus",
                            icon = Icons.Rounded.Timer,
                            onClick = onNavigateToFocus,
                            testTag = "hero_focus_button",
                        )
                        HeroMiniChip(
                            label = "Catat Belajar",
                            icon = Icons.Rounded.MenuBook,
                            onClick = onNavigateToStudyTracker,
                            testTag = "hero_study_button",
                        )
                    }
                }
            }
        }

        // Daily Study Goal + Productivity Summary Row
        item {
            MahasiswaCard(
                onClick = onNavigateToProgress,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dashboard_study_goal_card"),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StudyProgressRing(
                        progress = dailyProgress,
                        size = 86.dp,
                        strokeWidth = 9.dp,
                        progressColor = RoyalBlue600,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$dailyPercent%",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Target",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Target Belajar Hari Ini",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${DateUtils.formatDuration(uiState.todayStudyMinutes)} dari ${DateUtils.formatDuration(dailyTarget)}",
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMono),
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            SummaryStatMini(
                                label = "Tugas Selesai",
                                value = "${uiState.completedTasksCount}/${uiState.tasks.size}",
                                color = PriorityLowFg,
                                modifier = Modifier.weight(1f),
                            )
                            SummaryStatMini(
                                label = "Minggu Ini",
                                value = DateUtils.formatDuration(uiState.weeklyStudyMinutes),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }

        // Quick Actions Grid (2 rows x 3 cols)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Akses Cepat",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    QuickActionTile(
                        title = "Mode Fokus",
                        icon = Icons.Rounded.Timer,
                        onClick = onNavigateToFocus,
                        modifier = Modifier.weight(1f).testTag("qa_focus"),
                    )
                    QuickActionTile(
                        title = "Kalender",
                        icon = Icons.Rounded.CalendarMonth,
                        onClick = onNavigateToCalendar,
                        modifier = Modifier.weight(1f).testTag("qa_calendar"),
                    )
                    QuickActionTile(
                        title = "Progres",
                        icon = Icons.Rounded.Insights,
                        onClick = onNavigateToProgress,
                        modifier = Modifier.weight(1f).testTag("qa_progress"),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    QuickActionTile(
                        title = "Jadwal",
                        icon = Icons.Rounded.Schedule,
                        onClick = onNavigateToSchedule,
                        modifier = Modifier.weight(1f).testTag("qa_schedule"),
                    )
                    QuickActionTile(
                        title = "Catatan",
                        icon = Icons.Rounded.Description,
                        onClick = onNavigateToNotes,
                        modifier = Modifier.weight(1f).testTag("qa_notes"),
                    )
                    QuickActionTile(
                        title = "Profil",
                        icon = Icons.Rounded.TrendingUp,
                        onClick = onNavigateToProfile,
                        modifier = Modifier.weight(1f).testTag("qa_profile"),
                    )
                }
            }
        }

        // Today's Class Schedule
        item {
            SectionHeader(
                title = "Jadwal Hari Ini (${DateUtils.dayName(uiState.todayDayOfWeek)})",
                actionLabel = "Semua",
                onActionClick = onNavigateToSchedule,
                actionTestTag = "see_all_schedules",
            )
        }
        if (uiState.todaySchedules.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.Schedule,
                    title = "Tidak ada kelas hari ini",
                    description = "Manfaatkan waktu luang untuk belajar mandiri atau menyelesaikan tugas.",
                    ctaLabel = "Kelola Jadwal",
                    onCtaClick = onNavigateToSchedule,
                )
            }
        } else {
            items(uiState.todaySchedules, key = { "today_sched_${it.id}" }) { schedule ->
                DashboardScheduleItem(schedule = schedule, onClick = onNavigateToSchedule)
            }
        }

        // Upcoming Assignment Deadlines
        item {
            SectionHeader(
                title = "Deadline Terdekat",
                actionLabel = "Lihat Tugas",
                onActionClick = onNavigateToTasks,
                actionTestTag = "see_all_tasks",
            )
        }
        if (upcomingTasks.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.AssignmentTurnedIn,
                    title = "Semua tugas sudah selesai!",
                    description = "Kerja bagus! Tambahkan tugas baru jika ada penugasan berikutnya.",
                    ctaLabel = "Buka Tugas",
                    onCtaClick = onNavigateToTasks,
                )
            }
        } else {
            items(upcomingTasks, key = { "dash_task_${it.id}" }) { task ->
                DashboardTaskItem(
                    task = task,
                    isDark = isDark,
                    onClick = onNavigateToTasks,
                    onToggleComplete = { onCycleTaskStatus(task) },
                )
            }
        }

        // Upcoming Academic Events
        if (nextEvents.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Agenda Akademik",
                    actionLabel = "Kalender",
                    onActionClick = onNavigateToCalendar,
                    actionTestTag = "see_all_events",
                )
            }
            items(nextEvents, key = { "dash_event_${it.id}" }) { event ->
                MahasiswaCard(onClick = onNavigateToCalendar, contentPadding = 14.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            EventTypeBadge(typeCode = event.type, isDark = isDark)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = event.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${DateUtils.formatDateKeyReadable(event.dateKey)} • ${event.time} • ${event.location}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroMiniChip(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        color = Color.White,
        shape = RoundedCornerShape(12.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Navy900,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = Navy900,
            )
        }
    }
}

@Composable
private fun SummaryStatMini(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(12.dp),
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.Bold,
                ),
                color = color,
                maxLines = 1,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MahasiswaCard(
        modifier = modifier,
        onClick = onClick,
        contentPadding = 12.dp,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun DashboardScheduleItem(
    schedule: CourseScheduleEntity,
    onClick: () -> Unit,
) {
    val accent = CourseColors[schedule.colorIndex.mod(CourseColors.size)]
    MahasiswaCard(onClick = onClick, contentPadding = 14.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(48.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(accent),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = schedule.courseName,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(13.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${schedule.room} • ${schedule.lecturer}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(10.dp),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = schedule.startTime,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = schedule.endTime,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }
        }
    }
}

@Composable
private fun DashboardTaskItem(
    task: TaskEntity,
    isDark: Boolean,
    onClick: () -> Unit,
    onToggleComplete: () -> Unit,
) {
    MahasiswaCard(onClick = onClick, contentPadding = 14.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onToggleComplete,
                modifier = Modifier.size(40.dp).testTag("dash_task_toggle_${task.id}"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Ubah status tugas",
                    tint = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${task.subject} • ${DateUtils.formatDeadlineBadge(task.deadlineMillis)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            PriorityBadge(priorityCode = task.priority, isDark = isDark)
        }
    }
}
