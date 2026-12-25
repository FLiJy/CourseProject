package com.example.courseprojecttaskmanager.data.repository

import android.content.Context
import android.content.SharedPreferences
import android.util.Patterns
import com.example.courseprojecttaskmanager.data.local.AppSQLiteDatabase
import com.example.courseprojecttaskmanager.data.local.entity.UserEntity
import com.example.courseprojecttaskmanager.data.model.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AuthRepository(context: Context) {

    private val db = AppSQLiteDatabase.getInstance(context)
    private val prefs: SharedPreferences =
        context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_CURRENT_USER_ID = "current_user_id"
    }

    // Регистрация нового пользователя
    suspend fun register(email: String, password: String, name: String): Result<User> =
        withContext(Dispatchers.IO) {
            try {
                val cleanEmail = email.trim().lowercase()
                if (cleanEmail.isBlank()) {
                    return@withContext Result.failure(Exception("Email не может быть пустым"))
                }

                // Валидация формата e-mail адреса
                if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
                    return@withContext Result.failure(Exception("Введите корректный адрес электронной почты (например, name@mail.ru)"))
                }

                if (password.length < 4) {
                    return@withContext Result.failure(Exception("Пароль должен содержать не менее 4 символов"))
                }

                val existingUser = db.getUserByEmail(cleanEmail)
                if (existingUser != null) {
                    return@withContext Result.failure(Exception("Пользователь с таким Email уже зарегистрирован"))
                }

                val newUser = User(
                    email = cleanEmail,
                    name = name.trim().ifBlank { cleanEmail.substringBefore("@") }
                )
                val userEntity = UserEntity.fromUser(newUser, passwordHash = password)

                db.insertUser(userEntity)
                setCurrentUserId(newUser.id)

                Result.success(newUser)
            } catch (e: Exception) {
                e.printStackTrace()
                Result.failure(Exception("Ошибка базы данных: ${e.localizedMessage}"))
            }
        }

    // Авторизация пользователя через SQLite
    suspend fun login(email: String, password: String): Result<User> =
        withContext(Dispatchers.IO) {
            try {
                val cleanEmail = email.trim().lowercase()
                if (!Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()) {
                    return@withContext Result.failure(Exception("Введите корректный адрес электронной почты"))
                }

                val userEntity = db.getUserByEmail(cleanEmail)
                    ?: return@withContext Result.failure(Exception("Пользователь с таким Email не найден"))

                if (userEntity.passwordHash != password) {
                    return@withContext Result.failure(Exception("Неверный пароль"))
                }

                val user = userEntity.toUser()
                setCurrentUserId(user.id)
                Result.success(user)
            } catch (e: Exception) {
                e.printStackTrace()
                Result.failure(Exception("Ошибка авторизации: ${e.localizedMessage}"))
            }
        }

    // Выход из аккаунта
    fun logout() {
        prefs.edit().remove(KEY_CURRENT_USER_ID).apply()
    }

    // Получение текущего вошедшего пользователя из бд
    suspend fun getCurrentUser(): User? = withContext(Dispatchers.IO) {
        try {
            val currentId = prefs.getString(KEY_CURRENT_USER_ID, null) ?: return@withContext null
            val userEntity = db.getUserById(currentId) ?: return@withContext null
            userEntity.toUser()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun setCurrentUserId(userId: String) {
        prefs.edit().putString(KEY_CURRENT_USER_ID, userId).apply()
    }
}
