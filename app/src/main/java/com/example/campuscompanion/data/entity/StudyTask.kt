package com.example.campuscompanion.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "study_tasks")
data class StudyTask(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val dueDate: String,
    val priority: String = "Medium",
    val estimatedMinutes: Int = 30,
    val isCompleted: Boolean = false
)