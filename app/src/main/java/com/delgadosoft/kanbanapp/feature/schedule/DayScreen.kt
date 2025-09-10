package com.delgadosoft.kanbanapp.feature.schedule

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.delgadosoft.kanbanapp.projects.Task
import com.delgadosoft.kanbanapp.projects.TaskViewModel

@Composable
fun DayScreen(
    dateIso: String,
    vm: TaskViewModel = viewModel()
) {
    val tasks by vm.tasks.collectAsState()
    val dayTasks = remember(tasks, dateIso) { tasks.filter { it.date == dateIso } }

    var newTitle by remember { mutableStateOf("") }
    var newTime by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            "Tasks for $dateIso",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(12.dp))

        // Add bar
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = newTitle,
                onValueChange = { newTitle = it },
                label = { Text("Title") },
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = newTime,
                onValueChange = { newTime = it },
                label = { Text("Time (e.g. 14:00)") },
                modifier = Modifier.weight(1f)
            )
            OutlinedButton(
                onClick = {
                    if (newTitle.isNotBlank()) {
                        vm.addTask(Task(name = newTitle.trim(), date = dateIso, time = newTime.trim()))
                        newTitle = ""; newTime = ""
                    }
                }
            ) { Text("Add") }
        }

        Spacer(Modifier.height(16.dp))
        Divider()
        Spacer(Modifier.height(8.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(dayTasks, key = { it.id ?: (it.name + it.time) }) { t ->
                TaskRow(
                    task = t,
                    onDelete = { id -> id?.let { vm.deleteTask(it) } }
                )
                Divider()
            }
        }
    }
}

@Composable
private fun TaskRow(task: Task, onDelete: (String?) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Column(Modifier.weight(1f)) {
            Text(task.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
            val details = listOfNotNull(task.time.takeIf { it.isNotBlank() }, task.repeat.takeIf { it != "none" }).joinToString(" • ")
            if (details.isNotBlank()) Text(details, style = MaterialTheme.typography.bodySmall)
        }
        OutlinedButton(onClick = { onDelete(task.id) }) { Text("Delete") }
    }
}