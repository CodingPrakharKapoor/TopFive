package com.topfive.app.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.topfive.app.R
import com.topfive.app.data.Task
import com.topfive.app.databinding.ActivityMainBinding
import com.topfive.app.notification.NotificationHelper
import com.topfive.app.notification.TopFiveNotificationService

class MainActivity : AppCompatActivity() {

    private lateinit var b: ActivityMainBinding
    private lateinit var vm: TaskViewModel

    private lateinit var pendingAdapter: TaskAdapter
    private lateinit var completedAdapter: TaskAdapter

    /** Runtime permission for posting notifications (Android 13+). */
    private val notifPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startNotificationService()
        else Toast.makeText(
            this,
            "Notifications are off — the pinned task list won't appear.",
            Toast.LENGTH_LONG
        ).show()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityMainBinding.inflate(layoutInflater)
        setContentView(b.root)

        vm = ViewModelProvider(this)[TaskViewModel::class.java]

        setSupportActionBar(b.toolbar)
        supportActionBar?.title = "TopFive"

        setupPendingList()
        setupCompletedList()
        observeViewModel()
        setupFab()
        setupClearButton()

        // Kick off the foreground service that pins the notification.
        ensureNotificationPermissionAndStart()
    }

    private fun setupPendingList() {
        pendingAdapter = TaskAdapter(
            completedSection = false,
            onToggle = { task -> vm.markCompleted(task.id) },
            onDelete = { task -> vm.deleteTask(task) },
            onMoveUp = { task -> moveUp(task) },
            onMoveDown = { task -> moveDown(task) }
        )
        b.pendingList.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = pendingAdapter
            setHasFixedSize(false)
        }
    }

    private fun setupCompletedList() {
        completedAdapter = TaskAdapter(
            completedSection = true,
            onToggle = { task -> vm.markPending(task.id) },
            onDelete = { task -> vm.deleteTask(task) }
        )
        b.completedList.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = completedAdapter
            setHasFixedSize(false)
        }
    }

    private fun observeViewModel() {
        // Pending list shown in the app (full list, not just top 5).
        vm.allPending.observe(this) { tasks ->
            pendingAdapter.submitList(tasks)
            b.emptyPending.visibility = if (tasks.isNullOrEmpty()) View.VISIBLE else View.GONE
        }
        vm.completed.observe(this) { tasks ->
            completedAdapter.submitList(tasks)
            b.completedSection.visibility = if (tasks.isNullOrEmpty()) View.GONE else View.VISIBLE
        }
    }

    private fun setupFab() {
        b.fab.setOnClickListener {
            val maxP = (vm.allPending.value?.maxOfOrNull { it.priority } ?: 0) + 1
            TaskDialog(existing = null, maxPriority = 999) { title, body, priority ->
                vm.addTask(title, body, priority)
            }.show(supportFragmentManager, "add")
        }
    }

    private fun setupClearButton() {
        b.clearCompletedBtn.setOnClickListener {
            if (vm.completed.value.isNullOrEmpty()) {
                Toast.makeText(this, "Nothing to clear.", Toast.LENGTH_SHORT).show()
            } else {
                vm.clearCompleted()
                Toast.makeText(this, "Completed tasks cleared.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    /** Move a task one slot up in the priority ranking by swapping priorities with its predecessor. */
    private fun moveUp(task: Task) {
        val list = vm.allPending.value ?: return
        val idx = list.indexOfFirst { it.id == task.id }
        if (idx <= 0) return
        val above = list[idx - 1]
        vm.swapPriorities(task, above)
    }

    /** Move a task one slot down in the priority ranking by swapping priorities with its successor. */
    private fun moveDown(task: Task) {
        val list = vm.allPending.value ?: return
        val idx = list.indexOfFirst { it.id == task.id }
        if (idx < 0 || idx >= list.size - 1) return
        val below = list[idx + 1]
        vm.swapPriorities(task, below)
    }

    private fun ensureNotificationPermissionAndStart() {
        NotificationHelper.createChannel(this)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) startNotificationService()
            else notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            startNotificationService()
        }
    }

    private fun startNotificationService() {
        val intent = Intent(this, TopFiveNotificationService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
    }
}
