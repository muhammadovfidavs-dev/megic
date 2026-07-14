package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_records")
data class DailyRecord(
    @PrimaryKey val date: String, // format "YYYY-MM-DD"
    val mood: Int = 0,            // 1 to 5, 0 is unselected
    val note: String = "",        // freeform journal entry
    val completedHabitIds: String = "", // comma-separated habit IDs (e.g., "1,3,4")
    val aiReflection: String? = null,   // Gemini AI reflection
    val timestamp: Long = System.currentTimeMillis()
)
