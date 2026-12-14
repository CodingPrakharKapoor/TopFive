package com.topfive.app.data

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update

@Dao
interface TaskDao {

    /* ---------- Pending (active) tasks ---------- */

    /** Up to 5 lowest-priority-number tasks that are NOT completed, ranked by priority then by time. */
    @Query(
        """
        SELECT * FROM tasks
        WHERE completed = 0
        ORDER BY priority ASC, createdAt ASC
        LIMIT 5
        """
    )
    fun observeTopFivePending(): LiveData<List<Task>>

    @Query(
        """
        SELECT * FROM tasks
        WHERE completed = 0
        ORDER BY priority ASC, createdAt ASC
        """
    )
    fun observeAllPending(): LiveData<List<Task>>

    /** Snapshot (no LiveData) used by the foreground service to rebuild the notification. */
    @Query(
        """
        SELECT * FROM tasks
        WHERE completed = 0
        ORDER BY priority ASC, createdAt ASC
        LIMIT 5
        """
    )
    suspend fun topFivePendingSnapshot(): List<Task>

    /** Next available priority for a newly-added pending task (max + 1, or 1 if table empty). */
    @Query("SELECT IFNULL(MAX(priority), 0) + 1 FROM tasks WHERE completed = 0")
    suspend fun nextPriority(): Int

    /* ---------- Completed tasks ---------- */

    @Query("SELECT * FROM tasks WHERE completed = 1 ORDER BY completedAt DESC")
    fun observeCompleted(): LiveData<List<Task>>

    /* ---------- Mutations ---------- */

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(task: Task): Long

    @Update
    suspend fun update(task: Task)

    /** Update several rows in one transaction — used by drag-to-reorder. */
    @Transaction
    suspend fun updateAll(tasks: List<Task>) {
        tasks.forEach { update(it) }
    }

    @Delete
    suspend fun delete(task: Task)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteById(id: Long)

    /** Mark a task as completed and stamp the time. */
    @Query("UPDATE tasks SET completed = 1, completedAt = :timestamp WHERE id = :id")
    suspend fun markCompleted(id: Long, timestamp: Long = System.currentTimeMillis())

    /** Undo: move a task back to pending and clear the completed timestamp. */
    @Query("UPDATE tasks SET completed = 0, completedAt = NULL WHERE id = :id")
    suspend fun markPending(id: Long)

    /** Delete every completed task. Returns the number of rows deleted. */
    @Query("DELETE FROM tasks WHERE completed = 1")
    suspend fun deleteAllCompleted(): Int
}
