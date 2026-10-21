package com.example.campuscompanion.ui.courses

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.activityViewModels
import com.example.campuscompanion.R
import com.example.campuscompanion.data.entity.Course
import com.example.campuscompanion.databinding.DialogAddEditCourseBinding
import com.example.campuscompanion.ui.viewmodel.CampusViewModel
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class AddEditCourseDialogFragment : BottomSheetDialogFragment() {

    private var _binding: DialogAddEditCourseBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CampusViewModel by activityViewModels()
    private var editingCourse: Course? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = DialogAddEditCourseBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        editingCourse?.let { course ->
            binding.tvDialogTitle.text = getString(R.string.edit_course)
            binding.etCourseCode.setText(course.code)
            binding.etCourseName.setText(course.name)
            binding.etInstructor.setText(course.instructor)
            binding.etLocation.setText(course.location)
            binding.etDayOfWeek.setText(course.dayOfWeek)
            binding.etTime.setText(course.time)
        }

        binding.btnCancel.setOnClickListener { dismiss() }
        binding.btnSave.setOnClickListener { saveCourse() }
    }

    private fun saveCourse() {
        val code = binding.etCourseCode.text.toString().trim()
        val name = binding.etCourseName.text.toString().trim()
        val instructor = binding.etInstructor.text.toString().trim()
        val location = binding.etLocation.text.toString().trim()
        val day = binding.etDayOfWeek.text.toString().trim()
        val time = binding.etTime.text.toString().trim()

        if (code.isEmpty() || name.isEmpty()) {
            Toast.makeText(requireContext(), R.string.error_required_field, Toast.LENGTH_SHORT).show()
            return
        }

        val colors = listOf("#2563EB", "#7C3AED", "#059669", "#D97706", "#DC2626", "#0891B2")
        val randomColor = colors.random()

        if (editingCourse != null) {
            val updated = editingCourse!!.copy(
                code = code,
                name = name,
                instructor = instructor.ifEmpty { "TBD" },
                location = location.ifEmpty { "TBD" },
                dayOfWeek = day.ifEmpty { "TBD" },
                time = time.ifEmpty { "TBD" }
            )
            viewModel.updateCourse(updated)
        } else {
            val newCourse = Course(
                code = code,
                name = name,
                instructor = instructor.ifEmpty { "TBD" },
                location = location.ifEmpty { "TBD" },
                dayOfWeek = day.ifEmpty { "TBD" },
                time = time.ifEmpty { "TBD" },
                colorHex = randomColor
            )
            viewModel.insertCourse(newCourse)
        }

        dismiss()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance(course: Course? = null): AddEditCourseDialogFragment {
            return AddEditCourseDialogFragment().apply {
                editingCourse = course
            }
        }
    }
}