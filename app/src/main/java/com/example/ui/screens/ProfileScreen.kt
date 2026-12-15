package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.StudentProfileEntity
import com.example.ui.components.MahasiswaCard
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.JetBrainsMono
import com.example.util.DateUtils

@Composable
fun ProfileScreen(
    profile: StudentProfileEntity,
    onBack: () -> Unit,
    onUpdateProfile: (StudentProfileEntity) -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenProgress: () -> Unit,
    onOpenFocus: () -> Unit,
) {
    var showEditDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = "Profil Mahasiswa",
            subtitle = "Identitas & preferensi belajar",
            onBack = onBack,
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Identity Hero Card
            item {
                MahasiswaCard(contentPadding = 20.dp) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_student_avatar),
                            contentDescription = "Foto Profil Mahasiswa",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(92.dp)
                                .clip(CircleShape)
                                .border(3.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), CircleShape),
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = profile.name,
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = profile.university,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(20.dp),
                        ) {
                            Text(
                                text = "${profile.studyProgram} • Semester ${profile.semester}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        OutlinedButton(
                            onClick = { showEditDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("edit_profile_button"),
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Edit Profil & Target")
                        }
                    }
                }
            }

            // Academic details
            item {
                MahasiswaCard(contentPadding = 16.dp) {
                    Text(
                        text = "Informasi Akademik",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    ProfileInfoRow(icon = Icons.Rounded.Badge, label = "NIM", value = profile.studentId, mono = true)
                    Spacer(modifier = Modifier.height(10.dp))
                    ProfileInfoRow(icon = Icons.Rounded.School, label = "Program Studi", value = profile.studyProgram)
                    Spacer(modifier = Modifier.height(10.dp))
                    ProfileInfoRow(
                        icon = Icons.Rounded.Timer,
                        label = "Target Harian / Mingguan",
                        value = "${DateUtils.formatDuration(profile.dailyTargetMinutes)} / ${DateUtils.formatDuration(profile.weeklyTargetMinutes)}",
                        mono = true,
                    )
                }
            }

            // Display preferences
            item {
                MahasiswaCard(contentPadding = 16.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Mode Gelap", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Tampilan biru malam yang nyaman di mata",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Switch(
                            checked = profile.darkModeEnabled,
                            onCheckedChange = onToggleDarkMode,
                            modifier = Modifier.testTag("dark_mode_switch"),
                        )
                    }
                }
            }

            // Quick shortcuts
            item {
                Text(
                    text = "Pintasan Fitur",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
            item {
                MahasiswaCard(onClick = onOpenFocus, contentPadding = 14.dp) {
                    ProfileMenuRow(Icons.Rounded.Timer, "Mode Fokus Pomodoro", "Atur sesi belajar 25/5 menit")
                }
            }
            item {
                MahasiswaCard(onClick = onOpenCalendar, contentPadding = 14.dp) {
                    ProfileMenuRow(Icons.Rounded.CalendarMonth, "Kalender Akademik", "Kelola ujian, presentasi & agenda")
                }
            }
            item {
                MahasiswaCard(onClick = onOpenProgress, contentPadding = 14.dp) {
                    ProfileMenuRow(Icons.Rounded.Insights, "Progres Akademik", "Lihat statistik & target pribadi")
                }
            }
        }
    }

    if (showEditDialog) {
        EditProfileDialog(
            profile = profile,
            onDismiss = { showEditDialog = false },
            onSave = { updated ->
                onUpdateProfile(updated)
                showEditDialog = false
            },
        )
    }
}

@Composable
private fun ProfileInfoRow(
    icon: ImageVector,
    label: String,
    value: String,
    mono: Boolean = false,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                value,
                style = if (mono) MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMono)
                else MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(10.dp),
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(8.dp).size(20.dp),
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun EditProfileDialog(
    profile: StudentProfileEntity,
    onDismiss: () -> Unit,
    onSave: (StudentProfileEntity) -> Unit,
) {
    var name by remember { mutableStateOf(profile.name) }
    var studentId by remember { mutableStateOf(profile.studentId) }
    var university by remember { mutableStateOf(profile.university) }
    var program by remember { mutableStateOf(profile.studyProgram) }
    var semesterText by remember { mutableStateOf(profile.semester.toString()) }
    var dailyText by remember { mutableStateOf(profile.dailyTargetMinutes.toString()) }
    var weeklyText by remember { mutableStateOf(profile.weeklyTargetMinutes.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Profil Mahasiswa", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Lengkap") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("profile_name_input"),
                )
                OutlinedTextField(
                    value = studentId,
                    onValueChange = { studentId = it },
                    label = { Text("NIM") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = university,
                    onValueChange = { university = it },
                    label = { Text("Universitas") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = program,
                    onValueChange = { program = it },
                    label = { Text("Program Studi") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = semesterText,
                    onValueChange = { semesterText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Semester") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dailyText,
                        onValueChange = { dailyText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Target Harian (mnt)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = weeklyText,
                        onValueChange = { weeklyText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Target Mingguan") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        profile.copy(
                            name = name.trim().ifEmpty { profile.name },
                            studentId = studentId.trim().ifEmpty { profile.studentId },
                            university = university.trim().ifEmpty { profile.university },
                            studyProgram = program.trim().ifEmpty { profile.studyProgram },
                            semester = (semesterText.toIntOrNull() ?: profile.semester).coerceIn(1, 14),
                            dailyTargetMinutes = (dailyText.toIntOrNull() ?: profile.dailyTargetMinutes).coerceIn(15, 720),
                            weeklyTargetMinutes = (weeklyText.toIntOrNull() ?: profile.weeklyTargetMinutes).coerceIn(60, 5000),
                        )
                    )
                },
                modifier = Modifier.testTag("save_profile_button"),
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        },
    )
}
