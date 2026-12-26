package com.example.courseprojecttaskmanager.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.courseprojecttaskmanager.data.model.TaskItem
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

object ExportImportHelper {

    // Экспорт задач в формате CSV (Excel-совместимый)
    fun exportTasksToCsv(context: Context, tasks: List<TaskItem>, folderName: String = "Все"): Uri? {
        val csvHeader = "ID;Title;Subtask;Date;Category;Tags;IsCompleted\n"
        val csvRows = StringBuilder(csvHeader)

        for (task in tasks) {
            val titleClean = task.title.replace(";", ",").replace("\n", " ")
            val subtaskClean = task.subtask.replace(";", ",").replace("\n", " ")
            val categoryClean = task.category.replace(";", ",")
            val tagsClean = task.tags.joinToString("|").replace(";", ",")

            csvRows.append("${task.id};$titleClean;$subtaskClean;${task.date};$categoryClean;$tagsClean;${task.isCompleted}\n")
        }

        return try {
            val fileName = "FLiJ_Tasks_${folderName.replace(" ", "_")}.csv"
            val file = File(context.cacheDir, fileName)
            file.writeText(csvRows.toString(), Charsets.UTF_8)

            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    // Экспорт в формате короткой строки/JSON для отправки в мессенджерах
    fun exportTasksToJsonString(tasks: List<TaskItem>): String {
        val jsonArray = JSONArray()
        for (task in tasks) {
            val obj = JSONObject().apply {
                put("title", task.title)
                put("subtask", task.subtask)
                put("date", task.date)
                put("category", task.category)
                put("tags", JSONArray(task.tags))
                put("isCompleted", task.isCompleted)
            }
            jsonArray.put(obj)
        }
        return jsonArray.toString()
    }

    // Импорт задач из текстового содержимого CSV или JSON
    fun parseImportedTasks(importText: String, userId: String): List<TaskItem> {
        val result = mutableListOf<TaskItem>()
        val trimmed = importText.trim()

        if (trimmed.startsWith("[") && trimmed.endsWith("]")) {
            // Разбор JSON
            try {
                val jsonArray = JSONArray(trimmed)
                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    val tagsArray = obj.optJSONArray("tags")
                    val tagsList = mutableListOf<String>()
                    if (tagsArray != null) {
                        for (j in 0 until tagsArray.length()) {
                            tagsList.add(tagsArray.getString(j))
                        }
                    }

                    result.add(
                        TaskItem(
                            userId = userId,
                            title = obj.optString("title", "Импортированная задача"),
                            subtask = obj.optString("subtask", ""),
                            date = obj.optString("date", ""),
                            category = obj.optString("category", "Импорт"),
                            tags = tagsList,
                            isCompleted = obj.optBoolean("isCompleted", false)
                        )
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        } else {
            // Разбор CSV
            val lines = trimmed.lines()
            for (line in lines) {
                if (line.isBlank() || line.startsWith("ID;")) continue
                val parts = line.split(";")
                if (parts.size >= 6) {
                    val title = parts[1]
                    val subtask = parts[2]
                    val date = parts[3]
                    val category = parts[4]
                    val tags = if (parts[5].isBlank()) emptyList() else parts[5].split("|")
                    val isCompleted = parts.getOrNull(6)?.toBoolean() ?: false

                    result.add(
                        TaskItem(
                            userId = userId,
                            title = title,
                            subtask = subtask,
                            date = date,
                            category = category,
                            tags = tags,
                            isCompleted = isCompleted
                        )
                    )
                }
            }
        }

        return result
    }

    // Поделиться через системный Интент
    fun shareTasksFile(context: Context, tasks: List<TaskItem>, categoryName: String) {
        val uri = exportTasksToCsv(context, tasks, categoryName)
        val jsonText = exportTasksToJsonString(tasks)

        val intent = Intent(Intent.ACTION_SEND).apply {
            if (uri != null) {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } else {
                type = "text/plain"
            }
            putExtra(
                Intent.EXTRA_SUBJECT,
                "FLiJTaskManager: Поделиться папкой $categoryName"
            )
            putExtra(
                Intent.EXTRA_TEXT,
                "Вот набор задач из FLiJTaskManager (Папка: $categoryName):\n\nСкопируйте этот код и импортируйте в приложении:\n\n$jsonText"
            )
        }

        context.startActivity(Intent.createChooser(intent, "Поделиться папкой задач"))
    }
}
