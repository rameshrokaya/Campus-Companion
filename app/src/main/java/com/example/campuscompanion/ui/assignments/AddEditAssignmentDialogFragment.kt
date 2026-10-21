package com.example.campuscompanion.ui.assignments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.activityViewModels
import com.example.campuscompanion.R
import com.example.campuscompanion.data.entity.Assignment
import com.example.campuscompanion.data.entity.AssignmentWithCourse
import com.example.campuscompanion.data.entity.Course
import com.example.campuscompanion.databinding.DialogAddEditAssignmentBinding
import com.example.campuscompanion.ui.viewmodel.CampusViewModel
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class AddEditAssignmentDialogFragment : BottomSheetDialogFragment() {

    private var _binding: DialogAddEditAssignmentBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CampusViewModel by activityViewModels()
    private var editingItem: AssignmentWithCourse? = null
    private var coursesList: List<Course> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogAddEditAssignmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.allCourses.observe(viewLifecycleOwner) { courses ->
            coursesList = courses
            val labels = courses.map { "${it.code} - ${it.name}" }
            val adapter = ArrayAdapter(
                requireContext(),
                android.R.layout.simple_spinner_item,
                if (labels.isEmpty()) listOf("No courses available") else labels
            ).apply {
                setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            }
            binding.spinnerCourse.adapter = adapter

            editingItem?.let { item ->
                val index = courses.indexOfFirst { it.id == item.assignment.courseId }
                if (index >= 0) binding.spinnerCourse.setSelection(index)
            }
        }

        editingItem?.let { item ->
            val assignment = item.assignment
            binding.tvDialogTitle.text = getString(R.string.edit_assignment)
            binding.etTitle.setText(assignment.title)
            binding.etDescription.setText(assignment.description)
            binding.etDueDate.setText(assignment.dueDate)

            when (assignment.priority.lowercase()) {
                "high" -> binding.rbHigh.isChecked = true
                "low" -> binding.rbLow.isChecked = true
                else -> binding.rbMedium.isChecked = true
            }
        }

        binding.btnCancel.setOnClickListener { dismiss() }
        binding.btnSave.setOnClickListener { saveAssignment() }
    }

    private fun saveAssignment() {
        val title = binding.etTitle.text.toString().trim()
        val description = binding.etDescription.text.toString().trim()
        val dueDate = binding.etDueDate.text.toString().trim()

        if (title.isEmpty()) {
            Toast.makeText(requireContext(), R.string.error_required_field, Toast.LENGTH_SHORT).show()
            return
        }

        if (coursesList.isEmpty()) {
            Toast.makeText(requireContext(), "Please add a course first!", Toast.LENGTH_SHORT).show()
            return
        }

        val selectedCoursePosition = binding.spinnerCourse.selectedItemPosition
        val selectedCourseId = if (selectedCoursePosition in coursesList.indices) {
            coursesList[selectedCoursePosition].id
        } else coursesList.first().id

        val priority = when (binding.rgPriority.checkedRadioButtonId) {
            R.id.rbHigh -> "High"
            R.id.rbLow -> "Low"
            else -> "Medium"
        }

        if (editingItem != null) {
            val updated = editingItem!!.assignment.copy(
                courseId = selectedCourseId,
                title = title,
                description = description,
                dueDate = dueDate.ifEmpty { "Soon" },
                priority = priority
            )
            viewModel.updateAssignment(updated)
        } else {
            val newAssignment = Assignment(
                courseId = selectedCourseId,
                title = title,
                description = description,
                dueDate = dueDate.ifEmpty { "Soon" },
                priority = priority,
                isCompleted = false
            )
            viewModel.insertAssignment(newAssignment)
        }

        dismiss()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance(item: AssignmentWithCourse? = null): AddEditAssignmentDialogFragment {
            return AddEditAssignmentDialogFragment().apply {
                editingItem = item
            }
        }
    }
}