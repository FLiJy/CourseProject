package com.example.courseprojecttaskmanager.data.local.entity

import com.example.courseprojecttaskmanager.data.model.User

data class UserEntity(
    val id: String,
    val email: String,
    val name: String,
    val passwordHash: String
) {
    fun toUser(): User {
        return User(
            id = id,
            email = email,
            name = name
        )
    }

    companion object {
        fun fromUser(user: User, passwordHash: String): UserEntity {
            return UserEntity(
                id = user.id,
                email = user.email,
                name = user.name,
                passwordHash = passwordHash
            )
        }
    }
}
