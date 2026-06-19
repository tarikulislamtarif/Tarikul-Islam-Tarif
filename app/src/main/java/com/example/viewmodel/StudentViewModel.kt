package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class StudentViewModel(private val repository: StudentRepository) : ViewModel() {

    // Streams of data
    val scheduleItems: StateFlow<List<ScheduleItem>> = repository.allScheduleItems
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val studentTasks: StateFlow<List<StudentTask>> = repository.allStudentTasks
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val attendanceRecords: StateFlow<List<AttendanceRecord>> = repository.allAttendanceRecords
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val activityLogs: StateFlow<List<ActivityLog>> = repository.allActivityLogs
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val dailyJournals: StateFlow<List<DailyJournal>> = repository.allDailyJournals
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        seedInitialDataIfEmpty()
    }

    private fun seedInitialDataIfEmpty() {
        viewModelScope.launch {
            // Check if schedule is empty
            val currentSchedule = repository.allScheduleItems.first()
            if (currentSchedule.isEmpty()) {
                // Seed Timetable Classes
                repository.insertScheduleItem(
                    ScheduleItem(
                        subjectName = "Mathematics I",
                        dayOfWeek = "Monday",
                        startTime = "09:00 AM",
                        endTime = "10:30 AM",
                        roomNumber = "Room 302",
                        teacher = "Dr. Catherine Grace"
                    )
                )
                repository.insertScheduleItem(
                    ScheduleItem(
                        subjectName = "Physics Lab",
                        dayOfWeek = "Monday",
                        startTime = "11:00 AM",
                        endTime = "12:30 PM",
                        roomNumber = "Science Lab 1",
                        teacher = "Dr. Albert Finch"
                    )
                )
                repository.insertScheduleItem(
                    ScheduleItem(
                        subjectName = "English Composition",
                        dayOfWeek = "Tuesday",
                        startTime = "10:00 AM",
                        endTime = "11:30 AM",
                        roomNumber = "Humanities Hall",
                        teacher = "Ms. Sarah Brown"
                    )
                )
                repository.insertScheduleItem(
                    ScheduleItem(
                        subjectName = "Computer Science",
                        dayOfWeek = "Wednesday",
                        startTime = "01:00 PM",
                        endTime = "03:00 PM",
                        roomNumber = "Computing Lab B",
                        teacher = "Prof. Alan Turing"
                    )
                )
                repository.insertScheduleItem(
                    ScheduleItem(
                        subjectName = "Chemistry",
                        dayOfWeek = "Thursday",
                        startTime = "09:00 AM",
                        endTime = "10:30 AM",
                        roomNumber = "Room 401",
                        teacher = "Dr. Marie Curie"
                    )
                )

                // Seed Tasks
                val oneDay = 24 * 60 * 60 * 1000L
                repository.insertStudentTask(
                    StudentTask(
                        title = "Calculus Homework Sheet 4",
                        description = "Solve problem sets 1 to 5, including limits and derivatives.",
                        dueDateMillis = System.currentTimeMillis() + oneDay,
                        subjectName = "Mathematics I",
                        priority = "High"
                    )
                )
                repository.insertStudentTask(
                    StudentTask(
                        title = "Lab Report: Force & Excitation",
                        description = "Draft final report for pendulum friction measurements.",
                        dueDateMillis = System.currentTimeMillis() + (oneDay * 3),
                        subjectName = "Physics Lab",
                        priority = "Medium"
                    )
                )
                repository.insertStudentTask(
                    StudentTask(
                        title = "Read Shakespeare Act III",
                        description = "Prepare annotated notes on Hamlet's soliloquy.",
                        dueDateMillis = System.currentTimeMillis() + (oneDay * 5),
                        subjectName = "English Composition",
                        priority = "Low"
                    )
                )

                // Seed Attendance logs
                val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                repository.insertAttendanceRecord(
                    AttendanceRecord(
                        dateString = today,
                        subjectName = "Mathematics I",
                        status = "Present"
                    )
                )
                repository.insertAttendanceRecord(
                    AttendanceRecord(
                        dateString = today,
                        subjectName = "Physics Lab",
                        status = "Present"
                    )
                )

                // Seed some recreation/extracurricular activities
                repository.insertActivityLog(
                    ActivityLog(
                        title = "Football Club Practice",
                        description = "Drills on passing, fitness, and team defensive posture.",
                        category = "Sports",
                        timestampMillis = System.currentTimeMillis() - (oneDay / 2),
                        durationMinutes = 60
                    )
                )
                repository.insertActivityLog(
                    ActivityLog(
                        title = "Algorithms Coding Session",
                        description = "Practiced binary search trees and heap implementations on LeetCode.",
                        category = "Study",
                        timestampMillis = System.currentTimeMillis() - (oneDay * 2),
                        durationMinutes = 120
                    )
                )

                // Seed basic journal notes
                repository.insertDailyJournal(
                    DailyJournal(
                        dateString = today,
                        notes = "Had a highly productive day today! Understood calculus limits thoroughly and did soccer practice with the varsity group.",
                        moodRating = 5
                    )
                )
            }
        }
    }

    // --- Actions ---

    // Timetable
    fun addScheduleItem(
        subjectName: String,
        dayOfWeek: String,
        startTime: String,
        endTime: String,
        roomNumber: String,
        teacher: String
    ) {
        viewModelScope.launch {
            repository.insertScheduleItem(
                ScheduleItem(
                    subjectName = subjectName.trim(),
                    dayOfWeek = dayOfWeek,
                    startTime = startTime.trim(),
                    endTime = endTime.trim(),
                    roomNumber = roomNumber.trim(),
                    teacher = teacher.trim()
                )
            )
        }
    }

    fun deleteScheduleItem(item: ScheduleItem) {
        viewModelScope.launch {
            repository.deleteScheduleItem(item)
        }
    }

    // Tasks
    fun addStudentTask(
        title: String,
        description: String,
        dueDateMillis: Long,
        subjectName: String,
        priority: String
    ) {
        viewModelScope.launch {
            repository.insertStudentTask(
                StudentTask(
                    title = title.trim(),
                    description = description.trim(),
                    dueDateMillis = dueDateMillis,
                    subjectName = subjectName.trim(),
                    priority = priority
                )
            )
        }
    }

    fun toggleTaskCompletion(task: StudentTask) {
        viewModelScope.launch {
            repository.updateTaskStatus(task.id, !task.isCompleted)
        }
    }

    fun deleteStudentTask(task: StudentTask) {
        viewModelScope.launch {
            repository.deleteStudentTask(task)
        }
    }

    // Attendance
    fun addAttendanceRecord(dateString: String, subjectName: String, status: String) {
        viewModelScope.launch {
            repository.insertAttendanceRecord(
                AttendanceRecord(
                    dateString = dateString,
                    subjectName = subjectName.trim(),
                    status = status
                )
            )
        }
    }

    fun deleteAttendanceRecord(record: AttendanceRecord) {
        viewModelScope.launch {
            repository.deleteAttendanceRecord(record)
        }
    }

    // Extracurricular Activities
    fun addActivityLog(title: String, description: String, category: String, durationMinutes: Int) {
        viewModelScope.launch {
            repository.insertActivityLog(
                ActivityLog(
                    title = title.trim(),
                    description = description.trim(),
                    category = category,
                    timestampMillis = System.currentTimeMillis(),
                    durationMinutes = durationMinutes
                )
            )
        }
    }

    fun deleteActivityLog(log: ActivityLog) {
        viewModelScope.launch {
            repository.deleteActivityLog(log)
        }
    }

    // Daily Reflection Notes
    fun saveDailyJournal(dateString: String, notes: String, moodRating: Int) {
        viewModelScope.launch {
            // Lookup if a journal exists, and insert or update it
            val list = repository.allDailyJournals.first()
            val existing = list.find { it.dateString == dateString }
            val journal = DailyJournal(
                id = existing?.id ?: 0,
                dateString = dateString,
                notes = notes.trim(),
                moodRating = moodRating
            )
            repository.insertDailyJournal(journal)
        }
    }

    fun deleteDailyJournal(journal: DailyJournal) {
        viewModelScope.launch {
            repository.deleteDailyJournal(journal)
        }
    }

    companion object {
        fun provideFactory(repository: StudentRepository): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return StudentViewModel(repository) as T
            }
        }
    }
}
