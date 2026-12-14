package com.topfive.app.ui

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.topfive.app.data.Task
import com.topfive.app.databinding.ItemCompletedBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Adapter for the **Completed** section. Each row shows the title with a strikethrough, the
 * completion timestamp, and undo + delete buttons. Undo moves it back to pending.
 */
class CompletedTaskAdapter(
    private val onUndo: (Task) -> Unit,
    private val onDelete: (Task) -> Unit,
) : ListAdapter<Task, CompletedTaskAdapter.TaskVH>(DIFF) {

    private val timeFmt = SimpleDateFormat("dd MMM yyyy, h:mm a", Locale.getDefault())

    inner class TaskVH(val b: ItemCompletedBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskVH {
        val b = ItemCompletedBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TaskVH(b)
    }

    override fun onBindViewHolder(holder: TaskVH, position: Int) {
        val task = getItem(position)
        with(holder.b) {
            taskTitle.text = task.title
            // Strikethrough — applied in code (android:paintFlags is not a valid XML attribute).
            taskTitle.paintFlags = taskTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            if (task.body.isBlank()) {
                taskBody.visibility = View.GONE
            } else {
                taskBody.visibility = View.VISIBLE
                taskBody.text = task.body
            }
            completedTime.text = task.completedAt?.let { "Completed ${timeFmt.format(Date(it))}" }
                ?: "Completed"
            undoBtn.setOnClickListener { onUndo(task) }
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
