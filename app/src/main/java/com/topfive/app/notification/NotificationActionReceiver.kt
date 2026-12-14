package com.topfive.app.notification

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.RemoteInput
import com.topfive.app.data.TaskRepository
import com.topfive.app.data.TopFiveDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Receives two kinds of intents fired from the pinned notification:
 *
 *  - [ACTION_TOGGLE_TASK]: a checkbox was ticked. Mark the task complete (stamping the time so
 *    the app's Completed section shows when it was finished) and rebuild the notification from a
 *    fresh DB snapshot — the completed task instantly disappears and the next pending task fills
 *    its slot.
 *
 *  - [ACTION_ADD_TASK]: the user typed a new task title via the RemoteInput reply. Insert it at
 *    the end of the pending list and refresh the notification.
 */
class NotificationActionReceiver : BroadcastReceiver() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        // Acquire a goAsync permit so the receiver can finish its coroutine before being killed.
        val pendingResult = goAsync()
        val repository = TaskRepository(TopFiveDatabase.get(context.applicationContext).taskDao())

        scope.launch {
            try {
                when (action) {
                    NotificationHelper.ACTION_TOGGLE_TASK -> {
                        val taskId = intent.getLongExtra(NotificationHelper.EXTRA_TASK_ID, -1L)
                        if (taskId != -1L) {
                            repository.markCompleted(taskId)
                            refresh(context, repository)
                        }
                    }
                    NotificationHelper.ACTION_ADD_TASK -> {
                        val text = RemoteInput.getResultsFromIntent(intent)
                            ?.getCharSequence(NotificationHelper.EXTRA_TEXT_REPLY)
                            ?.toString()
                            ?.trim()
                            .orEmpty()
                        if (text.isNotEmpty()) {
                            repository.addAtEnd(text)
                            refresh(context, repository)
                        }
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    /** Rebuild the pinned notification from a fresh DB snapshot (top 5 pending). */
    private suspend fun refresh(context: Context, repository: TaskRepository) {
        val tasks = repository.topFivePendingSnapshot()
        val notification = NotificationHelper.build(context, tasks)
        val manager = context.getSystemService(NotificationManager::class.java)
        manager?.notify(NotificationHelper.NOTIFICATION_ID, notification)
    }
}
