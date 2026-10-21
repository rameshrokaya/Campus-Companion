package com.example.campuscompanion.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.campuscompanion.databinding.FragmentHomeBinding
import com.example.campuscompanion.ui.adapters.AssignmentAdapter
import com.example.campuscompanion.ui.adapters.CourseAdapter
import com.example.campuscompanion.ui.adapters.TaskAdapter
import com.example.campuscompanion.ui.assignments.AddEditAssignmentDialogFragment
import com.example.campuscompanion.ui.courses.AddEditCourseDialogFragment
import com.example.campuscompanion.ui.planner.AddEditTaskDialogFragment
import com.example.campuscompanion.ui.viewmodel.CampusViewModel

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CampusViewModel by activityViewModels()

    private lateinit var courseAdapter: CourseAdapter
    private lateinit var assignmentAdapter: AssignmentAdapter
    private lateinit var taskAdapter: TaskAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerViews()
        observeViewModel()
    }

    private fun setupRecyclerViews() {
        courseAdapter = CourseAdapter(
            onEditClick = { course ->
                AddEditCourseDialogFragment.newInstance(course)
                    .show(childFragmentManager, "edit_course")
            },
            onDeleteClick = { course ->
                viewModel.deleteCourse(course)
            }
        )
        binding.rvDashboardCourses.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = courseAdapter
        }

        assignmentAdapter = AssignmentAdapter(
            onToggleComplete = { item ->
                viewModel.toggleAssignmentCompletion(item)
            },
            onEditClick = { item ->
                AddEditAssignmentDialogFragment.newInstance(item)
                    .show(childFragmentManager, "edit_assignment")
            },
            onDeleteClick = { item ->
                viewModel.deleteAssignment(item.assignment)
            }
        )
        binding.rvDashboardAssignments.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = assignmentAdapter
        }

        taskAdapter = TaskAdapter(
            onToggleComplete = { task ->
                viewModel.toggleTaskCompletion(task)
            },
            onEditClick = { task ->
                AddEditTaskDialogFragment.newInstance(task)
                    .show(childFragmentManager, "edit_task")
            },
            onDeleteClick = { task ->
                viewModel.deleteTask(task)
            }
        )
        binding.rvDashboardTasks.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = taskAdapter
        }
    }

    private fun observeViewModel() {
        viewModel.allCourses.observe(viewLifecycleOwner) { courses ->
            binding.tvStatCourses.text = courses.size.toString()
            courseAdapter.submitList(courses)
        }

        viewModel.incompleteAssignmentsWithCourse.observe(viewLifecycleOwner) { assignments ->
            binding.tvStatAssignments.text = assignments.size.toString()
            assignmentAdapter.submitList(assignments)
        }

        viewModel.allTasks.observe(viewLifecycleOwner) { tasks ->
            val completed = tasks.count { it.isCompleted }
            binding.tvStatTasks.text = "$completed/${tasks.size}"
            taskAdapter.submitList(tasks)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}