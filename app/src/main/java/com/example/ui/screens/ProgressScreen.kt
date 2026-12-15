package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.LearningGoalEntity
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MahasiswaCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.SubScreenTopBar
import com.example.ui.components.TaskBreakdownDonut
import com.example.ui.components.WeeklyStudyBarChart
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.PriorityLowFg
import com.example.ui.theme.PriorityMediumFg
import com.example.ui.theme.RoyalBlue600
import com.example.util.DateUtils
import com.example.viewmodel.MainUiState

@Composable
fun ProgressScreen(
    uiState: MainUiState,
    onBack: () -> Unit,
    onAddGoal: (LearningGoalEntity) -> Unit,
    onIncrementGoal: (LearningGoalEntity, Int) -> Unit,
    onDeleteGoal: (LearningGoalEntity) -> Unit,
) {
    var showAddGoalDialog by remember { mutableStateOf(false) }

    val totalStudyMinutes = remember(uiState.studySessions) {
        uiState.studySessions.sumOf { it.durationMinutes }
    }
    val averageDailyMinutes = remember(uiState.last7DaysStudyPoints) {
        if (uiState.last7DaysStudyPoints.isEmpty()) 0
        else uiState.last7DaysStudyPoints.sumOf { it.minutes } / uiState.last7DaysStudyPoints.size
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = "Progres Akademik",
            subtitle = "Statistik belajar & target pribadimu",
            onBack = onBack,
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Top stat trio
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ProgressStatBox(
                        label = "Total Belajar",
                        value = DateUtils.formatDuration(totalStudyMinutes),
                        color = RoyalBlue600,
                        modifier = Modifier.weight(1f),
                    )
                    ProgressStatBox(
                        label = "Rata-rata/Hari",
                        value = DateUtils.formatDuration(averageDailyMinutes),
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f),
                    )
                    ProgressStatBox(
                        label = "Catatan",
                        value = "${uiState.notes.size}",
                        color = PriorityLowFg,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Completed assignments donut
            item {
                MahasiswaCard(contentPadding = 18.dp) {
                    Text(
                        text = "Ringkasan Tugas",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TaskBreakdownDonut(
                            completed = uiState.completedTasksCount,
                            inProgress = uiState.inProgressTasksCount,
                            notStarted = uiState.notStartedTasksCount,
                            size = 118.dp,
                        )
                        Spacer(modifier = Modifier.width(20.dp))
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            LegendItem(color = PriorityLowFg, label = "Selesai", count = uiState.completedTasksCount)
                            LegendItem(color = RoyalBlue600, label = "Dikerjakan", count = uiState.inProgressTasksCount)
                            LegendItem(color = PriorityMediumFg, label = "Belum Mulai", count = uiState.notStartedTasksCount)
                        }
                    }
                }
            }

            // Weekly productivity bar chart
            item {
                MahasiswaCard(contentPadding = 16.dp) {
                    Text(
                        text = "Produktivitas 7 Hari Terakhir",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    WeeklyStudyBarChart(
                        points = uiState.last7DaysStudyPoints,
                        dailyTargetMinutes = uiState.profile.dailyTargetMinutes.coerceAtLeast(30),
                    )
                }
            }

            // Personal Learning Goals
            item {
                SectionHeader(
                    title = "Target Belajar Pribadi",
                    actionLabel = "Tambah",
                    onActionClick = { showAddGoalDialog = true },
                    actionTestTag = "add_goal_button",
                )
            }

            if (uiState.learningGoals.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.Flag,
                        title = "Belum ada target belajar",
                        description = "Tetapkan target pribadi seperti menyelesaikan modul atau membaca jurnal.",
                        ctaLabel = "Tambah Target",
                        onCtaClick = { showAddGoalDialog = true },
                    )
                }
            } else {
                items(uiState.learningGoals, key = { it.id }) { goal ->
                    val ratio = (goal.currentValue.toFloat() / goal.targetValue.coerceAtLeast(1)).coerceIn(0f, 1f)
                    val pct = (ratio * 100).toInt()
                    MahasiswaCard(contentPadding = 14.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = goal.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "${goal.currentValue} / ${goal.targetValue} ${goal.unit} ($pct%)",
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMono),
                                    color = if (pct >= 100) PriorityLowFg else MaterialTheme.colorScheme.primary,
                                )
                            }
                            IconButton(
                                onClick = { onIncrementGoal(goal, -1) },
                                modifier = Modifier.size(36.dp),
                            ) {
                                Icon(Icons.Rounded.Remove, contentDescription = "Kurangi progres", modifier = Modifier.size(18.dp))
                            }
                            IconButton(
                                onClick = { onIncrementGoal(goal, 1) },
                                modifier = Modifier.size(36.dp).testTag("inc_goal_${goal.id}"),
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "Tambah progres", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            }
                            IconButton(
                                onClick = { onDeleteGoal(goal) },
                                modifier = Modifier.size(36.dp),
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus target", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { ratio },
                            color = if (pct >= 100) PriorityLowFg else MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                        )
                    }
                }
            }
        }
    }

    if (showAddGoalDialog) {
        AddGoalDialog(
            onDismiss = { showAddGoalDialog = false },
            onSave = { goal ->
                onAddGoal(goal)
                showAddGoalDialog = false
            },
        )
    }
}

@Composable
private fun ProgressStatBox(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    MahasiswaCard(modifier = modifier, contentPadding = 12.dp) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.Bold,
            ),
            color = color,
            maxLines = 1,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

@Composable
private fun LegendItem(color: Color, label: String, count: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(color),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        Text(
            text = "$count",
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.Bold,
            ),
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun AddGoalDialog(
    onDismiss: () -> Unit,
    onSave: (LearningGoalEntity) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var targetText by remember { mutableStateOf("10") }
    var unit by remember { mutableStateOf("modul") }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Target Belajar Baru", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        showError = false
                    },
                    label = { Text("Nama Target") },
                    isError = showError && title.isBlank(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("goal_title_input"),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = targetText,
                        onValueChange = { targetText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Target") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = unit,
                        onValueChange = { unit = it },
                        label = { Text("Satuan") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val target = (targetText.toIntOrNull() ?: 1).coerceAtLeast(1)
                    if (title.isBlank()) {
                        showError = true
                    } else {
                        onSave(
                            LearningGoalEntity(
                                title = title.trim(),
                                currentValue = 0,
                                targetValue = target,
                                unit = unit.trim().ifEmpty { "target" },
                            )
                        )
                    }
                },
                modifier = Modifier.testTag("save_goal_button"),
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        },
    )
}
