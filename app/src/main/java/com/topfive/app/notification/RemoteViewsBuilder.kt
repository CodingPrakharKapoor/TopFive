package com.topfive.app.notification

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.topfive.app.R
import com.topfive.app.data.Task

/**
 * Builds the expanded (custom big content) RemoteViews for the pinned notification.
 *
 * Layout: a fixed header row ("Top 5 Tasks") followed by up to 5 rows, each with a checkbox
 * and the task title. The checkbox's tap intent carries the task id so [NotificationActionReceiver]
 * knows which task to mark done.
 */
object RemoteViewsBuilder {

    fun build(context: Context, tasks: List<Task>): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.notification_collapsed)

        // We always show up to MAX_TASKS rows; fill or hide each slot.
        val rowIds = listOf(
            R.id.row_0, R.id.row_1, R.id.row_2, R.id.row_3, R.id.row_4
        )
        val checkboxIds = listOf(
            R.id.checkbox_0, R.id.checkbox_1, R.id.checkbox_2, R.id.checkbox_3, R.id.checkbox_4
        )
        val titleIds = listOf(
            R.id.title_0, R.id.title_1, R.id.title_2, R.id.title_3, R.id.title_4
        )
        val priorityIds = listOf(
            R.id.priority_0, R.id.priority_1, R.id.priority_2, R.id.priority_3, R.id.priority_4
        )

        for (i in 0 until NotificationHelper.MAX_TASKS) {
            val task = tasks.getOrNull(i)
            if (task == null) {
                views.setViewVisibility(rowIds[i], android.view.View.GONE)
                continue
            }
            views.setViewVisibility(rowIds[i], android.view.View.VISIBLE)
            views.setTextViewText(titleIds[i], task.title)
            views.setTextViewText(priorityIds[i], "#${i + 1}")

            // Checkbox tap -> broadcast to NotificationActionReceiver
            val intent = Intent(NotificationHelper.ACTION_TOGGLE_TASK).apply {
                setPackage(context.packageName)
                putExtra(NotificationHelper.EXTRA_TASK_ID, task.id)
                putExtra(NotificationHelper.EXTRA_REQUEST_CODE, i)
            }
            val pi = PendingIntent.getBroadcast(
                context,
                task.id.toInt(),                 // unique requestCode per task
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(checkboxIds[i], pi)
        }

        return views
    }
}
