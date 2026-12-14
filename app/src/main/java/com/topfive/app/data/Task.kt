package com.topfive.app.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * A single task the user wants to track.
 *
 * @param id        auto-generated row id
 * @param title     the heading shown in the app and in the pinned notification
 * @param body      optional longer description shown only inside the app
 * @param priority  lower number = higher priority (1 = most urgent). The top 5 by priority
 *                  are pinned in the notification. Reordering rewrites these 1..N.
 * @param completed true once the user ticks the checkbox (in the app OR in the notification)
 * @param completedAt epoch-millis of when the checkbox was ticked; null while still pending.
 *                    Kept so the user can undo an accidental tap and see when they finished it.
 * @param createdAt epoch-millis when the task was added
 */
@Entity(
    tableName = "tasks",
    indices = [Index(value = ["priority"])]
)
data class Task(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val body: String = "",
    val priority: Int,
    val completed: Boolean = false,
    val completedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)
