package com.example.courseprojecttaskmanager.data.repository

import android.content.Context
import com.example.courseprojecttaskmanager.data.local.AppSQLiteDatabase
import com.example.courseprojecttaskmanager.data.local.entity.TaskEntity
import com.example.courseprojecttaskmanager.data.model.TaskItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class TaskRepository(context: Context) {

    private val db = AppSQLiteDatabase.getInstance(context)

    suspend fun getTasksForUser(userId: String): List<TaskItem> = withContext(Dispatchers.IO) {
        try {
            db.getTasksForUser(userId).map { it.toTaskItem() }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    suspend fun addTask(task: TaskItem) = withContext(Dispatchers.IO) {
        try {
            db.insertTask(TaskEntity.fromTaskItem(task))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun updateTask(task: TaskItem) = withContext(Dispatchers.IO) {
        try {
            db.updateTask(TaskEntity.fromTaskItem(task))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun deleteTask(taskId: String) = withContext(Dispatchers.IO) {
        try {
            db.deleteTaskById(taskId)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
