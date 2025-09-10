package com.delgadosoft.kanbanapp.data

import android.content.Context
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import com.delgadosoft.kanbanapp.projects.Task
import java.io.File

class FileTaskRepository (
    private val context: Context,
    private val io: CoroutineDispatcher = Dispatchers.IO,
    private val fileName: String = "tasks.json"
){
    private val json = Json { prettyPrint = true; ignoreUnknownKeys = true }
    private val file: File get() = File(context.filesDir, fileName)
    private val mutex = Mutex()

    private val _tasks = MutableStateFlow<List<Task>>(emptyList())
    val tasks: StateFlow<List<Task>> = _tasks

    suspend fun load() = withContext(io) {
        mutex.withLock {
            if (!file.exists()) {
                file.createNewFile()
                file.writeText("[]")
            }
            runCatching {
                val text = file.readText()
                json.decodeFromString(ListSerializer(Task.serializer()), text)
            }.onSuccess { list ->
                _tasks.value = list
            }.onFailure {
                // Corrupt file? Reset to empty list.
                _tasks.value = emptyList()
                file.writeText("[]")
            }
        }
    }

    suspend fun add(task: Task) = withContext(io) {
        mutex.withLock {
            val newTask = if (task.id.isNullOrBlank()) task.copy(id = java.util.UUID.randomUUID().toString()) else task
            val updated = _tasks.value.toMutableList().apply { add(newTask) }
            saveInternal(updated)
        }
    }

    suspend fun delete(taskId: String) = withContext(io) {
        mutex.withLock {
            val updated = _tasks.value.filterNot { it.id == taskId }
            saveInternal(updated)
        }
    }

    suspend fun update(task: Task) = withContext(io) {
        mutex.withLock {
            val updated = _tasks.value.map { if (it.id == task.id) task else it }
            saveInternal(updated)
        }
    }

    private fun saveInternal(list: List<Task>) {
        _tasks.value = list
        val text = json.encodeToString(ListSerializer(Task.serializer()), list)
        // Atomic-ish write: write to temp then replace
        val tmp = File(file.parentFile, "${file.name}.tmp")
        tmp.writeText(text)
        if (file.exists()) file.delete()
        tmp.renameTo(file)
    }
}