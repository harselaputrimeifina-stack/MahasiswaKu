package com.example.ui.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Timelapse
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.TaskEntity
import com.example.data.TaskPriority
import com.example.data.TaskStatus
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MahasiswaCard
import com.example.ui.components.PriorityBadge
import com.example.ui.components.StatusBadge
import com.example.ui.theme.PriorityLowFg
import com.example.util.DateUtils

@Composable
fun TasksScreen(
    tasks: List<TaskEntity>,
    subjectSuggestions: List<String>,
    isDark: Boolean,
    onAddTask: (TaskEntity) -> Unit,
    onUpdateTask: (TaskEntity) -> Unit,
    onDeleteTask: (TaskEntity) -> Unit,
    onCycleStatus: (TaskEntity) -> Unit,
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedStatusFilter by remember { mutableStateOf<String?>(null) }
    var selectedPriorityFilter by remember { mutableStateOf<String?>(null) }
    var showFormDialog by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<TaskEntity?>(null) }
    var pendingDelete by remember { mutableStateOf<TaskEntity?>(null) }

    val filteredTasks = remember(tasks, searchQuery, selectedStatusFilter, selectedPriorityFilter) {
        tasks.filter { task ->
            val matchesQuery = searchQuery.isBlank() ||
                task.title.contains(searchQuery, ignoreCase = true) ||
                task.subject.contains(searchQuery, ignoreCase = true) ||
                task.description.contains(searchQuery, ignoreCase = true)
            val matchesStatus = selectedStatusFilter == null || task.status == selectedStatusFilter
            val matchesPriority = selectedPriorityFilter == null || task.priority == selectedPriorityFilter
            matchesQuery && matchesStatus && matchesPriority
        }.sortedWith(
            compareBy<TaskEntity>({ it.status == TaskStatus.COMPLETED.code }, { it.deadlineMillis })
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingTask = null
                    showFormDialog = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                modifier = Modifier.testTag("add_task_fab"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Tambah Tugas")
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
                    text = "Manajemen Tugas",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "${tasks.count { it.status != TaskStatus.COMPLETED.code }} aktif • ${tasks.count { it.status == TaskStatus.COMPLETED.code }} selesai",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Cari judul, mata kuliah, atau deskripsi...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("task_search_input"),
                )
            }

            // Status filter chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    FilterChip(
                        selected = selectedStatusFilter == null,
                        onClick = { selectedStatusFilter = null },
                        label = { Text("Semua Status") },
                    )
                }
                items(TaskStatus.entries) { status ->
                    FilterChip(
                        selected = selectedStatusFilter == status.code,
                        onClick = {
                            selectedStatusFilter = if (selectedStatusFilter == status.code) null else status.code
                        },
                        label = { Text(status.labelId) },
                    )
                }
            }

            // Priority filter chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(TaskPriority.entries) { priority ->
                    FilterChip(
                        selected = selectedPriorityFilter == priority.code,
                        onClick = {
                            selectedPriorityFilter = if (selectedPriorityFilter == priority.code) null else priority.code
                        },
                        label = { Text("Prioritas ${priority.labelId}") },
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (filteredTasks.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Rounded.Assignment,
                            title = "Tidak ada tugas ditemukan",
                            description = "Ubah filter pencarian atau tambahkan tugas kuliah baru.",
                            ctaLabel = "Tambah Tugas",
                            onCtaClick = {
                                editingTask = null
                                showFormDialog = true
                            },
                        )
                    }
                } else {
                    items(filteredTasks, key = { it.id }) { task ->
                        val isDone = task.status == TaskStatus.COMPLETED.code
                        MahasiswaCard(
                            onClick = {
                                editingTask = task
                                showFormDialog = true
                            },
                            contentPadding = 14.dp,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top,
                            ) {
                                IconButton(
                                    onClick = { onCycleStatus(task) },
                                    modifier = Modifier.size(40.dp).testTag("task_cycle_${task.id}"),
                                ) {
                                    val icon = when (TaskStatus.fromCode(task.status)) {
                                        TaskStatus.COMPLETED -> Icons.Rounded.CheckCircle
                                        TaskStatus.IN_PROGRESS -> Icons.Rounded.Timelapse
                                        TaskStatus.NOT_STARTED -> Icons.Rounded.RadioButtonUnchecked
                                    }
                                    val tint = when (TaskStatus.fromCode(task.status)) {
                                        TaskStatus.COMPLETED -> PriorityLowFg
                                        TaskStatus.IN_PROGRESS -> MaterialTheme.colorScheme.primary
                                        TaskStatus.NOT_STARTED -> MaterialTheme.colorScheme.outline
                                    }
                                    Icon(icon, contentDescription = "Ubah status", tint = tint)
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = task.title,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None,
                                        ),
                                        color = if (isDone) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${task.subject} • Deadline: ${DateUtils.formatMediumDate(task.deadlineMillis)} (${DateUtils.formatDeadlineBadge(task.deadlineMillis)})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    if (task.description.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = task.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        PriorityBadge(priorityCode = task.priority, isDark = isDark)
                                        StatusBadge(statusCode = task.status, isDark = isDark)
                                    }
                                }
                                Column {
                                    IconButton(
                                        onClick = {
                                            editingTask = task
                                            showFormDialog = true
                                        },
                                        modifier = Modifier.size(36.dp),
                                    ) {
                                        Icon(
                                            Icons.Rounded.Edit,
                                            contentDescription = "Edit Tugas",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                    IconButton(
                                        onClick = { pendingDelete = task },
                                        modifier = Modifier.size(36.dp).testTag("delete_task_${task.id}"),
                                    ) {
                                        Icon(
                                            Icons.Rounded.DeleteOutline,
                                            contentDescription = "Hapus Tugas",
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
        }
    }

    if (showFormDialog) {
        TaskFormDialog(
            initial = editingTask,
            subjectSuggestions = subjectSuggestions,
            onDismiss = { showFormDialog = false },
            onSave = { task ->
                if (editingTask == null) onAddTask(task) else onUpdateTask(task)
                showFormDialog = false
            },
        )
    }

    pendingDelete?.let { target ->
        ConfirmDeleteDialog(
            title = "Hapus Tugas?",
            message = "Tugas \"${target.title}\" akan dihapus permanen.",
            onConfirm = {
                onDeleteTask(target)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null },
        )
    }
}

@Composable
private fun TaskFormDialog(
    initial: TaskEntity?,
    subjectSuggestions: List<String>,
    onDismiss: () -> Unit,
    onSave: (TaskEntity) -> Unit,
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var subject by remember { mutableStateOf(initial?.subject ?: subjectSuggestions.firstOrNull().orEmpty()) }
    var deadlineKey by remember {
        mutableStateOf(
            if (initial != null) DateUtils.dateKeyFromMillis(initial.deadlineMillis)
            else DateUtils.dateKeyOffset(3)
        )
    }
    var priority by remember { mutableStateOf(initial?.priority ?: TaskPriority.MEDIUM.code) }
    var status by remember { mutableStateOf(initial?.status ?: TaskStatus.NOT_STARTED.code) }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (initial == null) "Tambah Tugas Baru" else "Edit Tugas",
                style = MaterialTheme.typography.headlineSmall,
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        showError = false
                    },
                    label = { Text("Judul Tugas") },
                    isError = showError && title.isBlank(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("task_title_input"),
                )
                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text("Mata Kuliah") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("task_subject_input"),
                )
                OutlinedTextField(
                    value = deadlineKey,
                    onValueChange = { deadlineKey = it },
                    label = { Text("Deadline (yyyy-MM-dd)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("task_deadline_input"),
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Deskripsi / Catatan") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth().testTag("task_desc_input"),
                )
                Text("Prioritas", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TaskPriority.entries.forEach { p ->
                        val selected = priority == p.code
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { priority = p.code },
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Text(
                                text = p.labelId,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            )
                        }
                    }
                }
                Text("Status", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TaskStatus.entries.forEach { s ->
                        val selected = status == s.code
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { status = s.code },
                            color = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Text(
                                text = s.labelId,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isBlank()) {
                        showError = true
                    } else {
                        val parsedDeadline = DateUtils.millisFromDateKey(deadlineKey.trim(), 23, 59)
                        onSave(
                            TaskEntity(
                                id = initial?.id ?: 0,
                                title = title.trim(),
                                description = description.trim(),
                                subject = subject.trim().ifEmpty { "Umum" },
                                deadlineMillis = parsedDeadline,
                                priority = priority,
                                status = status,
                                createdAtMillis = initial?.createdAtMillis ?: System.currentTimeMillis(),
                            )
                        )
                    }
                },
                modifier = Modifier.testTag("save_task_button"),
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        },
    )
}
