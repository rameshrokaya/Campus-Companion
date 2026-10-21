package com.example.campuscompanion.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.campuscompanion.data.database.AppDatabase
import com.example.campuscompanion.data.entity.Assignment
import com.example.campuscompanion.data.entity.AssignmentWithCourse
import com.example.campuscompanion.data.entity.Course
import com.example.campuscompanion.data.entity.StudyTask
import com.example.campuscompanion.data.repository.CampusRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class CampusViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: CampusRepository

    val allCourses: LiveData<List<Course>>
    val courseCount: LiveData<Int>

    val allAssignmentsWithCourse: LiveData<List<AssignmentWithCourse>>
    val incompleteAssignmentsWithCourse: LiveData<List<AssignmentWithCourse>>
    val completedAssignmentsWithCourse: LiveData<List<AssignmentWithCourse>>
    val pendingAssignmentCount: LiveData<Int>

    val allTasks: LiveData<List<StudyTask>>
    val incompleteTasks: LiveData<List<StudyTask>>
    val completedTaskCount: LiveData<Int>
    val totalTaskCount: LiveData<Int>

    init {
        val database = AppDatabase.getDatabase(application)
        repository = CampusRepository(
            database.courseDao(),
            database.assignmentDao(),
            database.studyTaskDao()
        )

        allCourses = repository.allCourses.asLiveData()
        courseCount = repository.courseCount.asLiveData()

        allAssignmentsWithCourse = repository.allAssignmentsWithCourse.asLiveData()
        incompleteAssignmentsWithCourse = repository.incompleteAssignmentsWithCourse.asLiveData()
        completedAssignmentsWithCourse = repository.completedAssignmentsWithCourse.asLiveData()
        pendingAssignmentCount = repository.pendingAssignmentCount.asLiveData()

        allTasks = repository.allTasks.asLiveData()
        incompleteTasks = repository.incompleteTasks.asLiveData()
        completedTaskCount = repository.completedTaskCount.asLiveData()
        totalTaskCount = repository.totalTaskCount.asLiveData()
    }

    // Courses
    fun insertCourse(course: Course) = viewModelScope.launch(Dispatchers.IO) {
        repository.insertCourse(course)
    }

    fun updateCourse(course: Course) = viewModelScope.launch(Dispatchers.IO) {
        repository.updateCourse(course)
    }

    fun deleteCourse(course: Course) = viewModelScope.launch(Dispatchers.IO) {
        repository.deleteCourse(course)
    }

    // Assignments
    fun insertAssignment(assignment: Assignment) = viewModelScope.launch(Dispatchers.IO) {
        repository.insertAssignment(assignment)
    }

    fun updateAssignment(assignment: Assignment) = viewModelScope.launch(Dispatchers.IO) {
        repository.updateAssignment(assignment)
    }

    fun deleteAssignment(assignment: Assignment) = viewModelScope.launch(Dispatchers.IO) {
        repository.deleteAssignment(assignment)
    }

    fun toggleAssignmentCompletion(item: AssignmentWithCourse) = viewModelScope.launch(Dispatchers.IO) {
        repository.toggleAssignmentCompletion(item.assignment.id, !item.assignment.isCompleted)
    }

    // Tasks
    fun insertTask(task: StudyTask) = viewModelScope.launch(Dispatchers.IO) {
        repository.insertTask(task)
    }

    fun updateTask(task: StudyTask) = viewModelScope.launch(Dispatchers.IO) {
        repository.updateTask(task)
    }

    fun deleteTask(task: StudyTask) = viewModelScope.launch(Dispatchers.IO) {
        repository.deleteTask(task)
    }

    fun toggleTaskCompletion(task: StudyTask) = viewModelScope.launch(Dispatchers.IO) {
        repository.toggleTaskCompletion(task.id, !task.isCompleted)
    }
}