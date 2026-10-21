package com.example.campuscompanion.ui.assignments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.campuscompanion.R
import com.example.campuscompanion.data.entity.AssignmentWithCourse
import com.example.campuscompanion.databinding.FragmentAssignmentsBinding
import com.example.campuscompanion.ui.adapters.AssignmentAdapter
import com.example.campuscompanion.ui.viewmodel.CampusViewModel

class AssignmentsFragment : Fragment() {

    private var _binding: FragmentAssignmentsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CampusViewModel by activityViewModels()
    private lateinit var adapter: AssignmentAdapter

    private var filterMode = FILTER_ALL

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAssignmentsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupFilterChips()

        binding.fabAddAssignment.setOnClickListener {
            AddEditAssignmentDialogFragment.newInstance()
                .show(childFragmentManager, "add_assignment")
        }

        observeData()
    }

    private fun setupRecyclerView() {
        adapter = AssignmentAdapter(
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
        binding.rvAssignments.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@AssignmentsFragment.adapter
        }
    }

    private fun setupFilterChips() {
        binding.chipGroupFilter.setOnCheckedStateChangeListener { _, checkedIds ->
            filterMode = when {
                checkedIds.contains(R.id.chipPending) -> FILTER_PENDING
                checkedIds.contains(R.id.chipCompleted) -> FILTER_COMPLETED
                else -> FILTER_ALL
            }
            observeData()
        }
    }

    private fun observeData() {
        val liveData = when (filterMode) {
            FILTER_PENDING -> viewModel.incompleteAssignmentsWithCourse
            FILTER_COMPLETED -> viewModel.completedAssignmentsWithCourse
            else -> viewModel.allAssignmentsWithCourse
        }

        liveData.observe(viewLifecycleOwner) { list ->
            adapter.submitList(list)
            updateEmptyState(list)
        }
    }

    private fun updateEmptyState(list: List<AssignmentWithCourse>) {
        if (list.isEmpty()) {
            binding.layoutEmptyState.visibility = View.VISIBLE
            binding.rvAssignments.visibility = View.GONE
        } else {
            binding.layoutEmptyState.visibility = View.GONE
            binding.rvAssignments.visibility = View.VISIBLE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val FILTER_ALL = 0
        private const val FILTER_PENDING = 1
        private const val FILTER_COMPLETED = 2
    }
}