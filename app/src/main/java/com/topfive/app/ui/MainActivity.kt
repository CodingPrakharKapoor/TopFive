package com.topfive.app.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Canvas
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.topfive.app.R
import com.topfive.app.data.Task
import com.topfive.app.databinding.ActivityMainBinding
import com.topfive.app.notification.NotificationHelper
import com.topfive.app.notification.TopFiveNotificationService
import java.util.Collections

class MainActivity : AppCompatActivity() {

    private lateinit var b: ActivityMainBinding
    private lateinit var vm: TaskViewModel

    private lateinit var pendingAdapter: PendingTaskAdapter
    private lateinit var completedAdapter: CompletedTaskAdapter
    private var touchHelper: ItemTouchHelper? = null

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
        pendingAdapter = PendingTaskAdapter(
            onComplete = { task -> vm.markCompleted(task.id) },
            onDelete = { task -> vm.deleteTask(task) },
            onStartDrag = { viewHolder -> touchHelper?.startDrag(viewHolder) }
        )
        b.pendingList.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = pendingAdapter
            setHasFixedSize(false)
            // Drag handle starts a drag; swiping is disabled.
            val callback = object : ItemTouchHelper.SimpleCallback(
                ItemTouchHelper.UP or ItemTouchHelper.DOWN, 0
            ) {
                override fun onMove(
                    rv: RecyclerView,
                    vh: RecyclerView.ViewHolder,
                    target: RecyclerView.ViewHolder
                ): Boolean {
                    // adapterPosition (not bindingAdapterPosition) — works on every RecyclerView
                    // version on the classpath. The deprecation is a warning, not an error.
                    val from: Int = vh.adapterPosition
                    val to: Int = target.adapterPosition
                    if (from == RecyclerView.NO_POSITION || to == RecyclerView.NO_POSITION) return false
                    // Reorder the live list so the user sees the row move as they drag.
                    val list = pendingAdapter.currentList.toMutableList()
                    if (from < to) {
                        for (i in from until to) Collections.swap(list, i, i + 1)
                    } else {
                        for (i in from downTo to + 1) Collections.swap(list, i, i - 1)
                    }
                    pendingAdapter.submitList(list)
                    return true
                }

                override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                    // Swiping disabled (swipeDirs = 0); no-op.
                }

                override fun clearView(rv: RecyclerView, vh: RecyclerView.ViewHolder) {
                    super.clearView(rv, vh)
                    // Drag finished — persist the new order to the DB.
                    vm.reorder(pendingAdapter.currentList)
                }

                override fun isLongPressDragEnabled(): Boolean = false
                override fun isItemViewSwipeEnabled(): Boolean = false

                override fun onChildDraw(
                    c: Canvas,
                    rv: RecyclerView,
                    vh: RecyclerView.ViewHolder,
                    dX: Float,
                    dY: Float,
                    actionState: Int,
                    isCurrentlyActive: Boolean
                ) {
                    // Lift the dragged row a little so it's visually distinct.
                    val v = vh.itemView
                    v.alpha = if (isCurrentlyActive) 0.85f else 1f
                    super.onChildDraw(c, rv, vh, dX, dY, actionState, isCurrentlyActive)
                }
            }
            touchHelper = ItemTouchHelper(callback).also { it.attachToRecyclerView(this) }
        }
    }

    private fun setupCompletedList() {
        completedAdapter = CompletedTaskAdapter(
            onUndo = { task -> vm.markPending(task.id) },
            onDelete = { task -> vm.deleteTask(task) }
        )
        b.completedList.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = completedAdapter
            setHasFixedSize(false)
        }
    }

    private fun observeViewModel() {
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
            TaskDialog(existing = null) { title, body, _ ->
                vm.addTask(title, body, (vm.allPending.value?.maxOfOrNull { it.priority } ?: 0) + 1)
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
