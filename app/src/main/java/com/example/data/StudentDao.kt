package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface StudentDao {

    // --- Schedule Item Queries ---
    @Query("SELECT * FROM schedule_items ORDER BY dayOfWeek ASC, startTime ASC")
    fun getAllScheduleItems(): Flow<List<ScheduleItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScheduleItem(item: ScheduleItem)

    @Delete
    suspend fun deleteScheduleItem(item: ScheduleItem)

    // --- Student Task Queries ---
    @Query("SELECT * FROM student_tasks ORDER BY isCompleted ASC, dueDateMillis ASC, priority DESC")
    fun getAllStudentTasks(): Flow<List<StudentTask>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudentTask(task: StudentTask)

    @Delete
    suspend fun deleteStudentTask(task: StudentTask)

    @Query("UPDATE student_tasks SET isCompleted = :isCompleted WHERE id = :id")
    suspend fun updateTaskStatus(id: Int, isCompleted: Boolean)

    // --- Attendance Record Queries ---
    @Query("SELECT * FROM attendance_records ORDER BY dateString DESC")
    fun getAllAttendanceRecords(): Flow<List<AttendanceRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendanceRecord(record: AttendanceRecord)

    @Delete
    suspend fun deleteAttendanceRecord(record: AttendanceRecord)

    // --- Activity Log Queries ---
    @Query("SELECT * FROM activity_logs ORDER BY timestampMillis DESC")
    fun getAllActivityLogs(): Flow<List<ActivityLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivityLog(log: ActivityLog)

    @Delete
    suspend fun deleteActivityLog(log: ActivityLog)

    // --- Daily Journal Queries ---
    @Query("SELECT * FROM daily_journals ORDER BY dateString DESC")
    fun getAllDailyJournals(): Flow<List<DailyJournal>>

    @Query("SELECT * FROM daily_journals WHERE dateString = :dateString LIMIT 1")
    fun getDailyJournalByDate(dateString: String): Flow<DailyJournal?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyJournal(journal: DailyJournal)

    @Delete
    suspend fun deleteDailyJournal(journal: DailyJournal)
}
