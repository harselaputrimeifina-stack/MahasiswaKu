package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CourseScheduleEntity
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MahasiswaCard
import com.example.ui.theme.CourseColors
import com.example.ui.theme.JetBrainsMono
import com.example.util.DateUtils

@Composable
fun ScheduleScreen(
    schedules: List<CourseScheduleEntity>,
    onAddSchedule: (CourseScheduleEntity) -> Unit,
    onUpdateSchedule: (CourseScheduleEntity) -> Unit,
    onDeleteSchedule: (CourseScheduleEntity) -> Unit,
) {
    var selectedDay by remember { mutableIntStateOf(DateUtils.todayDayOfWeek()) }
    var showFormDialog by remember { mutableStateOf(false) }
    var editingSchedule by remember { mutableStateOf<CourseScheduleEntity?>(null) }
    var pendingDelete by remember { mutableStateOf<CourseScheduleEntity?>(null) }

    val daySchedules = remember(schedules, selectedDay) {
        schedules.filter { it.dayOfWeek == selectedDay }.sortedBy { it.startTime }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingSchedule = null
                    showFormDialog = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                modifier = Modifier.testTag("add_schedule_fab"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Tambah Kelas")
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                Text(
                    text = "Jadwal Kuliah",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "Total ${schedules.size} mata kuliah dalam seminggu",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // Day selector strip (Sen - Min)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(DateUtils.dayNamesShort) { (dayNum, shortLabel) ->
                    val isSelected = selectedDay == dayNum
                    val count = schedules.count { it.dayOfWeek == dayNum }
                    val isToday = dayNum == DateUtils.todayDayOfWeek()
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { selectedDay = dayNum }
                            .testTag("day_tab_$dayNum"),
                        color = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(16.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant,
                        ),
                    ) {
                        Column(
                            modifier = Modifier
                                .width(56.dp)
                                .padding(vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = shortLabel,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) Color.White.copy(alpha = 0.22f)
                                        else if (isToday) MaterialTheme.colorScheme.primaryContainer
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "$count",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMono,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    Text(
                        text = DateUtils.dayName(selectedDay),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }

                if (daySchedules.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Rounded.Schedule,
                            title = "Belum ada kelas di hari ${DateUtils.dayName(selectedDay)}",
                            description = "Tambahkan jadwal kuliah baru untuk melengkapi kalender mingguanmu.",
                            ctaLabel = "Tambah Kelas",
                            onCtaClick = {
                                editingSchedule = null
                                showFormDialog = true
                            },
                        )
                    }
                } else {
                    items(daySchedules, key = { it.id }) { schedule ->
                        val accent = CourseColors[schedule.colorIndex.mod(CourseColors.size)]
                        MahasiswaCard(contentPadding = 16.dp) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(5.dp)
                                        .height(64.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(accent),
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        shape = RoundedCornerShape(8.dp),
                                    ) {
                                        Text(
                                            text = "${schedule.startTime} - ${schedule.endTime}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = JetBrainsMono,
                                                fontWeight = FontWeight.Bold,
                                            ),
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = schedule.courseName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Rounded.Person,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(14.dp),
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = schedule.lecturer,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Rounded.LocationOn,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(14.dp),
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = schedule.room,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                                Column {
                                    IconButton(
                                        onClick = {
                                            editingSchedule = schedule
                                            showFormDialog = true
                                        },
                                        modifier = Modifier.testTag("edit_schedule_${schedule.id}"),
                                    ) {
                                        Icon(
                                            Icons.Rounded.Edit,
                                            contentDescription = "Edit Kelas",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                    IconButton(
                                        onClick = { pendingDelete = schedule },
                                        modifier = Modifier.testTag("delete_schedule_${schedule.id}"),
                                    ) {
                                        Icon(
                                            Icons.Rounded.DeleteOutline,
                                            contentDescription = "Hapus Kelas",
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showFormDialog) {
        ScheduleFormDialog(
            initial = editingSchedule,
            defaultDay = selectedDay,
            onDismiss = { showFormDialog = false },
            onSave = { item ->
                if (editingSchedule == null) onAddSchedule(item) else onUpdateSchedule(item)
                selectedDay = item.dayOfWeek
                showFormDialog = false
            },
        )
    }

    pendingDelete?.let { target ->
        ConfirmDeleteDialog(
            title = "Hapus Jadwal Kelas?",
            message = "Jadwal \"${target.courseName}\" akan dihapus permanen dari daftar.",
            onConfirm = {
                onDeleteSchedule(target)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null },
        )
    }
}

@Composable
private fun ScheduleFormDialog(
    initial: CourseScheduleEntity?,
    defaultDay: Int,
    onDismiss: () -> Unit,
    onSave: (CourseScheduleEntity) -> Unit,
) {
    var courseName by remember { mutableStateOf(initial?.courseName ?: "") }
    var lecturer by remember { mutableStateOf(initial?.lecturer ?: "") }
    var room by remember { mutableStateOf(initial?.room ?: "") }
    var dayOfWeek by remember { mutableIntStateOf(initial?.dayOfWeek ?: defaultDay) }
    var startTime by remember { mutableStateOf(initial?.startTime ?: "08:00") }
    var endTime by remember { mutableStateOf(initial?.endTime ?: "09:40") }
    var colorIndex by remember { mutableIntStateOf(initial?.colorIndex ?: 0) }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (initial == null) "Tambah Kelas Baru" else "Edit Jadwal Kelas",
                style = MaterialTheme.typography.headlineSmall,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = courseName,
                    onValueChange = {
                        courseName = it
                        showError = false
                    },
                    label = { Text("Nama Mata Kuliah") },
                    isError = showError && courseName.isBlank(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("schedule_course_input"),
                )
                OutlinedTextField(
                    value = lecturer,
                    onValueChange = { lecturer = it },
                    label = { Text("Dosen Pengampu") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("schedule_lecturer_input"),
                )
                OutlinedTextField(
                    value = room,
                    onValueChange = { room = it },
                    label = { Text("Ruang / Gedung") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("schedule_room_input"),
                )
                Text("Hari", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(DateUtils.dayNamesShort) { (num, label) ->
                        val selected = dayOfWeek == num
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { dayOfWeek = num },
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = startTime,
                        onValueChange = { startTime = it },
                        label = { Text("Mulai (HH:mm)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = endTime,
                        onValueChange = { endTime = it },
                        label = { Text("Selesai (HH:mm)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Warna:", style = MaterialTheme.typography.labelMedium)
                    CourseColors.forEachIndexed { idx, color ->
                        Box(
                            modifier = Modifier
                                .size(if (colorIndex == idx) 28.dp else 22.dp)
                                .clip(CircleShape)
                                .background(color)
                                .clickable { colorIndex = idx },
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (courseName.isBlank()) {
                        showError = true
                    } else {
                        onSave(
                            CourseScheduleEntity(
                                id = initial?.id ?: 0,
                                courseName = courseName.trim(),
                                lecturer = lecturer.trim().ifEmpty { "Dosen Pengampu" },
                                room = room.trim().ifEmpty { "Ruang Kuliah" },
                                dayOfWeek = dayOfWeek,
                                startTime = startTime.trim().ifEmpty { "08:00" },
                                endTime = endTime.trim().ifEmpty { "09:40" },
                                colorIndex = colorIndex,
                            )
                        )
                    }
                },
                modifier = Modifier.testTag("save_schedule_button"),
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        },
    )
}
