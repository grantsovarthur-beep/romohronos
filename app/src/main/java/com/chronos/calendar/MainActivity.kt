package com.chronos.calendar

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

data class CalendarEventItem(
    val id: String,
    val title: String,
    val date: String,
    val startTime: String,
    val endTime: String,
    val category: String,
    val location: String,
    val completed: Boolean = false
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Color(0xFFF97316),
                    background = Color(0xFFF0F9FF),
                    surface = Color(0xFFFFFFFF)
                )
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ChronosCalendarScreen()
                }
            }
        }
    }
}

@Composable
fun CornerAppIconBadge(accentColor: Color) {
    val context = LocalContext.current
    val bitmap = remember {
        runCatching {
            val drawable = ContextCompat.getDrawable(context, R.drawable.ic_launcher_foreground)
                ?: ContextCompat.getDrawable(context, R.mipmap.ic_launcher)
            if (drawable != null) {
                val bmp = Bitmap.createBitmap(128, 128, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bmp)
                drawable.setBounds(0, 0, canvas.width, canvas.height)
                drawable.draw(canvas)
                bmp.asImageBitmap()
            } else null
        }.getOrNull()
    }

    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(accentColor.copy(alpha = 0.15f))
            .border(1.5.dp, accentColor, RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = "Иконка приложения",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(10.dp))
            )
        } else {
            Icon(
                Icons.Default.Star,
                contentDescription = "Иконка",
                tint = accentColor,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChronosCalendarScreen() {
    var currentMonth by remember { mutableStateOf(YearMonth.now()) }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var showAddDialog by remember { mutableStateOf(false) }

    val events = remember {
        mutableStateListOf(
            CalendarEventItem("ev-1", "Уроки рисования акварелью и лепка", "2026-12-02", "10:00", "11:30", "work", "Детская студия «Радуга»", false),
            CalendarEventItem("ev-2", "Плавание в детском бассейне", "2026-12-02", "13:30", "14:45", "health", "Спорткомплекс «Дельфин»", true),
            CalendarEventItem("ev-3", "Сборка конструктора LEGO с друзьями", "2026-12-02", "16:30", "18:00", "personal", "Дома в детской комнате", false),
            CalendarEventItem("ev-4", "Убрать игрушки и полить цветы", "2026-12-03", "11:00", "11:45", "finance", "Дома", false),
            CalendarEventItem("ev-5", "Весёлый английский язык и мультфильмы", "2026-12-03", "17:00", "18:00", "study", "Клуб «Умка»", false),
            CalendarEventItem("ev-6", "Поход в зоопарк и мороженое с семьёй", "2026-12-04", "12:00", "15:00", "personal", "Городской зоопарк", false),
            CalendarEventItem("ev-7", "Чтение сказки перед сном", "2026-12-01", "20:00", "20:45", "study", "Дома", true),
            CalendarEventItem("ev-8", "Катание на велосипеде в парке", "2026-12-06", "14:00", "15:30", "health", "Солнечный парк", false)
        )
    }

    val dayEvents = events.filter { it.date == selectedDate.toString() }
        .sortedBy { it.startTime }

    Scaffold(
        containerColor = Color(0xFFF0F9FF),
        topBar = {
            Surface(
                color = Color(0xFFFFFFFF),
                shadowElevation = 4.dp,
                shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Уменьшенная иконка приложения в левом верхнем углу + название месяца
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CornerAppIconBadge(accentColor = Color(0xFFF97316))

                        Column {
                            val monthName = currentMonth.month.getDisplayName(TextStyle.FULL_STANDALONE, Locale("ru"))
                                .replaceFirstChar { it.uppercase() }
                            Text(
                                text = "$monthName ${currentMonth.year}",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 19.sp,
                                color = Color(0xFF1E293B)
                            )
                            Text(
                                text = "Детский Календарь",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFFF97316)
                            )
                        }
                    }

                    // Кнопки переключения месяца
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        FilledTonalButton(
                            onClick = { currentMonth = currentMonth.minusMonths(1) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = Color(0xFFFEF3C7)
                            )
                        ) {
                            Text("◀", color = Color(0xFF1E293B), fontSize = 13.sp)
                        }
                        FilledTonalButton(
                            onClick = {
                                currentMonth = YearMonth.now()
                                selectedDate = LocalDate.now()
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = Color(0xFFF97316)
                            )
                        ) {
                            Text("Сегодня", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        FilledTonalButton(
                            onClick = { currentMonth = currentMonth.plusMonths(1) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = Color(0xFFFEF3C7)
                            )
                        ) {
                            Text("▶", color = Color(0xFF1E293B), fontSize = 13.sp)
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                shape = RoundedCornerShape(20.dp),
                containerColor = Color(0xFFF97316)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Добавить событие", tint = Color.White)
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            // Детская карточка календаря с мягкими углами
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFFFF)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    // Дни недели строго по центру каждого из 7 столбцов
                    val weekDays = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        weekDays.forEachIndexed { index, day ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (index >= 5) Color(0xFFFFE4E6) else Color(0xFFFEF3C7)
                                    )
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = day,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    color = if (index >= 5) Color(0xFFE11D48) else Color(0xFF1E293B)
                                )
                            }
                        }
                    }

                    val firstDayOfMonth = currentMonth.atDay(1)
                    val emptyLeadingDays = (firstDayOfMonth.dayOfWeek.value - 1)
                    val totalDays = currentMonth.lengthOfMonth()

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(7),
                        modifier = Modifier.height(276.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(emptyLeadingDays) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(42.dp)
                            )
                        }
                        items(totalDays) { index ->
                            val date = currentMonth.atDay(index + 1)
                            val isSelected = date == selectedDate
                            val isWeekend = date.dayOfWeek.value >= 6
                            val hasEvents = events.any { it.date == date.toString() }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(42.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (isSelected) Color(0xFFF97316)
                                        else if (isWeekend) Color(0xFFFFF1F2)
                                        else Color(0xFFFEF3C7).copy(alpha = 0.55f)
                                    )
                                    .clickable { selectedDate = date },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = (index + 1).toString(),
                                    textAlign = TextAlign.Center,
                                    fontSize = 15.sp,
                                    color = if (isSelected) Color.White
                                            else if (isWeekend) Color(0xFFE11D48)
                                            else Color(0xFF1E293B),
                                    fontWeight = FontWeight.Bold
                                )
                                if (hasEvents) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .padding(bottom = 4.dp)
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(if (isSelected) Color.White else Color(0xFFF97316))
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    Icons.Default.Star,
                    contentDescription = null,
                    tint = Color(0xFFF97316),
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Мои дела на $selectedDate (${dayEvents.size})",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF1E293B)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(dayEvents, key = { it.id }) { item ->
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFFFF)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${item.startTime} – ${item.endTime} · ${item.category}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFF97316)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = item.title,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1E293B)
                                )
                                if (item.location.isNotBlank()) {
                                    Text(
                                        text = item.location,
                                        fontSize = 12.sp,
                                        color = Color(0xFF64748B)
                                    )
                                }
                            }
                            IconButton(onClick = { events.remove(item) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Удалить", tint = Color(0xFF64748B))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var newTitle by remember { mutableStateOf("") }
        var newTime by remember { mutableStateOf("10:00") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            shape = RoundedCornerShape(24.dp),
            title = { Text("Новое дело или игра", fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { newTitle = it },
                        label = { Text("Что будем делать?") },
                        shape = RoundedCornerShape(14.dp)
                    )
                    OutlinedTextField(
                        value = newTime,
                        onValueChange = { newTime = it },
                        label = { Text("Во сколько? (ЧЧ:ММ)") },
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newTitle.isNotBlank()) {
                            events.add(
                                CalendarEventItem(
                                    id = System.currentTimeMillis().toString(),
                                    title = newTitle,
                                    date = selectedDate.toString(),
                                    startTime = newTime,
                                    endTime = "11:00",
                                    category = "Игры и друзья",
                                    location = ""
                                )
                            )
                            showAddDialog = false
                        }
                    },
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Добавить!")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Отмена")
                }
            }
        )
    }
}
