package com.example.to_do_listapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TaskPriority {
    LOW,
    MEDIUM,
    HIGH
}

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val description: String = "",
    val notes: String = "",
    val dueDate: Long? = null,
    val priority: TaskPriority = TaskPriority.LOW,
    val category: String = "General",
    val colorLabel: String = "default",
    val isCompleted: Boolean = false,
    val isReminderSet: Boolean = false,
    val reminderTime: Long? = null,
    val repeatDays: Int = 0,
    val subtasks: String = "",
    val isUrgent: Boolean = false,
    val isImportant: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
