package com.delgadosoft.kanbanapp.projects

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.delgadosoft.kanbanapp.data.FileTaskRepository
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class TaskViewModel(app: Application) : AndroidViewModel(app) {

    private val repository = FileTaskRepository(app.applicationContext)
    val tasks: StateFlow<List<Task>> = repository.tasks

    init {
        viewModelScope.launch {
            repository.load()
        }
    }

    fun addTask(task: Task) = viewModelScope.launch {
        repository.add(task)
    }

    fun deleteTask(taskId: String) = viewModelScope.launch {
        repository.delete(taskId)
    }

    fun updateTask(task: Task) = viewModelScope.launch {
        repository.update(task)
    }

}