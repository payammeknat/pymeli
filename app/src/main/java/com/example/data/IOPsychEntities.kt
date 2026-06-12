package com.example.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class Project(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val description: String,
    val createdDate: String
)

@Entity(
    tableName = "job_profiles",
    foreignKeys = [
        ForeignKey(
            entity = Project::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class JobProfile(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val projectId: Int,
    val jobTitle: String,
    val duties: String,
    val requiredSkills: String, // comma-separated
    val workConditions: String,
    val workInteractions: String,
    val jobPressures: String,
    val successIndicators: String,
    
    // Target profiles for fit calculations (0.0 to 100.0)
    val targetExtraversion: Float = 60f,
    val targetConscientiousness: Float = 70f,
    val targetNeuroticism: Float = 30f, // Low is usually preferred
    val targetAgreeableness: Float = 65f,
    val targetOpenness: Float = 60f,
    val targetResilience: Float = 70f,
    val targetMaxBurnout: Float = 40f, // Ideal maximum burnout candidate can tolerate
    val targetMaxStress: Float = 45f // Ideal maximum stress candidate can tolerate
)

@Entity(
    tableName = "employees",
    foreignKeys = [
        ForeignKey(
            entity = Project::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Employee(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val projectId: Int,
    val fullName: String,
    val gender: String,
    val age: Int,
    val education: String,
    val roleTitle: String
)

@Entity(tableName = "psych_tests")
data class PsychTest(
    @PrimaryKey val id: String, // e.g., "BIG_FOUR" or "CD_RISC"
    val title: String,
    val description: String,
    val isCustom: Boolean = false
)

@Entity(
    tableName = "test_questions",
    foreignKeys = [
        ForeignKey(
            entity = PsychTest::class,
            parentColumns = ["id"],
            childColumns = ["testId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class TestQuestion(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val testId: String,
    val questionText: String,
    val dimension: String, // e.g., "Conscientiousness", "Emotional Exhaustion"
    val gradingRule: Int = 1 // 1 = Normal, -1 = Reversed-scored
)

@Entity(
    tableName = "answers",
    foreignKeys = [
        ForeignKey(
            entity = Employee::class,
            parentColumns = ["id"],
            childColumns = ["employeeId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = TestQuestion::class,
            parentColumns = ["id"],
            childColumns = ["questionId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Answer(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val employeeId: Int,
    val questionId: Int,
    val selectedOptionValue: Int // 0 to 4 or 1 to 5 depending on the test
)

@Entity(
    tableName = "text_analyses",
    foreignKeys = [
        ForeignKey(
            entity = Employee::class,
            parentColumns = ["id"],
            childColumns = ["employeeId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class TextAnalysis(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val employeeId: Int,
    val narrativeText: String,
    val analysisResultText: String,
    val dateTime: String
)
