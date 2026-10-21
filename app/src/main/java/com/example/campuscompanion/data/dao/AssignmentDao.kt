package com.example.campuscompanion.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.campuscompanion.data.entity.Assignment
import com.example.campuscompanion.data.entity.AssignmentWithCourse
import kotlinx.coroutines.flow.Flow

@Dao
interface AssignmentDao {
    @Transaction
    @Query("SELECT * FROM assignments ORDER BY isCompleted ASC, dueDate ASC")
    fun getAllAssignmentsWithCourse(): Flow<List<AssignmentWithCourse>>

    @Transaction
    @Query("SELECT * FROM assignments WHERE isCompleted = 0 ORDER BY dueDate ASC")
    fun getIncompleteAssignmentsWithCourse(): Flow<List<AssignmentWithCourse>>

    @Transaction
    @Query("SELECT * FROM assignments WHERE isCompleted = 1 ORDER BY dueDate DESC")
    fun getCompletedAssignmentsWithCourse(): Flow<List<AssignmentWithCourse>>

    @Query("SELECT COUNT(*) FROM assignments WHERE isCompleted = 0")
    fun getPendingAssignmentCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssignment(assignment: Assignment): Long

    @Update
    suspend fun updateAssignment(assignment: Assignment): Int

    @Delete
    suspend fun deleteAssignment(assignment: Assignment): Int

    @Query("UPDATE assignments SET isCompleted = :isCompleted WHERE id = :id")
    suspend fun updateCompletionStatus(id: Long, isCompleted: Boolean): Int
}