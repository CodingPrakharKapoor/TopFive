package com.topfive.app.ui

import android.app.Dialog
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import com.topfive.app.data.Task
import com.topfive.app.databinding.DialogTaskBinding

/**
 * Dialog used both to add a new task and to edit an existing one.
 *
 * Title is required; body is optional; priority is an integer (1 = highest).
 * When [existing] is non-null the dialog is in edit mode and shows the task's current values.
 */
class TaskDialog(
    private val existing: Task? = null,
    private val maxPriority: Int = 99,
    private val onSave: (title: String, body: String, priority: Int) -> Unit
) : DialogFragment() {

    private var _binding: DialogTaskBinding? = null
    private val b get() = _binding!!

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        _binding = DialogTaskBinding.inflate(layoutInflater)
        existing?.let {
            b.titleInput.setText(it.title)
            b.bodyInput.setText(it.body)
            b.priorityInput.setText(it.priority.toString())
        } ?: b.priorityInput.setText("1")

        return AlertDialog.Builder(requireContext())
            .setTitle(if (existing == null) "Add Task" else "Edit Task")
            .setView(b.root)
            .setPositiveButton("Save") { _, _ ->
                val title = b.titleInput.text?.toString().orEmpty().trim()
                val body = b.bodyInput.text?.toString().orEmpty().trim()
                val priority = b.priorityInput.text?.toString()?.toIntOrNull()
                    ?.coerceIn(1, maxPriority) ?: 1
                if (title.isNotEmpty()) onSave(title, body, priority)
            }
            .setNegativeButton("Cancel", null)
            .create()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
