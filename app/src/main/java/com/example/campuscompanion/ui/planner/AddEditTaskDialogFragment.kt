package com.example.campuscompanion.ui.planner

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.activityViewModels
import com.example.campuscompanion.R
import com.example.campuscompanion.data.entity.StudyTask
import com.example.campuscompanion.databinding.DialogAddEditTaskBinding
import com.example.campuscompanion.ui.viewmodel.CampusViewModel
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class AddEditTaskDialogFragment : BottomSheetDialogFragment() {

    private var _binding: DialogAddEditTaskBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CampusViewModel by activityViewModels()
    private var editingTask: StudyTask? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogAddEditTaskBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        editingTask?.let { task ->
            binding.tvDialogTitle.text = getString(R.string.edit_task)
            binding.etTaskTitle.setText(task.title)
            binding.etTaskDescription.setText(task.description)
            binding.etEstimatedMinutes.setText(task.estimatedMinutes.toString())
            binding.etTaskDueDate.setText(task.dueDate)

            when (task.priority.lowercase()) {
                "high" -> binding.rbHigh.isChecked = true
                "low" -> binding.rbLow.isChecked = true
                else -> binding.rbMedium.isChecked = true
            }
        }

        binding.btnCancel.setOnClickListener { dismiss() }
        binding.btnSave.setOnClickListener { saveTask() }
    }

    private fun saveTask() {
        val title = binding.etTaskTitle.text.toString().trim()
        val description = binding.etTaskDescription.text.toString().trim()
        val minutesStr = binding.etEstimatedMinutes.text.toString().trim()
        val dueDate = binding.etTaskDueDate.text.toString().trim()

        if (title.isEmpty()) {
            Toast.makeText(requireContext(), R.string.error_required_field, Toast.LENGTH_SHORT).show()
            return
        }

        val estimatedMinutes = minutesStr.toIntOrNull() ?: 30
        val priority = when (binding.rgPriority.checkedRadioButtonId) {
            R.id.rbHigh -> "High"
            R.id.rbLow -> "Low"
            else -> "Medium"
        }

        if (editingTask != null) {
            val updated = editingTask!!.copy(
                title = title,
                description = description,
                estimatedMinutes = estimatedMinutes,
                dueDate = dueDate.ifEmpty { "Today" },
                priority = priority
            )
            viewModel.updateTask(updated)
        } else {
            val newTask = StudyTask(
                title = title,
                description = description,
                estimatedMinutes = estimatedMinutes,
                dueDate = dueDate.ifEmpty { "Today" },
                priority = priority,
                isCompleted = false
            )
            viewModel.insertTask(newTask)
        }

        dismiss()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance(task: StudyTask? = null): AddEditTaskDialogFragment {
            return AddEditTaskDialogFragment().apply {
                editingTask = task
            }
        }
    }
}