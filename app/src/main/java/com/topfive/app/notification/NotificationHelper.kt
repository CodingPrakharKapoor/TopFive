package com.topfive.app.notification

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.RemoteInput
import com.topfive.app.R
import com.topfive.app.data.Task
import com.topfive.app.ui.MainActivity

/**
 * Builds the pinned (foreground) notification that shows the user's top 5 pending tasks.
 *
 * Features:
 *  - Each task row has its own checkbox; ticking it marks the task complete (it moves to the
 *    app's Completed section) and the next pending task automatically fills its slot.
 *  - An "Add task" action uses [RemoteInput] so the user can type a new task title right in the
 *    notification shade without opening the app.
 *  - Tapping the notification body opens the app.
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
    /** Bundle key carrying the RemoteInput text typed by the user. */
    const val EXTRA_TEXT_REPLY = "task_text"

    /** Intent action fired when the user taps a checkbox in the notification. */
    const val ACTION_TOGGLE_TASK = "com.topfive.app.action.TOGGLE_TASK"
    /** Intent action fired when the user types a new task via the "Add task" reply. */
    const val ACTION_ADD_TASK = "com.topfive.app.action.ADD_TASK"
    /** Intent action fired when the user taps the notification body. Opens the app. */
    const val ACTION_OPEN_APP = "com.topfive.app.action.OPEN_APP"

    /** RemoteInput result key — must match EXTRA_TEXT_REPLY consumers. */
    private const val REMOTE_INPUT_KEY = "task_text"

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

        // "Add task" reply action — RemoteInput lets the user type in the shade.
        val addTaskIntent = Intent(context, NotificationActionReceiver::class.java).apply {
            action = ACTION_ADD_TASK
            setPackage(context.packageName)
        }
        val remoteInput = RemoteInput.Builder(REMOTE_INPUT_KEY)
            .setLabel("Task title")
            .build()
        val addTaskPi = PendingIntent.getBroadcast(
            context, 9001, addTaskIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        )
        val addAction = NotificationCompat.Action.Builder(
            R.drawable.ic_task, "Add task", addTaskPi
        )
            .addRemoteInput(remoteInput)
            .setAllowGeneratedReplies(false)
            .build()

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_task)
            .setContentTitle(
                if (tasks.isEmpty()) "TopFive — no pending tasks"
                else "TopFive — your top ${minOf(tasks.size, MAX_TASKS)} tasks"
            )
            .setContentText("Tap a checkbox to mark a task done.")
            .setContentIntent(openAppPi)
            .setCustomBigContentView(remoteViews)
            .addAction(addAction)
            .setOngoing(true)                       // can't be swiped away
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOnlyAlertOnce(true)
            .setShowWhen(false)

        return builder.build()
    }
}
