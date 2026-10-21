package com.example.campuscompanion.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "courses")
data class Course(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val code: String,
    val name: String,
    val instructor: String,
    val location: String,
    val dayOfWeek: String,
    val time: String,
    val colorHex: String = "#2563EB"
)