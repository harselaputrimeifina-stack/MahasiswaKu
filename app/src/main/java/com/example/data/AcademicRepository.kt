package com.example.data

import kotlinx.coroutines.flow.Flow

class AcademicRepository(private val db: AppDatabase) {
    val profile: Flow<StudentProfileEntity?> = db.profileDao().observeProfile()
    val schedules: Flow<List<CourseScheduleEntity>> = db.scheduleDao().observeAll()
    val tasks: Flow<List<TaskEntity>> = db.taskDao().observeAll()
    val notes: Flow<List<NoteEntity>> = db.noteDao().observeAll()
    val studySessions: Flow<List<StudySessionEntity>> = db.studySessionDao().observeAll()
    val academicEvents: Flow<List<AcademicEventEntity>> = db.academicEventDao().observeAll()
    val learningGoals: Flow<List<LearningGoalEntity>> = db.learningGoalDao().observeAll()

    suspend fun ensureSeeded() = SampleDataSeeder.seedIfEmpty(db)

    // Profile
    suspend fun saveProfile(profile: StudentProfileEntity) = db.profileDao().upsert(profile)

    // Schedules
    suspend fun addSchedule(schedule: CourseScheduleEntity) = db.scheduleDao().insert(schedule)
    suspend fun updateSchedule(schedule: CourseScheduleEntity) = db.scheduleDao().update(schedule)
    suspend fun deleteSchedule(schedule: CourseScheduleEntity) = db.scheduleDao().delete(schedule)

    // Tasks
    suspend fun addTask(task: TaskEntity) = db.taskDao().insert(task)
    suspend fun updateTask(task: TaskEntity) = db.taskDao().update(task)
    suspend fun deleteTask(task: TaskEntity) = db.taskDao().delete(task)

    // Notes
    suspend fun addNote(note: NoteEntity) = db.noteDao().insert(note)
    suspend fun updateNote(note: NoteEntity) = db.noteDao().update(note)
    suspend fun deleteNote(note: NoteEntity) = db.noteDao().delete(note)

    // Study Sessions
    suspend fun addStudySession(session: StudySessionEntity) = db.studySessionDao().insert(session)
    suspend fun deleteStudySession(session: StudySessionEntity) = db.studySessionDao().delete(session)

    // Academic Events
    suspend fun addEvent(event: AcademicEventEntity) = db.academicEventDao().insert(event)
    suspend fun updateEvent(event: AcademicEventEntity) = db.academicEventDao().update(event)
    suspend fun deleteEvent(event: AcademicEventEntity) = db.academicEventDao().delete(event)

    // Learning Goals
    suspend fun addGoal(goal: LearningGoalEntity) = db.learningGoalDao().insert(goal)
    suspend fun updateGoal(goal: LearningGoalEntity) = db.learningGoalDao().update(goal)
    suspend fun deleteGoal(goal: LearningGoalEntity) = db.learningGoalDao().delete(goal)
}
