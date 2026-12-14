package com.topfive.app.data

import androidx.lifecycle.LiveData

/**
 * Thin wrapper around [TaskDao] so the UI / service don't touch Room directly.
 * All suspend functions run on a background dispatcher via the callers' coroutine scope.
 */
class TaskRepository(private val dao: TaskDao) {

    fun observeTopFivePending(): LiveData<List<Task>> = dao.observeTopFivePending()
    fun observeAllPending(): LiveData<List<Task>> = dao.observeAllPending()
    fun observeCompleted(): LiveData<List<Task>> = dao.observeCompleted()

    suspend fun topFivePendingSnapshot(): List<Task> = dao.topFivePendingSnapshot()

    suspend fun add(title: String, body: String, priority: Int): Long =
        dao.insert(Task(title = title.trim(), body = body.trim(), priority = priority))

    suspend fun update(task: Task) = dao.update(task)

    suspend fun delete(task: Task) = dao.delete(task)

    suspend fun deleteById(id: Long) = dao.deleteById(id)

    suspend fun markCompleted(id: Long, timestamp: Long = System.currentTimeMillis()) =
        dao.markCompleted(id, timestamp)

    suspend fun markPending(id: Long) = dao.markPending(id)

    suspend fun clearCompleted(): Int = dao.deleteAllCompleted()

    /**
     * Swap the priority of two tasks. Used by the drag-to-reorder UI so the user can
     * re-rank their tasks; the top 5 by priority land in the notification.
     */
    suspend fun swapPriorities(a: Task, b: Task) {
        if (a.id == b.id) return
        dao.update(a.copy(priority = b.priority))
        dao.update(b.copy(priority = a.priority))
    }
}
