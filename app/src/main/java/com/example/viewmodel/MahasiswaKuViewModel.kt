package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AcademicEventEntity
import com.example.data.AcademicRepository
import com.example.data.AppDatabase
import com.example.data.CourseScheduleEntity
import com.example.data.LearningGoalEntity
import com.example.data.NoteEntity
import com.example.data.StudentProfileEntity
import com.example.data.StudySessionEntity
import com.example.data.TaskEntity
import com.example.data.TaskStatus
import com.example.util.DateUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class PomodoroPhase(val labelId: String, val durationMinutes: Int) {
    FOCUS("Sesi Fokus", 25),
    SHORT_BREAK("Istirahat Pendek", 5),
    LONG_BREAK("Istirahat Panjang", 15);

    val totalSeconds: Int get() = durationMinutes * 60
}

data class PomodoroState(
    val phase: PomodoroPhase = PomodoroPhase.FOCUS,
    val remainingSeconds: Int = PomodoroPhase.FOCUS.totalSeconds,
    val isRunning: Boolean = false,
    val completedSessionsToday: Int = 0,
    val selectedSubject: String = "Belajar Mandiri",
    val sessionJustCompletedMessage: String? = null,
)

data class DayStudyPoint(
    val dateKey: String,
    val dayLabel: String,
    val minutes: Int,
)

data class MainUiState(
    val isLoading: Boolean = true,
    val profile: StudentProfileEntity = StudentProfileEntity(
        id = 1,
        name = "Nadia Pratama",
        studentId = "2206081234",
        university = "Universitas Indonesia",
        studyProgram = "Teknik Informatika",
        semester = 5,
        dailyTargetMinutes = 180,
        weeklyTargetMinutes = 1080,
    ),
    val schedules: List<CourseScheduleEntity> = emptyList(),
    val tasks: List<TaskEntity> = emptyList(),
    val notes: List<NoteEntity> = emptyList(),
    val studySessions: List<StudySessionEntity> = emptyList(),
    val academicEvents: List<AcademicEventEntity> = emptyList(),
    val learningGoals: List<LearningGoalEntity> = emptyList(),
) {
    val todayDayOfWeek: Int get() = DateUtils.todayDayOfWeek()

    val todaySchedules: List<CourseScheduleEntity>
        get() = schedules.filter { it.dayOfWeek == todayDayOfWeek }.sortedBy { it.startTime }

    val activeTasks: List<TaskEntity>
        get() = tasks.filter { it.status != TaskStatus.COMPLETED.code }.sortedBy { it.deadlineMillis }

    val completedTasksCount: Int
        get() = tasks.count { it.status == TaskStatus.COMPLETED.code }

    val inProgressTasksCount: Int
        get() = tasks.count { it.status == TaskStatus.IN_PROGRESS.code }

    val notStartedTasksCount: Int
        get() = tasks.count { it.status == TaskStatus.NOT_STARTED.code }

    val todayStudyMinutes: Int
        get() {
            val today = DateUtils.todayDateKey()
            return studySessions.filter { it.dateKey == today }.sumOf { it.durationMinutes }
        }

    val last7DaysStudyPoints: List<DayStudyPoint>
        get() {
            val byDay = studySessions.groupBy { it.dateKey }
            return DateUtils.getLast7Days().map { (key, label) ->
                DayStudyPoint(
                    dateKey = key,
                    dayLabel = label,
                    minutes = byDay[key]?.sumOf { it.durationMinutes } ?: 0,
                )
            }
        }

    val weeklyStudyMinutes: Int
        get() = last7DaysStudyPoints.sumOf { it.minutes }

    val subjectOptions: List<String>
        get() = buildList {
            addAll(schedules.map { it.courseName })
            addAll(tasks.map { it.subject })
            addAll(notes.map { it.subject })
            add("Belajar Mandiri")
        }.map { it.trim() }.filter { it.isNotEmpty() }.distinct().sorted()

    val upcomingEvents: List<AcademicEventEntity>
        get() {
            val today = DateUtils.todayDateKey()
            return academicEvents.filter { it.dateKey >= today }.sortedWith(
                compareBy({ it.dateKey }, { it.time })
            )
        }
}

class MahasiswaKuViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = AcademicRepository(AppDatabase.getInstance(application))
    private val isSeeded = MutableStateFlow(false)

    val uiState: StateFlow<MainUiState> = combine(
        isSeeded,
        repository.profile,
        repository.schedules,
        repository.tasks,
        repository.notes,
        repository.studySessions,
        repository.academicEvents,
        repository.learningGoals,
    ) { values ->
        val seeded = values[0] as Boolean
        val profile = values[1] as? StudentProfileEntity
        @Suppress("UNCHECKED_CAST")
        val schedules = values[2] as List<CourseScheduleEntity>
        @Suppress("UNCHECKED_CAST")
        val tasks = values[3] as List<TaskEntity>
        @Suppress("UNCHECKED_CAST")
        val notes = values[4] as List<NoteEntity>
        @Suppress("UNCHECKED_CAST")
        val sessions = values[5] as List<StudySessionEntity>
        @Suppress("UNCHECKED_CAST")
        val events = values[6] as List<AcademicEventEntity>
        @Suppress("UNCHECKED_CAST")
        val goals = values[7] as List<LearningGoalEntity>

        MainUiState(
            isLoading = !seeded || profile == null,
            profile = profile ?: MainUiState().profile,
            schedules = schedules,
            tasks = tasks,
            notes = notes,
            studySessions = sessions,
            academicEvents = events,
            learningGoals = goals,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainUiState(),
    )

    private val _pomodoroState = MutableStateFlow(PomodoroState())
    val pomodoroState: StateFlow<PomodoroState> = _pomodoroState.asStateFlow()
    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            isSeeded.value = true
        }
    }

    // ---- Profile ----
    fun updateProfile(profile: StudentProfileEntity) {
        viewModelScope.launch { repository.saveProfile(profile) }
    }

    fun toggleDarkMode(enabled: Boolean) {
        val current = uiState.value.profile
        viewModelScope.launch {
            repository.saveProfile(current.copy(darkModeEnabled = enabled))
        }
    }

    // ---- Schedules CRUD ----
    fun addSchedule(schedule: CourseScheduleEntity) {
        viewModelScope.launch { repository.addSchedule(schedule) }
    }

    fun updateSchedule(schedule: CourseScheduleEntity) {
        viewModelScope.launch { repository.updateSchedule(schedule) }
    }

    fun deleteSchedule(schedule: CourseScheduleEntity) {
        viewModelScope.launch { repository.deleteSchedule(schedule) }
    }

    // ---- Tasks CRUD ----
    fun addTask(task: TaskEntity) {
        viewModelScope.launch { repository.addTask(task) }
    }

    fun updateTask(task: TaskEntity) {
        viewModelScope.launch { repository.updateTask(task) }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch { repository.deleteTask(task) }
    }

    fun cycleTaskStatus(task: TaskEntity) {
        val next = when (TaskStatus.fromCode(task.status)) {
            TaskStatus.NOT_STARTED -> TaskStatus.IN_PROGRESS
            TaskStatus.IN_PROGRESS -> TaskStatus.COMPLETED
            TaskStatus.COMPLETED -> TaskStatus.NOT_STARTED
        }
        updateTask(task.copy(status = next.code))
    }

    // ---- Notes CRUD ----
    fun addNote(note: NoteEntity) {
        viewModelScope.launch { repository.addNote(note.copy(updatedAtMillis = System.currentTimeMillis())) }
    }

    fun updateNote(note: NoteEntity) {
        viewModelScope.launch { repository.updateNote(note.copy(updatedAtMillis = System.currentTimeMillis())) }
    }

    fun deleteNote(note: NoteEntity) {
        viewModelScope.launch { repository.deleteNote(note) }
    }

    // ---- Study Sessions CRUD ----
    fun addStudySession(subject: String, durationMinutes: Int, notes: String = "", dateKey: String = DateUtils.todayDateKey()) {
        if (durationMinutes <= 0) return
        viewModelScope.launch {
            repository.addStudySession(
                StudySessionEntity(
                    subject = subject.trim().ifEmpty { "Belajar Mandiri" },
                    durationMinutes = durationMinutes,
                    dateKey = dateKey,
                    timestampMillis = System.currentTimeMillis(),
                    notes = notes.trim(),
                )
            )
        }
    }

    fun deleteStudySession(session: StudySessionEntity) {
        viewModelScope.launch { repository.deleteStudySession(session) }
    }

    // ---- Academic Events CRUD ----
    fun addEvent(event: AcademicEventEntity) {
        viewModelScope.launch { repository.addEvent(event) }
    }

    fun updateEvent(event: AcademicEventEntity) {
        viewModelScope.launch { repository.updateEvent(event) }
    }

    fun deleteEvent(event: AcademicEventEntity) {
        viewModelScope.launch { repository.deleteEvent(event) }
    }

    // ---- Learning Goals CRUD ----
    fun addGoal(goal: LearningGoalEntity) {
        viewModelScope.launch { repository.addGoal(goal) }
    }

    fun updateGoal(goal: LearningGoalEntity) {
        viewModelScope.launch { repository.updateGoal(goal) }
    }

    fun incrementGoal(goal: LearningGoalEntity, delta: Int) {
        val nextValue = (goal.currentValue + delta).coerceIn(0, goal.targetValue.coerceAtLeast(1))
        updateGoal(goal.copy(currentValue = nextValue))
    }

    fun deleteGoal(goal: LearningGoalEntity) {
        viewModelScope.launch { repository.deleteGoal(goal) }
    }

    // ---- Pomodoro Focus Timer ----
    fun selectPomodoroPhase(phase: PomodoroPhase) {
        timerJob?.cancel()
        _pomodoroState.update {
            it.copy(
                phase = phase,
                remainingSeconds = phase.totalSeconds,
                isRunning = false,
                sessionJustCompletedMessage = null,
            )
        }
    }

    fun selectPomodoroSubject(subject: String) {
        _pomodoroState.update { it.copy(selectedSubject = subject) }
    }

    fun togglePomodoro() {
        val current = _pomodoroState.value
        if (current.isRunning) {
            timerJob?.cancel()
            _pomodoroState.update { it.copy(isRunning = false) }
        } else {
            _pomodoroState.update { it.copy(isRunning = true, sessionJustCompletedMessage = null) }
            timerJob?.cancel()
            timerJob = viewModelScope.launch {
                while (true) {
                    delay(1000L)
                    val state = _pomodoroState.value
                    if (!state.isRunning) break
                    if (state.remainingSeconds <= 1) {
                        onPomodoroComplete(state)
                        break
                    } else {
                        _pomodoroState.update { it.copy(remainingSeconds = it.remainingSeconds - 1) }
                    }
                }
            }
        }
    }

    fun resetPomodoro() {
        timerJob?.cancel()
        _pomodoroState.update {
            it.copy(
                remainingSeconds = it.phase.totalSeconds,
                isRunning = false,
                sessionJustCompletedMessage = null,
            )
        }
    }

    fun clearPomodoroMessage() {
        _pomodoroState.update { it.copy(sessionJustCompletedMessage = null) }
    }

    private fun onPomodoroComplete(state: PomodoroState) {
        val nextPhase = if (state.phase == PomodoroPhase.FOCUS) {
            addStudySession(
                subject = state.selectedSubject,
                durationMinutes = state.phase.durationMinutes,
                notes = "Sesi Fokus Pomodoro selesai",
            )
            PomodoroPhase.SHORT_BREAK
        } else {
            PomodoroPhase.FOCUS
        }
        val completedCount = if (state.phase == PomodoroPhase.FOCUS) {
            state.completedSessionsToday + 1
        } else {
            state.completedSessionsToday
        }
        val message = if (state.phase == PomodoroPhase.FOCUS) {
            "Sesi fokus 25 menit tersimpan ke Pelacak Belajar! Waktunya istirahat."
        } else {
            "Istirahat selesai! Siap untuk sesi fokus berikutnya?"
        }
        _pomodoroState.update {
            it.copy(
                phase = nextPhase,
                remainingSeconds = nextPhase.totalSeconds,
                isRunning = false,
                completedSessionsToday = completedCount,
                sessionJustCompletedMessage = message,
            )
        }
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }
}
