package com.example.campuscompanion.ui.adapters

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.campuscompanion.data.entity.Course
import com.example.campuscompanion.databinding.ItemCourseBinding

class CourseAdapter(
    private val onEditClick: (Course) -> Unit,
    private val onDeleteClick: (Course) -> Unit
) : ListAdapter<Course, CourseAdapter.CourseViewHolder>(CourseDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CourseViewHolder {
        val binding = ItemCourseBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CourseViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CourseViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class CourseViewHolder(
        private val binding: ItemCourseBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(course: Course) {
            binding.tvCourseCode.text = course.code
            binding.tvCourseName.text = course.name
            binding.tvInstructor.text = course.instructor
            binding.tvSchedule.text = "${course.dayOfWeek} | ${course.time}"
            binding.tvLocation.text = course.location

            runCatching {
                val color = Color.parseColor(course.colorHex)
                binding.tvCourseCode.backgroundTintList = ColorStateList.valueOf(color)
                binding.tvCourseCode.setTextColor(Color.WHITE)
            }

            binding.btnEditCourse.setOnClickListener { onEditClick(course) }
            binding.btnDeleteCourse.setOnClickListener { onDeleteClick(course) }
        }
    }

    class CourseDiffCallback : DiffUtil.ItemCallback<Course>() {
        override fun areItemsTheSame(oldItem: Course, newItem: Course): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Course, newItem: Course): Boolean {
            return oldItem == newItem
        }
    }
}