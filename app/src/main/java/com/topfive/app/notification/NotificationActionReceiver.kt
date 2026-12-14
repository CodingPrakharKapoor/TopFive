package com.topfive.app.notification

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.topfive.app.data.TaskRepository
import com.topfive.app.data.TopFiveDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Fired when the user taps a checkbox inside the pinned notification.
 *
 * Marks the corresponding task complete (stamping the time) and refreshes the notification
 * from a fresh DB snapshot. The completed task instantly disappears from the notification
 * but stays inside the app's "Completed" section so the user can undo an accidental tap.
 */
class NotificationActionReceiver : BroadcastReceiver() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != NotificationHelper.ACTION_TOGGLE_TASK) return
        val taskId = intent.getLongExtra(NotificationHelper.EXTRA_TASK_ID, -1L)
        if (taskId == -1L) return

        // Acquire a goAsync permit so the receiver can finish its coroutine before being killed.
        val pendingResult = goAsync()
        val repository = TaskRepository(TopFiveDatabase.get(context.applicationContext).taskDao())

        scope.launch {
            try {
                // Mark complete and stamp the time (so the user can later see "completed at" in the app).
                repository.markCompleted(taskId)

                // Rebuild the pinned notification from a fresh DB snapshot (top 5 pending).
                val tasks = repository.topFivePendingSnapshot()
                val notification = NotificationHelper.build(context, tasks)
                val manager = context.getSystemService(NotificationManager::class.java)
                manager?.notify(NotificationHelper.NOTIFICATION_ID, notification)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
