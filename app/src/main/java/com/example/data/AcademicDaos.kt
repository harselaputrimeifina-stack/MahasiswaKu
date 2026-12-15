package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {
    @Query("SELECT * FROM student_profile WHERE id = 1 LIMIT 1")
    fun observeProfile(): Flow<StudentProfileEntity?>

    @Query("SELECT COUNT(*) FROM student_profile")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(profile: StudentProfileEntity)
}

@Dao
interface ScheduleDao {
    @Query("SELECT * FROM course_schedules ORDER BY dayOfWeek ASC, startTime ASC")
    fun observeAll(): Flow<List<CourseScheduleEntity>>

    @Query("SELECT COUNT(*) FROM course_schedules")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(schedule: CourseScheduleEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(schedules: List<CourseScheduleEntity>)

    @Update
    suspend fun update(schedule: CourseScheduleEntity)

    @Delete
    suspend fun delete(schedule: CourseScheduleEntity)
}

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY deadlineMillis ASC")
    fun observeAll(): Flow<List<TaskEntity>>

    @Query("SELECT COUNT(*) FROM tasks")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(task: TaskEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(tasks: List<TaskEntity>)

    @Update
    suspend fun update(task: TaskEntity)

    @Delete
    suspend fun delete(task: TaskEntity)
}

@Dao
interface NoteDao {
    @Query("SELECT * FROM academic_notes ORDER BY updatedAtMillis DESC")
    fun observeAll(): Flow<List<NoteEntity>>

    @Query("SELECT COUNT(*) FROM academic_notes")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: NoteEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(notes: List<NoteEntity>)

    @Update
    suspend fun update(note: NoteEntity)

    @Delete
    suspend fun delete(note: NoteEntity)
}

@Dao
interface StudySessionDao {
    @Query("SELECT * FROM study_sessions ORDER BY timestampMillis DESC")
    fun observeAll(): Flow<List<StudySessionEntity>>

    @Query("SELECT COUNT(*) FROM study_sessions")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: StudySessionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(sessions: List<StudySessionEntity>)

    @Delete
    suspend fun delete(session: StudySessionEntity)
}

@Dao
interface AcademicEventDao {
    @Query("SELECT * FROM academic_events ORDER BY dateKey ASC, time ASC")
    fun observeAll(): Flow<List<AcademicEventEntity>>

    @Query("SELECT COUNT(*) FROM academic_events")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(event: AcademicEventEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(events: List<AcademicEventEntity>)

    @Update
    suspend fun update(event: AcademicEventEntity)

    @Delete
    suspend fun delete(event: AcademicEventEntity)
}

@Dao
interface LearningGoalDao {
    @Query("SELECT * FROM learning_goals ORDER BY id ASC")
    fun observeAll(): Flow<List<LearningGoalEntity>>

    @Query("SELECT COUNT(*) FROM learning_goals")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(goal: LearningGoalEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(goals: List<LearningGoalEntity>)

    @Update
    suspend fun update(goal: LearningGoalEntity)

    @Delete
    suspend fun delete(goal: LearningGoalEntity)
}
