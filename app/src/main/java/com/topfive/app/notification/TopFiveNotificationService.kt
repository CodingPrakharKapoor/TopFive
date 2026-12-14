package com.topfive.app.notification

import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.Observer
import com.topfive.app.R
import com.topfive.app.data.Task
import com.topfive.app.data.TaskRepository
import com.topfive.app.data.TopFiveDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Foreground service that owns the pinned Top-5 notification.
 *
 * It observes the top-5-pending-tasks LiveData and rebuilds the notification every time the
 * list changes (a task added, completed, deleted, or re-prioritized).
 *
 * Started with startForegroundService() from [com.topfive.app.ui.MainActivity] and from
 * [BootReceiver] after a reboot.
 */
class TopFiveNotificationService : Service(), LifecycleOwner {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private lateinit var repository: TaskRepository
    private var observer: Observer<List<Task>>? = null

    // Minimal LifecycleRegistry so LiveData.observe() works inside a Service.
    private val lifecycleRegistry = LifecycleRegistry(this)
    override val lifecycle: Lifecycle get() = lifecycleRegistry

    override fun onCreate() {
        super.onCreate()
        repository = TaskRepository(TopFiveDatabase.get(this).taskDao())
        NotificationHelper.createChannel(this)

        // Start in foreground immediately with a placeholder so the system doesn't kill us.
        val placeholder = NotificationCompat.Builder(this, NotificationHelper.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_task)
            .setContentTitle("TopFive")
            .setContentText("Loading your tasks…")
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
        startForeground(NotificationHelper.NOTIFICATION_ID, placeholder)

        // Mark the service as started (CREATED -> STARTED) so LiveData delivers updates.
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)

        // Observe top-5 tasks and rebuild notification on every change.
        observer = Observer<List<Task>> { tasks ->
            updateNotification(tasks ?: emptyList())
        }
        repository.observeTopFivePending().observe(this, observer!!)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY   // restart if killed
    }

    private fun updateNotification(tasks: List<Task>) {
        val notification = NotificationHelper.build(this, tasks)
        val manager = getSystemService(NotificationManager::class.java)
        manager?.notify(NotificationHelper.NOTIFICATION_ID, notification)
    }

    /** Force-rebuild the notification from a fresh DB snapshot (used after a checkbox tick). */
    fun refreshFromDb() {
        scope.launch {
            val tasks = repository.topFivePendingSnapshot()
            val notification = NotificationHelper.build(this@TopFiveNotificationService, tasks)
            val manager = getSystemService(NotificationManager::class.java)
            manager?.notify(NotificationHelper.NOTIFICATION_ID, notification)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        scope.cancel()
        super.onDestroy()
    }
}
