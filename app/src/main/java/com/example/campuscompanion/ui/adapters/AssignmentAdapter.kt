package com.example.campuscompanion.ui.adapters

import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.campuscompanion.R
import com.example.campuscompanion.data.entity.AssignmentWithCourse
import com.example.campuscompanion.databinding.ItemAssignmentBinding

class AssignmentAdapter(
    private val onToggleComplete: (AssignmentWithCourse) -> Unit,
    private val onEditClick: (AssignmentWithCourse) -> Unit,
    private val onDeleteClick: (AssignmentWithCourse) -> Unit
) : ListAdapter<AssignmentWithCourse, AssignmentAdapter.AssignmentViewHolder>(AssignmentDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AssignmentViewHolder {
        val binding = ItemAssignmentBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return AssignmentViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AssignmentViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class AssignmentViewHolder(
        private val binding: ItemAssignmentBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: AssignmentWithCourse) {
            val assignment = item.assignment
            val course = item.course

            binding.tvAssignmentTitle.text = assignment.title
            binding.tvAssignmentDescription.text = assignment.description
            binding.tvDueDate.text = assignment.dueDate

            if (course != null) {
                binding.tvCourseBadge.text = course.code
                runCatching {
                    val color = Color.parseColor(course.colorHex)
                    binding.tvCourseBadge.backgroundTintList = ColorStateList.valueOf(color)
                    binding.tvCourseBadge.setTextColor(Color.WHITE)
                }
            } else {
                binding.tvCourseBadge.text = "General"
            }

            // Priority styling
            val context = binding.root.context
            val (bgColor, textColor) = when (assignment.priority.lowercase()) {
                "high" -> Pair(
                    ContextCompat.getColor(context, R.color.priority_high_bg),
                    ContextCompat.getColor(context, R.color.priority_high_text)
                )
                "medium" -> Pair(
                    ContextCompat.getColor(context, R.color.priority_medium_bg),
                    ContextCompat.getColor(context, R.color.priority_medium_text)
                )
                else -> Pair(
                    ContextCompat.getColor(context, R.color.priority_low_bg),
                    ContextCompat.getColor(context, R.color.priority_low_text)
                )
            }
            binding.tvPriorityBadge.text = "${assignment.priority} Priority"
            binding.tvPriorityBadge.backgroundTintList = ColorStateList.valueOf(bgColor)
            binding.tvPriorityBadge.setTextColor(textColor)

            // Checkbox and strikethrough
            binding.cbComplete.setOnCheckedChangeListener(null)
            binding.cbComplete.isChecked = assignment.isCompleted

            if (assignment.isCompleted) {
                binding.tvAssignmentTitle.paintFlags =
                    binding.tvAssignmentTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                binding.tvAssignmentTitle.setTextColor(
                    ContextCompat.getColor(context, R.color.text_hint)
                )
            } else {
                binding.tvAssignmentTitle.paintFlags =
                    binding.tvAssignmentTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                binding.tvAssignmentTitle.setTextColor(
                    ContextCompat.getColor(context, R.color.text_primary)
                )
            }

            binding.cbComplete.setOnClickListener { onToggleComplete(item) }
            binding.btnEditAssignment.setOnClickListener { onEditClick(item) }
            binding.btnDeleteAssignment.setOnClickListener { onDeleteClick(item) }
        }
    }

    class AssignmentDiffCallback : DiffUtil.ItemCallback<AssignmentWithCourse>() {
        override fun areItemsTheSame(
            oldItem: AssignmentWithCourse,
            newItem: AssignmentWithCourse
        ): Boolean {
            return oldItem.assignment.id == newItem.assignment.id
        }

        override fun areContentsTheSame(
            oldItem: AssignmentWithCourse,
            newItem: AssignmentWithCourse
        ): Boolean {
            return oldItem == newItem
        }
    }
}