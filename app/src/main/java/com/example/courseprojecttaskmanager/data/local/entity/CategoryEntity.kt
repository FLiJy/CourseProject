package com.example.courseprojecttaskmanager.data.local.entity

import java.util.UUID

data class CategoryEntity(
    val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val name: String,
    val colorHex: String = "#4285F4"
)
