package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "schedule_items")
data class ScheduleItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val subjectName: String,
    val dayOfWeek: String, // e.g. "Monday", "Tuesday"
    val startTime: String, // e.g. "09:00"
    val endTime: String,   // e.g. "10:30"
    val roomNumber: String, // e.g. "Room 204"
    val teacher: String    // e.g. "Prof. Green"
)

@Entity(tableName = "student_tasks")
data class StudentTask(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val dueDateMillis: Long,
    val subjectName: String,
    val priority: String, // "High", "Medium", "Low"
    val isCompleted: Boolean = false
)

@Entity(tableName = "attendance_records")
data class AttendanceRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dateString: String, // YYYY-MM-DD
    val subjectName: String,
    val status: String // "Present", "Absent", "Excused"
)

@Entity(tableName = "activity_logs")
data class ActivityLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val category: String, // "Study", "Sports", "Hobby", "Wellness", "Other"
    val timestampMillis: Long,
    val durationMinutes: Int
)

@Entity(tableName = "daily_journals")
data class DailyJournal(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dateString: String, // YYYY-MM-DD
    val notes: String,
    val moodRating: Int // 1 to 5
)
