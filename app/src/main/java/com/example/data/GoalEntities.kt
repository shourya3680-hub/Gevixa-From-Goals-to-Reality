package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "goals")
data class Goal(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val complexity: String = "Medium",
    val timeRequirement: String = "N/A",
    val budgetRequirement: String = "N/A",
    val skillsNeeded: String = "", // Comma-separated values
    val riskFactors: String = "", // Comma-separated or newline-separated values
    val progress: Float = 0.0f, // 0.0 to 1.0
    val healthScore: Int = 85, // 0-100 indicating Likelihood of Success
    val successProbability: Int = 85, // 0-100 success rate
    val productivityScore: Int = 75, // 0-100 performance score
    val status: String = "Active", // "Active", "Completed"
    val deadline: String = "N/A",
    val estimatedCompletionDate: String = "N/A",
    val createdAt: Long = System.currentTimeMillis()
) : Serializable

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val goalId: Int,
    val title: String,
    val description: String = "",
    val estimatedTime: String = "N/A",
    val difficulty: String = "Medium", // "Easy", "Medium", "Hard"
    val priority: String = "Medium", // "Low", "Medium", "High"
    val status: String = "Not Started", // "Not Started", "In Progress", "Completed"
    val order: Int = 0
) : Serializable

@Entity(tableName = "phases")
data class Phase(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val goalId: Int,
    val name: String, // e.g. "Phase 1: Setup & Discovery"
    val description: String = ""
) : Serializable

@Entity(tableName = "resources")
data class ResourceItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val goalId: Int,
    val title: String,
    val url: String = "",
    val type: String = "Tool" // "Video", "Tool", "Course", "Article"
) : Serializable

@Entity(tableName = "costs")
data class CostBreakdown(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val goalId: Int,
    val item: String,
    val cost: String
) : Serializable

@Entity(tableName = "ai_recommendations")
data class AiRecommendation(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val goalId: Int,
    val text: String,
    val type: String = "Recommendation" // "Recommendation", "Warning", "Optimization"
) : Serializable

@Entity(tableName = "timetable_slots")
data class TimetableSlot(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val goalId: Int,
    val dayOfWeek: String, // "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"
    val startTime: String, // e.g., "08:00 AM" or "14:30"
    val endTime: String,   // e.g., "09:30 AM" or "16:00"
    val activity: String,  // activity descriptor title
    val colorHex: String = "#3B82F6" // styling color tint
) : Serializable

data class CloudBackupData(
    val goals: List<Goal>,
    val tasks: List<Task>,
    val phases: List<Phase>,
    val resources: List<ResourceItem>,
    val costs: List<CostBreakdown>,
    val recommendations: List<AiRecommendation>,
    val timetableSlots: List<TimetableSlot> = emptyList()
) : Serializable
