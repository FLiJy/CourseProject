package com.example.courseprojecttaskmanager.data.local.entity

import com.example.courseprojecttaskmanager.data.model.TaskItem

data class TaskEntity(
    val id: String,
    val userId: String,
    val title: String,
    val subtask: String,
    val date: String,
    val isCompleted: Boolean,
    val category: String = "",
    val tags: String = ""
) {
    fun toTaskItem(): TaskItem {
        val tagsList = if (tags.isBlank()) {
            emptyList()
        } else {
            tags.split(",").map { it.trim() }.filter { it.isNotBlank() }
        }
        return TaskItem(
            id = id,
            userId = userId,
            title = title,
            subtask = subtask,
            date = date,
            isCompleted = isCompleted,
            category = category,
            tags = tagsList
        )
    }

    companion object {
        fun fromTaskItem(task: TaskItem): TaskEntity {
            return TaskEntity(
                id = task.id,
                userId = task.userId,
                title = task.title,
                subtask = task.subtask,
                date = task.date,
                isCompleted = task.isCompleted,
                category = task.category,
                tags = task.tags.joinToString(",")
            )
        }
    }
}
