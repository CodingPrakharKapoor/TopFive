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

    /** Add a task with an explicit priority. */
    suspend fun add(title: String, body: String, priority: Int): Long =
        dao.insert(Task(title = title.trim(), body = body.trim(), priority = priority))

    /**
     * Add a task at the bottom of the pending list (priority = next available).
     * Used by the notification "Add Task" quick-add where the user only types a title.
     */
    suspend fun addAtEnd(title: String): Long {
        val priority = dao.nextPriority()
        return dao.insert(Task(title = title.trim(), priority = priority))
    }

    suspend fun update(task: Task) = dao.update(task)

    suspend fun delete(task: Task) = dao.delete(task)

    suspend fun deleteById(id: Long) = dao.deleteById(id)

    suspend fun markCompleted(id: Long, timestamp: Long = System.currentTimeMillis()) =
        dao.markCompleted(id, timestamp)

    suspend fun markPending(id: Long) = dao.markPending(id)

    suspend fun clearCompleted(): Int = dao.deleteAllCompleted()

    /**
     * Rewrite priorities 1..N to match the given visual order.
     * Used by the drag-to-reorder UI; only tasks whose priority actually changed are written.
     */
    suspend fun reorder(orderedTasks: List<Task>) {
        val changed = orderedTasks.mapIndexedNotNull { index, task ->
            if (task.priority == index + 1) null else task.copy(priority = index + 1)
        }
        if (changed.isNotEmpty()) dao.updateAll(changed)
    }
}
