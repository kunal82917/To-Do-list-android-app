package com.example.to_do_listapp

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import com.example.to_do_listapp.data.TaskDatabase
import com.example.to_do_listapp.data.TaskRepository
import com.example.to_do_listapp.reminder.AlarmScheduler
import com.example.to_do_listapp.ui.screens.DashboardScreen
import com.example.to_do_listapp.ui.theme.ToDoListTheme
import com.example.to_do_listapp.ui.viewmodel.TaskViewModel
import com.example.to_do_listapp.ui.viewmodel.TaskViewModelFactory
import com.example.to_do_listapp.data.HabitRepository
import com.example.to_do_listapp.ui.viewmodel.HabitViewModel
import com.example.to_do_listapp.ui.viewmodel.HabitViewModelFactory

class MainActivity : ComponentActivity() {

    private val requestNotificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            Toast.makeText(this, "Reminders enabled!", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Notifications permission denied. Alarms won't show notifications.", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = TaskDatabase.getDatabase(applicationContext)
        val alarmScheduler = AlarmScheduler(applicationContext)
        val repository = TaskRepository(database.taskDao, alarmScheduler)
        
        val viewModelFactory = TaskViewModelFactory(repository)
        val viewModel = ViewModelProvider(this, viewModelFactory)[TaskViewModel::class.java]

        val habitRepository = HabitRepository(database.habitDao)
        val habitViewModelFactory = HabitViewModelFactory(habitRepository)
        val habitViewModel = ViewModelProvider(this, habitViewModelFactory)[HabitViewModel::class.java]

        checkNotificationPermission()

        setContent {
            ToDoListTheme {
                DashboardScreen(
                    viewModel = viewModel,
                    habitViewModel = habitViewModel
                )
            }
        }
    }

    private fun checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
