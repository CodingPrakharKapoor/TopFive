package com.topfive.app.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.topfive.app.data.Task
import com.topfive.app.databinding.ItemTaskBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Adapter that shows tasks in a list. The same adapter is used for the pending list and the
 * completed list; [completedSection] controls whether the checkbox shows a completion time
 * instead of priority, and whether tap = undo.
 */
class TaskAdapter(
    private val completedSection: Boolean,
    private val onToggle: (Task) -> Unit,
    private val onDelete: (Task) -> Unit,
    private val onMoveUp: ((Task) -> Unit)? = null,
    private val onMoveDown: ((Task) -> Unit)? = null,
) : ListAdapter<Task, TaskAdapter.TaskVH>(DIFF) {

    private val timeFmt = SimpleDateFormat("dd MMM, h:mm a", Locale.getDefault())

    inner class TaskVH(val b: ItemTaskBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskVH {
        val b = ItemTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TaskVH(b)
    }

    override fun onBindViewHolder(holder: TaskVH, position: Int) {
        val task = getItem(position)
        with(holder.b) {
            // Detach the listener BEFORE mutating isChecked, otherwise rebinding fires a bogus
            // toggle callback for the wrong task.
            checkBox.setOnCheckedChangeListener(null)
            taskTitle.text = task.title
            if (task.body.isBlank()) {
                taskBody.visibility = View.GONE
            } else {
                taskBody.visibility = View.VISIBLE
                taskBody.text = task.body
            }

            if (completedSection) {
                checkBox.isChecked = true
                checkBox.setOnCheckedChangeListener { _, _ -> onToggle(task) }
                priorityLabel.visibility = View.GONE
                completedTime.visibility = View.VISIBLE
                completedTime.text = task.completedAt?.let { "Done at ${timeFmt.format(Date(it))}" }
                    ?: "Completed"
                moveUpBtn.visibility = View.GONE
                moveDownBtn.visibility = View.GONE
            } else {
                checkBox.isChecked = false
                checkBox.setOnCheckedChangeListener { _, _ -> onToggle(task) }
                priorityLabel.visibility = View.VISIBLE
                priorityLabel.text = "#${position + 1}"
                completedTime.visibility = View.GONE
                moveUpBtn.visibility = if (position == 0) View.GONE else View.VISIBLE
                moveDownBtn.visibility = if (position == itemCount - 1) View.GONE else View.VISIBLE
                moveUpBtn.setOnClickListener { onMoveUp?.invoke(task) }
                moveDownBtn.setOnClickListener { onMoveDown?.invoke(task) }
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
