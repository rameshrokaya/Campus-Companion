package com.example.campuscompanion.data.repository

import com.example.campuscompanion.data.dao.AssignmentDao
import com.example.campuscompanion.data.dao.CourseDao
import com.example.campuscompanion.data.dao.StudyTaskDao
import com.example.campuscompanion.data.entity.Assignment
import com.example.campuscompanion.data.entity.AssignmentWithCourse
import com.example.campuscompanion.data.entity.Course
import com.example.campuscompanion.data.entity.StudyTask
import kotlinx.coroutines.flow.Flow

class CampusRepository(
    private val courseDao: CourseDao,
    private val assignmentDao: AssignmentDao,
    private val studyTaskDao: StudyTaskDao
) {
    // Courses
    val allCourses: Flow<List<Course>> = courseDao.getAllCourses()
    val courseCount: Flow<Int> = courseDao.getCourseCount()

    suspend fun insertCourse(course: Course): Long = courseDao.insertCourse(course)
    suspend fun updateCourse(course: Course) = courseDao.updateCourse(course)
    suspend fun deleteCourse(course: Course) = courseDao.deleteCourse(course)

    // Assignments
    val allAssignmentsWithCourse: Flow<List<AssignmentWithCourse>> = assignmentDao.getAllAssignmentsWithCourse()
    val incompleteAssignmentsWithCourse: Flow<List<AssignmentWithCourse>> = assignmentDao.getIncompleteAssignmentsWithCourse()
    val completedAssignmentsWithCourse: Flow<List<AssignmentWithCourse>> = assignmentDao.getCompletedAssignmentsWithCourse()
    val pendingAssignmentCount: Flow<Int> = assignmentDao.getPendingAssignmentCount()

    suspend fun insertAssignment(assignment: Assignment): Long = assignmentDao.insertAssignment(assignment)
    suspend fun updateAssignment(assignment: Assignment) = assignmentDao.updateAssignment(assignment)
    suspend fun deleteAssignment(assignment: Assignment) = assignmentDao.deleteAssignment(assignment)
    suspend fun toggleAssignmentCompletion(id: Long, isCompleted: Boolean) = assignmentDao.updateCompletionStatus(id, isCompleted)

    // Study Tasks
    val allTasks: Flow<List<StudyTask>> = studyTaskDao.getAllTasks()
    val incompleteTasks: Flow<List<StudyTask>> = studyTaskDao.getIncompleteTasks()
    val completedTaskCount: Flow<Int> = studyTaskDao.getCompletedTaskCount()
    val totalTaskCount: Flow<Int> = studyTaskDao.getTotalTaskCount()

    suspend fun insertTask(task: StudyTask): Long = studyTaskDao.insertTask(task)
    suspend fun updateTask(task: StudyTask) = studyTaskDao.updateTask(task)
    suspend fun deleteTask(task: StudyTask) = studyTaskDao.deleteTask(task)
    suspend fun toggleTaskCompletion(id: Long, isCompleted: Boolean) = studyTaskDao.updateCompletionStatus(id, isCompleted)
}