package com.example.data.repository

import android.util.Log
import com.example.BuildConfig
import com.example.data.*
import com.example.data.api.GenerateContentRequest
import com.example.data.api.Content
import com.example.data.api.Part
import com.example.data.api.GenerationConfig
import com.example.data.api.GeneratedPlanResponse
import com.example.data.api.RetrofitClient
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class GoalRepository(private val goalDao: GoalDao) {

    val allGoals: Flow<List<Goal>> = goalDao.getAllGoals()

    fun getGoalById(id: Int): Flow<Goal?> = goalDao.getGoalById(id)

    fun getTasksForGoal(goalId: Int): Flow<List<Task>> = goalDao.getTasksForGoal(goalId)

    fun getPhasesForGoal(goalId: Int): Flow<List<Phase>> = goalDao.getPhasesForGoal(goalId)

    fun getResourcesForGoal(goalId: Int): Flow<List<ResourceItem>> = goalDao.getResourcesForGoal(goalId)

    fun getCostsForGoal(goalId: Int): Flow<List<CostBreakdown>> = goalDao.getCostsForGoal(goalId)

    fun getRecommendationsForGoal(goalId: Int): Flow<List<AiRecommendation>> = goalDao.getRecommendationsForGoal(goalId)

    // --- Suspended Interactive Actions ---

    suspend fun insertTask(task: Task) = goalDao.insertTask(task)

    suspend fun updateTask(task: Task) = goalDao.updateTask(task)

    suspend fun updateGoal(goal: Goal) = goalDao.updateGoal(goal)

    suspend fun deleteGoalById(goalId: Int) = withContext(Dispatchers.IO) {
        goalDao.deleteGoalById(goalId)
        goalDao.deleteTasksForGoal(goalId)
        goalDao.deletePhasesForGoal(goalId)
        goalDao.deleteResourcesForGoal(goalId)
        goalDao.deleteCostsForGoal(goalId)
        goalDao.deleteRecommendationsForGoal(goalId)
    }

    suspend fun updateGoalProgress(goalId: Int, tasks: List<Task>) = withContext(Dispatchers.IO) {
        if (tasks.isEmpty()) return@withContext
        val completedCount = tasks.count { it.status == "Completed" }
        val newProgress = completedCount.toFloat() / tasks.size
        // Fetch goal manually, update progress, save
        // We'll trust viewmodel updates this based on state list or Dao operations
    }

    // --- Gemini Plan Trigger Engine ---

    suspend fun generateAndSavePlan(goalPrompt: String, useAdvancedModel: Boolean = false): Int = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            throw IllegalStateException("API Key is empty or unset. Please configure GEMINI_API_KEY inside the Secrets panel of AI Studio.")
        }

        val systemPrompt = """
You are "Gevixa", a premium Chief of Staff and AI action agent.
Your core function is to convert a user's goal into a complete, highly-structured execution plan.
Do not act as a chatbot. Take action and generate practical, precise, and highly detailed roadmaps, task lists, cost predictions, timeline schedules, risk detections, and AI suggestion feeds.

You MUST respond strictly with a single valid JSON object representing the plan, containing these fields:
1. title: The goal name matching the user's prompt (e.g. "Plan Goa Trip" or "Start Travel Channel")
2. description: Short, highly inspiring overview (1-2 sentences).
3. complexity: "Low", "Medium", or "High"
4. timeRequirement: Total estimated duration (e.g., "3 Months", "2 Weeks")
5. budgetRequirement: Total estimated project cost (e.g., "${'$'}300 to ${'$'}500", "Free")
6. skillsNeeded: Comma-separated list of 3-5 core skills required.
7. riskFactors: Comma-separated list of 2-3 main bottlenecks or risks.
8. healthScore: Success probability percentage from 0 to 100 based on initial evaluation.
9. successProbability: Success probability percentage from 0 to 100.
10. productivityScore: Default score of 78 (representing performance status).
11. deadline: Suggested maximum timeframe (e.g., "90 Days" or "30 Days").
12. estimatedCompletionDate: Estimated calendar target month (e.g., "Sept 2026", "Nov 2026").
13. phases: A list of 4 key chronological, distinct phase objects, each with 'name' and 'description'.
14. tasks: A list of 8-12 actionable, micro-level tasks, each having:
    - title: Precise direct task name
    - description: One line summary of what to do
    - estimatedTime: Duration to complete (e.g., "2 hours", "5 days")
    - difficulty: "Easy", "Medium", or "Hard"
    - priority: "High", "Medium", or "Low"
15. resources: A list of 4 genuine, helpful learning resource objects, each having:
    - title: Resource title
    - url: Specific learning platform or mock URL (e.g. "https://youtube.com/creatoracademy")
    - type: "Video", "Tool", "Course", or "Article"
16. costs: A list of 3 budgeted item objects, each having:
    - item: Item name
    - cost: Dollar amount or "Free"
17. recommendations: A list of 3 intelligent recommendations or warnings related to bottlenecks, each having:
    - text: Direct action advice
    - type: "Recommendation", "Warning", or "Optimization"
        """.trimIndent()

        val prompt = "User goal to execute: \"$goalPrompt\""

        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt)))),
            generationConfig = GenerationConfig(
                responseMimeType = "application/json",
                temperature = 0.5f
            ),
            systemInstruction = Content(parts = listOf(Part(text = systemPrompt)))
        )

        try {
            val model = if (useAdvancedModel) "gemini-3.1-pro-preview" else "gemini-3.5-flash"
            val apiResponse = RetrofitClient.executeWithRetry(model, apiKey, request)
            val jsonText = apiResponse.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: throw IllegalStateException("Empty response received from Gemini API.")

            // Log raw JSON for debugging
            Log.d("GoalRepository", "Raw Gemini JSON: $jsonText")

            // Parse response with Moshi builder
            val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
            val adapter = moshi.adapter(GeneratedPlanResponse::class.java)
            val plan = adapter.fromJson(jsonText) ?: throw IllegalStateException("Failed to parse Gemini generated JSON plan.")

            // --- Database Transaction ---
            val newGoal = Goal(
                title = plan.title,
                description = plan.description,
                complexity = plan.complexity,
                timeRequirement = plan.timeRequirement,
                budgetRequirement = plan.budgetRequirement,
                skillsNeeded = plan.skillsNeeded,
                riskFactors = plan.riskFactors,
                healthScore = plan.healthScore,
                successProbability = plan.successProbability,
                productivityScore = plan.productivityScore,
                deadline = plan.deadline,
                estimatedCompletionDate = plan.estimatedCompletionDate,
                status = "Active"
            )

            // Save Goal and get generated ID
            val insertedGoalId = goalDao.insertGoal(newGoal).toInt()

            // Map and save Phases
            val dbPhases = plan.phases.map {
                Phase(
                    goalId = insertedGoalId,
                    name = it.name,
                    description = it.description
                )
            }
            goalDao.insertPhases(dbPhases)

            // Map and save Tasks
            val dbTasks = plan.tasks.mapIndexed { index, it ->
                Task(
                    goalId = insertedGoalId,
                    title = it.title,
                    description = it.description,
                    estimatedTime = it.estimatedTime,
                    difficulty = it.difficulty,
                    priority = it.priority,
                    status = "Not Started",
                    order = index
                )
            }
            goalDao.insertTasks(dbTasks)

            // Map and save Resources
            val dbResources = plan.resources.map {
                ResourceItem(
                    goalId = insertedGoalId,
                    title = it.title,
                    url = it.url,
                    type = it.type
                )
            }
            goalDao.insertResources(dbResources)

            // Map and save Cost Breakdown
            val dbCosts = plan.costs.map {
                CostBreakdown(
                    goalId = insertedGoalId,
                    item = it.item,
                    cost = it.cost
                )
            }
            goalDao.insertCosts(dbCosts)

            // Map and save AI Recommendations
            val dbRecommendations = plan.recommendations.map {
                AiRecommendation(
                    goalId = insertedGoalId,
                    text = it.text,
                    type = it.type
                )
            }
            goalDao.insertRecommendations(dbRecommendations)

            return@withContext insertedGoalId

        } catch (e: Exception) {
            Log.e("GoalRepository", "Plan Generation Failed", e)
            throw e
        }
    }

    suspend fun optimizeAndSavePlan(goalId: Int, goalPrompt: String, useAdvancedModel: Boolean = true): Unit = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            throw IllegalStateException("API Key is empty or unset. Please configure GEMINI_API_KEY inside the Secrets panel of AI Studio.")
        }

        val model = if (useAdvancedModel) "gemini-3.1-pro-preview" else "gemini-3.5-flash"
        val smartPromptAddon = if (useAdvancedModel) {
            "\nSince we are executing this with GEVIXA ADVANCED REASONING BRAIN (gemini-3.1-pro-preview), deliver exceptionally precise, enterprise-grade planning directions, deeper phase descriptions, professional resources, granular budgets, and highly comprehensive recommendations."
        } else ""

        val systemPrompt = """
You are "Gevixa", a premium Chief of Staff and AI action agent.
Your assignment is to audit, optimize, and completely update an existing goal/project plan that the user is actively working on.$smartPromptAddon
Re-evaluate and rebuild the detailed strategy to make it highly optimized. Generate custom phases, ultra-specific tasks, helpful resources, exact budgets, and critical recommendations.

You MUST respond strictly with a single valid JSON object representing the plan, containing these fields:
1. title: The goal name (matched to existing goal prompt)
2. description: Short, revised, premium overview with elevated business/project context.
3. complexity: "Low", "Medium", or "High"
4. timeRequirement: Total estimated duration (refined)
5. budgetRequirement: Total estimated project cost (refined)
6. skillsNeeded: Comma-separated list of 3-5 core skills required.
7. riskFactors: Comma-separated list of 2-3 main bottlenecks or risks.
8. healthScore: Updated high accuracy success likelihood percentage from 0 to 100.
9. successProbability: Re-estimated success confidence percentage from 0 to 100.
10. productivityScore: Default score of 88 (representing optimized status).
11. deadline: Suggested maximum timeframe.
12. estimatedCompletionDate: Refined estimated target month.
13. phases: A list of 4 chronological, distinct, elevated phase objects, each with 'name' and 'description'.
14. tasks: A list of 8-12 hyper-detailed actionable tasks, each having:
    - title: Precise direct task name
    - description: Super specific direct instruction
    - estimatedTime: Duration to complete
    - difficulty: "Easy", "Medium", or "Hard"
    - priority: "High", "Medium", or "Low"
15. resources: A list of 4 highly professional genuine learning resource objects, each having:
    - title: Resource title
    - url: Useful platform or educational URL
    - type: "Video", "Tool", "Course", or "Article"
16. costs: A list of 3 detailed budgeted item objects, each having:
    - item: Item name
    - cost: Dollar amount or "Free"
17. recommendations: A list of 3 hyper-intelligent, detailed risk mitigations or optimizations, each having:
    - text: Direct action advice
    - type: "Recommendation", "Warning", or "Optimization"
        """.trimIndent()

        val prompt = "Perform a deep optimize audit and revision of the existing goal plan: \"$goalPrompt\""

        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt)))),
            generationConfig = GenerationConfig(
                responseMimeType = "application/json",
                temperature = 0.4f
            ),
            systemInstruction = Content(parts = listOf(Part(text = systemPrompt)))
        )

        try {
            val apiResponse = RetrofitClient.executeWithRetry(model, apiKey, request)
            val jsonText = apiResponse.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: throw IllegalStateException("Empty response received from Gevixa Optimizer API.")

            Log.d("GoalRepository", "Raw Optimizer JSON: $jsonText")

            val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
            val adapter = moshi.adapter(GeneratedPlanResponse::class.java)
            val plan = adapter.fromJson(jsonText) ?: throw IllegalStateException("Failed to parse Gevixa optimized JSON plan.")

            // Clear existing related entities
            goalDao.deletePhasesForGoal(goalId)
            goalDao.deleteTasksForGoal(goalId)
            goalDao.deleteResourcesForGoal(goalId)
            goalDao.deleteCostsForGoal(goalId)
            goalDao.deleteRecommendationsForGoal(goalId)

            // Update parent Goal entity
            val updatedGoal = Goal(
                id = goalId,
                title = plan.title,
                description = plan.description,
                complexity = plan.complexity,
                timeRequirement = plan.timeRequirement,
                budgetRequirement = plan.budgetRequirement,
                skillsNeeded = plan.skillsNeeded,
                riskFactors = plan.riskFactors,
                progress = 0.0f, // Reset progress.
                healthScore = plan.healthScore,
                successProbability = plan.successProbability,
                productivityScore = plan.productivityScore,
                deadline = plan.deadline,
                estimatedCompletionDate = plan.estimatedCompletionDate,
                status = "Active"
            )
            goalDao.updateGoal(updatedGoal)

            // Insert new sub-entities
            val dbPhases = plan.phases.map {
                Phase(goalId = goalId, name = it.name, description = it.description)
            }
            goalDao.insertPhases(dbPhases)

            val dbTasks = plan.tasks.mapIndexed { index, it ->
                Task(
                    goalId = goalId,
                    title = it.title,
                    description = it.description,
                    estimatedTime = it.estimatedTime,
                    difficulty = it.difficulty,
                    priority = it.priority,
                    status = "Not Started",
                    order = index
                )
            }
            goalDao.insertTasks(dbTasks)

            val dbResources = plan.resources.map {
                ResourceItem(goalId = goalId, title = it.title, url = it.url, type = it.type)
            }
            goalDao.insertResources(dbResources)

            val dbCosts = plan.costs.map {
                CostBreakdown(goalId = goalId, item = it.item, cost = it.cost)
            }
            goalDao.insertCosts(dbCosts)

            val dbRecommendations = plan.recommendations.map {
                AiRecommendation(goalId = goalId, text = it.text, type = it.type)
            }
            goalDao.insertRecommendations(dbRecommendations)

        } catch (e: Exception) {
            Log.e("GoalRepository", "AI Plan Optimization Failed", e)
            throw e
        }
    }

    // --- Timetable Repository Access ---
    fun getTimetableForGoal(goalId: Int): Flow<List<TimetableSlot>> = goalDao.getTimetableForGoal(goalId)

    suspend fun insertTimetableSlot(slot: TimetableSlot) = withContext(Dispatchers.IO) {
        goalDao.insertTimetableSlot(slot)
    }

    suspend fun insertTimetableSlots(slots: List<TimetableSlot>) = withContext(Dispatchers.IO) {
        goalDao.insertTimetableSlots(slots)
    }

    suspend fun deleteTimetableSlotById(id: Int) = withContext(Dispatchers.IO) {
        goalDao.deleteTimetableSlotById(id)
    }

    suspend fun getFullBackupData(): CloudBackupData = withContext(Dispatchers.IO) {
        CloudBackupData(
            goals = goalDao.getAllGoalsDirect(),
            tasks = goalDao.getAllTasksDirect(),
            phases = goalDao.getAllPhasesDirect(),
            resources = goalDao.getAllResourcesDirect(),
            costs = goalDao.getAllCostsDirect(),
            recommendations = goalDao.getAllRecommendationsDirect(),
            timetableSlots = goalDao.getAllTimetableSlotsDirect()
        )
    }

    suspend fun restoreBackupData(backup: CloudBackupData) = withContext(Dispatchers.IO) {
        // Purging tables for clean restoration override
        goalDao.deleteAllGoals()
        goalDao.deleteAllTasks()
        goalDao.deleteAllPhases()
        goalDao.deleteAllResources()
        goalDao.deleteAllCosts()
        goalDao.deleteAllRecommendations()
        goalDao.deleteAllTimetableSlots()

        // Re-inject tables with retrieved cloud state
        if (backup.goals.isNotEmpty()) {
            goalDao.insertGoals(backup.goals)
        }
        if (backup.tasks.isNotEmpty()) {
            goalDao.insertTasks(backup.tasks)
        }
        if (backup.phases.isNotEmpty()) {
            goalDao.insertPhases(backup.phases)
        }
        if (backup.resources.isNotEmpty()) {
            goalDao.insertResources(backup.resources)
        }
        if (backup.costs.isNotEmpty()) {
            goalDao.insertCosts(backup.costs)
        }
        if (backup.recommendations.isNotEmpty()) {
            goalDao.insertRecommendations(backup.recommendations)
        }
        if (backup.timetableSlots.isNotEmpty()) {
            goalDao.insertTimetableSlots(backup.timetableSlots)
        }
    }
}
