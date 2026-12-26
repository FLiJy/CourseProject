package com.example.courseprojecttaskmanager

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.courseprojecttaskmanager.data.model.TaskItem
import com.example.courseprojecttaskmanager.data.model.User
import com.example.courseprojecttaskmanager.data.repository.AppThemeMode
import com.example.courseprojecttaskmanager.data.repository.AuthRepository
import com.example.courseprojecttaskmanager.data.repository.SettingsRepository
import com.example.courseprojecttaskmanager.data.repository.TaskRepository
import com.example.courseprojecttaskmanager.ui.auth.AuthScreen
import com.example.courseprojecttaskmanager.ui.calendar.CalendarScreen
import com.example.courseprojecttaskmanager.ui.profile.ProfileDialog
import com.example.courseprojecttaskmanager.ui.settings.SettingsScreen
import com.example.courseprojecttaskmanager.ui.theme.CourseProjecttaskManagerTheme
import com.example.courseprojecttaskmanager.util.ExportImportHelper
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

enum class AppScreen {
    TASKS,
    CALENDAR,
    SETTINGS
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val settingsRepository = remember { SettingsRepository(context) }
            var currentThemeMode by remember { mutableStateOf(settingsRepository.getThemeMode()) }

            CourseProjecttaskManagerTheme(themeMode = currentThemeMode) {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AppNavigation(
                        currentThemeMode = currentThemeMode,
                        onThemeModeChanged = { mode ->
                            currentThemeMode = mode
                            settingsRepository.setThemeMode(mode)
                        },
                        settingsRepository = settingsRepository,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun AppNavigation(
    currentThemeMode: AppThemeMode,
    onThemeModeChanged: (AppThemeMode) -> Unit,
    settingsRepository: SettingsRepository,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val authRepository = remember { AuthRepository(context) }
    val taskRepository = remember { TaskRepository(context) }

    var currentUser by remember { mutableStateOf<User?>(null) }
    var isAuthLoaded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        try {
            currentUser = authRepository.getCurrentUser()
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            isAuthLoaded = true
        }
    }

    if (!isAuthLoaded) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    Crossfade(targetState = currentUser, label = "AuthFlow") { user ->
        if (user == null) {
            AuthScreen(
                onLoginSuccess = { loggedInUser ->
                    currentUser = loggedInUser
                },
                onRegisterSuccess = { registeredUser ->
                    currentUser = registeredUser
                },
                onLoginClick = { email, pass ->
                    authRepository.login(email, pass)
                },
                onRegisterClick = { email, pass, name ->
                    authRepository.register(email, pass, name)
                },
                modifier = modifier
            )
        } else {
            MainTaskScreen(
                user = user,
                taskRepository = taskRepository,
                settingsRepository = settingsRepository,
                currentThemeMode = currentThemeMode,
                onThemeModeChanged = onThemeModeChanged,
                onLogout = {
                    authRepository.logout()
                    currentUser = null
                },
                modifier = modifier
            )
        }
    }
}

@Composable
fun MainTaskScreen(
    user: User,
    taskRepository: TaskRepository,
    settingsRepository: SettingsRepository,
    currentThemeMode: AppThemeMode,
    onThemeModeChanged: (AppThemeMode) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var currentScreen by remember { mutableStateOf(AppScreen.TASKS) }
    val tasks = remember { mutableStateListOf<TaskItem>() }

    var isNotificationsEnabled by remember {
        mutableStateOf(settingsRepository.isNotificationsEnabled())
    }

    // Состояния фильтрации, поиска и меню
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Все") }
    var selectedStatusFilter by remember { mutableStateOf("Все") }

    var isCategoryDropdownExpanded by remember { mutableStateOf(false) }
    var isStatusDropdownExpanded by remember { mutableStateOf(false) }

    var taskToEdit by remember { mutableStateOf<TaskItem?>(null) }
    var showImportDialog by remember { mutableStateOf(false) }

    fun refreshTasks() {
        scope.launch {
            try {
                val loaded = taskRepository.getTasksForUser(user.id)
                tasks.clear()
                tasks.addAll(loaded)
                val upcoming = loaded.firstOrNull { !it.isCompleted }
                if (isNotificationsEnabled) {
                    com.example.courseprojecttaskmanager.notification.NotificationHelper.updateLockScreenUpcomingTaskNotification(context, upcoming)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    LaunchedEffect(user.id) {
        refreshTasks()
    }

    var showAddTaskDialog by remember { mutableStateOf(false) }
    var showProfileDialog by remember { mutableStateOf(false) }

    if (currentScreen == AppScreen.CALENDAR) {
        CalendarScreen(
            user = user,
            tasks = tasks,
            taskRepository = taskRepository,
            coroutineScope = scope,
            onBack = { currentScreen = AppScreen.TASKS },
            onTaskUpdated = { refreshTasks() },
            modifier = modifier
        )
        return
    }

    if (currentScreen == AppScreen.SETTINGS) {
        SettingsScreen(
            user = user,
            currentThemeMode = currentThemeMode,
            isNotificationsEnabled = isNotificationsEnabled,
            onThemeModeChanged = onThemeModeChanged,
            onNotificationsToggled = { enabled ->
                isNotificationsEnabled = enabled
                settingsRepository.setNotificationsEnabled(enabled)
            },
            onBack = { currentScreen = AppScreen.TASKS },
            modifier = modifier
        )
        return
    }

    // Все доступные папки
    val defaultCategories = listOf("Все", "Личное", "Работа", "Учёба", "Покупки")
    val taskCategories = tasks.map { it.category }.filter { it.isNotBlank() }.distinct()
    val allCategories = (defaultCategories + taskCategories).distinct()

    // Находим ближайшее незавершённое мероприятие / задачу
    val upcomingTask = tasks.firstOrNull { !it.isCompleted }

    // Отфильтрованный список задач
    val filteredTasks = tasks.filter { task ->
        val matchesCategory = if (selectedCategory == "Все") {
            true
        } else {
            task.category.equals(selectedCategory, ignoreCase = true)
        }

        val matchesStatus = when (selectedStatusFilter) {
            "Активные" -> !task.isCompleted
            "Завершённые" -> task.isCompleted
            else -> true
        }

        val matchesSearch = if (searchQuery.isBlank()) {
            true
        } else {
            val query = searchQuery.trim().lowercase()
            task.title.lowercase().contains(query) ||
                    task.subtask.lowercase().contains(query) ||
                    task.category.lowercase().contains(query) ||
                    task.tags.any { it.lowercase().contains(query) }
        }

        matchesCategory && matchesStatus && matchesSearch
    }

    Row(
        modifier = modifier.fillMaxSize()
    ) {
        // --- ЛЕВАЯ ПАНЕЛЬ ---
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .width(64.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                .padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Кнопка добавления задачи (+)
                SidebarButton(
                    onClick = { showAddTaskDialog = true },
                    desc = "Кнопка добавления задачи"
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Кнопка добавления задачи",
                        modifier = Modifier.size(28.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                // Кнопка календаря
                SidebarButton(
                    onClick = { currentScreen = AppScreen.CALENDAR },
                    desc = "Кнопка просмотра календаря с задачами на даты"
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Icon(
                            imageVector = Icons.Default.DateRange,
                            contentDescription = "Календарь",
                            modifier = Modifier.size(28.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "18",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }

                // Кнопка настроек
                SidebarButton(
                    onClick = { currentScreen = AppScreen.SETTINGS },
                    desc = "Настройки приложения"
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Настройки",
                        modifier = Modifier.size(26.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Профиль пользователя
            SidebarButton(
                onClick = { showProfileDialog = true },
                desc = "Профиль пользователя"
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Профиль",
                    modifier = Modifier.size(28.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        VerticalDivider(
            color = MaterialTheme.colorScheme.outlineVariant,
            thickness = 1.dp
        )

        // --- ОСНОВНАЯ ОБЛАСТЬ С ЗАДАЧАМИ ---
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // Верхний заголовок с кнопками импорта/экспорта
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { showImportDialog = true },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Импортировать задачи",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                Text(
                    text = "FLiJTaskManager",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )

                IconButton(
                    onClick = {
                        ExportImportHelper.shareTasksFile(context, filteredTasks, selectedCategory)
                    },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Поделиться папкой",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Text(
                text = user.name.ifBlank { user.email },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            )

            // --- ПАНЕЛЬ БЫСТРОГО ДОСТУПА: БЛИЖАЙШЕЕ МЕРОПРИЯТИЕ ---
            upcomingTask?.let { task ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "⚡",
                            fontSize = 20.sp,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Ближайшее мероприятие: ${task.title}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (task.date.isNotBlank() || task.category.isNotBlank()) {
                                Text(
                                    text = "${task.date} ${if (task.category.isNotBlank()) "• 📁 ${task.category}" else ""}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }
            }

            // 1. Поисковая строка
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Поиск задач, тегов, папок...", fontSize = 13.sp) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Поиск"
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Очистить поиск"
                            )
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            )

            // 2. ВЫПАДАЮЩИЕ СПИСКИ ФИЛЬТРАЦИИ (Папки + Статусы)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            ) {
                // ВЫПАДАЮЩИЙ СПИСОК ПАПОК
                Box(modifier = Modifier.weight(1f)) {
                    OutlinedButton(
                        onClick = { isCategoryDropdownExpanded = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = if (selectedCategory == "Все") "📁 Все папки" else "📁 $selectedCategory",
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = "Выбор папки"
                        )
                    }

                    DropdownMenu(
                        expanded = isCategoryDropdownExpanded,
                        onDismissRequest = { isCategoryDropdownExpanded = false }
                    ) {
                        allCategories.forEach { category ->
                            DropdownMenuItem(
                                text = { Text(if (category == "Все") "📁 Все папки" else "📁 $category") },
                                onClick = {
                                    selectedCategory = category
                                    isCategoryDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                // ВЫПАДАЮЩИЙ СПИСОК СТАТУСОВ
                Box(modifier = Modifier.weight(1f)) {
                    OutlinedButton(
                        onClick = { isStatusDropdownExpanded = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = when (selectedStatusFilter) {
                                "Активные" -> "⏳ Активные"
                                "Завершённые" -> "✅ Завершённые"
                                else -> "Все статусы"
                            },
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = "Выбор статуса"
                        )
                    }

                    DropdownMenu(
                        expanded = isStatusDropdownExpanded,
                        onDismissRequest = { isStatusDropdownExpanded = false }
                    ) {
                        listOf("Все", "Активные", "Завершённые").forEach { status ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        when (status) {
                                            "Активные" -> "⏳ Активные"
                                            "Завершённые" -> "✅ Завершённые"
                                            else -> "Все статусы"
                                        }
                                    )
                                },
                                onClick = {
                                    selectedStatusFilter = status
                                    isStatusDropdownExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            // Быстрая лента прокрутки чипсов папок
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
            ) {
                items(allCategories) { category ->
                    val isSelected = category == selectedCategory
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedCategory = category },
                        label = {
                            Text(
                                text = if (category == "Все") "Все" else "📁 $category",
                                fontSize = 11.sp
                            )
                        }
                    )
                }
            }

            // Список задач
            if (filteredTasks.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (searchQuery.isNotBlank()) "Ничего не найдено по запросу «$searchQuery»" else "Задачи отсутствуют",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(
                        items = filteredTasks,
                        key = { it.id }
                    ) { task ->
                        TaskCard(
                            task = task,
                            onToggleComplete = {
                                val index = tasks.indexOfFirst { t -> t.id == task.id }
                                if (index != -1) {
                                    val updated = task.copy(isCompleted = !task.isCompleted)
                                    tasks[index] = updated
                                    scope.launch {
                                        taskRepository.updateTask(updated)
                                    }
                                }
                            },
                            onEditTask = {
                                taskToEdit = task
                            },
                            onDeleteTask = {
                                scope.launch {
                                    taskRepository.deleteTask(task.id)
                                }
                                tasks.removeIf { it.id == task.id }
                            }
                        )
                    }
                }
            }
        }
    }

    // Диалог создания задачи
    if (showAddTaskDialog) {
        AddTaskDialog(
            onDismiss = { showAddTaskDialog = false },
            onTaskAdded = { title, subtask, date, category, tags ->
                val newTask = TaskItem(
                    userId = user.id,
                    title = title,
                    subtask = subtask,
                    date = date,
                    category = category,
                    tags = tags
                )
                scope.launch {
                    taskRepository.addTask(newTask)
                }
                tasks.add(newTask)
                showAddTaskDialog = false
            }
        )
    }

    // Диалог редактирования задачи
    taskToEdit?.let { task ->
        EditTaskDialog(
            task = task,
            onDismiss = { taskToEdit = null },
            onTaskSaved = { updatedTask ->
                val index = tasks.indexOfFirst { t -> t.id == updatedTask.id }
                if (index != -1) {
                    tasks[index] = updatedTask
                    scope.launch {
                        taskRepository.updateTask(updatedTask)
                    }
                }
                taskToEdit = null
            }
        )
    }

    // Диалог импорта задач
    if (showImportDialog) {
        ImportTasksDialog(
            onDismiss = { showImportDialog = false },
            onImportConfirmed = { importText ->
                val importedTasks = ExportImportHelper.parseImportedTasks(importText, user.id)
                if (importedTasks.isNotEmpty()) {
                    scope.launch {
                        importedTasks.forEach { taskRepository.addTask(it) }
                        refreshTasks()
                    }
                    Toast.makeText(context, "Импортировано задач: ${importedTasks.size}", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Не удалось разобрать данные для импорта", Toast.LENGTH_SHORT).show()
                }
                showImportDialog = false
            }
        )
    }

    // Диалог профиля пользователя
    if (showProfileDialog) {
        ProfileDialog(
            user = user,
            taskCount = tasks.size,
            onDismiss = { showProfileDialog = false },
            onLogout = {
                showProfileDialog = false
                onLogout()
            }
        )
    }
}

@Composable
fun ImportTasksDialog(
    onDismiss: () -> Unit,
    onImportConfirmed: (importText: String) -> Unit
) {
    var importText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Импортировать задачи / папку") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Вставьте скопированный код или CSV содержимое:",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = importText,
                    onValueChange = { importText = it },
                    placeholder = { Text("Вставьте JSON или CSV список задач...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (importText.isNotBlank()) {
                        onImportConfirmed(importText)
                    }
                },
                enabled = importText.isNotBlank()
            ) {
                Text("Загрузить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        }
    )
}

@Composable
fun SidebarButton(
    onClick: () -> Unit,
    desc: String,
    content: @Composable () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                shape = RoundedCornerShape(10.dp)
            )
            .semantics { contentDescription = desc },
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            content()
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TaskCard(
    task: TaskItem,
    onToggleComplete: () -> Unit,
    onEditTask: () -> Unit,
    onDeleteTask: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggleComplete() },
        colors = CardDefaults.cardColors(
            containerColor = if (task.isCompleted)
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
            else
                MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = task.isCompleted,
                onCheckedChange = { onToggleComplete() }
            )

            Spacer(modifier = Modifier.width(10.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                    color = if (task.isCompleted)
                        MaterialTheme.colorScheme.onSurfaceVariant
                    else
                        MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (task.subtask.isNotBlank()) {
                    Text(
                        text = task.subtask,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                if (task.date.isNotBlank()) {
                    Text(
                        text = task.date,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                if (task.category.isNotBlank() || task.tags.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(top = 6.dp)
                    ) {
                        if (task.category.isNotBlank()) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "📁 ${task.category}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        task.tags.forEach { tag ->
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = if (tag.startsWith("#")) tag else "#$tag",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }

            IconButton(
                onClick = onEditTask,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Редактировать задачу",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }

            IconButton(
                onClick = onDeleteTask,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Удалить задачу",
                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun AddTaskDialog(
    onDismiss: () -> Unit,
    onTaskAdded: (title: String, subtask: String, date: String, category: String, tags: List<String>) -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var subtask by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Личное") }
    var tagsInput by remember { mutableStateOf("") }

    val calendar = remember { Calendar.getInstance() }
    val datePickerDialog = remember {
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val selectedCal = Calendar.getInstance().apply {
                    set(year, month, dayOfMonth)
                }
                val sdf = SimpleDateFormat("d MMMM yyyy", Locale.forLanguageTag("ru"))
                date = sdf.format(selectedCal.time)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
    }

    val quickCategories = listOf("Личное", "Работа", "Учёба", "Покупки")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Добавить новую задачу") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Название задачи") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = subtask,
                    onValueChange = { subtask = it },
                    label = { Text("дополнительная информация") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { datePickerDialog.show() }
                ) {
                    OutlinedTextField(
                        value = date,
                        onValueChange = {},
                        readOnly = true,
                        enabled = false,
                        label = { Text("Дата задачи") },
                        placeholder = { Text("Выберите дату из календаря") },
                        trailingIcon = {
                            IconButton(onClick = { datePickerDialog.show() }) {
                                Icon(
                                    imageVector = Icons.Default.DateRange,
                                    contentDescription = "Выбрать дату из календаря",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            disabledTextColor = MaterialTheme.colorScheme.onSurface,
                            disabledBorderColor = MaterialTheme.colorScheme.outline,
                            disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            disabledPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Column {
                    Text(
                        text = "Папка / Категория:",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        items(quickCategories) { cat ->
                            SuggestionChip(
                                onClick = { category = cat },
                                label = { Text(cat, fontSize = 11.sp) },
                                border = if (category == cat) SuggestionChipDefaults.suggestionChipBorder(
                                    true,
                                    borderColor = MaterialTheme.colorScheme.primary
                                ) else null
                            )
                        }
                    }
                    OutlinedTextField(
                        value = category,
                        onValueChange = { category = it },
                        label = { Text("Имя папки") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                    )
                }

                OutlinedTextField(
                    value = tagsInput,
                    onValueChange = { tagsInput = it },
                    label = { Text("Теги (через запятую, например: важно, срочно)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        val parsedTags = tagsInput
                            .split(",")
                            .map { it.trim().removePrefix("#") }
                            .filter { it.isNotBlank() }
                        onTaskAdded(title, subtask, date, category.trim(), parsedTags)
                    }
                },
                enabled = title.isNotBlank()
            ) {
                Text("Добавить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        }
    )
}

@Composable
fun EditTaskDialog(
    task: TaskItem,
    onDismiss: () -> Unit,
    onTaskSaved: (updatedTask: TaskItem) -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf(task.title) }
    var subtask by remember { mutableStateOf(task.subtask) }
    var date by remember { mutableStateOf(task.date) }
    var category by remember { mutableStateOf(task.category) }
    var tagsInput by remember { mutableStateOf(task.tags.joinToString(", ")) }

    val calendar = remember { Calendar.getInstance() }
    val datePickerDialog = remember {
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val selectedCal = Calendar.getInstance().apply {
                    set(year, month, dayOfMonth)
                }
                val sdf = SimpleDateFormat("d MMMM yyyy", Locale.forLanguageTag("ru"))
                date = sdf.format(selectedCal.time)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
    }

    val quickCategories = listOf("Личное", "Работа", "Учёба", "Покупки")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Редактировать задачу") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Название задачи") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = subtask,
                    onValueChange = { subtask = it },
                    label = { Text("Описание") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { datePickerDialog.show() }
                ) {
                    OutlinedTextField(
                        value = date,
                        onValueChange = {},
                        readOnly = true,
                        enabled = false,
                        label = { Text("Дата задачи") },
                        placeholder = { Text("Выберите дату из календаря") },
                        trailingIcon = {
                            IconButton(onClick = { datePickerDialog.show() }) {
                                Icon(
                                    imageVector = Icons.Default.DateRange,
                                    contentDescription = "Выбрать дату",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            disabledTextColor = MaterialTheme.colorScheme.onSurface,
                            disabledBorderColor = MaterialTheme.colorScheme.outline,
                            disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            disabledPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Column {
                    Text(
                        text = "Папка / Категория:",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        items(quickCategories) { cat ->
                            SuggestionChip(
                                onClick = { category = cat },
                                label = { Text(cat, fontSize = 11.sp) },
                                border = if (category == cat) SuggestionChipDefaults.suggestionChipBorder(
                                    true,
                                    borderColor = MaterialTheme.colorScheme.primary
                                ) else null
                            )
                        }
                    }
                    OutlinedTextField(
                        value = category,
                        onValueChange = { category = it },
                        label = { Text("Имя папки") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                    )
                }

                OutlinedTextField(
                    value = tagsInput,
                    onValueChange = { tagsInput = it },
                    label = { Text("Теги (через запятую, например: важно, срочно)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        val parsedTags = tagsInput
                            .split(",")
                            .map { it.trim().removePrefix("#") }
                            .filter { it.isNotBlank() }
                        onTaskSaved(
                            task.copy(
                                title = title.trim(),
                                subtask = subtask.trim(),
                                date = date,
                                category = category.trim(),
                                tags = parsedTags
                            )
                        )
                    }
                },
                enabled = title.isNotBlank()
            ) {
                Text("Сохранить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
fun MainTaskScreenPreview() {
    CourseProjecttaskManagerTheme {
        val dummyTask = TaskItem(
            userId = "123",
            title = "Пример задачи",
            subtask = "Описание или подзадача",
            date = "18 Октября 2026",
            category = "Работа",
            tags = listOf("важно", "проект")
        )
        TaskCard(
            task = dummyTask,
            onToggleComplete = {},
            onEditTask = {},
            onDeleteTask = {}
        )
    }
}
