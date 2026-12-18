package com.example.courseprojecttaskmanager.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class TaskNotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra("title") ?: "Напоминание о задаче"
        val message = intent.getStringExtra("message") ?: "У вас есть запланированная задача!"
        val taskId = intent.getStringExtra("taskId") ?: "0"

        NotificationHelper.showNotification(
            context = context,
            title = title,
            message = message,
            notificationId = taskId.hashCode()
        )
    }
}
