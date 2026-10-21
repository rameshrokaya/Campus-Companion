package com.example.campuscompanion.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.campuscompanion.data.dao.AssignmentDao
import com.example.campuscompanion.data.dao.CourseDao
import com.example.campuscompanion.data.dao.StudyTaskDao
import com.example.campuscompanion.data.entity.Assignment
import com.example.campuscompanion.data.entity.Course
import com.example.campuscompanion.data.entity.StudyTask
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [Course::class, Assignment::class, StudyTask::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun courseDao(): CourseDao
    abstract fun assignmentDao(): AssignmentDao
    abstract fun studyTaskDao(): StudyTaskDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "campus_companion_db"
                )
                .addCallback(AppDatabaseCallback())
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }

        private class AppDatabaseCallback : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        seedDatabase(database)
                    }
                }
            }
        }

        private suspend fun seedDatabase(db: AppDatabase) {
            val courseDao = db.courseDao()
            val assignmentDao = db.assignmentDao()
            val taskDao = db.studyTaskDao()

            val c1Id = courseDao.insertCourse(
                Course(
                    code = "CS 101",
                    name = "Intro to Computer Science",
                    instructor = "Dr. Alan Turing",
                    location = "Tech Hall - Rm 102",
                    dayOfWeek = "Mon, Wed",
                    time = "09:00 AM - 10:30 AM",
                    colorHex = "#2563EB"
                )
            )

            val c2Id = courseDao.insertCourse(
                Course(
                    code = "MATH 201",
                    name = "Linear Algebra & Calculus",
                    instructor = "Prof. Katherine Johnson",
                    location = "Science Bldg - Rm 305",
                    dayOfWeek = "Tue, Thu",
                    time = "11:00 AM - 12:30 PM",
                    colorHex = "#7C3AED"
                )
            )

            val c3Id = courseDao.insertCourse(
                Course(
                    code = "ENG 102",
                    name = "Academic Writing & Research",
                    instructor = "Dr. Maya Angelou",
                    location = "Humanities - Rm 210",
                    dayOfWeek = "Fri",
                    time = "01:00 PM - 03:00 PM",
                    colorHex = "#059669"
                )
            )

            assignmentDao.insertAssignment(
                Assignment(
                    courseId = c1Id,
                    title = "Data Structures Midterm Project",
                    description = "Implement a student management system using Room Database & Navigation Component.",
                    dueDate = "Tomorrow",
                    priority = "High",
                    isCompleted = false
                )
            )

            assignmentDao.insertAssignment(
                Assignment(
                    courseId = c2Id,
                    title = "Matrix Transformation Problem Set",
                    description = "Complete exercises 4.1 to 4.8 from textbook chapter 4.",
                    dueDate = "Fri, Nov 10",
                    priority = "Medium",
                    isCompleted = false
                )
            )

            assignmentDao.insertAssignment(
                Assignment(
                    courseId = c3Id,
                    title = "Research Paper Outline",
                    description = "Submit 2-page outline with cited references.",
                    dueDate = "Mon, Nov 13",
                    priority = "Low",
                    isCompleted = true
                )
            )

            taskDao.insertTask(
                StudyTask(
                    title = "Review Room DB Annotations",
                    description = "Study @Entity, @PrimaryKey, and @Relation annotations for Android Kotlin.",
                    dueDate = "Today",
                    priority = "High",
                    estimatedMinutes = 45,
                    isCompleted = false
                )
            )

            taskDao.insertTask(
                StudyTask(
                    title = "Practice Calculus Integration Problems",
                    description = "Solve 5 practice problems from lecture notes.",
                    dueDate = "Today",
                    priority = "Medium",
                    estimatedMinutes = 30,
                    isCompleted = true
                )
            )
        }
    }
}