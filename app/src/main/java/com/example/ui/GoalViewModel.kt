package com.example.ui

import android.app.Application
import android.util.Log
import com.example.BuildConfig
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.data.repository.GoalRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed interface FlowPilotScreen {
    object Landing : FlowPilotScreen
    object Dashboard : FlowPilotScreen
    object GoalDetail : FlowPilotScreen
}

enum class SidebarTab {
    Dashboard, Goals, Tasks, Timeline, Resources, Copilot, Timetable, Settings
}

data class ChatMessage(
    val id: String,
    val sender: String, // "User" or "AI"
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

class GoalViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = GoalRepository(database.goalDao())

    // --- User Account Cloud Sync State Vectors ---
    private val prefs = application.getSharedPreferences("GevixaUserPrefs", android.content.Context.MODE_PRIVATE)

    private val _userEmail = MutableStateFlow<String?>(null)
    val userEmail: StateFlow<String?> = _userEmail.asStateFlow()

    private val _userDisplayName = MutableStateFlow<String?>(null)
    val userDisplayName: StateFlow<String?> = _userDisplayName.asStateFlow()

    private val _isCloudSynced = MutableStateFlow(true)
    val isCloudSynced: StateFlow<Boolean> = _isCloudSynced.asStateFlow()

    private val _isSyncLoading = MutableStateFlow(false)
    val isSyncLoading: StateFlow<Boolean> = _isSyncLoading.asStateFlow()

    // Auth flow dialog toggle state
    private val _showAuthDialog = MutableStateFlow(false)
    val showAuthDialog: StateFlow<Boolean> = _showAuthDialog.asStateFlow()

    init {
        val savedEmail = prefs.getString("current_logged_in_email", null)
        val savedName = prefs.getString("current_logged_in_name", null)
        if (savedEmail != null && savedName != null) {
            _userEmail.value = savedEmail
            _userDisplayName.value = savedName
        }
    }

    // --- State Vectors ---
    val allGoals: StateFlow<List<Goal>> = repository.allGoals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _currentScreen = MutableStateFlow<FlowPilotScreen>(FlowPilotScreen.Landing)
    val currentScreen: StateFlow<FlowPilotScreen> = _currentScreen.asStateFlow()

    private val _currentTab = MutableStateFlow(SidebarTab.Dashboard)
    val currentTab: StateFlow<SidebarTab> = _currentTab.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _activeGoalId = MutableStateFlow<Int?>(null)
    val activeGoalId: StateFlow<Int?> = _activeGoalId.asStateFlow()

    // --- Intelligence Level Vectors ---
    private val _useAdvancedModel = MutableStateFlow(false)
    val useAdvancedModel: StateFlow<Boolean> = _useAdvancedModel.asStateFlow()

    // --- Auto-Bug Repair & Autonomous Self-Healing Core ---
    private val _isAutoBugRepairEnabled = MutableStateFlow(true)
    val isAutoBugRepairEnabled: StateFlow<Boolean> = _isAutoBugRepairEnabled.asStateFlow()

    private val _healingLogs = MutableStateFlow<List<String>>(
        listOf("Autonomous diagnostic loop initialized. System: Stable.")
    )
    val healingLogs: StateFlow<List<String>> = _healingLogs.asStateFlow()

    private val _healingCount = MutableStateFlow(0)
    val healingCount: StateFlow<Int> = _healingCount.asStateFlow()

    fun setAutoBugRepairEnabled(enabled: Boolean) {
        _isAutoBugRepairEnabled.value = enabled
        addHealingLog("Auto-Repair Engine ${if (enabled) "ENABLED" else "DISABLED"}")
    }

    fun addHealingLog(message: String) {
        val timestamp = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())
        _healingLogs.value = (listOf("[$timestamp] $message") + _healingLogs.value).take(6)
    }

    fun incrementHealing() {
        _healingCount.value = _healingCount.value + 1
    }

    // --- Interactive Copilot Chat Vectors ---
    private val _chatMessages = MutableStateFlow<Map<Int, List<ChatMessage>>>(emptyMap())
    val chatMessages: StateFlow<Map<Int, List<ChatMessage>>> = _chatMessages.asStateFlow()

    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading: StateFlow<Boolean> = _isChatLoading.asStateFlow()

    fun setUseAdvancedModel(enabled: Boolean) {
        _useAdvancedModel.value = enabled
    }

    // --- Dynamic Sub-States for Active Goal ---
    @OptIn(ExperimentalCoroutinesApi::class)
    val activeGoal: StateFlow<Goal?> = _activeGoalId
        .flatMapLatest { id ->
            if (id == null) flowOf(null) else repository.getGoalById(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val activeTasks: StateFlow<List<Task>> = _activeGoalId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else repository.getTasksForGoal(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val activePhases: StateFlow<List<Phase>> = _activeGoalId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else repository.getPhasesForGoal(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val activeResources: StateFlow<List<ResourceItem>> = _activeGoalId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else repository.getResourcesForGoal(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val activeCosts: StateFlow<List<CostBreakdown>> = _activeGoalId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else repository.getCostsForGoal(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val activeRecommendations: StateFlow<List<AiRecommendation>> = _activeGoalId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else repository.getRecommendationsForGoal(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val activeTimetableSlots: StateFlow<List<TimetableSlot>> = _activeGoalId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else repository.getTimetableForGoal(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Hero Input Rotation State ---
    val rotatingExamples = listOf(
        "Start a travel YouTube channel",
        "Plan my dream Goa trip",
        "Learn generative AI engineering",
        "Launch a premium DTC clothing brand",
        "Get fit with 90-day kettlebell routine",
        "Build an offline-first micro-startup"
    )
    private val _rotatingExampleIndex = MutableStateFlow(0)
    val rotatingExampleIndex: StateFlow<Int> = _rotatingExampleIndex.asStateFlow()

    private val _userGoalInput = MutableStateFlow("")
    val userGoalInput: StateFlow<String> = _userGoalInput.asStateFlow()

    init {
        // Automatically cycle examples in Hero description every 2.5 seconds
        viewModelScope.launch {
            while (true) {
                delay(2500)
                _rotatingExampleIndex.value = (_rotatingExampleIndex.value + 1) % rotatingExamples.size
            }
        }

        // Auto-select latest active goal on startup if available
        viewModelScope.launch {
            allGoals.collectLatest { goals ->
                if (_activeGoalId.value == null && goals.isNotEmpty()) {
                    val active = goals.firstOrNull { it.status == "Active" } ?: goals.firstOrNull()
                    if (active != null) {
                        _activeGoalId.value = active.id
                    }
                }
            }
        }
    }

    // --- Interactive Operations ---

    fun updateGoalInput(input: String) {
        _userGoalInput.value = input
    }

    fun selectRotatingExampleAsInput() {
        _userGoalInput.value = rotatingExamples[_rotatingExampleIndex.value]
    }

    fun navigateToScreen(screen: FlowPilotScreen) {
        _currentScreen.value = screen
    }

    fun selectTab(tab: SidebarTab) {
        _currentTab.value = tab
    }

    fun selectGoal(goalId: Int) {
        _activeGoalId.value = goalId
        _currentTab.value = SidebarTab.Dashboard
        _currentScreen.value = FlowPilotScreen.Dashboard
    }

    fun clearErrorMessage() {
        _errorMessage.value = null
    }

    // --- Heavy AI Actions ---

    fun generateNewPlan(prompt: String) {
        if (prompt.isBlank()) {
            _errorMessage.value = "Goal input cannot be blank."
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val goalId = repository.generateAndSavePlan(prompt, _useAdvancedModel.value)
                _activeGoalId.value = goalId
                _userGoalInput.value = "" // clear input
                _currentTab.value = SidebarTab.Dashboard
                _currentScreen.value = FlowPilotScreen.Dashboard
            } catch (e: Exception) {
                _errorMessage.value = getReadableErrorMessage(e)
                Log.e("GoalViewModel", "Failed to generate plan for: $prompt", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateTaskStatus(task: Task, newStatus: String) {
        viewModelScope.launch {
            val updatedTask = task.copy(status = newStatus)
            repository.updateTask(updatedTask)

            // Recalculate goal progress
            val tasks = activeTasks.value.map { if (it.id == task.id) updatedTask else it }
            val completedCount = tasks.count { it.status == "Completed" }
            val percent = if (tasks.isNotEmpty()) completedCount.toFloat() / tasks.size else 0f

            // Adjust values dynamically based on task completions call database
            activeGoal.value?.let { goal ->
                // Health score dynamic improvement with more tasks done
                val healthAdj = 85 + (percent * 15).toInt()
                val successAdj = 80 + (percent * 20).toInt()
                val scoreAdj = 75 + (percent * 25).toInt()

                repository.updateGoal(
                    goal.copy(
                        progress = percent,
                        healthScore = healthAdj.coerceAtMost(100),
                        successProbability = successAdj.coerceAtMost(100),
                        productivityScore = scoreAdj.coerceAtMost(100)
                    )
                )
            }
        }
    }

    fun addNewTask(title: String, description: String, estimatedTime: String, difficulty: String, priority: String) {
        val goalId = _activeGoalId.value ?: return
        viewModelScope.launch {
            val task = Task(
                goalId = goalId,
                title = title,
                description = description,
                estimatedTime = estimatedTime,
                difficulty = difficulty,
                priority = priority,
                status = "Not Started",
                order = activeTasks.value.size
            )
            repository.insertTask(task)

            // Dynamic progress updates on new state addition
            val updatedTasks = activeTasks.value + task
            val completedCount = updatedTasks.count { it.status == "Completed" }
            val percent = completedCount.toFloat() / updatedTasks.size
            activeGoal.value?.let { goal ->
                repository.updateGoal(goal.copy(progress = percent))
            }
        }
    }

    fun deleteGoal(goalId: Int) {
        viewModelScope.launch {
            repository.deleteGoalById(goalId)
            _activeGoalId.value = null
            _currentScreen.value = FlowPilotScreen.Landing
        }
    }

    // --- Advanced Intelligent Optimization & Interactive Chat ---

    fun optimizeCurrentGoalWithAi() {
        val goalId = _activeGoalId.value ?: return
        val goalTitle = activeGoal.value?.title ?: return
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                repository.optimizeAndSavePlan(goalId, goalTitle, _useAdvancedModel.value)
                // Select Dashboard tab to reload layout smoothly
                _currentTab.value = SidebarTab.Dashboard
            } catch (e: Exception) {
                _errorMessage.value = getReadableErrorMessage(e)
                Log.e("GoalViewModel", "Failed to optimize goal with advanced AI", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun sendChatMessage(text: String) {
        val goalId = _activeGoalId.value ?: return
        val goal = activeGoal.value ?: return
        if (text.isBlank()) return

        // Add user message to state
        val userMsg = ChatMessage(
            id = java.util.UUID.randomUUID().toString(),
            sender = "User",
            text = text
        )
        val currentGoalMessages = _chatMessages.value[goalId] ?: emptyList()
        val updatedMessages = currentGoalMessages + userMsg
        _chatMessages.value = _chatMessages.value + (goalId to updatedMessages)

        viewModelScope.launch {
            _isChatLoading.value = true
            try {
                // Background context of active goal
                val tasksString = activeTasks.value.joinToString(", ") { "${it.title} (${it.status})" }
                val phasesString = activePhases.value.joinToString(", ") { it.name }
                val recsString = activeRecommendations.value.joinToString(", ") { it.text }
                
                val chatHistoryHeader = "Discussion about goal: \"${goal.title}\" (${goal.description}). Complexity: ${goal.complexity}. Progress: ${(goal.progress*100).toInt()}%. Tasks in project: $tasksString. Roadmap phases: $phasesString. Key Recommendations: $recsString."
                
                val systemPrompt = """
You are "Gevixa AI", an exceptionally intelligent executive advisor, personal Chief of Staff, and business mentor. 
Your purpose is to assist the user in executing their active goal perfectly, acting with remarkable clarity, depth, and tactical precision. 
Do not give brief or superficial chatbot replies. Give insightful, structured, actionable advice, suggesting specific tools, templates, and procedures. Refer whenever relevant to their existing tasks and phases listed in the project context.
                """.trimIndent()

                // Form history for the prompt
                val historyString = updatedMessages.takeLast(10).joinToString("\n") { "${it.sender}: ${it.text}" }
                
                val promptText = """
Goal Background Context:
$chatHistoryHeader

Recent Message History:
$historyString

AI Assistant:
                """.trimIndent()

                val apiKey = BuildConfig.GEMINI_API_KEY
                val model = if (_useAdvancedModel.value) "gemini-3.1-pro-preview" else "gemini-3.5-flash"

                val request = com.example.data.api.GenerateContentRequest(
                    contents = listOf(com.example.data.api.Content(parts = listOf(com.example.data.api.Part(text = promptText)))),
                    generationConfig = com.example.data.api.GenerationConfig(
                        temperature = 0.7f
                    ),
                    systemInstruction = com.example.data.api.Content(parts = listOf(com.example.data.api.Part(text = systemPrompt)))
                )

                val apiResponse = com.example.data.api.RetrofitClient.executeWithRetry(
                    model = model,
                    apiKey = apiKey,
                    request = request,
                    maxRetries = 3,
                    autoRepair = _isAutoBugRepairEnabled.value,
                    onHealed = { msg ->
                        addHealingLog(msg)
                        incrementHealing()
                    }
                )
                val responseText = apiResponse.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                    ?: "I apologize, but I received an empty response. Let me check my connection."

                val aiMsg = ChatMessage(
                    id = java.util.UUID.randomUUID().toString(),
                    sender = "AI",
                    text = responseText
                )
                
                _chatMessages.value = _chatMessages.value + (goalId to (updatedMessages + aiMsg))
            } catch (e: Exception) {
                val readableError = getReadableErrorMessage(e)
                val errorMsg = ChatMessage(
                    id = java.util.UUID.randomUUID().toString(),
                    sender = "AI",
                    text = "Operational Incident: $readableError"
                )
                _chatMessages.value = _chatMessages.value + (goalId to (updatedMessages + errorMsg))
            } finally {
                _isChatLoading.value = false
            }
        }
    }

    private fun getReadableErrorMessage(e: Exception): String {
        val msg = e.message ?: ""
        return when {
            msg.contains("429") || (e is retrofit2.HttpException && e.code() == 429) -> {
                "API Rate Limit Exceeded (HTTP 429). The Gemini service is temporarily busy. " +
                        "This frequently happens on standard quotas. Please wait a minute and try again, " +
                        "or disable Pro Brain to use the Standard Flight model."
            }
            msg.contains("API Key is empty") || msg.contains("API Key is unset") -> {
                "API Key is missing. Please configure GEMINI_API_KEY inside the Secrets panel of AI Studio and restart the application."
            }
            else -> {
                e.localizedMessage ?: "A network connection or protocol error occurred. Please verify your internet and API configuration."
            }
        }
    }

    fun setShowAuthDialog(show: Boolean) {
        _showAuthDialog.value = show
    }

    fun registerAndLogin(email: String, name: String, pass: String): String? {
        val cleanEmail = email.trim().lowercase()
        val cleanName = name.trim()
        val cleanPass = pass.trim()
        
        if (cleanEmail.isEmpty() || cleanName.isEmpty() || cleanPass.isEmpty()) {
            return "All fields are required."
        }
        
        if (prefs.contains("user_pass_$cleanEmail")) {
            return "An account with this email already exists."
        }
        
        // Save user registry
        prefs.edit()
            .putString("user_pass_$cleanEmail", cleanPass)
            .putString("user_name_$cleanEmail", cleanName)
            .putString("current_logged_in_email", cleanEmail)
            .putString("current_logged_in_name", cleanName)
            .apply()
            
        _userEmail.value = cleanEmail
        _userDisplayName.value = cleanName
        _isCloudSynced.value = false // brand new account, not synced yet
        return null // success
    }

    fun loginUser(email: String, pass: String): String? {
        val cleanEmail = email.trim().lowercase()
        val cleanPass = pass.trim()
        
        if (cleanEmail.isEmpty() || cleanPass.isEmpty()) {
            return "Email and password are required."
        }
        
        val savedPass = prefs.getString("user_pass_$cleanEmail", null)
        if (savedPass == null) {
            return "No account found with this email. Please register."
        }
        
        if (savedPass != cleanPass) {
            return "Incorrect password."
        }
        
        // Fetch display name
        val savedName = prefs.getString("user_name_$cleanEmail", "Mission Commander") ?: "Mission Commander"
        prefs.edit()
            .putString("current_logged_in_email", cleanEmail)
            .putString("current_logged_in_name", savedName)
            .apply()
            
        _userEmail.value = cleanEmail
        _userDisplayName.value = savedName
        _isCloudSynced.value = true // will verify or restore backup
        
        // Try to auto-restore backup if it exists in "cloud" storage
        if (prefs.contains("user_cloud_backup_$cleanEmail")) {
            restoreMissionsFromCloudBackup()
        }
        return null // success
    }

    fun logoutUser() {
        prefs.edit()
            .remove("current_logged_in_email")
            .remove("current_logged_in_name")
            .apply()
        _userEmail.value = null
        _userDisplayName.value = null
        _isCloudSynced.value = true
        // Keep existing database in guest mode for visual integrity
    }

    fun backupMissionsToCloud() {
        val email = _userEmail.value ?: return
        viewModelScope.launch {
            _isSyncLoading.value = true
            _errorMessage.value = null
            try {
                // Delay to simulate beautiful cloud handshake network roundtrip
                kotlinx.coroutines.delay(1200)
                
                val backupData = repository.getFullBackupData()
                val moshi = com.squareup.moshi.Moshi.Builder()
                    .add(com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory())
                    .build()
                val adapter = moshi.adapter(CloudBackupData::class.java)
                val jsonStr = adapter.toJson(backupData)
                
                prefs.edit()
                    .putString("user_cloud_backup_$email", jsonStr)
                    .putLong("user_cloud_backup_time_$email", System.currentTimeMillis())
                    .apply()
                _isCloudSynced.value = true
            } catch (e: Exception) {
                _errorMessage.value = "Cloud Backup Sync Failed: ${e.localizedMessage}"
                Log.e("GoalViewModel", "Cloud Backup Sync Failed", e)
            } finally {
                _isSyncLoading.value = false
            }
        }
    }

    fun restoreMissionsFromCloudBackup() {
        val email = _userEmail.value ?: return
        val jsonStr = prefs.getString("user_cloud_backup_$email", null) ?: return
        
        viewModelScope.launch {
            _isSyncLoading.value = true
            _errorMessage.value = null
            try {
                // Simulate secure remote restore transaction
                kotlinx.coroutines.delay(1000)
                val moshi = com.squareup.moshi.Moshi.Builder()
                    .add(com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory())
                    .build()
                val adapter = moshi.adapter(CloudBackupData::class.java)
                val backupData = adapter.fromJson(jsonStr)
                if (backupData != null) {
                    repository.restoreBackupData(backupData)
                    _isCloudSynced.value = true
                    
                    // Reset active goal ID to first reconstructed goal if available
                    val restoredGoals = backupData.goals
                    if (restoredGoals.isNotEmpty()) {
                        _activeGoalId.value = restoredGoals.first().id
                    } else {
                        _activeGoalId.value = null
                    }
                }
            } catch (e: Exception) {
                _errorMessage.value = "Cloud Restore Failed: ${e.localizedMessage}"
                Log.e("GoalViewModel", "Cloud Restore Failed", e)
            } finally {
                _isSyncLoading.value = false
            }
        }
    }

    // --- Timetable Routine Maker Operations ---
    fun addTimetableSlot(
        dayOfWeek: String,
        startTime: String,
        endTime: String,
        activity: String,
        colorHex: String = "#3B82F6"
    ) {
        val goalId = _activeGoalId.value ?: return
        viewModelScope.launch {
            try {
                repository.insertTimetableSlot(
                    TimetableSlot(
                        goalId = goalId,
                        dayOfWeek = dayOfWeek,
                        startTime = startTime,
                        endTime = endTime,
                        activity = activity,
                        colorHex = colorHex
                    )
                )
                if (_userEmail.value != null) {
                    _isCloudSynced.value = false
                }
            } catch (e: Exception) {
                _errorMessage.value = "Failed to add timetable slot: ${e.localizedMessage}"
            }
        }
    }

    fun deleteTimetableSlot(slotId: Int) {
        viewModelScope.launch {
            try {
                repository.deleteTimetableSlotById(slotId)
                if (_userEmail.value != null) {
                    _isCloudSynced.value = false
                }
            } catch (e: Exception) {
                _errorMessage.value = "Failed to delete timetable slot: ${e.localizedMessage}"
            }
        }
    }

    fun generateRoutineSuggestions(blueprintType: String) {
        val goalId = _activeGoalId.value ?: return
        val currentGoalTitle = activeGoal.value?.title ?: "Mission Goals"
        
        viewModelScope.launch {
            _isSyncLoading.value = true
            try {
                // Predefined high-quality routines styled beautiful according to study focus:
                val baseTimeSlots = when (blueprintType) {
                    "Academic Study Focus" -> listOf(
                        Triple("Monday", "09:00 AM - 11:00 AM", "Lecture & Theory Deep-Dive"),
                        Triple("Wednesday", "10:00 AM - 12:00 PM", "Core Problem-Solving & Exercises"),
                        Triple("Friday", "02:00 PM - 04:00 PM", "Practical Lab & Projects Code"),
                        Triple("Saturday", "10:00 AM - 11:30 AM", "Weekly Revision & Weak Spots Review"),
                        Triple("Sunday", "04:00 PM - 05:00 PM", "Active Recall Sandbox & Planning")
                    )
                    "Deep Work Sprint" -> listOf(
                        Triple("Monday", "08:00 AM - 10:30 AM", "Deep Concentration Block: Core Milestone"),
                        Triple("Tuesday", "08:00 AM - 10:30 AM", "Deep Concentration Block: Architecture Spec"),
                        Triple("Wednesday", "08:00 AM - 10:30 AM", "Deep Concentration Block: Execution Phase"),
                        Triple("Thursday", "08:00 AM - 10:30 AM", "Deep Concentration Block: Bug Hunt"),
                        Triple("Friday", "09:00 AM - 10:30 AM", "Sprint Summary & Retrospective")
                    )
                    "Weekend Warrior Habit" -> listOf(
                        Triple("Saturday", "08:00 AM - 10:00 AM", "Morning Grind: Primary Deliverables"),
                        Triple("Saturday", "01:00 PM - 03:00 PM", "Afternoon Lab: Building Prototype"),
                        Triple("Sunday", "09:00 AM - 11:00 AM", "System Architecture & Refinement"),
                        Triple("Sunday", "04:00 PM - 06:00 PM", "Mock Tests, Reviews & Documenting")
                    )
                    else -> listOf(
                        Triple("Monday", "09:00 AM - 10:30 AM", "Core Research & Study"),
                        Triple("Wednesday", "09:00 AM - 10:30 AM", "Active Project Implementation"),
                        Triple("Friday", "09:00 AM - 10:30 AM", "Review, Troubleshooting & Retrospect")
                    )
                }

                // Color assignments to make it stylish (ElectricBlue, SuccessGreen, WarningGold, Coral, soft Lavender-purple hexes)
                val colors = listOf("#00F0FF", "#22C55E", "#EAB308", "#EF4444", "#C084FC", "#F472B6")

                val slotsToInsert = baseTimeSlots.mapIndexed { index, triple ->
                    val color = colors[index % colors.size]
                    val times = triple.second.split(" - ")
                    val start = times.getOrElse(0) { "09:00 AM" }
                    val end = times.getOrElse(1) { "11:00 AM" }
                    
                    TimetableSlot(
                        goalId = goalId,
                        dayOfWeek = triple.first,
                        startTime = start,
                        endTime = end,
                        activity = "$currentGoalTitle: ${triple.third}",
                        colorHex = color
                    )
                }

                repository.insertTimetableSlots(slotsToInsert)
                if (_userEmail.value != null) {
                    _isCloudSynced.value = false
                }
            } catch (e: Exception) {
                _errorMessage.value = "Failed to auto-generate timetable: ${e.localizedMessage}"
            } finally {
                _isSyncLoading.value = false
            }
        }
    }
}
