package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.components.MahasiswaCard
import com.example.ui.components.StudyProgressRing
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.PriorityLowFg
import com.example.ui.theme.RoyalBlue600
import com.example.util.DateUtils
import com.example.viewmodel.PomodoroPhase
import com.example.viewmodel.PomodoroState

@Composable
fun FocusScreen(
    pomodoroState: PomodoroState,
    subjectOptions: List<String>,
    onBack: () -> Unit,
    onSelectPhase: (PomodoroPhase) -> Unit,
    onSelectSubject: (String) -> Unit,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onDismissMessage: () -> Unit,
) {
    val total = pomodoroState.phase.totalSeconds.coerceAtLeast(1)
    val progress = 1f - (pomodoroState.remainingSeconds.toFloat() / total)
    val ringColor = if (pomodoroState.phase == PomodoroPhase.FOCUS) RoyalBlue600 else PriorityLowFg

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        SubScreenTopBar(
            title = "Mode Fokus",
            subtitle = "Teknik Pomodoro untuk belajar mendalam",
            onBack = onBack,
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Phase Selector Chips
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PomodoroPhase.entries.forEach { phase ->
                val selected = pomodoroState.phase == phase
                FilterChip(
                    selected = selected,
                    onClick = { onSelectPhase(phase) },
                    label = {
                        Text(
                            text = when (phase) {
                                PomodoroPhase.FOCUS -> "Fokus 25m"
                                PomodoroPhase.SHORT_BREAK -> "Istirahat 5m"
                                PomodoroPhase.LONG_BREAK -> "Panjang 15m"
                            },
                            style = MaterialTheme.typography.labelMedium,
                        )
                    },
                    modifier = Modifier.testTag("pomodoro_phase_${phase.name}"),
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Main Timer Ring
        StudyProgressRing(
            progress = progress,
            size = 248.dp,
            strokeWidth = 16.dp,
            progressColor = ringColor,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    color = ringColor.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Text(
                        text = pomodoroState.phase.labelId,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = ringColor,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = DateUtils.formatTimer(pomodoroState.remainingSeconds),
                    style = MaterialTheme.typography.displayLarge.copy(fontFamily = JetBrainsMono),
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.testTag("pomodoro_timer_text"),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (pomodoroState.isRunning) "Tetap fokus..." else "Siap dimulai",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Start / Pause & Reset controls
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            OutlinedIconButton(
                onClick = onResetTimer,
                modifier = Modifier
                    .size(56.dp)
                    .testTag("pomodoro_reset_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Reset Timer",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(26.dp),
                )
            }

            Button(
                onClick = onToggleTimer,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = ringColor),
                contentPadding = PaddingValues(horizontal = 32.dp, vertical = 18.dp),
                modifier = Modifier.testTag("pomodoro_start_pause_button"),
            ) {
                Icon(
                    imageVector = if (pomodoroState.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (pomodoroState.isRunning) "Jeda" else "Mulai",
                    tint = Color.White,
                    modifier = Modifier.size(26.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (pomodoroState.isRunning) "Jeda" else "Mulai",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        AnimatedVisibility(visible = pomodoroState.sessionJustCompletedMessage != null) {
            MahasiswaCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                contentPadding = 14.dp,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = PriorityLowFg)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = pomodoroState.sessionJustCompletedMessage.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = onDismissMessage) { Text("OK") }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Subject selector for automatic session logging
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Mata Kuliah Fokus",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(subjectOptions) { subject ->
                    FilterChip(
                        selected = pomodoroState.selectedSubject == subject,
                        onClick = { onSelectSubject(subject) },
                        label = { Text(subject) },
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Session summary card
        MahasiswaCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            contentPadding = 16.dp,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "Sesi Fokus Hari Ini",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "${pomodoroState.completedSessionsToday} sesi selesai",
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMono),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Text(
                    text = "Timer tetap berjalan\nsaat pindah halaman",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.End,
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))
    }
}
