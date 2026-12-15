package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TaskPriority(val code: String, val labelId: String) {
    HIGH("HIGH", "Tinggi"),
    MEDIUM("MEDIUM", "Sedang"),
    LOW("LOW", "Rendah");

    companion object {
        fun fromCode(code: String): TaskPriority =
            entries.firstOrNull { it.code == code } ?: MEDIUM
    }
}

enum class TaskStatus(val code: String, val labelId: String) {
    NOT_STARTED("NOT_STARTED", "Belum Mulai"),
    IN_PROGRESS("IN_PROGRESS", "Dikerjakan"),
    COMPLETED("COMPLETED", "Selesai");

    companion object {
        fun fromCode(code: String): TaskStatus =
            entries.firstOrNull { it.code == code } ?: NOT_STARTED
    }
}

enum class EventType(val code: String, val labelId: String) {
    EXAM("EXAM", "Ujian"),
    PRESENTATION("PRESENTATION", "Presentasi"),
    EVENT("EVENT", "Acara");

    companion object {
        fun fromCode(code: String): EventType =
            entries.firstOrNull { it.code == code } ?: EVENT
    }
}

@Entity(tableName = "student_profile")
data class StudentProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val studentId: String,
    val university: String,
    val studyProgram: String,
    val semester: Int,
    val dailyTargetMinutes: Int,
    val weeklyTargetMinutes: Int,
    val darkModeEnabled: Boolean = false,
)

@Entity(tableName = "course_schedules")
data class CourseScheduleEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val courseName: String,
    val lecturer: String,
    val room: String,
    val dayOfWeek: Int, // 1 = Senin .. 7 = Minggu
    val startTime: String, // "08:00"
    val endTime: String, // "09:40"
    val colorIndex: Int = 0,
)

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val subject: String,
    val deadlineMillis: Long,
    val priority: String, // HIGH, MEDIUM, LOW
    val status: String, // NOT_STARTED, IN_PROGRESS, COMPLETED
    val createdAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "academic_notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val subject: String,
    val content: String,
    val updatedAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "study_sessions")
data class StudySessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val subject: String,
    val durationMinutes: Int,
    val dateKey: String, // "yyyy-MM-dd"
    val timestampMillis: Long = System.currentTimeMillis(),
    val notes: String = "",
)

@Entity(tableName = "academic_events")
data class AcademicEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val type: String, // EXAM, PRESENTATION, EVENT
    val dateKey: String, // "yyyy-MM-dd"
    val time: String, // "09:00"
    val location: String,
    val description: String,
)

@Entity(tableName = "learning_goals")
data class LearningGoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val currentValue: Int,
    val targetValue: Int,
    val unit: String,
)
