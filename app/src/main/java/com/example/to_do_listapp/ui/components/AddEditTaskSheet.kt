package com.example.to_do_listapp.ui.components

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.to_do_listapp.data.Task
import com.example.to_do_listapp.data.TaskPriority
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditTaskSheet(
    taskToEdit: Task?,
    onDismiss: () -> Unit,
    onSave: (title: String, description: String, notes: String, dueDate: Long?,
             priority: TaskPriority, category: String, colorLabel: String,
             isReminderSet: Boolean, reminderTime: Long?,
             repeatDays: Int, subtasks: String,
             isUrgent: Boolean, isImportant: Boolean) -> Unit,
    onDelete: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    preFilledDueDate: Long? = null
) {
    val context = LocalContext.current
    val calendar = Calendar.getInstance()

    var title by remember { mutableStateOf(taskToEdit?.title ?: "") }
    var description by remember { mutableStateOf(taskToEdit?.description ?: "") }
    var notes by remember { mutableStateOf(taskToEdit?.notes ?: "") }
    var priority by remember { mutableStateOf(taskToEdit?.priority ?: TaskPriority.LOW) }
    var category by remember { mutableStateOf(taskToEdit?.category ?: "Work") }
    var colorLabel by remember { mutableStateOf(taskToEdit?.colorLabel ?: "default") }
    var repeatDays by remember { mutableStateOf(taskToEdit?.repeatDays?.toFloat() ?: 0f) }
    var dueDate by remember { mutableStateOf<Long?>(taskToEdit?.dueDate ?: preFilledDueDate) }
    var isReminderSet by remember { mutableStateOf(taskToEdit?.isReminderSet ?: false) }
    var reminderTime by remember { mutableStateOf<Long?>(taskToEdit?.reminderTime) }
    var hasSpecificTime by remember { mutableStateOf(taskToEdit?.reminderTime != null) }
    var isUrgent by remember { mutableStateOf(taskToEdit?.isUrgent ?: false) }
    var isImportant by remember { mutableStateOf(taskToEdit?.isImportant ?: false) }
    var subtaskText by remember { mutableStateOf("") }
    var subtasksList by remember {
        mutableStateOf(
            taskToEdit?.subtasks?.split("|")?.filter { it.isNotBlank() } ?: emptyList()
        )
    }

    val categoriesList = listOf("Work", "Personal", "Shopping", "Urgent", "Wellness")
    val colorOptions = listOf(
        "default" to Color(0xFF6366F1),
        "red" to Color(0xFFEF4444),
        "green" to Color(0xFF10B981),
        "blue" to Color(0xFF3B82F6),
        "orange" to Color(0xFFF59E0B),
        "pink" to Color(0xFFEC4899),
        "cyan" to Color(0xFF06B6D4)
    )

    val dateTimeFormatter = remember { SimpleDateFormat("MMM d, yyyy  •  h:mm a", Locale.getDefault()) }
    val dateOnlyFormatter = remember { SimpleDateFormat("MMM d, yyyy", Locale.getDefault()) }
    val timeOnlyFormatter = remember { SimpleDateFormat("h:mm a", Locale.getDefault()) }

    // Outer column: scrollable form on top, pinned buttons at bottom
    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
    ) {
        // Scrollable form content
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(top = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = if (taskToEdit == null) "Add New Task" else "Edit Task",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            OutlinedTextField(
                value = title, onValueChange = { title = it },
                label = { Text("Task Title") },
                placeholder = { Text("What needs to be done?") },
                modifier = Modifier.fillMaxWidth(), singleLine = true,
                keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Next)
            )

            OutlinedTextField(
                value = description, onValueChange = { description = it },
                label = { Text("Description") },
                placeholder = { Text("Add details...") },
                modifier = Modifier.fillMaxWidth(), maxLines = 3
            )

            OutlinedTextField(
                value = notes, onValueChange = { notes = it },
                label = { Text("Notes") },
                placeholder = { Text("Additional notes...") },
                modifier = Modifier.fillMaxWidth(), maxLines = 4
            )

            // Priority
            Text("Priority", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TaskPriority.values().forEach { level ->
                    FilterChip(
                        selected = priority == level,
                        onClick = { priority = level },
                        label = { Text(level.name) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Eisenhower Matrix Flags
            Text("Eisenhower Matrix", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = isUrgent,
                    onClick = { isUrgent = !isUrgent },
                    label = { Text("Urgent") },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = isImportant,
                    onClick = { isImportant = !isImportant },
                    label = { Text("Important") },
                    modifier = Modifier.weight(1f)
                )
            }

            // Color Label
            Text("Color Label", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                colorOptions.forEach { (name, color) ->
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(color)
                            .clickable { colorLabel = name }
                            .then(
                                if (colorLabel == name) Modifier.background(
                                    color.copy(alpha = 0.5f), CircleShape
                                ) else Modifier
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (colorLabel == name) {
                            Box(Modifier.size(16.dp).clip(CircleShape).background(Color.White))
                        }
                    }
                }
            }

            // Category
            Text("Category", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                categoriesList.forEach { cat ->
                    FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                }
            }

            // Deadline (Date + Time)
            Text("Deadline", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            
            // Due Date Selector
            Row(
                modifier = Modifier.fillMaxWidth().clickable {
                    val cal = Calendar.getInstance()
                    if (dueDate != null) cal.timeInMillis = dueDate!!
                    DatePickerDialog(context, { _, y, m, d ->
                        val newCal = Calendar.getInstance()
                        dueDate?.let { newCal.timeInMillis = it }
                        newCal.set(Calendar.YEAR, y)
                        newCal.set(Calendar.MONTH, m)
                        newCal.set(Calendar.DAY_OF_MONTH, d)
                        if (!hasSpecificTime) {
                            newCal.set(Calendar.HOUR_OF_DAY, 12)
                            newCal.set(Calendar.MINUTE, 0)
                            newCal.set(Calendar.SECOND, 0)
                            newCal.set(Calendar.MILLISECOND, 0)
                        }
                        dueDate = newCal.timeInMillis
                    }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
                }.padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(imageVector = Icons.Default.DateRange, contentDescription = "Due Date", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text("Due Date", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = dueDate?.let { dateOnlyFormatter.format(Date(it)) } ?: "Tap to set date",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (dueDate != null) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (dueDate != null) {
                    IconButton(onClick = {
                        dueDate = null
                        hasSpecificTime = false
                        isReminderSet = false
                        reminderTime = null
                    }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Close, "Clear date", modifier = Modifier.size(18.dp))
                    }
                }
            }

            // Due Time Selector (only enabled if Date is set)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = dueDate != null) {
                        val cal = Calendar.getInstance()
                        dueDate?.let { cal.timeInMillis = it }
                        TimePickerDialog(context, { _, h, min ->
                            val newCal = Calendar.getInstance()
                            dueDate?.let { newCal.timeInMillis = it }
                            newCal.set(Calendar.HOUR_OF_DAY, h)
                            newCal.set(Calendar.MINUTE, min)
                            newCal.set(Calendar.SECOND, 0)
                            newCal.set(Calendar.MILLISECOND, 0)
                            dueDate = newCal.timeInMillis
                            hasSpecificTime = true
                            isReminderSet = true
                            reminderTime = newCal.timeInMillis
                        }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), false).show()
                    }
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.AccessTime, 
                    contentDescription = "Due Time", 
                    tint = if (dueDate != null) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                )
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        "Due Time", 
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (dueDate != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                    )
                    Text(
                        text = if (dueDate == null) {
                            "Set due date first"
                        } else if (hasSpecificTime) {
                            timeOnlyFormatter.format(Date(dueDate!!))
                        } else {
                            "Tap to set time (Optional)"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (dueDate != null && hasSpecificTime) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (dueDate != null) 1f else 0.38f)
                    )
                }
                if (dueDate != null && hasSpecificTime) {
                    IconButton(onClick = {
                        hasSpecificTime = false
                        isReminderSet = false
                        reminderTime = null
                        // reset dueDate time to default 12:00 PM
                        val cal = Calendar.getInstance()
                        dueDate?.let {
                            cal.timeInMillis = it
                            cal.set(Calendar.HOUR_OF_DAY, 12)
                            cal.set(Calendar.MINUTE, 0)
                            cal.set(Calendar.SECOND, 0)
                            cal.set(Calendar.MILLISECOND, 0)
                            dueDate = cal.timeInMillis
                        }
                    }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Close, "Clear time", modifier = Modifier.size(18.dp))
                    }
                }
            }

            // Notification Switch when specific time is set
            if (dueDate != null && hasSpecificTime) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f),
                            RoundedCornerShape(12.dp)
                        )
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "Notification",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Notify me on deadline", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                        Text(
                            text = "Alert at ${timeOnlyFormatter.format(Date(dueDate!!))} on ${dateOnlyFormatter.format(Date(dueDate!!))}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = isReminderSet,
                        onCheckedChange = { checked ->
                            isReminderSet = checked
                            reminderTime = if (checked) dueDate else null
                        }
                    )
                }
            }

            // Repeat
            Text("Repeat Every (Days)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Column(Modifier.fillMaxWidth()) {
                Slider(
                    value = repeatDays,
                    onValueChange = { repeatDays = it },
                    valueRange = 0f..30f,
                    steps = 29
                )
                Text(
                    text = if (repeatDays.toInt() == 0) "No Repeat" else "Every ${repeatDays.toInt()} day(s)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Subtasks
            Text("Subtasks", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = subtaskText, onValueChange = { subtaskText = it },
                    placeholder = { Text("Add a subtask...") },
                    modifier = Modifier.weight(1f), singleLine = true
                )
                Spacer(Modifier.width(8.dp))
                IconButton(onClick = {
                    if (subtaskText.isNotBlank()) {
                        subtasksList = (subtasksList + subtaskText.trim()).toMutableList()
                        subtaskText = ""
                    }
                }) { Icon(Icons.Default.Add, "Add subtask") }
            }
            subtasksList.forEachIndexed { index, subtask ->
                Row(Modifier.fillMaxWidth().padding(start = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("• $subtask", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                    IconButton(onClick = {
                        subtasksList = subtasksList.toMutableList().apply { removeAt(index) }
                    }, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Delete, "Remove", modifier = Modifier.size(16.dp))
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }

        // Pinned Save / Cancel buttons — always visible at the bottom
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (taskToEdit != null && onDelete != null) {
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, "Delete", tint = MaterialTheme.colorScheme.error)
                }
            }
            OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("Cancel") }
            Button(onClick = {
                if (title.isNotBlank()) {
                    onSave(title.trim(), description.trim(), notes.trim(), dueDate, priority,
                        category.trim(), colorLabel, isReminderSet && reminderTime != null,
                        if (isReminderSet) reminderTime else null, repeatDays.toInt(),
                        subtasksList.joinToString("|"), isUrgent, isImportant)
                }
            }, enabled = title.isNotBlank(), modifier = Modifier.weight(1f)) { Text("Save") }
        }
    }
}
