package com.example.courseprojecttaskmanager.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.courseprojecttaskmanager.data.model.User
import org.json.JSONArray
import org.json.JSONObject

class AuthRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_CURRENT_USER_ID = "current_user_id"
        private const val KEY_USERS_LIST = "users_list"
    }

    // Регистрация нового пользователя
    fun register(email: String, password: String, name: String): Result<User> {
        val cleanEmail = email.trim().lowercase()
        if (cleanEmail.isBlank()) {
            return Result.failure(Exception("Email не может быть пустым"))
        }
        if (password.length < 4) {
            return Result.failure(Exception("Пароль должен содержать не менее 4 символов"))
        }

        val users = loadAllUsers()
        if (users.any { it.user.email == cleanEmail }) {
            return Result.failure(Exception("Пользователь с таким Email уже зарегистрирован"))
        }

        val newUser = User(
            email = cleanEmail,
            name = name.trim().ifBlank { cleanEmail.substringBefore("@") }
        )
        val userRecord = UserRecord(user = newUser, password = password)

        val updatedRecords = users + userRecord
        saveAllUsers(updatedRecords)
        setCurrentUserId(newUser.id)

        return Result.success(newUser)
    }

    // Авторизация пользователя
    fun login(email: String, password: String): Result<User> {
        val cleanEmail = email.trim().lowercase()
        val users = loadAllUsers()
        val match = users.find { it.user.email == cleanEmail }
            ?: return Result.failure(Exception("Пользователь с таким Email не найден"))

        if (match.password != password) {
            return Result.failure(Exception("Неверный пароль"))
        }

        setCurrentUserId(match.user.id)
        return Result.success(match.user)
    }

    // Выход из аккаунта
    fun logout() {
        prefs.edit().remove(KEY_CURRENT_USER_ID).apply()
    }

    // Получение текущего вошедшего пользователя
    fun getCurrentUser(): User? {
        val currentId = prefs.getString(KEY_CURRENT_USER_ID, null) ?: return null
        return loadAllUsers().find { it.user.id == currentId }?.user
    }

    private fun setCurrentUserId(userId: String) {
        prefs.edit().putString(KEY_CURRENT_USER_ID, userId).apply()
    }

    private fun loadAllUsers(): List<UserRecord> {
        val jsonString = prefs.getString(KEY_USERS_LIST, null) ?: return emptyList()
        val result = mutableListOf<UserRecord>()
        try {
            val jsonArray = JSONArray(jsonString)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val user = User(
                    id = obj.getString("id"),
                    email = obj.getString("email"),
                    name = obj.optString("name", "")
                )
                val password = obj.getString("password")
                result.add(UserRecord(user, password))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return result
    }

    private fun saveAllUsers(records: List<UserRecord>) {
        val jsonArray = JSONArray()
        for (rec in records) {
            val obj = JSONObject().apply {
                put("id", rec.user.id)
                put("email", rec.user.email)
                put("name", rec.user.name)
                put("password", rec.password)
            }
            jsonArray.put(obj)
        }
        prefs.edit().putString(KEY_USERS_LIST, jsonArray.toString()).apply()
    }

    private data class UserRecord(
        val user: User,
        val password: String
    )
}
