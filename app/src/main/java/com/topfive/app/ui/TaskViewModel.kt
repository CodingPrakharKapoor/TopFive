package com.topfive.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.topfive.app.data.Task
import com.topfive.app.data.TaskRepository
import com.topfive.app.data.TopFiveDatabase
import kotlinx.coroutines.launch

class TaskViewModel(app: Application) : AndroidViewModel(app) {

    private val repository = TaskRepository(TopFiveDatabase.get(app).taskDao())

    val topFivePending: LiveData<List<Task>> = repository.observeTopFivePending()
    val allPending: LiveData<List<Task>> = repository.observeAllPending()
    val completed: LiveData<List<Task>> = repository.observeCompleted()

    fun addTask(title: String, body: String, priority: Int) = viewModelScope.launch {
        repository.add(title, body, priority)
    }

    /** Quick-add from the notification — appends at the end of the pending list. */
    fun addQuickFromNotification(title: String) = viewModelScope.launch {
        repository.addAtEnd(title)
    }

    fun updateTask(task: Task) = viewModelScope.launch {
        repository.update(task)
    }

    fun deleteTask(task: Task) = viewModelScope.launch {
        repository.delete(task)
    }

    fun deleteTaskById(id: Long) = viewModelScope.launch {
        repository.deleteById(id)
    }

    fun markCompleted(id: Long) = viewModelScope.launch {
        repository.markCompleted(id)
    }

    fun markPending(id: Long) = viewModelScope.launch {
        repository.markPending(id)
    }

    fun clearCompleted() = viewModelScope.launch {
        repository.clearCompleted()
    }

    /**
     * Persist a new visual order for the pending list. [orderedTasks] is the full pending list
     * in the order the user just dropped it into. We rewrite priorities 1..N.
     */
    fun reorder(orderedTasks: List<Task>) = viewModelScope.launch {
        repository.reorder(orderedTasks)
    }
}
