package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocationOn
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.AcademicEventEntity
import com.example.data.EventType
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.EventTypeBadge
import com.example.ui.components.MahasiswaCard
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.InfoBlueFg
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.PriorityHighFg
import com.example.ui.theme.PriorityMediumFg
import com.example.util.DateUtils

@Composable
fun CalendarScreen(
    events: List<AcademicEventEntity>,
    isDark: Boolean,
    onBack: () -> Unit,
    onAddEvent: (AcademicEventEntity) -> Unit,
    onUpdateEvent: (AcademicEventEntity) -> Unit,
    onDeleteEvent: (AcademicEventEntity) -> Unit,
) {
    val initialYm = remember { DateUtils.currentYearMonth() }
    var currentYear by remember { mutableIntStateOf(initialYm.first) }
    var currentMonth by remember { mutableIntStateOf(initialYm.second) }
    var selectedDateKey by remember { mutableStateOf(DateUtils.todayDateKey()) }
    var showFormDialog by remember { mutableStateOf(false) }
    var editingEvent by remember { mutableStateOf<AcademicEventEntity?>(null) }
    var pendingDelete by remember { mutableStateOf<AcademicEventEntity?>(null) }

    val eventsByDate = remember(events) { events.groupBy { it.dateKey } }
    val selectedDayEvents = remember(eventsByDate, selectedDateKey) {
        eventsByDate[selectedDateKey].orEmpty().sortedBy { it.time }
    }
    val upcomingReminders = remember(events) {
        val today = DateUtils.todayDateKey()
        events.filter { it.dateKey >= today }.sortedWith(compareBy({ it.dateKey }, { it.time })).take(5)
    }

    val daysInMonth = DateUtils.daysInMonth(currentYear, currentMonth)
    val startOffset = DateUtils.firstDayOffsetMondayBased(currentYear, currentMonth)
    val totalCells = ((startOffset + daysInMonth + 6) / 7) * 7
    val todayKey = DateUtils.todayDateKey()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingEvent = null
                    showFormDialog = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                modifier = Modifier.testTag("add_event_fab"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Tambah Agenda")
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            SubScreenTopBar(
                title = "Kalender Akademik",
                subtitle = "Ujian, presentasi & agenda kampus",
                onBack = onBack,
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Monthly calendar card
                item {
                    MahasiswaCard(contentPadding = 14.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            IconButton(
                                onClick = {
                                    if (currentMonth == 0) {
                                        currentMonth = 11
                                        currentYear -= 1
                                    } else {
                                        currentMonth -= 1
                                    }
                                },
                                modifier = Modifier.testTag("prev_month_button"),
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Bulan Sebelumnya")
                            }
                            Text(
                                text = DateUtils.monthLabel(currentYear, currentMonth),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            IconButton(
                                onClick = {
                                    if (currentMonth == 11) {
                                        currentMonth = 0
                                        currentYear += 1
                                    } else {
                                        currentMonth += 1
                                    }
                                },
                                modifier = Modifier.testTag("next_month_button"),
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Bulan Berikutnya")
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Weekday headers
                        Row(modifier = Modifier.fillMaxWidth()) {
                            DateUtils.dayNamesShort.forEach { (_, label) ->
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Calendar rows
                        for (rowStart in 0 until totalCells step 7) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                for (col in 0 until 7) {
                                    val cellIndex = rowStart + col
                                    val dayNumber = cellIndex - startOffset + 1
                                    if (dayNumber in 1..daysInMonth) {
                                        val dateKey = DateUtils.dateKeyFor(currentYear, currentMonth, dayNumber)
                                        val dayEvents = eventsByDate[dateKey].orEmpty()
                                        val isSelected = selectedDateKey == dateKey
                                        val isToday = dateKey == todayKey
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1f)
                                                .padding(2.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(
                                                    when {
                                                        isSelected -> MaterialTheme.colorScheme.primary
                                                        isToday -> MaterialTheme.colorScheme.primaryContainer
                                                        else -> Color.Transparent
                                                    }
                                                )
                                                .clickable { selectedDateKey = dateKey },
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(
                                                    text = "$dayNumber",
                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                        fontFamily = JetBrainsMono,
                                                        fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal,
                                                    ),
                                                    color = when {
                                                        isSelected -> Color.White
                                                        isToday -> MaterialTheme.colorScheme.primary
                                                        else -> MaterialTheme.colorScheme.onSurface
                                                    },
                                                )
                                                if (dayEvents.isNotEmpty()) {
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                                        dayEvents.take(3).forEach { ev ->
                                                            val dotColor = if (isSelected) Color.White else when (EventType.fromCode(ev.type)) {
                                                                EventType.EXAM -> PriorityHighFg
                                                                EventType.PRESENTATION -> PriorityMediumFg
                                                                EventType.EVENT -> InfoBlueFg
                                                            }
                                                            Box(
                                                                modifier = Modifier
                                                                    .size(5.dp)
                                                                    .clip(CircleShape)
                                                                    .background(dotColor),
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    } else {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }

                // Selected day header & events
                item {
                    Text(
                        text = "Agenda ${DateUtils.formatDateKeyReadable(selectedDateKey)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }

                if (selectedDayEvents.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Rounded.CalendarMonth,
                            title = "Tidak ada agenda di tanggal ini",
                            description = "Tambahkan jadwal ujian, presentasi, atau acara kampus.",
                            ctaLabel = "Tambah Agenda",
                            onCtaClick = {
                                editingEvent = null
                                showFormDialog = true
                            },
                        )
                    }
                } else {
                    items(selectedDayEvents, key = { "sel_${it.id}" }) { event ->
                        AcademicEventCard(
                            event = event,
                            isDark = isDark,
                            onEdit = {
                                editingEvent = event
                                showFormDialog = true
                            },
                            onDelete = { pendingDelete = event },
                        )
                    }
                }

                // Upcoming reminders
                if (upcomingReminders.isNotEmpty()) {
                    item {
                        Text(
                            text = "Pengingat Mendatang",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                    items(upcomingReminders, key = { "up_${it.id}" }) { event ->
                        AcademicEventCard(
                            event = event,
                            isDark = isDark,
                            onEdit = {
                                editingEvent = event
                                showFormDialog = true
                            },
                            onDelete = { pendingDelete = event },
                        )
                    }
                }
            }
        }
    }

    if (showFormDialog) {
        EventFormDialog(
            initial = editingEvent,
            defaultDateKey = selectedDateKey,
            onDismiss = { showFormDialog = false },
            onSave = { event ->
                if (editingEvent == null) onAddEvent(event) else onUpdateEvent(event)
                selectedDateKey = event.dateKey
                showFormDialog = false
            },
        )
    }

    pendingDelete?.let { target ->
        ConfirmDeleteDialog(
            title = "Hapus Agenda?",
            message = "Agenda \"${target.title}\" akan dihapus permanen.",
            onConfirm = {
                onDeleteEvent(target)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null },
        )
    }
}

@Composable
private fun AcademicEventCard(
    event: AcademicEventEntity,
    isDark: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    MahasiswaCard(contentPadding = 14.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    EventTypeBadge(typeCode = event.type, isDark = isDark)
                    Text(
                        text = "${DateUtils.formatDateKeyReadable(event.dateKey)} • ${event.time}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = event.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (event.location.isNotBlank()) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(13.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = event.location,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                if (event.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = event.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Column {
                IconButton(onClick = onEdit, modifier = Modifier.size(36.dp)) {
                    Icon(
                        Icons.Rounded.Edit,
                        contentDescription = "Edit Agenda",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                    Icon(
                        Icons.Rounded.DeleteOutline,
                        contentDescription = "Hapus Agenda",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun EventFormDialog(
    initial: AcademicEventEntity?,
    defaultDateKey: String,
    onDismiss: () -> Unit,
    onSave: (AcademicEventEntity) -> Unit,
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var type by remember { mutableStateOf(initial?.type ?: EventType.EXAM.code) }
    var dateKey by remember { mutableStateOf(initial?.dateKey ?: defaultDateKey) }
    var time by remember { mutableStateOf(initial?.time ?: "09:00") }
    var location by remember { mutableStateOf(initial?.location ?: "") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (initial == null) "Tambah Agenda Akademik" else "Edit Agenda",
                style = MaterialTheme.typography.headlineSmall,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        showError = false
                    },
                    label = { Text("Judul Agenda") },
                    isError = showError && title.isBlank(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("event_title_input"),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    EventType.entries.forEach { et ->
                        val selected = type == et.code
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { type = et.code },
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Text(
                                text = et.labelId,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            )
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dateKey,
                        onValueChange = { dateKey = it },
                        label = { Text("Tanggal (yyyy-MM-dd)") },
                        singleLine = true,
                        modifier = Modifier.weight(1.4f),
                    )
                    OutlinedTextField(
                        value = time,
                        onValueChange = { time = it },
                        label = { Text("Jam") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Lokasi / Ruang") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Catatan (opsional)") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isBlank()) {
                        showError = true
                    } else {
                        onSave(
                            AcademicEventEntity(
                                id = initial?.id ?: 0,
                                title = title.trim(),
                                type = type,
                                dateKey = dateKey.trim().ifEmpty { defaultDateKey },
                                time = time.trim().ifEmpty { "09:00" },
                                location = location.trim(),
                                description = description.trim(),
                            )
                        )
                    }
                },
                modifier = Modifier.testTag("save_event_button"),
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        },
    )
}
