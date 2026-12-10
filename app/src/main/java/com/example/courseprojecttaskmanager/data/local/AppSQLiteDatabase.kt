package com.example.courseprojecttaskmanager.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.courseprojecttaskmanager.data.local.entity.TaskEntity
import com.example.courseprojecttaskmanager.data.local.entity.UserEntity

class AppSQLiteDatabase(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "task_manager_sqlite.db"
        private const val DATABASE_VERSION = 2

        @Volatile
        private var INSTANCE: AppSQLiteDatabase? = null

        fun getInstance(context: Context): AppSQLiteDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = AppSQLiteDatabase(context.applicationContext)
                INSTANCE = instance
                instance
            }
        }
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS users (
                id TEXT PRIMARY KEY,
                email TEXT UNIQUE,
                name TEXT,
                passwordHash TEXT
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS tasks (
                id TEXT PRIMARY KEY,
                userId TEXT,
                title TEXT,
                subtask TEXT,
                date TEXT,
                isCompleted INTEGER,
                category TEXT,
                tags TEXT
            )
            """.trimIndent()
        )
    }

    override fun onOpen(db: SQLiteDatabase) {
        super.onOpen(db)
        // Гарантируем добавление колонок category и tags если БД была создана ранее в версии 1
        try {
            db.execSQL("ALTER TABLE tasks ADD COLUMN category TEXT")
        } catch (e: Exception) {
            // Колонка уже существует
        }
        try {
            db.execSQL("ALTER TABLE tasks ADD COLUMN tags TEXT")
        } catch (e: Exception) {
            // Колонка уже существует
        }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            try {
                db.execSQL("ALTER TABLE tasks ADD COLUMN category TEXT")
            } catch (e: Exception) {
                // Игнорируем
            }
            try {
                db.execSQL("ALTER TABLE tasks ADD COLUMN tags TEXT")
            } catch (e: Exception) {
                // Игнорируем
            }
        }
    }

    // юзеры

    fun getUserByEmail(email: String): UserEntity? {
        val db = readableDatabase
        val cursor = db.query(
            "users",
            null,
            "LOWER(email) = LOWER(?)",
            arrayOf(email.trim()),
            null,
            null,
            null
        )
        cursor.use { c ->
            if (c.moveToFirst()) {
                val id = c.getString(c.getColumnIndexOrThrow("id"))
                val userEmail = c.getString(c.getColumnIndexOrThrow("email"))
                val name = c.getString(c.getColumnIndexOrThrow("name"))
                val passwordHash = c.getString(c.getColumnIndexOrThrow("passwordHash"))
                return UserEntity(id = id, email = userEmail, name = name, passwordHash = passwordHash)
            }
        }
        return null
    }

    fun getUserById(id: String): UserEntity? {
        val db = readableDatabase
        val cursor = db.query(
            "users",
            null,
            "id = ?",
            arrayOf(id),
            null,
            null,
            null
        )
        cursor.use { c ->
            if (c.moveToFirst()) {
                val userId = c.getString(c.getColumnIndexOrThrow("id"))
                val userEmail = c.getString(c.getColumnIndexOrThrow("email"))
                val name = c.getString(c.getColumnIndexOrThrow("name"))
                val passwordHash = c.getString(c.getColumnIndexOrThrow("passwordHash"))
                return UserEntity(id = userId, email = userEmail, name = name, passwordHash = passwordHash)
            }
        }
        return null
    }

    fun insertUser(user: UserEntity) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("id", user.id)
            put("email", user.email)
            put("name", user.name)
            put("passwordHash", user.passwordHash)
        }
        db.insertWithOnConflict("users", null, values, SQLiteDatabase.CONFLICT_REPLACE)
    }

    // задачи

    fun getTasksForUser(userId: String): List<TaskEntity> {
        val list = mutableListOf<TaskEntity>()
        val db = readableDatabase
        val cursor = db.query(
            "tasks",
            null,
            "userId = ?",
            arrayOf(userId),
            null,
            null,
            "isCompleted ASC"
        )
        cursor.use { c ->
            while (c.moveToNext()) {
                val id = c.getString(c.getColumnIndexOrThrow("id"))
                val uId = c.getString(c.getColumnIndexOrThrow("userId"))
                val title = c.getString(c.getColumnIndexOrThrow("title"))
                val subtask = c.getString(c.getColumnIndexOrThrow("subtask"))
                val date = c.getString(c.getColumnIndexOrThrow("date"))
                val isCompletedInt = c.getInt(c.getColumnIndexOrThrow("isCompleted"))
                val categoryIdx = c.getColumnIndex("category")
                val category = if (categoryIdx != -1) c.getString(categoryIdx) ?: "" else ""
                val tagsIdx = c.getColumnIndex("tags")
                val tags = if (tagsIdx != -1) c.getString(tagsIdx) ?: "" else ""

                list.add(
                    TaskEntity(
                        id = id,
                        userId = uId,
                        title = title,
                        subtask = subtask,
                        date = date,
                        isCompleted = isCompletedInt == 1,
                        category = category,
                        tags = tags
                    )
                )
            }
        }
        return list
    }

    fun insertTask(task: TaskEntity) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("id", task.id)
            put("userId", task.userId)
            put("title", task.title)
            put("subtask", task.subtask)
            put("date", task.date)
            put("isCompleted", if (task.isCompleted) 1 else 0)
            put("category", task.category)
            put("tags", task.tags)
        }
        db.insertWithOnConflict("tasks", null, values, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun updateTask(task: TaskEntity) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("title", task.title)
            put("subtask", task.subtask)
            put("date", task.date)
            put("isCompleted", if (task.isCompleted) 1 else 0)
            put("category", task.category)
            put("tags", task.tags)
        }
        db.update("tasks", values, "id = ?", arrayOf(task.id))
    }

    fun deleteTaskById(taskId: String) {
        val db = writableDatabase
        db.delete("tasks", "id = ?", arrayOf(taskId))
    }
}
