package com.example.courseprojecttaskmanager.data.local.entity

import java.util.UUID

data class TagEntity(
    val id: String = UUID.randomUUID().toString(),
    val taskId: String,
    val name: String
)
