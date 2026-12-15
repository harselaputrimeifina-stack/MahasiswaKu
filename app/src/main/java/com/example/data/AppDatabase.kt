package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.util.DateUtils

@Database(
    entities = [
        StudentProfileEntity::class,
        CourseScheduleEntity::class,
        TaskEntity::class,
        NoteEntity::class,
        StudySessionEntity::class,
        AcademicEventEntity::class,
        LearningGoalEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun scheduleDao(): ScheduleDao
    abstract fun taskDao(): TaskDao
    abstract fun noteDao(): NoteDao
    abstract fun studySessionDao(): StudySessionDao
    abstract fun academicEventDao(): AcademicEventDao
    abstract fun learningGoalDao(): LearningGoalDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "mahasiswaku_db",
                ).fallbackToDestructiveMigration(true).build()
                INSTANCE = instance
                instance
            }
        }
    }
}

object SampleDataSeeder {
    suspend fun seedIfEmpty(db: AppDatabase) {
        if (db.profileDao().count() == 0) {
            db.profileDao().upsert(
                StudentProfileEntity(
                    id = 1,
                    name = "Nadia Pratama",
                    studentId = "2206081234",
                    university = "Universitas Indonesia",
                    studyProgram = "Teknik Informatika",
                    semester = 5,
                    dailyTargetMinutes = 180,
                    weeklyTargetMinutes = 1080,
                    darkModeEnabled = false,
                )
            )
        }

        if (db.scheduleDao().count() == 0) {
            val today = DateUtils.todayDayOfWeek()
            val secondTodayDay = if (today in 1..5) today else 1
            val baseSchedules = listOf(
                CourseScheduleEntity(
                    courseName = "Algoritma & Pemrograman",
                    lecturer = "Dr. Budi Santoso, M.Kom.",
                    room = "Gedung A • 2.301",
                    dayOfWeek = secondTodayDay,
                    startTime = "08:00",
                    endTime = "09:40",
                    colorIndex = 0,
                ),
                CourseScheduleEntity(
                    courseName = "Basis Data Lanjut",
                    lecturer = "Rina Wijaya, Ph.D.",
                    room = "Lab DB • 3.104",
                    dayOfWeek = secondTodayDay,
                    startTime = "10:15",
                    endTime = "12:00",
                    colorIndex = 1,
                ),
                CourseScheduleEntity(
                    courseName = "Rekayasa Perangkat Lunak",
                    lecturer = "Ir. Hendra Kusuma, M.T.",
                    room = "Gedung B • 1.205",
                    dayOfWeek = ((secondTodayDay) % 5) + 1,
                    startTime = "08:30",
                    endTime = "10:10",
                    colorIndex = 2,
                ),
                CourseScheduleEntity(
                    courseName = "Jaringan Komputer",
                    lecturer = "Dian Permata, M.Sc.",
                    room = "Lab Jarkom • 4.202",
                    dayOfWeek = ((secondTodayDay + 1) % 5) + 1,
                    startTime = "13:00",
                    endTime = "14:40",
                    colorIndex = 3,
                ),
                CourseScheduleEntity(
                    courseName = "Kecerdasan Buatan",
                    lecturer = "Prof. Arif Rahman, Ph.D.",
                    room = "Gedung C • 2.401",
                    dayOfWeek = ((secondTodayDay + 2) % 5) + 1,
                    startTime = "09:00",
                    endTime = "10:40",
                    colorIndex = 4,
                ),
                CourseScheduleEntity(
                    courseName = "Sistem Operasi",
                    lecturer = "Taufik Hidayat, M.Kom.",
                    room = "Gedung A • 3.102",
                    dayOfWeek = ((secondTodayDay + 3) % 5) + 1,
                    startTime = "13:30",
                    endTime = "15:10",
                    colorIndex = 0,
                ),
                CourseScheduleEntity(
                    courseName = "Interaksi Manusia & Komputer",
                    lecturer = "Maya Sari, S.Kom., M.Des.",
                    room = "Studio Desain • 2.108",
                    dayOfWeek = ((secondTodayDay + 4) % 5) + 1,
                    startTime = "10:00",
                    endTime = "11:40",
                    colorIndex = 2,
                ),
            )
            // If today is Sat/Sun, also add one class for today so dashboard preview feels rich
            val allSchedules = if (today > 5) {
                baseSchedules + CourseScheduleEntity(
                    courseName = "Asistensi Algoritma",
                    lecturer = "Tim Asisten Lab",
                    room = "Ruang Diskusi • 1.04",
                    dayOfWeek = today,
                    startTime = "09:30",
                    endTime = "11:00",
                    colorIndex = 3,
                )
            } else {
                baseSchedules
            }
            db.scheduleDao().insertAll(allSchedules)
        }

        if (db.taskDao().count() == 0) {
            db.taskDao().insertAll(
                listOf(
                    TaskEntity(
                        title = "Laporan Normalisasi Database 3NF",
                        description = "Buat ERD lengkap dan normalisasi studi kasus sistem akademik kampus hingga bentuk 3NF beserta penjelasan dependensi fungsional.",
                        subject = "Basis Data Lanjut",
                        deadlineMillis = DateUtils.deadlineMillisOffset(1, 23, 59),
                        priority = TaskPriority.HIGH.code,
                        status = TaskStatus.IN_PROGRESS.code,
                    ),
                    TaskEntity(
                        title = "Implementasi Algoritma Dijkstra",
                        description = "Kerjakan latihan graf terpendek menggunakan bahasa Kotlin dan lampirkan analisis kompleksitas waktu Big-O.",
                        subject = "Algoritma & Pemrograman",
                        deadlineMillis = DateUtils.deadlineMillisOffset(2, 18, 0),
                        priority = TaskPriority.HIGH.code,
                        status = TaskStatus.NOT_STARTED.code,
                    ),
                    TaskEntity(
                        title = "Wireframe Aplikasi Mahasiswa",
                        description = "Susun alur pengguna dan 5 halaman wireframe high-fidelity untuk tugas kelompok IMK.",
                        subject = "Interaksi Manusia & Komputer",
                        deadlineMillis = DateUtils.deadlineMillisOffset(4, 23, 59),
                        priority = TaskPriority.MEDIUM.code,
                        status = TaskStatus.IN_PROGRESS.code,
                    ),
                    TaskEntity(
                        title = "Resume Paper Machine Learning",
                        description = "Ringkas paper terbaru tentang evaluasi model klasifikasi teks berbahasa Indonesia maksimal 3 halaman.",
                        subject = "Kecerdasan Buatan",
                        deadlineMillis = DateUtils.deadlineMillisOffset(6, 20, 0),
                        priority = TaskPriority.MEDIUM.code,
                        status = TaskStatus.NOT_STARTED.code,
                    ),
                    TaskEntity(
                        title = "Latihan Konfigurasi Subnetting VLSM",
                        description = "Selesaikan 8 soal pembagian IP kelas C untuk topologi 4 gedung kampus.",
                        subject = "Jaringan Komputer",
                        deadlineMillis = DateUtils.deadlineMillisOffset(9, 23, 59),
                        priority = TaskPriority.LOW.code,
                        status = TaskStatus.NOT_STARTED.code,
                    ),
                    TaskEntity(
                        title = "Dokumen Spesifikasi Kebutuhan SRS",
                        description = "Finalisasi bab 1 sampai bab 3 untuk proyek akhir Rekayasa Perangkat Lunak bersama tim.",
                        subject = "Rekayasa Perangkat Lunak",
                        deadlineMillis = DateUtils.deadlineMillisOffset(-1, 23, 59),
                        priority = TaskPriority.HIGH.code,
                        status = TaskStatus.COMPLETED.code,
                    ),
                    TaskEntity(
                        title = "Kuis Pengantar Thread & Proses",
                        description = "Kuis daring mengenai scheduling CPU, deadlock, dan sinkronisasi mutex.",
                        subject = "Sistem Operasi",
                        deadlineMillis = DateUtils.deadlineMillisOffset(-3, 15, 0),
                        priority = TaskPriority.LOW.code,
                        status = TaskStatus.COMPLETED.code,
                    ),
                )
            )
        }

        if (db.noteDao().count() == 0) {
            val now = System.currentTimeMillis()
            db.noteDao().insertAll(
                listOf(
                    NoteEntity(
                        title = "Normalisasi Basis Data (1NF - 3NF)",
                        subject = "Basis Data Lanjut",
                        content = "• 1NF: Setiap atribut bersifat atomik dan tidak ada grup berulang.\n• 2NF: Memenuhi 1NF dan tidak ada ketergantungan parsial terhadap primary key gabungan.\n• 3NF: Memenuhi 2NF dan tidak ada ketergantungan transitif antar atribut non-kunci.\n• Catatan: Gunakan BCNF jika masih terdapat anomali pembaruan.",
                        updatedAtMillis = now - 2 * 3600_000L,
                    ),
                    NoteEntity(
                        title = "Kompleksitas Waktu Big-O",
                        subject = "Algoritma & Pemrograman",
                        content = "Urutan efisiensi dari terbaik ke terburuk:\nO(1) < O(log n) < O(n) < O(n log n) < O(n²) < O(2ⁿ)\n\nTips ujian:\n- Binary Search: O(log n)\n- Merge Sort & Heap Sort: O(n log n)\n- Quicksort terburuk: O(n²), rata-rata: O(n log n).",
                        updatedAtMillis = now - 8 * 3600_000L,
                    ),
                    NoteEntity(
                        title = "Prinsip SOLID & Clean Architecture",
                        subject = "Rekayasa Perangkat Lunak",
                        content = "S - Single Responsibility Principle\nO - Open/Closed Principle\nL - Liskov Substitution Principle\nI - Interface Segregation Principle\nD - Dependency Inversion Principle\n\nPisahkan UI, ViewModel, Repository, dan Data Source agar mudah diuji dan dirawat.",
                        updatedAtMillis = now - 26 * 3600_000L,
                    ),
                    NoteEntity(
                        title = "Perbandingan Model OSI & TCP/IP",
                        subject = "Jaringan Komputer",
                        content = "Layer TCP/IP:\n1. Application (HTTP, DNS, SMTP)\n2. Transport (TCP, UDP)\n3. Internet (IP, ICMP)\n4. Network Access (Ethernet, Wi-Fi)\n\nTCP bersifat connection-oriented & reliable, sedangkan UDP cepat dengan overhead rendah.",
                        updatedAtMillis = now - 52 * 3600_000L,
                    ),
                    NoteEntity(
                        title = "Metode Evaluasi Usability Testing",
                        subject = "Interaksi Manusia & Komputer",
                        content = "Gunakan skenario tugas nyata dengan 5 responden untuk menemukan hingga 85% masalah UX utama.\nUkur 3 metrik inti: tingkat keberhasilan (effectiveness), waktu penyelesaian (efficiency), dan skor SUS (satisfaction).",
                        updatedAtMillis = now - 74 * 3600_000L,
                    ),
                )
            )
        }

        if (db.studySessionDao().count() == 0) {
            val now = System.currentTimeMillis()
            val dayMs = 24L * 3600_000L
            db.studySessionDao().insertAll(
                listOf(
                    StudySessionEntity(subject = "Basis Data Lanjut", durationMinutes = 50, dateKey = DateUtils.dateKeyOffset(0), timestampMillis = now - 3600_000L, notes = "Latihan SQL Join & 3NF"),
                    StudySessionEntity(subject = "Algoritma & Pemrograman", durationMinutes = 45, dateKey = DateUtils.dateKeyOffset(0), timestampMillis = now - 9000_000L, notes = "Implementasi graf & Dijkstra"),
                    StudySessionEntity(subject = "Kecerdasan Buatan", durationMinutes = 110, dateKey = DateUtils.dateKeyOffset(-1), timestampMillis = now - dayMs, notes = "Membaca jurnal evaluasi model"),
                    StudySessionEntity(subject = "Jaringan Komputer", durationMinutes = 75, dateKey = DateUtils.dateKeyOffset(-2), timestampMillis = now - 2 * dayMs, notes = "Latihan VLSM & Wireshark"),
                    StudySessionEntity(subject = "Rekayasa Perangkat Lunak", durationMinutes = 135, dateKey = DateUtils.dateKeyOffset(-3), timestampMillis = now - 3 * dayMs, notes = "Finalisasi dokumen SRS"),
                    StudySessionEntity(subject = "Sistem Operasi", durationMinutes = 90, dateKey = DateUtils.dateKeyOffset(-4), timestampMillis = now - 4 * dayMs, notes = "Materi deadlock & semaphore"),
                    StudySessionEntity(subject = "Interaksi Manusia & Komputer", durationMinutes = 60, dateKey = DateUtils.dateKeyOffset(-5), timestampMillis = now - 5 * dayMs, notes = "Sketsa wireframe aplikasi"),
                    StudySessionEntity(subject = "Algoritma & Pemrograman", durationMinutes = 120, dateKey = DateUtils.dateKeyOffset(-6), timestampMillis = now - 6 * dayMs, notes = "Review dynamic programming"),
                )
            )
        }

        if (db.academicEventDao().count() == 0) {
            db.academicEventDao().insertAll(
                listOf(
                    AcademicEventEntity(
                        title = "UTS Basis Data Lanjut",
                        type = EventType.EXAM.code,
                        dateKey = DateUtils.dateKeyOffset(3),
                        time = "08:00",
                        location = "Auditorium Gedung A",
                        description = "Materi: ERD, Aljabar Relasional, Normalisasi 1NF-BCNF, dan SQL Kompleks.",
                    ),
                    AcademicEventEntity(
                        title = "Presentasi Proyek RPL",
                        type = EventType.PRESENTATION.code,
                        dateKey = DateUtils.dateKeyOffset(5),
                        time = "13:30",
                        location = "Ruang Seminar 2.1",
                        description = "Demo prototipe sprint 1 dan evaluasi arsitektur bersama dosen pengampu.",
                    ),
                    AcademicEventEntity(
                        title = "Seminar Nasional Teknologi",
                        type = EventType.EVENT.code,
                        dateKey = DateUtils.dateKeyOffset(8),
                        time = "09:00",
                        location = "Balai Sidang Kampus",
                        description = "Topik: Pengembangan Aplikasi Mobile Modern & Kecerdasan Buatan di Indonesia.",
                    ),
                    AcademicEventEntity(
                        title = "Kuis Jaringan Komputer",
                        type = EventType.EXAM.code,
                        dateKey = DateUtils.dateKeyOffset(11),
                        time = "10:15",
                        location = "Lab Jarkom • 4.202",
                        description = "Subnetting IPv4, routing statis, dan protokol transport TCP/UDP.",
                    ),
                    AcademicEventEntity(
                        title = "Presentasi Riset AI Kelompok",
                        type = EventType.PRESENTATION.code,
                        dateKey = DateUtils.dateKeyOffset(1),
                        time = "10:30",
                        location = "Gedung C • 2.401",
                        description = "Pemaparan perbandingan akurasi model Naive Bayes vs SVM.",
                    ),
                )
            )
        }

        if (db.learningGoalDao().count() == 0) {
            db.learningGoalDao().insertAll(
                listOf(
                    LearningGoalEntity(
                        title = "Selesaikan Modul Algoritma",
                        currentValue = 11,
                        targetValue = 15,
                        unit = "modul",
                    ),
                    LearningGoalEntity(
                        title = "Baca Jurnal Kecerdasan Buatan",
                        currentValue = 3,
                        targetValue = 4,
                        unit = "jurnal",
                    ),
                    LearningGoalEntity(
                        title = "Sesi Fokus Pomodoro Bulan Ini",
                        currentValue = 22,
                        targetValue = 30,
                        unit = "sesi",
                    ),
                    LearningGoalEntity(
                        title = "Latihan Soal UTS Semester 5",
                        currentValue = 40,
                        targetValue = 60,
                        unit = "soal",
                    ),
                )
            )
        }
    }
}
