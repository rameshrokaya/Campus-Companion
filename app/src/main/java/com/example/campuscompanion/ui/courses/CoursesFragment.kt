package com.example.campuscompanion.ui.courses

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.campuscompanion.databinding.FragmentCoursesBinding
import com.example.campuscompanion.ui.adapters.CourseAdapter
import com.example.campuscompanion.ui.viewmodel.CampusViewModel

class CoursesFragment : Fragment() {

    private var _binding: FragmentCoursesBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CampusViewModel by activityViewModels()
    private lateinit var adapter: CourseAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCoursesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()

        binding.fabAddCourse.setOnClickListener {
            AddEditCourseDialogFragment.newInstance()
                .show(childFragmentManager, "add_course")
        }

        viewModel.allCourses.observe(viewLifecycleOwner) { courses ->
            adapter.submitList(courses)
            if (courses.isEmpty()) {
                binding.layoutEmptyState.visibility = View.VISIBLE
                binding.rvCourses.visibility = View.GONE
            } else {
                binding.layoutEmptyState.visibility = View.GONE
                binding.rvCourses.visibility = View.VISIBLE
            }
        }
    }

    private fun setupRecyclerView() {
        adapter = CourseAdapter(
            onEditClick = { course ->
                AddEditCourseDialogFragment.newInstance(course)
                    .show(childFragmentManager, "edit_course")
            },
            onDeleteClick = { course ->
                viewModel.deleteCourse(course)
            }
        )
        binding.rvCourses.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@CoursesFragment.adapter
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}