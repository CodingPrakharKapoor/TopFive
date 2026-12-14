package com.topfive.app.ui

import android.app.Dialog
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import com.topfive.app.data.Task
import com.topfive.app.databinding.DialogTaskBinding

/**
 * Dialog used to add a new task or edit an existing one. Title required, body optional.
 * Priority is now auto-assigned by the caller (the next free slot), so the user only types
 * a title and an optional body — faster to add.
 */
class TaskDialog(
    private val existing: Task? = null,
    private val onSave: (title: String, body: String, priority: Int) -> Unit
) : DialogFragment() {

    private var _binding: DialogTaskBinding? = null
    private val b get() = _binding!!

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        _binding = DialogTaskBinding.inflate(layoutInflater)
        existing?.let {
            b.titleInput.setText(it.title)
            b.bodyInput.setText(it.body)
        }
        // Hide the priority field — auto-assigned.
        b.priorityInputLayout.visibility = android.view.View.GONE

        return AlertDialog.Builder(requireContext())
            .setTitle(if (existing == null) "Add Task" else "Edit Task")
            .setView(b.root)
            .setPositiveButton("Save") { _, _ ->
                val title = b.titleInput.text?.toString().orEmpty().trim()
                val body = b.bodyInput.text?.toString().orEmpty().trim()
                val priority = existing?.priority ?: 1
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
