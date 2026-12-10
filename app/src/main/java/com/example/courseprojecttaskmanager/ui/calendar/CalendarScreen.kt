package com.example.courseprojecttaskmanager.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.courseprojecttaskmanager.AddTaskDialog
import com.example.courseprojecttaskmanager.TaskCard
import com.example.courseprojecttaskmanager.data.model.TaskItem
import com.example.courseprojecttaskmanager.data.model.User
import com.example.courseprojecttaskmanager.data.repository.TaskRepository
import com.example.courseprojecttaskmanager.ui.theme.CourseProjecttaskManagerTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun CalendarScreen(
    user: User,
    tasks: List<TaskItem>,
    taskRepository: TaskRepository,
    coroutineScope: CoroutineScope,
    onBack: () -> Unit,
    onTaskUpdated: () -> Unit,
    modifier: Modifier = Modifier
) {
    var calendar by remember { mutableStateOf(Calendar.getInstance()) }
    var selectedDay by remember { mutableIntStateOf(calendar.get(Calendar.DAY_OF_MONTH)) }

    val monthNames = arrayOf(
        "Январь", "Февраль", "Март", "Апрель", "Май", "Июнь",
        "Июль", "Август", "Сентябрь", "Октябрь", "Ноябрь", "Декабрь"
    )

    val currentMonthName = monthNames[calendar.get(Calendar.MONTH)]
    val currentYear = calendar.get(Calendar.YEAR)

    val selectedDateCalendar = remember(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), selectedDay) {
        Calendar.getInstance().apply {
            set(Calendar.YEAR, calendar.get(Calendar.YEAR))
            set(Calendar.MONTH, calendar.get(Calendar.MONTH))
            set(Calendar.DAY_OF_MONTH, selectedDay)
        }
    }

    val sdfFull = SimpleDateFormat("d MMMM yyyy", Locale.forLanguageTag("ru"))
    val selectedDateString = sdfFull.format(selectedDateCalendar.time)

    // Задачи на выбранный день
    val tasksForSelectedDay = tasks.filter { task ->
        isTaskMatchingDate(task.date, selectedDateCalendar)
    }

    var showAddTaskDialog by remember { mutableStateOf(false) }
    var taskToEdit by remember { mutableStateOf<TaskItem?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // верхний ьар
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Назад к задачам",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "КАЛЕНДАРЬ ЗАДАЧ",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // секта календаря
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            val newCal = calendar.clone() as Calendar
                            newCal.add(Calendar.MONTH, -1)
                            calendar = newCal
                            selectedDay = 1
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "Предыдущий месяц"
                        )
                    }

                    Text(
                        text = "$currentMonthName $currentYear",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    IconButton(
                        onClick = {
                            val newCal = calendar.clone() as Calendar
                            newCal.add(Calendar.MONTH, 1)
                            calendar = newCal
                            selectedDay = 1
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Следующий месяц"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // заголовки дней недели
                val weekDays = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    weekDays.forEach { dayName ->
                        Text(
                            text = dayName,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Сетка дней месяца
                val daysGrid = remember(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH)) {
                    calculateDaysGrid(calendar)
                }

                val maxDaysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
                val rows = daysGrid.chunked(7)

                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    rows.forEach { week ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            week.forEach { dayNumber ->
                                if (dayNumber != null && dayNumber in 1..maxDaysInMonth) {
                                    val isSelected = (dayNumber == selectedDay)
                                    val dayCalendar = Calendar.getInstance().apply {
                                        set(Calendar.YEAR, calendar.get(Calendar.YEAR))
                                        set(Calendar.MONTH, calendar.get(Calendar.MONTH))
                                        set(Calendar.DAY_OF_MONTH, dayNumber)
                                    }

                                    val hasTasks = tasks.any { task ->
                                        isTaskMatchingDate(task.date, dayCalendar)
                                    }

                                    CalendarDayCell(
                                        dayNumber = dayNumber,
                                        isSelected = isSelected,
                                        hasTasks = hasTasks,
                                        onClick = { selectedDay = dayNumber },
                                        modifier = Modifier.weight(1f)
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        //задачи на выбранный день
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Задачи на $selectedDateString",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            IconButton(
                onClick = { showAddTaskDialog = true },
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Добавить задачу на эту дату",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (tasksForSelectedDay.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "На этот день задач нет",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(
                    items = tasksForSelectedDay,
                    key = { it.id }
                ) { task ->
                    TaskCard(
                        task = task,
                        onToggleComplete = {
                            coroutineScope.launch {
                                taskRepository.updateTask(task.copy(isCompleted = !task.isCompleted))
                                onTaskUpdated()
                            }
                        },
                        onEditTask = {
                            taskToEdit = task
                        },
                        onDeleteTask = {
                            coroutineScope.launch {
                                taskRepository.deleteTask(task.id)
                                onTaskUpdated()
                            }
                        }
                    )
                }
            }
        }
    }

    taskToEdit?.let { task ->
        com.example.courseprojecttaskmanager.EditTaskDialog(
            task = task,
            onDismiss = { taskToEdit = null },
            onTaskSaved = { updatedTask ->
                coroutineScope.launch {
                    taskRepository.updateTask(updatedTask)
                    onTaskUpdated()
                }
                taskToEdit = null
            }
        )
    }

    if (showAddTaskDialog) {
        AddTaskDialog(
            onDismiss = { showAddTaskDialog = false },
            onTaskAdded = { title, subtask, date, category, tags ->
                val taskDate = date.ifBlank { selectedDateString }
                val newTask = TaskItem(
                    userId = user.id,
                    title = title,
                    subtask = subtask,
                    date = taskDate,
                    category = category,
                    tags = tags
                )
                coroutineScope.launch {
                    taskRepository.addTask(newTask)
                    onTaskUpdated()
                }
                showAddTaskDialog = false
            }
        )
    }
}

@Composable
fun CalendarDayCell(
    dayNumber: Int,
    isSelected: Boolean,
    hasTasks: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = if (isSelected) {
        MaterialTheme.colorScheme.primary
    } else {
        Color.Transparent
    }

    val textColor = if (isSelected) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(1.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            onClick = onClick,
            shape = CircleShape,
            color = backgroundColor,
            modifier = Modifier.size(36.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                Text(
                    text = dayNumber.toString(),
                    fontSize = 13.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = textColor,
                    textAlign = TextAlign.Center
                )

                Box(
                    modifier = Modifier
                        .padding(top = 1.dp)
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(
                            if (hasTasks) {
                                if (isSelected) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.primary
                            } else {
                                Color.Transparent
                            }
                        )
                )
            }
        }
    }
}

private fun calculateDaysGrid(calendar: Calendar): List<Int?> {
    val cal = calendar.clone() as Calendar
    cal.set(Calendar.DAY_OF_MONTH, 1)

    val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
    val firstDayOffset = (dayOfWeek + 5) % 7

    val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val grid = mutableListOf<Int?>()

    for (i in 0 until firstDayOffset) {
        grid.add(null)
    }
    for (day in 1..daysInMonth) {
        grid.add(day)
    }

    val totalSlots = 42
    while (grid.size < totalSlots) {
        grid.add(null)
    }

    return grid
}

private fun isTaskMatchingDate(taskDate: String, targetCalendar: Calendar): Boolean {
    if (taskDate.isBlank()) return false

    val cleanTaskDate = taskDate.trim().lowercase()

    val sdfFull = SimpleDateFormat("d MMMM yyyy", Locale.forLanguageTag("ru"))
    val targetFull = sdfFull.format(targetCalendar.time).lowercase()
    if (cleanTaskDate == targetFull) return true

    val sdfShort = SimpleDateFormat("d MMMM", Locale.forLanguageTag("ru"))
    val targetShort = sdfShort.format(targetCalendar.time).lowercase()
    if (cleanTaskDate == targetShort) return true

    val day = targetCalendar.get(Calendar.DAY_OF_MONTH)
    val monthRoots = arrayOf(
        "январ", "феврал", "март", "апрел", "маи", "май", "июн",
        "июл", "август", "сентябр", "октябр", "ноябр", "декабр"
    )
    val monthRoot = monthRoots[targetCalendar.get(Calendar.MONTH)]

    val tokens = cleanTaskDate.split(Regex("[\\s.,\\-]+"))
    val hasExactDay = tokens.any { it == day.toString() || it == String.format(Locale.ROOT, "%02d", day) }
    val hasMonth = tokens.any { it.contains(monthRoot) }

    return hasExactDay && hasMonth
}

@Preview(showBackground = true)
@Composable
fun CalendarScreenPreview() {
    val dummyUser = User(email = "test@example.com", name = "Тест")
    val dummyTasks = listOf(
        TaskItem(userId = dummyUser.id, title = "Задача 1", subtask = "Описание", date = "18 Октября 2026")
    )
    val context = LocalContext.current
    val repository = remember { TaskRepository(context) }
    val scope = remember { CoroutineScope(kotlinx.coroutines.Dispatchers.Main) }

    CourseProjecttaskManagerTheme {
        CalendarScreen(
            user = dummyUser,
            tasks = dummyTasks,
            taskRepository = repository,
            coroutineScope = scope,
            onBack = {},
            onTaskUpdated = {}
        )
    }
}
