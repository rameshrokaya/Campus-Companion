package com.example.campuscompanion.ui.adapters

import android.content.res.ColorStateList
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.campuscompanion.R
import com.example.campuscompanion.data.entity.StudyTask
import com.example.campuscompanion.databinding.ItemTaskBinding

class TaskAdapter(
    private val onToggleComplete: (StudyTask) -> Unit,
    private val onEditClick: (StudyTask) -> Unit,
    private val onDeleteClick: (StudyTask) -> Unit
) : ListAdapter<StudyTask, TaskAdapter.TaskViewHolder>(TaskDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemTaskBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class TaskViewHolder(
        private val binding: ItemTaskBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(task: StudyTask) {
            binding.tvTaskTitle.text = task.title
            binding.tvTaskDescription.text = task.description
            binding.tvEstimatedMinutes.text = "${task.estimatedMinutes} mins"
            binding.tvTaskDueDate.text = task.dueDate

            val context = binding.root.context
            val (bgColor, textColor) = when (task.priority.lowercase()) {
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
            binding.tvTaskPriority.text = "${task.priority} Priority"
            binding.tvTaskPriority.backgroundTintList = ColorStateList.valueOf(bgColor)
            binding.tvTaskPriority.setTextColor(textColor)

            binding.cbTaskComplete.setOnCheckedChangeListener(null)
            binding.cbTaskComplete.isChecked = task.isCompleted

            if (task.isCompleted) {
                binding.tvTaskTitle.paintFlags =
                    binding.tvTaskTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                binding.tvTaskTitle.setTextColor(
                    ContextCompat.getColor(context, R.color.text_hint)
                )
            } else {
                binding.tvTaskTitle.paintFlags =
                    binding.tvTaskTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                binding.tvTaskTitle.setTextColor(
                    ContextCompat.getColor(context, R.color.text_primary)
                )
            }

            binding.cbTaskComplete.setOnClickListener { onToggleComplete(task) }
            binding.btnEditTask.setOnClickListener { onEditClick(task) }
            binding.btnDeleteTask.setOnClickListener { onDeleteClick(task) }
        }
    }

    class TaskDiffCallback : DiffUtil.ItemCallback<StudyTask>() {
        override fun areItemsTheSame(oldItem: StudyTask, newItem: StudyTask): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: StudyTask, newItem: StudyTask): Boolean {
            return oldItem == newItem
        }
    }
}