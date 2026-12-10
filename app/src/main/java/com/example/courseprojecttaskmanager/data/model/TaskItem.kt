package com.example.courseprojecttaskmanager.data.model

import java.util.UUID

data class TaskItem(
    val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val title: String,
    val subtask: String = "",
    val date: String = "",
    val isCompleted: Boolean = false,
    val category: String = "",
    val tags: List<String> = emptyList()
)
