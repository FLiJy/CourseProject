package com.example.courseprojecttaskmanager.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.courseprojecttaskmanager.data.model.TaskItem
import org.json.JSONArray
import org.json.JSONObject

class TaskRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("tasks_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_TASKS = "user_tasks_list"
    }

    fun getTasksForUser(userId: String): List<TaskItem> {
        val allTasks = loadAllTasks()
        val userTasks = allTasks.filter { it.userId == userId }

        // Если у пользователя пока нет задач, создаём стартовые задачи по концепту
        if (userTasks.isEmpty() && !hasUserBeenInitialized(userId)) {
            val initialTasks = createInitialTasksForUser(userId)
            val updated = allTasks + initialTasks
            saveAllTasks(updated)
            markUserInitialized(userId)
            return initialTasks
        }

        return userTasks
    }

    fun addTask(task: TaskItem) {
        val tasks = loadAllTasks().toMutableList()
        tasks.add(task)
        saveAllTasks(tasks)
    }

    fun updateTask(task: TaskItem) {
        val tasks = loadAllTasks().toMutableList()
        val index = tasks.indexOfFirst { it.id == task.id }
        if (index != -1) {
            tasks[index] = task
            saveAllTasks(tasks)
        }
    }

    fun deleteTask(taskId: String) {
        val tasks = loadAllTasks().filter { it.id != taskId }
        saveAllTasks(tasks)
    }

    private fun loadAllTasks(): List<TaskItem> {
        val jsonString = prefs.getString(KEY_TASKS, null) ?: return emptyList()
        val result = mutableListOf<TaskItem>()
        try {
            val jsonArray = JSONArray(jsonString)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                result.add(
                    TaskItem(
                        id = obj.getString("id"),
                        userId = obj.getString("userId"),
                        title = obj.getString("title"),
                        subtask = obj.optString("subtask", ""),
                        date = obj.optString("date", ""),
                        isCompleted = obj.optBoolean("isCompleted", false)
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return result
    }

    private fun saveAllTasks(tasks: List<TaskItem>) {
        val jsonArray = JSONArray()
        for (task in tasks) {
            val obj = JSONObject().apply {
                put("id", task.id)
                put("userId", task.userId)
                put("title", task.title)
                put("subtask", task.subtask)
                put("date", task.date)
                put("isCompleted", task.isCompleted)
            }
            jsonArray.put(obj)
        }
        prefs.edit().putString(KEY_TASKS, jsonArray.toString()).apply()
    }

    private fun hasUserBeenInitialized(userId: String): Boolean {
        return prefs.getBoolean("init_user_$userId", false)
    }

    private fun markUserInitialized(userId: String) {
        prefs.edit().putBoolean("init_user_$userId", true).apply()
    }

    private fun createInitialTasksForUser(userId: String): List<TaskItem> {
        return listOf(
            TaskItem(userId = userId, title = "Задача 1", subtask = "подзадача", date = "дата задачи"),
            TaskItem(userId = userId, title = "Задача 2", subtask = "подзадача", date = "дата задачи"),
            TaskItem(userId = userId, title = "Задача 3", subtask = "подзадача", date = "дата задачи"),
            TaskItem(userId = userId, title = "Задача 4", subtask = "подзадача", date = "дата задачи")
        )
    }
}
