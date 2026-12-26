package com.example.courseprojecttaskmanager.notification

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.courseprojecttaskmanager.MainActivity
import com.example.courseprojecttaskmanager.data.model.TaskItem

object NotificationHelper {

    private const val CHANNEL_ID = "task_reminders_channel"
    private const val CHANNEL_NAME = "Напоминания о задачах"

    private const val LOCK_SCREEN_CHANNEL_ID = "lock_screen_upcoming_channel"
    private const val LOCK_SCREEN_CHANNEL_NAME = "Ближайшее мероприятие (Экран блокировки)"
    private const val LOCK_SCREEN_NOTIFICATION_ID = 8888

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Канал для локальных уведомлений о задачах"
                enableVibration(true)
            }
            manager.createNotificationChannel(channel)

            val lockScreenChannel = NotificationChannel(
                LOCK_SCREEN_CHANNEL_ID,
                LOCK_SCREEN_CHANNEL_NAME,
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Закреплённое уведомление о ближайшей задаче на экране блокировки"
                setShowBadge(true)
            }
            manager.createNotificationChannel(lockScreenChannel)
        }
    }

    fun updateLockScreenUpcomingTaskNotification(context: Context, task: TaskItem?) {
        createNotificationChannel(context)
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (task == null) {
            manager.cancel(LOCK_SCREEN_NOTIFICATION_ID)
            return
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                return
            }
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            LOCK_SCREEN_NOTIFICATION_ID,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val subtextInfo = buildString {
            if (task.date.isNotBlank()) append(task.date)
            if (task.category.isNotBlank()) {
                if (isNotEmpty()) append(" • ")
                append("📁 ").append(task.category)
            }
            if (task.subtask.isNotBlank()) {
                if (isNotEmpty()) append(" — ")
                append(task.subtask)
            }
        }

        val builder = NotificationCompat.Builder(context, LOCK_SCREEN_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle("⚡ Ближайшее мероприятие: ${task.title}")
            .setContentText(subtextInfo.ifBlank { "Запланированная задача" })
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setContentIntent(pendingIntent)
            .setOnlyAlertOnce(true)

        manager.notify(LOCK_SCREEN_NOTIFICATION_ID, builder.build())
    }

    fun showNotification(context: Context, title: String, message: String, notificationId: Int) {
        createNotificationChannel(context)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(context, "Разрешите уведомления в настройках устройства!", Toast.LENGTH_LONG).show()
                return
            }
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(notificationId, builder.build())
    }

    fun scheduleNotification(
        context: Context,
        taskId: String,
        title: String,
        subtask: String,
        triggerAtMillis: Long
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val intent = Intent(context, TaskNotificationReceiver::class.java).apply {
            putExtra("taskId", taskId)
            putExtra("title", "⏰ Напоминание: $title")
            putExtra("message", subtask.ifBlank { "Запланированная задача" })
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            taskId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun cancelNotification(context: Context, taskId: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, TaskNotificationReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            taskId.hashCode(),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
        }
    }
}
