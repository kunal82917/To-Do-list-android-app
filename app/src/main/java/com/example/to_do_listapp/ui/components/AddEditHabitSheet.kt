package com.example.to_do_listapp.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.to_do_listapp.data.Habit
import com.example.to_do_listapp.data.HabitFrequencyType
import com.example.to_do_listapp.data.HabitGoalType
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditHabitSheet(
    onDismiss: () -> Unit,
    habitToEdit: Habit? = null,
    onDelete: (() -> Unit)? = null,
    onSave: (
        name: String, description: String, freqType: HabitFrequencyType, freqVal: String,
        goalType: HabitGoalType, goalAmt: Int, startDate: Long, goalDays: Int, reminderTime: Long?
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    var name by remember(habitToEdit) { mutableStateOf(habitToEdit?.name ?: "") }
    var description by remember(habitToEdit) { mutableStateOf(habitToEdit?.description ?: "") }
    var frequencyType by remember(habitToEdit) { mutableStateOf(habitToEdit?.frequencyType ?: HabitFrequencyType.DAILY_SPECIFIC_DAYS) }
    var goalType by remember(habitToEdit) { mutableStateOf(habitToEdit?.goalType ?: HabitGoalType.BOOLEAN) }
    var goalAmountStr by remember(habitToEdit) { mutableStateOf(habitToEdit?.goalAmount?.toString() ?: "1") }
    
    var selectedDays by remember(habitToEdit) { 
        mutableStateOf(
            if (habitToEdit?.frequencyType == HabitFrequencyType.DAILY_SPECIFIC_DAYS) {
                habitToEdit.frequencyValue.split(",").mapNotNull { it.toIntOrNull() }.toSet()
            } else setOf(1,2,3,4,5,6,7)
        )
    }
    var timesPerWeek by remember(habitToEdit) { 
        mutableStateOf(
            if (habitToEdit?.frequencyType == HabitFrequencyType.WEEKLY_COUNT) habitToEdit.frequencyValue else "3"
        ) 
    }
    var intervalDays by remember(habitToEdit) { 
        mutableStateOf(
            if (habitToEdit?.frequencyType == HabitFrequencyType.INTERVAL_DAYS) habitToEdit.frequencyValue else "2"
        ) 
    }
    var goalDaysStr by remember(habitToEdit) { mutableStateOf(habitToEdit?.goalDays?.toString() ?: "21") }
    
    val daysOfWeek = listOf(
        1 to "Sun", 2 to "Mon", 3 to "Tue", 4 to "Wed", 5 to "Thu", 6 to "Fri", 7 to "Sat"
    )
    
    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(if (habitToEdit != null) "Edit Habit" else "Add Habit", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            
            OutlinedTextField(
                value = name, onValueChange = { name = it },
                label = { Text("Habit Name") },
                placeholder = { Text("e.g. Drink Water") },
                modifier = Modifier.fillMaxWidth(), singleLine = true
            )
            
            OutlinedTextField(
                value = description, onValueChange = { description = it },
                label = { Text("Description") },
                modifier = Modifier.fillMaxWidth(), maxLines = 3
            )
            
            Text("Frequency", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = frequencyType == HabitFrequencyType.DAILY_SPECIFIC_DAYS, onClick = { frequencyType = HabitFrequencyType.DAILY_SPECIFIC_DAYS }, label = { Text("Specific Days") })
                FilterChip(selected = frequencyType == HabitFrequencyType.WEEKLY_COUNT, onClick = { frequencyType = HabitFrequencyType.WEEKLY_COUNT }, label = { Text("Weekly") })
                FilterChip(selected = frequencyType == HabitFrequencyType.INTERVAL_DAYS, onClick = { frequencyType = HabitFrequencyType.INTERVAL_DAYS }, label = { Text("Interval") })
            }
            
            if (frequencyType == HabitFrequencyType.DAILY_SPECIFIC_DAYS) {
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    daysOfWeek.forEach { (id, name) ->
                        FilterChip(
                            selected = selectedDays.contains(id),
                            onClick = { 
                                selectedDays = if (selectedDays.contains(id)) selectedDays - id else selectedDays + id
                            },
                            label = { Text(name) }
                        )
                    }
                }
            } else if (frequencyType == HabitFrequencyType.WEEKLY_COUNT) {
                OutlinedTextField(
                    value = timesPerWeek, onValueChange = { timesPerWeek = it },
                    label = { Text("Times per week") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true,
                    keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Number)
                )
            } else if (frequencyType == HabitFrequencyType.INTERVAL_DAYS) {
                OutlinedTextField(
                    value = intervalDays, onValueChange = { intervalDays = it },
                    label = { Text("Repeat every X days") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true,
                    keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Number)
                )
            }
            
            Text("Goal Type", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = goalType == HabitGoalType.BOOLEAN, onClick = { goalType = HabitGoalType.BOOLEAN }, label = { Text("Yes/No") })
                FilterChip(selected = goalType == HabitGoalType.NUMERIC, onClick = { goalType = HabitGoalType.NUMERIC }, label = { Text("Numeric") })
            }
            
            if (goalType == HabitGoalType.NUMERIC) {
                OutlinedTextField(
                    value = goalAmountStr, onValueChange = { goalAmountStr = it },
                    label = { Text("Daily Goal Amount") },
                    placeholder = { Text("e.g. 8 for 8 cups") },
                    modifier = Modifier.fillMaxWidth(), singleLine = true,
                    keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Number)
                )
            }
            
            OutlinedTextField(
                value = goalDaysStr, onValueChange = { goalDaysStr = it },
                label = { Text("Duration (Days)") },
                placeholder = { Text("0 for forever") },
                modifier = Modifier.fillMaxWidth(), singleLine = true,
                keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Number)
            )
            
        }
        
        HorizontalDivider()
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            if (habitToEdit != null && onDelete != null) {
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete Habit", tint = MaterialTheme.colorScheme.error)
                }
            }
            OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("Cancel") }
            Button(onClick = {
                if (name.isNotBlank()) {
                    val goalAmt = goalAmountStr.toIntOrNull() ?: 1
                    val gDays = goalDaysStr.toIntOrNull() ?: 21
                    
                    val freqVal = when (frequencyType) {
                        HabitFrequencyType.DAILY_SPECIFIC_DAYS -> selectedDays.joinToString(",")
                        HabitFrequencyType.WEEKLY_COUNT -> timesPerWeek.ifBlank { "3" }
                        HabitFrequencyType.INTERVAL_DAYS -> intervalDays.ifBlank { "2" }
                    }
                    
                    onSave(
                        name.trim(), description.trim(), frequencyType, freqVal,
                        goalType, goalAmt, System.currentTimeMillis(), gDays, null
                    )
                }
            }, enabled = name.isNotBlank(), modifier = Modifier.weight(1f)) { Text("Save") }
        }
    }
}
