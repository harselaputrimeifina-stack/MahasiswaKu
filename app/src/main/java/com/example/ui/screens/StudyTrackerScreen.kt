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
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import com.example.data.StudySessionEntity
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MahasiswaCard
import com.example.ui.components.WeeklyStudyBarChart
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.Navy900
import com.example.util.DateUtils
import com.example.viewmodel.MainUiState

@Composable
fun StudyTrackerScreen(
    uiState: MainUiState,
    onAddSession: (subject: String, durationMinutes: Int, notes: String) -> Unit,
    onDeleteSession: (StudySessionEntity) -> Unit,
    onOpenFocusMode: () -> Unit,
) {
    var showAddDialog by remember { mutableStateOf(false) }
    val dailyTarget = uiState.profile.dailyTargetMinutes.coerceAtLeast(1)
    val weeklyTarget = uiState.profile.weeklyTargetMinutes.coerceAtLeast(1)
    val dailyRatio = (uiState.todayStudyMinutes.toFloat() / dailyTarget).coerceIn(0f, 1f)
    val weeklyRatio = (uiState.weeklyStudyMinutes.toFloat() / weeklyTarget).coerceIn(0f, 1f)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                modifier = Modifier.testTag("add_study_session_fab"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Catat Sesi Belajar")
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Column {
                    Text(
                        text = "Pelacak Belajar",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "Pantau durasi dan konsistensi belajarmu setiap hari",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Focus Mode Launch Card
            item {
                Surface(
                    onClick = onOpenFocusMode,
                    shape = RoundedCornerShape(20.dp),
                    color = Navy900,
                    modifier = Modifier.fillMaxWidth().testTag("open_focus_mode_banner"),
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.Rounded.Timer,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Mode Fokus Pomodoro",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                            )
                            Text(
                                text = "25 menit fokus • 5 menit istirahat • simpan otomatis",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.8f),
                            )
                        }
                        Surface(
                            color = Color.White,
                            shape = CircleShape,
                        ) {
                            Icon(
                                Icons.Rounded.PlayArrow,
                                contentDescription = "Mulai Fokus",
                                tint = Navy900,
                                modifier = Modifier.padding(8.dp).size(22.dp),
                            )
                        }
                    }
                }
            }

            // Daily & Weekly Targets
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    TargetProgressCard(
                        title = "Hari Ini",
                        currentLabel = DateUtils.formatDuration(uiState.todayStudyMinutes),
                        targetLabel = "Target ${DateUtils.formatDuration(dailyTarget)}",
                        progress = dailyRatio,
                        modifier = Modifier.weight(1f),
                    )
                    TargetProgressCard(
                        title = "7 Hari Terakhir",
                        currentLabel = DateUtils.formatDuration(uiState.weeklyStudyMinutes),
                        targetLabel = "Target ${DateUtils.formatDuration(weeklyTarget)}",
                        progress = weeklyRatio,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Weekly Chart Card
            item {
                MahasiswaCard(contentPadding = 16.dp) {
                    Text(
                        text = "Grafik Belajar Mingguan",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    WeeklyStudyBarChart(
                        points = uiState.last7DaysStudyPoints,
                        dailyTargetMinutes = dailyTarget,
                    )
                }
            }

            item {
                Text(
                    text = "Riwayat Sesi Belajar",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }

            if (uiState.studySessions.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.MenuBook,
                        title = "Belum ada sesi belajar",
                        description = "Catat sesi belajarmu atau mulai timer Pomodoro agar grafik terisi otomatis.",
                        ctaLabel = "Catat Sesi",
                        onCtaClick = { showAddDialog = true },
                    )
                }
            } else {
                items(uiState.studySessions, key = { it.id }) { session ->
                    MahasiswaCard(contentPadding = 14.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Text(
                                    text = "${session.durationMinutes}m",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = JetBrainsMono,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = session.subject,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = buildString {
                                        append(DateUtils.formatDateKeyReadable(session.dateKey))
                                        if (session.notes.isNotBlank()) append(" • ${session.notes}")
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            IconButton(
                                onClick = { onDeleteSession(session) },
                                modifier = Modifier.size(38.dp),
                            ) {
                                Icon(
                                    Icons.Rounded.DeleteOutline,
                                    contentDescription = "Hapus Sesi",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddStudySessionDialog(
            subjectSuggestions = uiState.subjectOptions,
            onDismiss = { showAddDialog = false },
            onSave = { subject, duration, notes ->
                onAddSession(subject, duration, notes)
                showAddDialog = false
            },
        )
    }
}

@Composable
private fun TargetProgressCard(
    title: String,
    currentLabel: String,
    targetLabel: String,
    progress: Float,
    modifier: Modifier = Modifier,
) {
    MahasiswaCard(modifier = modifier, contentPadding = 14.dp) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = currentLabel,
            style = MaterialTheme.typography.headlineSmall.copy(
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.Bold,
            ),
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(4.dp)),
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = targetLabel,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun AddStudySessionDialog(
    subjectSuggestions: List<String>,
    onDismiss: () -> Unit,
    onSave: (subject: String, durationMinutes: Int, notes: String) -> Unit,
) {
    var subject by remember { mutableStateOf(subjectSuggestions.firstOrNull() ?: "Belajar Mandiri") }
    var durationText by remember { mutableStateOf("45") }
    var notes by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Catat Sesi Belajar", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text("Mata Kuliah / Topik") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("session_subject_input"),
                )
                OutlinedTextField(
                    value = durationText,
                    onValueChange = {
                        durationText = it.filter { ch -> ch.isDigit() }
                        showError = false
                    },
                    label = { Text("Durasi (menit)") },
                    isError = showError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("session_duration_input"),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(25, 45, 60, 90).forEach { preset ->
                        Surface(
                            onClick = { durationText = preset.toString() },
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                        ) {
                            Text(
                                text = "${preset}m",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Catatan Singkat (opsional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val mins = durationText.toIntOrNull() ?: 0
                    if (mins <= 0) {
                        showError = true
                    } else {
                        onSave(subject, mins, notes)
                    }
                },
                modifier = Modifier.testTag("save_session_button"),
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        },
    )
}
