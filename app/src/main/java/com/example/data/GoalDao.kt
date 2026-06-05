package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface GoalDao {

    // --- Goal Queries ---
    @Query("SELECT * FROM goals ORDER BY createdAt DESC")
    fun getAllGoals(): Flow<List<Goal>>

    @Query("SELECT * FROM goals WHERE id = :id LIMIT 1")
    fun getGoalById(id: Int): Flow<Goal?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: Goal): Long

    @Update
    suspend fun updateGoal(goal: Goal)

    @Query("DELETE FROM goals WHERE id = :id")
    suspend fun deleteGoalById(id: Int)


    // --- Task Queries ---
    @Query("SELECT * FROM tasks WHERE goalId = :goalId ORDER BY `order` ASC")
    fun getTasksForGoal(goalId: Int): Flow<List<Task>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: Task): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<Task>)

    @Update
    suspend fun updateTask(task: Task)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteTaskById(id: Int)

    @Query("DELETE FROM tasks WHERE goalId = :goalId")
    suspend fun deleteTasksForGoal(goalId: Int)


    // --- Phase Queries ---
    @Query("SELECT * FROM phases WHERE goalId = :goalId ORDER BY id ASC")
    fun getPhasesForGoal(goalId: Int): Flow<List<Phase>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPhases(phases: List<Phase>)

    @Query("DELETE FROM phases WHERE goalId = :goalId")
    suspend fun deletePhasesForGoal(goalId: Int)


    // --- Resource Queries ---
    @Query("SELECT * FROM resources WHERE goalId = :goalId ORDER BY id ASC")
    fun getResourcesForGoal(goalId: Int): Flow<List<ResourceItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResources(resources: List<ResourceItem>)

    @Query("DELETE FROM resources WHERE goalId = :goalId")
    suspend fun deleteResourcesForGoal(goalId: Int)


    // --- Cost Queries ---
    @Query("SELECT * FROM costs WHERE goalId = :goalId ORDER BY id ASC")
    fun getCostsForGoal(goalId: Int): Flow<List<CostBreakdown>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCosts(costs: List<CostBreakdown>)

    @Query("DELETE FROM costs WHERE goalId = :goalId")
    suspend fun deleteCostsForGoal(goalId: Int)


    // --- Recommendations Queries ---
    @Query("SELECT * FROM ai_recommendations WHERE goalId = :goalId ORDER BY id ASC")
    fun getRecommendationsForGoal(goalId: Int): Flow<List<AiRecommendation>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecommendations(recommendations: List<AiRecommendation>)

    @Query("DELETE FROM ai_recommendations WHERE goalId = :goalId")
    suspend fun deleteRecommendationsForGoal(goalId: Int)

    // --- Cloud Sync Backup & Restoration Flat Queries ---
    @Query("SELECT * FROM goals")
    suspend fun getAllGoalsDirect(): List<Goal>

    @Query("SELECT * FROM tasks")
    suspend fun getAllTasksDirect(): List<Task>

    @Query("SELECT * FROM phases")
    suspend fun getAllPhasesDirect(): List<Phase>

    @Query("SELECT * FROM resources")
    suspend fun getAllResourcesDirect(): List<ResourceItem>

    @Query("SELECT * FROM costs")
    suspend fun getAllCostsDirect(): List<CostBreakdown>

    @Query("SELECT * FROM ai_recommendations")
    suspend fun getAllRecommendationsDirect(): List<AiRecommendation>

    // Bulk Insertion
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoals(goals: List<Goal>)

    // Database Purge
    @Query("DELETE FROM goals")
    suspend fun deleteAllGoals()

    @Query("DELETE FROM tasks")
    suspend fun deleteAllTasks()

    @Query("DELETE FROM phases")
    suspend fun deleteAllPhases()

    @Query("DELETE FROM resources")
    suspend fun deleteAllResources()

    @Query("DELETE FROM costs")
    suspend fun deleteAllCosts()

    @Query("DELETE FROM ai_recommendations")
    suspend fun deleteAllRecommendations()

    // --- Timetable Queries ---
    @Query("SELECT * FROM timetable_slots WHERE goalId = :goalId ORDER BY id ASC")
    fun getTimetableForGoal(goalId: Int): Flow<List<TimetableSlot>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimetableSlot(slot: TimetableSlot): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimetableSlots(slots: List<TimetableSlot>)

    @Query("DELETE FROM timetable_slots WHERE id = :id")
    suspend fun deleteTimetableSlotById(id: Int)

    @Query("DELETE FROM timetable_slots WHERE goalId = :goalId")
    suspend fun deleteTimetableSlotsForGoal(goalId: Int)

    @Query("SELECT * FROM timetable_slots")
    suspend fun getAllTimetableSlotsDirect(): List<TimetableSlot>

    @Query("DELETE FROM timetable_slots")
    suspend fun deleteAllTimetableSlots()
}
