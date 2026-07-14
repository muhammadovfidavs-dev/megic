package com.example.ui

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.List
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.DailyRecord
import com.example.data.Habit
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

enum class Screen {
    Today, History, Habits
}

@Composable
fun DailyCompassApp(viewModel: DailyCompassViewModel) {
    var currentScreen by remember { mutableStateOf(Screen.Today) }
    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
    val activeHabits by viewModel.activeHabits.collectAsStateWithLifecycle()
    val allRecords by viewModel.allRecords.collectAsStateWithLifecycle()
    val selectedRecord by viewModel.selectedRecord.collectAsStateWithLifecycle()
    val aiLoading by viewModel.aiLoading.collectAsStateWithLifecycle()
    val aiError by viewModel.aiError.collectAsStateWithLifecycle()

    Scaffold(
        bottomBar = {
            // Samsung One UI 8: Premium Floating Capsule Bottom Navigation Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Transparent)
                    .padding(start = 24.dp, end = 24.dp, bottom = 20.dp)
            ) {
                NavigationBar(
                    containerColor = OneUiSurface.copy(alpha = 0.95f),
                    tonalElevation = 12.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(76.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .border(BorderStroke(1.dp, OneUiWhite.copy(alpha = 0.08f)), RoundedCornerShape(28.dp))
                        .testTag("bottom_nav")
                ) {
                    NavigationBarItem(
                        selected = currentScreen == Screen.Today,
                        onClick = { currentScreen = Screen.Today },
                        icon = {
                            Icon(
                                imageVector = if (currentScreen == Screen.Today) Icons.Rounded.Today else Icons.Outlined.Today,
                                contentDescription = "Сегодня",
                                modifier = Modifier.size(24.dp)
                            )
                        },
                        label = { Text("Сегодня", fontWeight = FontWeight.SemiBold, fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = OneUiBackground,
                            selectedTextColor = OneUiBlue,
                            indicatorColor = OneUiBlue,
                            unselectedIconColor = OneUiMuted,
                            unselectedTextColor = OneUiMuted
                        ),
                        modifier = Modifier.testTag("nav_today")
                    )
                    NavigationBarItem(
                        selected = currentScreen == Screen.History,
                        onClick = { currentScreen = Screen.History },
                        icon = {
                            Icon(
                                imageVector = if (currentScreen == Screen.History) Icons.Rounded.History else Icons.Outlined.History,
                                contentDescription = "История",
                                modifier = Modifier.size(24.dp)
                            )
                        },
                        label = { Text("Путь", fontWeight = FontWeight.SemiBold, fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = OneUiBackground,
                            selectedTextColor = OneUiBlue,
                            indicatorColor = OneUiBlue,
                            unselectedIconColor = OneUiMuted,
                            unselectedTextColor = OneUiMuted
                        ),
                        modifier = Modifier.testTag("nav_history")
                    )
                    NavigationBarItem(
                        selected = currentScreen == Screen.Habits,
                        onClick = { currentScreen = Screen.Habits },
                        icon = {
                            Icon(
                                imageVector = if (currentScreen == Screen.Habits) Icons.Rounded.List else Icons.Outlined.List,
                                contentDescription = "Привычки",
                                modifier = Modifier.size(24.dp)
                            )
                        },
                        label = { Text("Привычки", fontWeight = FontWeight.SemiBold, fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = OneUiBackground,
                            selectedTextColor = OneUiBlue,
                            indicatorColor = OneUiBlue,
                            unselectedIconColor = OneUiMuted,
                            unselectedTextColor = OneUiMuted
                        ),
                        modifier = Modifier.testTag("nav_habits")
                    )
                }
            }
        },
        containerColor = OneUiBackground
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding()) // Custom padding to avoid floating overlapping
        ) {
            when (currentScreen) {
                Screen.Today -> TodayScreen(
                    viewModel = viewModel,
                    selectedDate = selectedDate,
                    activeHabits = activeHabits,
                    record = selectedRecord,
                    aiLoading = aiLoading,
                    aiError = aiError
                )
                Screen.History -> HistoryScreen(
                    records = allRecords,
                    onSelectDate = { date ->
                        viewModel.selectDate(date)
                        currentScreen = Screen.Today
                    }
                )
                Screen.Habits -> HabitsScreen(
                    activeHabits = activeHabits,
                    onAddHabit = { viewModel.addNewHabit(it) },
                    onArchiveHabit = { viewModel.archiveHabit(it) }
                )
            }
        }
    }
}

@Composable
fun TodayScreen(
    viewModel: DailyCompassViewModel,
    selectedDate: String,
    activeHabits: List<Habit>,
    record: DailyRecord?,
    aiLoading: Boolean,
    aiError: String?
) {
    val context = LocalContext.current
    var journalText by remember(selectedDate, record) { mutableStateOf(record?.note ?: "") }
    var selectedMood by remember(selectedDate, record) { mutableIntStateOf(record?.mood ?: 0) }

    val completedIds = remember(record) {
        if (record == null || record.completedHabitIds.isEmpty()) {
            emptyList()
        } else {
            record.completedHabitIds.split(",").mapNotNull { it.toIntOrNull() }
        }
    }

    fun triggerSave(newMood: Int = selectedMood, newNote: String = journalText, newCompleted: List<Int> = completedIds) {
        viewModel.saveRecord(newMood, newNote, newCompleted)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("today_screen_scroll"),
        contentPadding = PaddingValues(top = 16.dp, bottom = 40.dp)
    ) {
        // One UI Style Hero Header Block
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_banner_1784001587244),
                    contentDescription = "Cosmic One UI constellations Banner",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                // Bottom fade gradient
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, OneUiBackground.copy(alpha = 0.98f)),
                                startY = 120f
                            )
                        )
                )
                
                // One UI signature top header (airy, clean, comfortable one-hand reach)
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 24.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = "Daily Compass",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontSize = 32.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.5).sp
                        ),
                        color = OneUiWhite
                    )
                    Text(
                        text = "Осознанность и баланс каждого дня",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OneUiMuted
                    )
                }
            }
        }

        // One UI 8 Rounded Date Selector Widget
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                colors = CardDefaults.cardColors(containerColor = OneUiSurface),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.dp, OneUiWhite.copy(alpha = 0.05f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            val newDate = adjustDateByDays(selectedDate, -1)
                            viewModel.selectDate(newDate)
                        },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(OneUiSurfaceVariant)
                            .size(40.dp)
                            .testTag("prev_day_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ChevronLeft,
                            contentDescription = "Предыдущий день",
                            tint = OneUiWhite
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = formatFriendlyDate(selectedDate),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OneUiWhite
                        )
                        if (selectedDate == DailyCompassViewModel.getCurrentDateString()) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 4.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(OneUiBlue.copy(alpha = 0.15f))
                                    .padding(horizontal = 10.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "Сегодня",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OneUiBlue,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = {
                            val newDate = adjustDateByDays(selectedDate, 1)
                            viewModel.selectDate(newDate)
                        },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(OneUiSurfaceVariant)
                            .size(40.dp)
                            .testTag("next_day_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = "Следующий день",
                            tint = OneUiWhite
                        )
                    }
                }
            }
        }

        // Mood Tracker Selector (Bubbly Samsung One UI layout)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                colors = CardDefaults.cardColors(containerColor = OneUiSurface),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.dp, OneUiWhite.copy(alpha = 0.05f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Каково ваше самочувствие?",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = OneUiWhite,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        val moods = listOf(
                            1 to "😫",
                            2 to "😔",
                            3 to "😐",
                            4 to "😊",
                            5 to "🤩"
                        )
                        moods.forEach { (level, emoji) ->
                            val isSelected = selectedMood == level
                            val scale by animateFloatAsState(if (isSelected) 1.25f else 1.0f)
                            val containerColor = if (isSelected) OneUiBlue else OneUiSurfaceVariant
                            
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(containerColor)
                                    .clickable {
                                        selectedMood = level
                                        triggerSave(newMood = level)
                                    }
                                    .testTag("mood_$level"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = emoji,
                                    fontSize = 26.sp,
                                    modifier = Modifier.scale(scale)
                                )
                            }
                        }
                    }
                    
                    if (selectedMood > 0) {
                        val moodDescription = when (selectedMood) {
                            1 -> "Очень трудно / Истощение"
                            2 -> "Грустно / Не в тонусе"
                            3 -> "Нейтрально / Обычный день"
                            4 -> "Хорошо / Позитивный настрой"
                            5 -> "Превосходно / Готов к свершениям!"
                            else -> ""
                        }
                        Box(
                            modifier = Modifier
                                .padding(top = 16.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(OneUiBlue.copy(alpha = 0.1f))
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = moodDescription,
                                style = MaterialTheme.typography.bodyMedium,
                                color = OneUiIndigo,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Habits Circle Checklist (One UI 8 Squircle Toggles)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                colors = CardDefaults.cardColors(containerColor = OneUiSurface),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.dp, OneUiWhite.copy(alpha = 0.05f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Ежедневные привычки",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = OneUiWhite
                            )
                            Text(
                                text = "Маленькие шаги ведут к прогрессу",
                                style = MaterialTheme.typography.bodySmall,
                                color = OneUiMuted
                            )
                        }
                        
                        if (activeHabits.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(OneUiIndigo.copy(alpha = 0.15f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "${completedIds.size}/${activeHabits.size}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = OneUiIndigo,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (activeHabits.isEmpty()) {
                        Text(
                            text = "Активных привычек нет. Настройте их во вкладке 'Привычки'.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = OneUiMuted,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            activeHabits.forEach { habit ->
                                val isCompleted = completedIds.contains(habit.id)
                                val rowBgColor = if (isCompleted) OneUiSurfaceVariant.copy(alpha = 0.5f) else OneUiSurfaceVariant

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(rowBgColor)
                                        .clickable {
                                            val newList = if (isCompleted) {
                                                completedIds.filter { it != habit.id }
                                            } else {
                                                completedIds + habit.id
                                            }
                                            triggerSave(newCompleted = newList)
                                        }
                                        .padding(horizontal = 16.dp, vertical = 12.dp)
                                        .testTag("habit_row_${habit.id}"),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Custom Round Squircle Checkbox (One UI Trademark)
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (isCompleted) OneUiBlue else OneUiWhite.copy(alpha = 0.1f))
                                            .border(
                                                width = if (isCompleted) 0.dp else 1.5.dp,
                                                color = if (isCompleted) Color.Transparent else OneUiWhite.copy(alpha = 0.3f),
                                                shape = RoundedCornerShape(8.dp)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isCompleted) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = "Done",
                                                tint = OneUiBackground,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }

                                    Text(
                                        text = habit.name,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = if (isCompleted) FontWeight.Normal else FontWeight.SemiBold
                                        ),
                                        color = if (isCompleted) OneUiMuted else OneUiWhite,
                                        modifier = Modifier.padding(start = 12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Breathing Compass (One UI Box breathing integration)
        item {
            BreathingCompassWidget()
        }

        // Journal & Self-Reflection Notes (One UI 8 clean card)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                colors = CardDefaults.cardColors(containerColor = OneUiSurface),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.dp, OneUiWhite.copy(alpha = 0.05f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Text(
                        text = "Дневник и мысли за день",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = OneUiWhite,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    Text(
                        text = "Опишите свои победы, переживания или открытия дня",
                        style = MaterialTheme.typography.bodySmall,
                        color = OneUiMuted,
                        modifier = Modifier.padding(bottom = 14.dp)
                    )

                    OutlinedTextField(
                        value = journalText,
                        onValueChange = {
                            journalText = it
                            triggerSave(newNote = it)
                        },
                        placeholder = {
                            Text(
                                "Напишите что-нибудь искреннее...",
                                color = OneUiMuted
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .testTag("journal_input"),
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = OneUiSurfaceVariant.copy(alpha = 0.5f),
                            unfocusedContainerColor = OneUiSurfaceVariant.copy(alpha = 0.3f),
                            focusedBorderColor = OneUiBlue,
                            unfocusedBorderColor = Color.Transparent,
                            focusedTextColor = OneUiWhite,
                            unfocusedTextColor = OneUiWhite
                        )
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            triggerSave()
                            Toast.makeText(context, "Ваш день сохранен в памяти телефона", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("save_journal_btn"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OneUiSurfaceVariant,
                            contentColor = OneUiWhite
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(imageVector = Icons.Rounded.Save, contentDescription = "Save", tint = OneUiBlue)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Сохранить изменения", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Gemini AI Smart reflection and coaching
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                colors = CardDefaults.cardColors(containerColor = OneUiSurfaceVariant),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.dp, OneUiBlue.copy(alpha = 0.25f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "🔮 Анализ от Gemini AI",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OneUiBlue
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(OneUiLavender.copy(alpha = 0.15f))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "v3.5 Flash",
                                style = MaterialTheme.typography.labelSmall,
                                color = OneUiLavender,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    when {
                        aiLoading -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                CircularProgressIndicator(color = OneUiBlue, strokeWidth = 3.dp)
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "Коуч Gemini настраивает компас вашей души...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = OneUiIndigo,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                        aiError != null -> {
                            Column(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Ошибка Gemini AI:",
                                    color = SoftPink,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = aiError,
                                    color = OneUiWhite.copy(alpha = 0.8f),
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                                Text(
                                    text = "💡 Пожалуйста, добавьте рабочий GEMINI_API_KEY в панели Secrets в AI Studio.",
                                    color = OneUiBlue,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(top = 8.dp)
                                )
                            }
                        }
                        !record?.aiReflection.isNullOrBlank() -> {
                            Column {
                                Text(
                                    text = record?.aiReflection!!,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = OneUiWhite,
                                    lineHeight = 22.sp
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                Button(
                                    onClick = { viewModel.generateAiReflection() },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = OneUiSurface,
                                        contentColor = OneUiBlue
                                    ),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(imageVector = Icons.Rounded.Refresh, contentDescription = "Refresh")
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Обновить анализ ИИ", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        else -> {
                            Column {
                                Text(
                                    text = "Нажмите на кнопку ниже, чтобы ИИ проанализировал ваше состояние, дал мудрые наставления и подобрал вдохновляющую цитату на день.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = OneUiWhite.copy(alpha = 0.7f)
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                Button(
                                    onClick = {
                                        triggerSave()
                                        viewModel.generateAiReflection()
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = OneUiBlue,
                                        contentColor = OneUiBackground
                                    ),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("get_ai_reflection_btn")
                                ) {
                                    Icon(imageVector = Icons.Rounded.AutoAwesome, contentDescription = "Spark")
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Получить разбор от ИИ", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BreathingCompassWidget() {
    var isRunning by remember { mutableStateOf(false) }
    var currentStep by remember { mutableIntStateOf(0) } // 0: In, 1: Hold, 2: Out, 3: Hold
    var secondsLeft by remember { mutableIntStateOf(4) }

    LaunchedEffect(isRunning, currentStep, secondsLeft) {
        if (isRunning) {
            kotlinx.coroutines.delay(1000L)
            if (secondsLeft > 1) {
                secondsLeft -= 1
            } else {
                currentStep = (currentStep + 1) % 4
                secondsLeft = 4
            }
        }
    }

    val stepName = when (currentStep) {
        0 -> "Вдохните воздух"
        1 -> "Задержите дыхание"
        2 -> "Выдохните полностью"
        3 -> "Задержите дыхание"
        else -> ""
    }

    val stepDescription = when (currentStep) {
        0 -> "Наполняйте легкие чистой энергией"
        1 -> "Почувствуйте тишину внутри себя"
        2 -> "Освободитесь от напряжения"
        3 -> "Осознайте момент покоя"
        else -> ""
    }

    val targetDiameter = when (currentStep) {
        0 -> 110.dp + (110.dp * ((4 - secondsLeft + 1).toFloat() / 4f))
        1 -> 220.dp
        2 -> 220.dp - (110.dp * ((4 - secondsLeft + 1).toFloat() / 4f))
        3 -> 110.dp
        else -> 110.dp
    }
    
    val animatedDiameter by animateDpAsState(
        targetValue = if (isRunning) targetDiameter else 140.dp,
        animationSpec = tween(1000, easing = LinearEasing),
        label = "breathingDiameter"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = OneUiSurface),
        shape = RoundedCornerShape(28.dp),
        border = BorderStroke(1.dp, SoftCyan.copy(alpha = 0.15f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "🧘 Дыхательный Компас",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = SoftCyan
                    )
                    Text(
                        text = "Квадратное дыхание 4-4-4-4",
                        style = MaterialTheme.typography.bodySmall,
                        color = OneUiMuted
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isRunning) SoftCyan.copy(alpha = 0.15f) else OneUiSurfaceVariant)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (isRunning) "АКТИВЕН" else "ПАУЗА",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isRunning) SoftCyan else OneUiMuted,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            // High-end Breathing animation sphere
            Box(
                modifier = Modifier
                    .height(230.dp)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                // Background soft halo glow
                Box(
                    modifier = Modifier
                        .size(animatedDiameter + 40.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    if (isRunning) SoftCyan.copy(alpha = 0.15f) else OneUiBlue.copy(alpha = 0.08f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                // Breathing Sphere
                Box(
                    modifier = Modifier
                        .size(animatedDiameter)
                        .clip(CircleShape)
                        .background(
                            Brush.sweepGradient(
                                colors = listOf(OneUiBlue, SoftCyan, OneUiLavender, OneUiBlue)
                            )
                        )
                        .padding(4.dp)
                        .clip(CircleShape)
                        .background(OneUiBackground),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (isRunning) {
                            Text(
                                text = stepName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = OneUiWhite,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "$secondsLeft",
                                style = MaterialTheme.typography.displayMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = SoftCyan
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.SelfImprovement,
                                contentDescription = "Zen",
                                tint = SoftCyan,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Начать практику",
                                style = MaterialTheme.typography.bodySmall,
                                color = OneUiMuted,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            if (isRunning) {
                Text(
                    text = stepDescription,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SoftCyan,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            // Buttons controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Button(
                    onClick = {
                        isRunning = !isRunning
                        if (!isRunning) {
                            currentStep = 0
                            secondsLeft = 4
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isRunning) OneUiLavender else OneUiBlue,
                        contentColor = OneUiBackground
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.testTag("breathing_control_btn")
                ) {
                    Icon(
                        imageVector = if (isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = "PlayPause"
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isRunning) "Пауза" else "Начать дышать",
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                if (isRunning || currentStep > 0) {
                    Spacer(modifier = Modifier.width(12.dp))
                    OutlinedButton(
                        onClick = {
                            isRunning = false
                            currentStep = 0
                            secondsLeft = 4
                        },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = OneUiWhite),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Сбросить", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
fun HistoryScreen(
    records: List<DailyRecord>,
    onSelectDate: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 24.dp, start = 20.dp, end = 20.dp)
    ) {
        // One UI signature clean header space
        Text(
            text = "Ваш личный путь",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.5).sp
            ),
            color = OneUiWhite,
            modifier = Modifier.padding(bottom = 2.dp)
        )
        Text(
            text = "График вашей рефлексии и привычек",
            style = MaterialTheme.typography.bodyMedium,
            color = OneUiMuted,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if (records.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = "Empty Path",
                        tint = OneUiMuted.copy(alpha = 0.3f),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Вы на начале своего пути",
                        style = MaterialTheme.typography.titleMedium,
                        color = OneUiMuted,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Сделайте первую отметку настроения сегодня!",
                        style = MaterialTheme.typography.bodySmall,
                        color = OneUiMuted.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
                    )
                }
            }
        } else {
            val totalDays = records.size
            val recordsWithMood = records.filter { it.mood > 0 }
            val averageMood = if (recordsWithMood.isNotEmpty()) {
                recordsWithMood.map { it.mood }.average()
            } else {
                0.0
            }
            val totalHabitsDone = records.sumOf { record ->
                if (record.completedHabitIds.isBlank()) 0 else record.completedHabitIds.split(",").size
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                // Samsung One UI Stats Grid Widget
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp),
                        colors = CardDefaults.cardColors(containerColor = OneUiSurface),
                        shape = RoundedCornerShape(28.dp),
                        border = BorderStroke(1.dp, OneUiWhite.copy(alpha = 0.05f))
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                text = "Статистика осознанности",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = OneUiBlue,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                // Stats 1: Days
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "$totalDays",
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = OneUiWhite
                                    )
                                    Text(
                                        text = "Дней ведения",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = OneUiMuted,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                // Stats 2: Mood Rating
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = String.format(Locale.US, "%.1f", averageMood),
                                            style = MaterialTheme.typography.headlineMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = SoftCyan
                                        )
                                        Text(
                                            text = "★",
                                            color = SoftCyan,
                                            modifier = Modifier.padding(start = 2.dp),
                                            fontSize = 18.sp
                                        )
                                    }
                                    Text(
                                        text = "Ср. настроение",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = OneUiMuted,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                // Stats 3: Habits Total
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "$totalHabitsDone",
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = OneUiLavender
                                    )
                                    Text(
                                        text = "Привычек",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = OneUiMuted,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            // One UI 8 Mood Contribution Matrix Pixels
                            Text(
                                text = "Тренд настроения (Последние 10 дней):",
                                style = MaterialTheme.typography.bodySmall,
                                color = OneUiWhite.copy(alpha = 0.8f),
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 10.dp)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Start,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                records.take(10).reversed().forEach { rec ->
                                    val pixelColor = when (rec.mood) {
                                        1 -> Color(0xFFEF5350)
                                        2 -> Color(0xFFFF7043)
                                        3 -> Color(0xFFFFCA28)
                                        4 -> Color(0xFF66BB6A)
                                        5 -> Color(0xFF26A69A)
                                        else -> OneUiWhite.copy(alpha = 0.15f)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .padding(end = 6.dp)
                                            .size(28.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(pixelColor),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        val pixelEmoji = when (rec.mood) {
                                            1 -> "😫"
                                            2 -> "😔"
                                            3 -> "😐"
                                            4 -> "😊"
                                            5 -> "🤩"
                                            else -> "🤷"
                                        }
                                        Text(text = pixelEmoji, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                // Subtitle
                item {
                    Text(
                        text = "Лента вашей истории",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = OneUiWhite,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }

                items(records) { record ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectDate(record.date) }
                            .testTag("history_item_${record.date}"),
                        colors = CardDefaults.cardColors(containerColor = OneUiSurface),
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, OneUiWhite.copy(alpha = 0.04f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = formatFriendlyDate(record.date),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = OneUiWhite
                                )
                                val moodEmoji = when (record.mood) {
                                    1 -> "😫"
                                    2 -> "😔"
                                    3 -> "😐"
                                    4 -> "😊"
                                    5 -> "🤩"
                                    else -> "🤷"
                                }
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(OneUiSurfaceVariant),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = moodEmoji, fontSize = 18.sp)
                                }
                            }

                            if (record.note.isNotBlank()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = record.note,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = OneUiWhite.copy(alpha = 0.8f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (record.completedHabitIds.isNotEmpty()) {
                                    val count = record.completedHabitIds.split(",").size
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(OneUiIndigo.copy(alpha = 0.12f))
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = "Выполнено привычек: $count",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = OneUiIndigo,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                } else {
                                    Text(
                                        text = "Привычки не отмечены",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OneUiMuted
                                    )
                                }

                                if (!record.aiReflection.isNullOrBlank()) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(OneUiBlue.copy(alpha = 0.15f))
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = "Анализ ИИ 🔮",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = OneUiBlue,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HabitsScreen(
    activeHabits: List<Habit>,
    onAddHabit: (String) -> Unit,
    onArchiveHabit: (Int) -> Unit
) {
    var newHabitName by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 24.dp, start = 20.dp, end = 20.dp)
    ) {
        // One UI signature header space
        Text(
            text = "Привычки",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.5).sp
            ),
            color = OneUiWhite,
            modifier = Modifier.padding(bottom = 2.dp)
        )
        Text(
            text = "Редактируйте свои регулярные ритуалы и дисциплинируйте дух",
            style = MaterialTheme.typography.bodyMedium,
            color = OneUiMuted,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // New habit custom capsule input
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = newHabitName,
                onValueChange = { newHabitName = it },
                placeholder = { Text("Новая привычка...", color = OneUiMuted) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("add_habit_input"),
                shape = RoundedCornerShape(20.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = OneUiSurface,
                    unfocusedContainerColor = OneUiSurface,
                    focusedBorderColor = OneUiBlue,
                    unfocusedBorderColor = Color.Transparent,
                    focusedTextColor = OneUiWhite,
                    unfocusedTextColor = OneUiWhite
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = {
                    if (newHabitName.isNotBlank()) {
                        onAddHabit(newHabitName)
                        newHabitName = ""
                        focusManager.clearFocus()
                    }
                })
            )

            Spacer(modifier = Modifier.width(10.dp))

            Button(
                onClick = {
                    if (newHabitName.isNotBlank()) {
                        onAddHabit(newHabitName)
                        newHabitName = ""
                        focusManager.clearFocus()
                    }
                },
                modifier = Modifier
                    .size(52.dp)
                    .testTag("add_habit_submit_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = OneUiBlue, contentColor = OneUiBackground),
                shape = RoundedCornerShape(18.dp),
                contentPadding = PaddingValues(0.dp)
            ) {
                Icon(imageVector = Icons.Rounded.Add, contentDescription = "Add", modifier = Modifier.size(24.dp))
            }
        }

        Text(
            text = "Список активных привычек",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = OneUiWhite,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        if (activeHabits.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Активных привычек нет. Начните добавлять их!",
                    color = OneUiMuted,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                items(activeHabits) { habit ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("habit_card_${habit.id}"),
                        colors = CardDefaults.cardColors(containerColor = OneUiSurface),
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, OneUiWhite.copy(alpha = 0.04f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = habit.name,
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                color = OneUiWhite,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { onArchiveHabit(habit.id) },
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(OneUiSurfaceVariant)
                                    .size(36.dp)
                                    .testTag("archive_habit_btn_${habit.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Delete,
                                    contentDescription = "Удалить/Архивировать",
                                    tint = SoftPink,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// Helpers
fun adjustDateByDays(dateString: String, days: Int): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    return try {
        val date = sdf.parse(dateString) ?: Date()
        val calendar = Calendar.getInstance()
        calendar.time = date
        calendar.add(Calendar.DAY_OF_YEAR, days)
        sdf.format(calendar.time)
    } catch (e: Exception) {
        dateString
    }
}

fun formatFriendlyDate(dateString: String): String {
    val parser = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val formatter = SimpleDateFormat("d MMMM yyyy г.", Locale("ru"))
    return try {
        val date = parser.parse(dateString) ?: return dateString
        formatter.format(date)
    } catch (e: Exception) {
        dateString
    }
}
