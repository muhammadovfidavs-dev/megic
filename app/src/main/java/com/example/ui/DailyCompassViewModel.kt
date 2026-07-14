package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.network.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class DailyCompassViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: DailyCompassRepository

    init {
        val database = DailyCompassDatabase.getDatabase(application)
        repository = DailyCompassRepository(database.dao())
        
        // Initialize default habits if database is empty
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val currentHabits = repository.activeHabits.first()
                if (currentHabits.isEmpty()) {
                    val defaults = listOf(
                        "Зарядка / Спорт",
                        "Пить 2л воды",
                        "Чтение книг",
                        "Медитация",
                        "8 часов сна"
                    )
                    defaults.forEach { name ->
                        repository.insertHabit(Habit(name = name))
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    val activeHabits: StateFlow<List<Habit>> = repository.activeHabits
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allRecords: StateFlow<List<DailyRecord>> = repository.allRecords
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedDate = MutableStateFlow(getCurrentDateString())
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val selectedRecord: StateFlow<DailyRecord?> = _selectedDate
        .flatMapLatest { date -> repository.getRecordByDateFlow(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _aiLoading = MutableStateFlow(false)
    val aiLoading: StateFlow<Boolean> = _aiLoading.asStateFlow()

    private val _aiError = MutableStateFlow<String?>(null)
    val aiError: StateFlow<String?> = _aiError.asStateFlow()

    fun selectDate(date: String) {
        _selectedDate.value = date
    }

    fun saveRecord(mood: Int, note: String, completedIds: List<Int>) {
        viewModelScope.launch(Dispatchers.IO) {
            val dateStr = _selectedDate.value
            val existing = repository.getRecordByDate(dateStr)
            val completedString = completedIds.joinToString(",")
            val updatedRecord = DailyRecord(
                date = dateStr,
                mood = mood,
                note = note,
                completedHabitIds = completedString,
                aiReflection = existing?.aiReflection,
                timestamp = System.currentTimeMillis()
            )
            repository.insertRecord(updatedRecord)
        }
    }

    fun addNewHabit(name: String) {
        viewModelScope.launch(Dispatchers.IO) {
            if (name.isNotBlank()) {
                repository.insertHabit(Habit(name = name.trim()))
            }
        }
    }

    fun archiveHabit(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.archiveHabitById(id)
        }
    }

    fun generateAiReflection() {
        val record = selectedRecord.value ?: DailyRecord(date = _selectedDate.value)
        val dateStr = _selectedDate.value
        val habits = activeHabits.value
        val completedIds = if (record.completedHabitIds.isEmpty()) {
            emptyList()
        } else {
            record.completedHabitIds.split(",").mapNotNull { it.toIntOrNull() }
        }

        _aiLoading.value = true
        _aiError.value = null

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val apiKey = com.example.BuildConfig.GEMINI_API_KEY
                if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
                    throw IllegalStateException("API-ключ Gemini отсутствует в панели Secrets.")
                }

                val habitsText = habits.map { habit ->
                    val completed = completedIds.contains(habit.id)
                    "- ${habit.name}: ${if (completed) "Выполнено" else "Не выполнено"}"
                }.joinToString("\n")

                val moodText = when (record.mood) {
                    1 -> "Ужасное 😫"
                    2 -> "Плохое 😔"
                    3 -> "Обычное 😐"
                    4 -> "Хорошее 😊"
                    5 -> "Отличное 🤩"
                    else -> "Не указано 🤷"
                }

                val prompt = """
                Проанализируй мой день:
                Дата: $dateStr
                Настроение: $moodText
                Привычки на сегодня:
                $habitsText

                Записи за день (мысли и дела):
                ${record.note.ifBlank { "Нет записей" }}

                Дай мне краткий, поддерживающий и мудрый разбор дня (Оценка дня), практичные советы (Советы) и одну глубокую цитату (Вдохновение). Пиши на русском языке в теплом тоне коуча. Будь лаконичен (до 150 слов). Используй понятное форматирование со смайликами.
                """.trimIndent()

                val request = GeminiRequest(
                    contents = listOf(Content(parts = listOf(Part(text = prompt)))),
                    systemInstruction = Content(parts = listOf(Part(text = "Вы — профессиональный, теплый и мудрый коуч по рефлексии и осознанности.")))
                )

                val response = RetrofitClient.service.generateContent(apiKey, request)
                val reflection = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                    ?: throw IllegalStateException("Пустой ответ от Gemini")

                // Save reflection in database
                val updatedRecord = record.copy(
                    aiReflection = reflection,
                    timestamp = System.currentTimeMillis()
                )
                repository.insertRecord(updatedRecord)
            } catch (e: Exception) {
                _aiError.value = e.localizedMessage ?: "Произошла неизвестная ошибка при генерации."
            } finally {
                _aiLoading.value = false
            }
        }
    }

    companion object {
        fun getCurrentDateString(): String {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            return sdf.format(Date())
        }
    }
}
