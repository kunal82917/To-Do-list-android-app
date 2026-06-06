package com.example.to_do_listapp.reminder

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.to_do_listapp.data.TaskDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class TaskReminderReceiver : BroadcastReceiver() {

    companion object {
        const val CHANNEL_ID = "task_reminders_channel"
        const val ACTION_COMPLETE = "com.example.to_do_listapp.ACTION_COMPLETE"
        const val ACTION_SNOOZE = "com.example.to_do_listapp.ACTION_SNOOZE"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        val taskId = intent.getIntExtra("TASK_ID", -1)
        val taskTitle = intent.getStringExtra("TASK_TITLE") ?: "Task Reminder"
        val taskDescription = intent.getStringExtra("TASK_DESCRIPTION") ?: ""

        when (action) {
            Intent.ACTION_BOOT_COMPLETED -> {
                Log.d("TaskReminderReceiver", "Rescheduling alarms on boot")
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val database = TaskDatabase.getDatabase(context)
                        val activeTasks = database.taskDao.getActiveTasks().first()
                        val scheduler = AlarmScheduler(context)
                        val now = System.currentTimeMillis()
                        activeTasks.forEach { task ->
                            val alarmTime = task.reminderTime ?: task.dueDate
                            if (alarmTime != null && alarmTime > now) {
                                scheduler.schedule(task)
                            }
                        }
                    } catch (e: Exception) {
                        Log.e("TaskReminderReceiver", "Error rescheduling alarms on boot", e)
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
            ACTION_COMPLETE -> {
                if (taskId == -1) return
                Log.d("TaskReminderReceiver", "Completing task $taskId")
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val database = TaskDatabase.getDatabase(context)
                        val task = database.taskDao.getTaskById(taskId)
                        if (task != null) {
                            val updatedTask = task.copy(
                                isCompleted = true,
                                isReminderSet = false,
                                reminderTime = null
                            )
                            database.taskDao.updateTask(updatedTask)
                            AlarmScheduler(context).cancel(updatedTask)
                        }
                    } catch (e: Exception) {
                        Log.e("TaskReminderReceiver", "Error completing task", e)
                    } finally {
                        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                        notificationManager.cancel(taskId)
                        pendingResult.finish()
                    }
                }
            }
            ACTION_SNOOZE -> {
                if (taskId == -1) return
                Log.d("TaskReminderReceiver", "Snoozing task $taskId")
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val database = TaskDatabase.getDatabase(context)
                        val task = database.taskDao.getTaskById(taskId)
                        if (task != null) {
                            val snoozeTime = System.currentTimeMillis() + 10 * 60 * 1000 // 10 minutes
                            val updatedTask = task.copy(
                                reminderTime = snoozeTime
                            )
                            database.taskDao.updateTask(updatedTask)
                            AlarmScheduler(context).schedule(updatedTask)
                        }
                    } catch (e: Exception) {
                        Log.e("TaskReminderReceiver", "Error snoozing task", e)
                    } finally {
                        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                        notificationManager.cancel(taskId)
                        pendingResult.finish()
                    }
                }
            }
            else -> {
                if (taskId == -1) return
                showNotification(context, taskId, taskTitle, taskDescription)
            }
        }
    }

    private fun showNotification(context: Context, taskId: Int, title: String, description: String) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Task Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                this.description = "Channel for task due reminders"
            }
            notificationManager.createNotificationChannel(channel)
        }

        val completeIntent = Intent(context, TaskReminderReceiver::class.java).apply {
            this.action = ACTION_COMPLETE
            putExtra("TASK_ID", taskId)
        }
        val completePendingIntent = PendingIntent.getBroadcast(
            context,
            taskId + 100000,
            completeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val snoozeIntent = Intent(context, TaskReminderReceiver::class.java).apply {
            this.action = ACTION_SNOOZE
            putExtra("TASK_ID", taskId)
            putExtra("TASK_TITLE", title)
            putExtra("TASK_DESCRIPTION", description)
        }
        val snoozePendingIntent = PendingIntent.getBroadcast(
            context,
            taskId + 200000,
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val openAppIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)
        val openAppPendingIntent = openAppIntent?.let {
            PendingIntent.getActivity(
                context,
                taskId + 300000,
                it,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("⏰ Task Due: $title")
            .setContentText(description.ifBlank { "Your task deadline has arrived!" })
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setContentIntent(openAppPendingIntent)
            .addAction(android.R.drawable.ic_menu_save, "Complete", completePendingIntent)
            .addAction(android.R.drawable.ic_menu_recent_history, "Snooze 10m", snoozePendingIntent)
            .build()

        notificationManager.notify(taskId, notification)
    }
}
