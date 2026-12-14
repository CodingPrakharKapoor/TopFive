package com.topfive.app.notification

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.topfive.app.R
import com.topfive.app.data.Task
import com.topfive.app.ui.MainActivity

/**
 * Builds the pinned (foreground) notification that shows the user's top 5 pending tasks.
 *
 * The notification is built with a [RemoteViews] layout so each task gets its own checkbox.
 * Tapping a checkbox fires [NotificationActionReceiver] via a unique PendingIntent, which marks
 * the task complete in the database; the foreground service then rebuilds the notification.
 */
object NotificationHelper {

    const val CHANNEL_ID = "topfive.tasks"
    const val CHANNEL_NAME = "Top 5 Tasks"
    const val NOTIFICATION_ID = 1001

    /** Max tasks the notification can show. */
    const val MAX_TASKS = 5

    /** Extra key on the receiver intent: id of the task to toggle. */
    const val EXTRA_TASK_ID = "task_id"
    /** Extra key on the receiver intent: request code used for the PendingIntent. */
    const val EXTRA_REQUEST_CODE = "request_code"

    /** Intent action fired when the user taps a checkbox in the notification. */
    const val ACTION_TOGGLE_TASK = "com.topfive.app.action.TOGGLE_TASK"
    /** Intent action fired when the user taps the notification body. Opens the app. */
    const val ACTION_OPEN_APP = "com.topfive.app.action.OPEN_APP"

    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java)
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_LOW   // low = no sound; it's a pinned reminder
            ).apply {
                description = "Persistent list of your top 5 tasks, pinned to the status bar."
                setShowBadge(false)
                enableLights(false)
                enableVibration(false)
            }
            manager?.createNotificationChannel(channel)
        }
    }

    /** Build (or rebuild) the pinned notification from the given list of tasks. */
    fun build(context: Context, tasks: List<Task>): Notification {
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            action = ACTION_OPEN_APP
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openAppPi = PendingIntent.getActivity(
            context, 0, openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val remoteViews = RemoteViewsBuilder.build(context, tasks)

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_task)
            .setContentTitle(
                if (tasks.isEmpty()) "TopFive — no pending tasks"
                else "TopFive — your top ${minOf(tasks.size, MAX_TASKS)} tasks"
            )
            .setContentText("Tap a checkbox to mark a task done.")
            .setContentIntent(openAppPi)
            .setCustomBigContentView(remoteViews)
            .setOngoing(true)                       // can't be swiped away
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOnlyAlertOnce(true)
            .setShowWhen(false)

        return builder.build()
    }
}
