package com.example.data

import kotlinx.coroutines.flow.Flow

class DailyCompassRepository(private val dao: DailyCompassDao) {
    val activeHabits: Flow<List<Habit>> = dao.getActiveHabits()
    val allRecords: Flow<List<DailyRecord>> = dao.getAllRecords()

    fun getRecordByDateFlow(date: String): Flow<DailyRecord?> = dao.getRecordByDateFlow(date)

    suspend fun getRecordByDate(date: String): DailyRecord? = dao.getRecordByDate(date)

    suspend fun insertHabit(habit: Habit) = dao.insertHabit(habit)

    suspend fun updateHabit(habit: Habit) = dao.updateHabit(habit)

    suspend fun archiveHabitById(id: Int) = dao.archiveHabitById(id)

    suspend fun insertRecord(record: DailyRecord) = dao.insertRecord(record)
}
