package com.example.data

import kotlinx.coroutines.flow.Flow

class StudentRepository(private val studentDao: StudentDao) {

    // --- Timetable ---
    val allScheduleItems: Flow<List<ScheduleItem>> = studentDao.getAllScheduleItems()

    suspend fun insertScheduleItem(item: ScheduleItem) {
        studentDao.insertScheduleItem(item)
    }

    suspend fun deleteScheduleItem(item: ScheduleItem) {
        studentDao.deleteScheduleItem(item)
    }

    // --- Tasks ---
    val allStudentTasks: Flow<List<StudentTask>> = studentDao.getAllStudentTasks()

    suspend fun insertStudentTask(task: StudentTask) {
        studentDao.insertStudentTask(task)
    }

    suspend fun deleteStudentTask(task: StudentTask) {
        studentDao.deleteStudentTask(task)
    }

    suspend fun updateTaskStatus(id: Int, isCompleted: Boolean) {
        studentDao.updateTaskStatus(id, isCompleted)
    }

    // --- Attendance ---
    val allAttendanceRecords: Flow<List<AttendanceRecord>> = studentDao.getAllAttendanceRecords()

    suspend fun insertAttendanceRecord(record: AttendanceRecord) {
        studentDao.insertAttendanceRecord(record)
    }

    suspend fun deleteAttendanceRecord(record: AttendanceRecord) {
        studentDao.deleteAttendanceRecord(record)
    }

    // --- Activity Log ---
    val allActivityLogs: Flow<List<ActivityLog>> = studentDao.getAllActivityLogs()

    suspend fun insertActivityLog(log: ActivityLog) {
        studentDao.insertActivityLog(log)
    }

    suspend fun deleteActivityLog(log: ActivityLog) {
        studentDao.deleteActivityLog(log)
    }

    // --- Daily Journal ---
    val allDailyJournals: Flow<List<DailyJournal>> = studentDao.getAllDailyJournals()

    fun getDailyJournalByDate(dateString: String): Flow<DailyJournal?> {
        return studentDao.getDailyJournalByDate(dateString)
    }

    suspend fun insertDailyJournal(journal: DailyJournal) {
        studentDao.insertDailyJournal(journal)
    }

    suspend fun deleteDailyJournal(journal: DailyJournal) {
        studentDao.deleteDailyJournal(journal)
    }
}
