package com.topfive.app.ui

import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.topfive.app.data.Task
import com.topfive.app.databinding.ItemTaskBinding

/**
 * Adapter for the **pending** (active) list. Each row shows a checkbox, the priority badge,
 * the title/body, and a drag handle on the right.
 *
 * Drag-to-reorder is wired with [ItemTouchHelper]. The handle is the only thing that starts a
 * drag (so a normal tap on the row never accidentally picks the task up).
 */
class PendingTaskAdapter(
    private val onComplete: (Task) -> Unit,
    private val onDelete: (Task) -> Unit,
    private val onStartDrag: (RecyclerView.ViewHolder) -> Unit,
) : ListAdapter<Task, PendingTaskAdapter.TaskVH>(DIFF) {

    inner class TaskVH(val b: ItemTaskBinding) : RecyclerView.ViewHolder(b.root) {
        init {
            // Drag handle — only this view starts a drag.
            b.dragHandle.setOnTouchListener { _, event ->
                if (event.actionMasked == MotionEvent.ACTION_DOWN) {
                    onStartDrag(this)
                }
                false
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskVH {
        val b = ItemTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TaskVH(b)
    }

    override fun onBindViewHolder(holder: TaskVH, position: Int) {
        val task = getItem(position)
        with(holder.b) {
            // Detach the listener BEFORE mutating isChecked, otherwise rebinding fires a
            // bogus toggle callback for the wrong task.
            checkBox.setOnCheckedChangeListener(null)
            checkBox.isChecked = false
            checkBox.setOnCheckedChangeListener { _, _ -> onComplete(task) }

            priorityBadge.text = "${position + 1}"
            taskTitle.text = task.title
            if (task.body.isBlank()) {
                taskBody.visibility = View.GONE
            } else {
                taskBody.visibility = View.VISIBLE
                taskBody.text = task.body
            }
            deleteBtn.setOnClickListener { onDelete(task) }
        }
    }

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<Task>() {
            override fun areItemsTheSame(o: Task, n: Task) = o.id == n.id
            override fun areContentsTheSame(o: Task, n: Task) = o == n
        }
    }
}
