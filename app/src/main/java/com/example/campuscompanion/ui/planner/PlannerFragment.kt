package com.example.campuscompanion.ui.planner

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.campuscompanion.databinding.FragmentPlannerBinding
import com.example.campuscompanion.ui.adapters.TaskAdapter
import com.example.campuscompanion.ui.viewmodel.CampusViewModel

class PlannerFragment : Fragment() {

    private var _binding: FragmentPlannerBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CampusViewModel by activityViewModels()
    private lateinit var adapter: TaskAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPlannerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()

        binding.fabAddTask.setOnClickListener {
            AddEditTaskDialogFragment.newInstance()
                .show(childFragmentManager, "add_task")
        }

        viewModel.allTasks.observe(viewLifecycleOwner) { tasks ->
            adapter.submitList(tasks)

            val total = tasks.size
            val completed = tasks.count { it.isCompleted }
            val percent = if (total > 0) (completed * 100) / total else 0

            binding.tvProgressPercent.text = "$percent%"
            binding.progressIndicator.setProgress(percent, true)

            if (tasks.isEmpty()) {
                binding.layoutEmptyState.visibility = View.VISIBLE
                binding.rvTasks.visibility = View.GONE
            } else {
                binding.layoutEmptyState.visibility = View.GONE
                binding.rvTasks.visibility = View.VISIBLE
            }
        }
    }

    private fun setupRecyclerView() {
        adapter = TaskAdapter(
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
        binding.rvTasks.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@PlannerFragment.adapter
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}