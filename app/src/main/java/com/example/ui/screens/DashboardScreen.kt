package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.AiRecommendation
import com.example.data.CostBreakdown
import com.example.data.Goal
import com.example.data.Phase
import com.example.data.ResourceItem
import com.example.data.Task
import com.example.data.TimetableSlot
import com.example.ui.FlowPilotScreen
import com.example.ui.GoalViewModel
import com.example.ui.SidebarTab
import com.example.ui.theme.*
import com.example.R
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import kotlinx.coroutines.launch
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: GoalViewModel,
    modifier: Modifier = Modifier
) {
    val activeGoal by viewModel.activeGoal.collectAsState()
    val allGoals by viewModel.allGoals.collectAsState()
    val activeTasks by viewModel.activeTasks.collectAsState()
    val activePhases by viewModel.activePhases.collectAsState()
    val activeResources by viewModel.activeResources.collectAsState()
    val activeCosts by viewModel.activeCosts.collectAsState()
    val activeRecs by viewModel.activeRecommendations.collectAsState()
    val currentTab by viewModel.currentTab.collectAsState()
    val showAuthDialog by viewModel.showAuthDialog.collectAsState()

    val context = LocalContext.current
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    // Task Creation Dialog State
    var showAddTaskDialog by remember { mutableStateOf(false) }

    // Sliding Left Drawer configuration representing Desktop Sidebar
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = Obsidian,
                modifier = Modifier.width(300.dp)
            ) {
                // Drawer Header / Logo
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF0D0D0D))
                        .padding(24.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_gevixa_logo),
                            contentDescription = "Logo icon",
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .border(BorderStroke(1.dp, GlassBorder), RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Gevixa",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Autonomous AI Chief of Staff",
                        color = ElectricBlue,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Divider(color = GlassBorder)

                // Menu items
                Spacer(modifier = Modifier.height(16.dp))
                SidebarTab.values().forEach { tab ->
                    val isSelected = currentTab == tab
                    NavigationDrawerItem(
                        icon = {
                            Icon(
                                imageVector = getTabIcon(tab),
                                contentDescription = null,
                                tint = if (isSelected) ElectricBlue else TextGray
                            )
                        },
                        label = {
                            Text(
                                text = tab.name,
                                color = if (isSelected) Color.White else TextGray,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        selected = isSelected,
                        onClick = {
                            coroutineScope.launch { drawerState.close() }
                            viewModel.selectTab(tab)
                        },
                        colors = NavigationDrawerItemDefaults.colors(
                            selectedContainerColor = Color(0x1F4F8CFF),
                            unselectedContainerColor = Color.Transparent
                        ),
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .testTag("drawer_menu_${tab.name.lowercase()}")
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                Divider(color = GlassBorder)

                // User Profile Section
                val userEmail by viewModel.userEmail.collectAsState()
                val userDisplayName by viewModel.userDisplayName.collectAsState()
                val isSynced by viewModel.isCloudSynced.collectAsState()

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            coroutineScope.launch { drawerState.close() }
                            viewModel.setShowAuthDialog(true)
                        }
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(if (userEmail != null) Color(0xFFC084FC) else ElectricBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (userEmail != null) (userDisplayName ?: "U").take(2).uppercase() else "GS",
                            color = Color.Black,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = userDisplayName ?: "Guest Sandbox",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = userEmail ?: "Local Mode (No Sync)",
                            color = if (userEmail != null) {
                                if (isSynced) SuccessGreen else WarningGold
                            } else TextGray,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    ) {
        // Main Container Screen
        Scaffold(
            containerColor = SpaceBlack,
            topBar = {
                // Premium Dynamic App Bar
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = activeGoal?.title ?: "No Mission Active",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (activeGoal != null) {
                                Text(
                                    text = "Complexity: ${activeGoal?.complexity} • Target: ${activeGoal?.estimatedCompletionDate}",
                                    color = TextGray,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    },
                    modifier = Modifier.testTag("dashboard_top_bar"),
                    navigationIcon = {
                        IconButton(
                            onClick = {
                                coroutineScope.launch { drawerState.open() }
                            },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "Menu drawer toggle",
                                tint = Color.White
                            )
                        }
                    },
                    actions = {
                        // Quick Add Task Button for Active Mission
                        if (activeGoal != null) {
                            IconButton(
                                onClick = { showAddTaskDialog = true },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AddTask,
                                    contentDescription = "Quick add task button",
                                    tint = ElectricBlue
                                )
                            }
                        }

                        // Exit button to go back to Landing Setup
                        IconButton(
                            onClick = { viewModel.navigateToScreen(FlowPilotScreen.Landing) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddBox,
                                contentDescription = "Create new mission",
                                tint = TextGray
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Obsidian,
                        titleContentColor = Color.White
                    )
                )
            },
            bottomBar = {
                // Custom Navigation Bar supporting standard Active pill indexes
                NavigationBar(
                    containerColor = Obsidian,
                    tonalElevation = 8.dp,
                    modifier = Modifier.testTag("dashboard_bottom_bar")
                ) {
                    val tabs = listOf(
                        Triple(SidebarTab.Dashboard, Icons.Default.Dashboard, "Home"),
                        Triple(SidebarTab.Tasks, Icons.Default.Assignment, "Board"),
                        Triple(SidebarTab.Copilot, Icons.Default.Forum, "Copilot"),
                        Triple(SidebarTab.Timeline, Icons.Default.Timeline, "Roadmap"),
                        Triple(SidebarTab.Resources, Icons.Default.MenuBook, "Resources")
                    )

                    tabs.forEach { (tab, icon, label) ->
                        val isSelected = currentTab == tab
                        NavigationBarItem(
                            icon = { Icon(imageVector = icon, contentDescription = label) },
                            label = { Text(text = label, fontSize = 11.sp) },
                            selected = isSelected,
                            onClick = { viewModel.selectTab(tab) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = ElectricBlue,
                                selectedTextColor = ElectricBlue,
                                unselectedIconColor = TextGray,
                                unselectedTextColor = TextGray,
                                indicatorColor = Color(0x1F4F8CFF)
                            )
                        )
                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(SpaceBlack)
            ) {
                // SUGGEST SIGN-IN AND CLOUD SYNC DIRECTIVE REMINDER BANNER
                val userEmail by viewModel.userEmail.collectAsState()
                if (userEmail == null) {
                    var isBannerDismissed by remember { mutableStateOf(false) }
                    if (!isBannerDismissed) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0x33C084FC))
                                .clickable { viewModel.setShowAuthDialog(true) }
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CloudQueue,
                                contentDescription = "Sync warning reminder icon",
                                tint = Color(0xFFC084FC),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Guest mode: Sign in or register in Gevixa Cloud to secure your progress boards from accidental app deletions.",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "SIGN IN",
                                color = Color(0xFFC084FC),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(
                                onClick = { isBannerDismissed = true },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Dismiss reminder banner",
                                    tint = TextGray,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    if (activeGoal == null) {
                    // Empty state visual when no goals exist
                    EmptyStateDashboard(onCreateNew = {
                        viewModel.navigateToScreen(FlowPilotScreen.Landing)
                    })
                } else {
                    // Active content router based on selected Tab state
                    AnimatedContent(
                        targetState = currentTab,
                        transitionSpec = {
                            fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(150))
                        },
                        label = "TabContentAnimation"
                    ) { tab ->
                        when (tab) {
                            SidebarTab.Dashboard -> DashboardHomeTab(
                                goal = activeGoal!!,
                                tasks = activeTasks,
                                recs = activeRecs,
                                onUpdateStatus = { t, s -> viewModel.updateTaskStatus(t, s) },
                                viewModel = viewModel
                            )
                            SidebarTab.Tasks -> GoalDetailScreen(
                                goal = activeGoal!!,
                                tasks = activeTasks,
                                recs = activeRecs,
                                onUpdateStatus = { t, s -> viewModel.updateTaskStatus(t, s) },
                                onDeleteGoal = { id -> viewModel.deleteGoal(id) }
                            )
                            SidebarTab.Timeline -> TimelineTab(
                                goal = activeGoal!!,
                                phases = activePhases,
                                costs = activeCosts
                            )
                            SidebarTab.Resources -> ResourcesTab(
                                resources = activeResources
                            )
                            SidebarTab.Copilot -> CopilotTab(
                                goal = activeGoal!!,
                                viewModel = viewModel
                            )
                            SidebarTab.Goals -> GoalsListTab(
                                goals = allGoals,
                                activeId = activeGoal!!.id,
                                onSelect = { viewModel.selectGoal(it) },
                                onDelete = { viewModel.deleteGoal(it) }
                            )
                            SidebarTab.Settings -> SetupSettingsTab(
                                activeGoal = activeGoal!!,
                                viewModel = viewModel
                            )
                            SidebarTab.Timetable -> TimetableTab(
                                goal = activeGoal!!,
                                viewModel = viewModel
                            )
                        }
                    }
                }
            }
        }
    }
    }

    // Task Addition Modal Window
    if (showAddTaskDialog) {
        AddTaskDialog(
            onDismiss = { showAddTaskDialog = false },
            onConfirm = { t, d, est, diff, prio ->
                viewModel.addNewTask(t, d, est, diff, prio)
                showAddTaskDialog = false
                Toast.makeText(context, "Action task appended successfully!", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // Gevixa Cloud Authentication & Backup Overlay
    if (showAuthDialog) {
        com.example.ui.components.GevixaAuthDialog(
            viewModel = viewModel,
            onDismiss = { viewModel.setShowAuthDialog(false) }
        )
    }
}

// Helper to resolve icon representations
private fun getTabIcon(tab: SidebarTab): ImageVector {
    return when (tab) {
        SidebarTab.Dashboard -> Icons.Default.Dashboard
        SidebarTab.Goals -> Icons.Default.TrackChanges
        SidebarTab.Tasks -> Icons.Default.Assignment
        SidebarTab.Timeline -> Icons.Default.Timeline
        SidebarTab.Resources -> Icons.Default.MenuBook
        SidebarTab.Copilot -> Icons.Default.Forum
        SidebarTab.Settings -> Icons.Default.Settings
        SidebarTab.Timetable -> Icons.Default.Schedule
    }
}

// --- Empty State UI ---

@Composable
fun EmptyStateDashboard(onCreateNew: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0x0CFFFFFF))
                .border(BorderStroke(1.dp, GlassBorder), RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.RocketLaunch,
                contentDescription = null,
                tint = TextGray,
                modifier = Modifier.size(36.dp)
            )
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "No active missions.",
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Create your first tactical program to break down parameters and configure automated timelines.",
            color = TextGray,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            lineHeight = 20.sp
        )
        Spacer(modifier = Modifier.height(28.dp))
        Button(
            onClick = onCreateNew,
            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = Color.Black),
            shape = RoundedCornerShape(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "Create First Mission", fontWeight = FontWeight.Bold)
            }
        }
    }
}

// --- Reusable Framer Motion Entrance Animation Component ---
@Composable
fun FramerMotionEntrance(
    index: Int,
    content: @Composable () -> Unit
) {
    val isVisible = remember { mutableStateOf(false) }
    
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(index * 110L) // Staggered delay mimicking framer-motion stagger Children!
        isVisible.value = true
    }
    
    val alphaAnim by animateFloatAsState(
        targetValue = if (isVisible.value) 1f else 0f,
        animationSpec = androidx.compose.animation.core.spring(
            dampingRatio = 0.76f, // Signature Framer bouncy response
            stiffness = androidx.compose.animation.core.Spring.StiffnessMediumLow
        ),
        label = "FramerAlpha"
    )
    
    val offsetAnim by animateFloatAsState(
        targetValue = if (isVisible.value) 0f else 32f, // Fine-tuned offset for smooth sliding entry
        animationSpec = androidx.compose.animation.core.spring(
            dampingRatio = 0.76f,
            stiffness = androidx.compose.animation.core.Spring.StiffnessMediumLow
        ),
        label = "FramerOffset"
    )
    
    val scaleAnim by animateFloatAsState(
        targetValue = if (isVisible.value) 1f else 0.94f, // Soft microscopic scaling transition
        animationSpec = androidx.compose.animation.core.spring(
            dampingRatio = 0.76f,
            stiffness = androidx.compose.animation.core.Spring.StiffnessMediumLow
        ),
        label = "FramerScale"
    )
    
    Box(
        modifier = Modifier
            .graphicsLayer {
                alpha = alphaAnim
                translationY = offsetAnim
                scaleX = scaleAnim
                scaleY = scaleAnim
            }
    ) {
        content()
    }
}

// --- Tab 1: Dashboard Home Widget Grid ---

@Composable
fun DashboardHomeTab(
    goal: Goal,
    tasks: List<Task>,
    recs: List<AiRecommendation>,
    onUpdateStatus: (Task, String) -> Unit,
    viewModel: GoalViewModel
) {
    val useAdvancedModel by viewModel.useAdvancedModel.collectAsStateWithLifecycle()
    val completedCount = tasks.count { it.status == "Completed" }
    val progressPercent = (goal.progress * 100).toInt()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Dashboard Indicator Card
        item {
            FramerMotionEntrance(index = 0) {
                Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Obsidian, Color(0xFF0D1424))
                        )
                    )
                    .border(BorderStroke(1.dp, GlassBorder), RoundedCornerShape(16.dp))
                    .padding(20.dp)
            ) {
                Column {
                    Text(
                        text = "ACTIVE PILOT RUNNING",
                        color = ElectricBlue,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = goal.title,
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = goal.description,
                        color = TextGray,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    // Progress indicators
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Project Progress",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "$progressPercent% Done",
                            color = SuccessGreen,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Animated linear progress bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(Color(0x1AFFFFFF))
                    ) {
                        val progressAnim by animateFloatAsState(
                            targetValue = goal.progress,
                            animationSpec = tween(800),
                            label = "LinearProgressAnimation"
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(progressAnim)
                                .clip(CircleShape)
                                .background(SuccessGreen)
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "$completedCount of ${tasks.size} execution tasks completed",
                        color = TextGray,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }

        // Dashboard Widgets Row
        item {
            FramerMotionEntrance(index = 1) {
                Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Goal Health Widget
                Card(
                    colors = CardDefaults.cardColors(containerColor = Obsidian),
                    border = BorderStroke(1.dp, GlassBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Favorite,
                                contentDescription = null,
                                tint = DangerRed,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Goal Health", color = TextGray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "${goal.healthScore}%", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (goal.healthScore > 80) "Optimal Success Track" else "High Danger Risk",
                            color = if (goal.healthScore > 80) SuccessGreen else WarningGold,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // Success Probability Widget
                Card(
                    colors = CardDefaults.cardColors(containerColor = Obsidian),
                    border = BorderStroke(1.dp, GlassBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.TrendingUp,
                                contentDescription = null,
                                tint = SuccessGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Success Prob.", color = TextGray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "${goal.successProbability}%", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Daily performance score",
                            color = TextGray,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }

        // Upcoming Deadlines Widget info
        item {
            FramerMotionEntrance(index = 2) {
                Card(
                colors = CardDefaults.cardColors(containerColor = Obsidian),
                border = BorderStroke(1.dp, GlassBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Event,
                                contentDescription = null,
                                tint = WarningGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Upcoming Milestones", color = TextGray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = goal.deadline, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0x1AF59E0B))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(text = "90 Days Plan", color = WarningGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

        // Today's Action Items
        item {
            FramerMotionEntrance(index = 3) {
                Text(
                text = "UPCOMING CRITICAL TASKS",
                color = TextGray,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }
    }

        val incomplete = tasks.filter { it.status != "Completed" }
        if (incomplete.isEmpty()) {
            item {
                FramerMotionEntrance(index = 4) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0x06FFFFFF))
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "🎉 All tasks finished! Active project fully updated.",
                            color = SuccessGreen,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        } else {
            itemsIndexed(incomplete.take(3)) { taskIdx, task ->
                FramerMotionEntrance(index = 4 + taskIdx) {
                    Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Obsidian)
                        .border(BorderStroke(1.dp, GlassBorder), RoundedCornerShape(12.dp))
                        .clickable {
                            val dialogStatus = when (task.status) {
                                "Not Started" -> "In Progress"
                                "In Progress" -> "Completed"
                                else -> "Not Started"
                            }
                            onUpdateStatus(task, dialogStatus)
                        }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Checkbox indicator
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .border(BorderStroke(2.dp, getTaskBorderColor(task.priority)), CircleShape)
                            .clip(CircleShape)
                            .background(Color.Transparent),
                        contentAlignment = Alignment.Center
                    ) {
                        if (task.status == "In Progress") {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(ElectricBlue)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = task.title,
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (task.description.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = task.description,
                                color = TextGray,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    // Priority tag
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(getTaskMutedTagBackground(task.priority))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = task.priority,
                            color = getTaskPriorityColor(task.priority),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Suggestions block snippet
        item {
            FramerMotionEntrance(index = 7) {
                Text(
                text = "REALTIME CHIEF FEED",
                color = TextGray,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }
    }

        if (recs.isEmpty()) {
            item {
                FramerMotionEntrance(index = 8) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "Analyzing parameters. Suggestions incoming shortly.", color = TextGray, fontSize = 12.sp)
                    }
                }
            }
        } else {
            itemsIndexed(recs.take(2)) { recIdx, rec ->
                FramerMotionEntrance(index = 8 + recIdx) {
                    Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0x06FFFFFF))
                        .border(
                            BorderStroke(1.dp, getRecBorderColor(rec.type)),
                            RoundedCornerShape(12.dp)
                        )
                        .padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = getRecommendationIcon(rec.type),
                        contentDescription = rec.type,
                        tint = getRecommendationColor(rec.type),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = rec.type.uppercase(),
                            color = getRecommendationColor(rec.type),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = rec.text,
                            color = Color.White,
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }
    }

        // GEVIXA INTELLIGENCE UPGRADE & SYSTEM OPTIMIZER CARD
        item {
            FramerMotionEntrance(index = 10) {
                Card(
                colors = CardDefaults.cardColors(containerColor = Obsidian),
                border = BorderStroke(1.dp, if (useAdvancedModel) Color(0xFFC084FC).copy(alpha = 0.5f) else Color(0x334F8CFF)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = if (useAdvancedModel) Color(0xFFC084FC) else ElectricBlue,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "GEVIXA INTENT ENGINE",
                                color = if (useAdvancedModel) Color(0xFFC084FC) else ElectricBlue,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (useAdvancedModel) Color(0x33A855F7) else Color(0x1F4F8CFF))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (useAdvancedModel) "PRO BRAIN ENABLED" else "STANDARD FLIGHT",
                                color = if (useAdvancedModel) Color(0xFFC084FC) else ElectricBlue,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = if (useAdvancedModel) 
                            "Your roadmap is running on the Advanced Reasoning Engine. Optimize now to rebuild tasks, refine budgets, and enhance timeline probability." 
                            else "Enhance your mission with Gevixa Pro. Rebuild tasks with 10x deeper instructions, exact budget forecasts, and critical risk warning metrics.",
                        color = Color.White,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.optimizeCurrentGoalWithAi() },
                            colors = ButtonDefaults.buttonColors(containerColor = if (useAdvancedModel) Color(0xFFA855F7) else ElectricBlue),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Optimize Plan",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        Button(
                            onClick = { viewModel.selectTab(SidebarTab.Copilot) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0x1AFFFFFF)),
                            border = BorderStroke(1.dp, GlassBorder),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Forum,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "AI Mentorship",
                                fontSize = 11.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
    }
}

// --- Tab 3: Timeline & Phases ---

@Composable
fun TimelineTab(
    goal: Goal,
    phases: List<Phase>,
    costs: List<CostBreakdown>
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "EXECUTION ROADMAP TIMELINE",
                color = TextGray,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }

        if (phases.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "Preparing dynamic process milestones.", color = TextGray, fontSize = 13.sp)
                }
            }
        } else {
            items(phases) { phase ->
                Row(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Vertical Timeline Line representation
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(end = 16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color(0x1F4F8CFF))
                                .border(BorderStroke(1.dp, ElectricBlue), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "${phases.indexOf(phase) + 1}", color = ElectricBlue, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        // Vertical dashed indicator
                        Box(
                            modifier = Modifier
                                .width(2.dp)
                                .height(60.dp)
                                .background(GlassBorder)
                        )
                    }

                    // Timeline Phase Description
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Obsidian),
                        border = BorderStroke(1.dp, GlassBorder),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = phase.name,
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            if (phase.description.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = phase.description,
                                    color = TextGray,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // Cost breakdown predictions title
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ESTIMATED CAPITAL ALLOCATION",
                    color = TextGray,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Project Budget: ${goal.budgetRequirement}",
                    color = ElectricBlue,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (costs.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "Predicting cost items.", color = TextGray, fontSize = 12.sp)
                }
            }
        } else {
            items(costs) { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Obsidian)
                        .border(BorderStroke(1.dp, GlassBorder), RoundedCornerShape(8.dp))
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.item,
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = item.cost,
                        color = SuccessGreen,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// --- Tab 4: Learning & Resources ---

@Composable
fun ResourcesTab(
    resources: List<com.example.data.ResourceItem>
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "STRATEGIC INTEL ASSETS",
                color = TextGray,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }

        if (resources.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "Compiling platform resources.", color = TextGray, fontSize = 12.sp)
                }
            }
        } else {
            items(resources) { article ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Obsidian)
                        .border(BorderStroke(1.dp, GlassBorder), RoundedCornerShape(12.dp))
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Type Badge Icon
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0x0CFFFFFF))
                            .border(BorderStroke(1.dp, GlassBorder), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        val iconRes = when (article.type) {
                            "Video" -> Icons.Default.PlayCircle
                            "Course" -> Icons.Default.School
                            "Tool" -> Icons.Default.Build
                            else -> Icons.Default.Article
                        }
                        Icon(
                            imageVector = iconRes,
                            contentDescription = article.type,
                            tint = ElectricBlue,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = article.title,
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = article.url.ifEmpty { "Intel verified link" },
                            color = TextGray,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0x1A4F8CFF))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = article.type.uppercase(),
                            color = ElectricBlue,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

// --- Tab 5: Goals List Tab ---

@Composable
fun GoalsListTab(
    goals: List<Goal>,
    activeId: Int,
    onSelect: (Int) -> Unit,
    onDelete: (Int) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "ALL PROGRAMMED TARGETS",
                color = TextGray,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }

        if (goals.isEmpty()) {
            item {
                FramerMotionEntrance(index = 0) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "No recorded targets. Launch new program.", color = TextGray)
                    }
                }
            }
        } else {
            itemsIndexed(goals) { goalIdx, goal ->
                val isSelected = goal.id == activeId
                FramerMotionEntrance(index = goalIdx) {
                    Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) Color(0x0C4F8CFF) else Obsidian)
                        .border(
                            BorderStroke(1.dp, if (isSelected) ElectricBlue else GlassBorder),
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { onSelect(goal.id) }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = goal.title,
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            if (isSelected) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(ElectricBlue)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(text = "ACTIVE", color = Color.Black, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = goal.description,
                            color = TextGray,
                            fontSize = 12.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    IconButton(onClick = { onDelete(goal.id) }) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = DangerRed)
                    }
                }
            }
        }
    }
    }
}

// --- Tab 6: Setup Settings Tab ---

@Composable
fun SetupSettingsTab(activeGoal: Goal, viewModel: GoalViewModel) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            val userEmail by viewModel.userEmail.collectAsState()
            val userDisplayName by viewModel.userDisplayName.collectAsState()

            Card(
                colors = CardDefaults.cardColors(containerColor = Obsidian),
                border = BorderStroke(1.dp, GlassBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "GEVIXA CLOUD ACCOUNT & RECOVERY",
                        color = Color(0xFFC084FC),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (userEmail != null) 
                            "Logged in as $userDisplayName ($userEmail).\nKeep your custom goal boards and checklist progressions backed up." 
                        else 
                            "Restore or sync your tactical planning achievements securely to safeguard against app re-installation.",
                        color = Color.White,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                    
                    Spacer(modifier = Modifier.height(14.dp))
                    
                    Button(
                        onClick = { viewModel.setShowAuthDialog(true) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0x33C084FC),
                            contentColor = Color.White
                        ),
                        border = BorderStroke(1.dp, Color(0xFFC084FC).copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudQueue, 
                            contentDescription = null, 
                            modifier = Modifier.size(16.dp),
                            tint = Color(0xFFC084FC)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (userEmail != null) "Manage Backups & Cloud Sync" else "Sign In or Register Account", 
                            fontSize = 13.sp, 
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "API INTERFACE & KEYS",
                color = TextGray,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Obsidian),
                border = BorderStroke(1.dp, GlassBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "GEMINI SECRETS SYSTEM",
                        color = ElectricBlue,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Your API credentials and security signatures are handled securely inside compiled container environments. Dynamic key integration processes operate securely in the background.",
                        color = Color.White,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                    
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "To configure custom tokens, refer to Google AI Studio's Secrets Manager before building production packages.",
                        color = WarningGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 15.sp
                    )
                }
            }
        }
    }
}

// --- Tab 7: Timetable Routine Maker ---
@Composable
fun TimetableTab(
    goal: Goal,
    viewModel: GoalViewModel
) {
    val timetableSlots by viewModel.activeTimetableSlots.collectAsState()
    val isSyncLoading by viewModel.isSyncLoading.collectAsState()

    var selectedDay by remember { mutableStateOf("Monday") }
    var showAddSlotDialog by remember { mutableStateOf(false) }

    val daysOfWeek = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
    val filteredSlots = timetableSlots.filter { it.dayOfWeek.equals(selectedDay, ignoreCase = true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // --- ROUTINE MAKER HEADER BLOCK ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "DAILY EXECUTION ROUTINE",
                    color = Color(0xFFC084FC),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Routine Timetable",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Tactical schedule blocks for: ${goal.title}",
                    color = TextGray,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Button(
                onClick = { showAddSlotDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.Black)
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "Add Slot", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // --- WEEKDAY SELECTOR TABS ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            daysOfWeek.forEach { day ->
                val isSelected = day == selectedDay
                val daySlotsCount = timetableSlots.count { it.dayOfWeek.equals(day, ignoreCase = true) }
                
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) Color(0x224F8CFF) else Obsidian)
                        .border(
                            BorderStroke(
                                1.dp, 
                                if (isSelected) ElectricBlue else GlassBorder
                            ),
                            RoundedCornerShape(10.dp)
                        )
                        .clickable { selectedDay = day }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = day.take(3).uppercase(),
                            color = if (isSelected) Color.White else TextGray,
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                        if (daySlotsCount > 0) {
                            Spacer(modifier = Modifier.height(3.dp))
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) ElectricBlue else Color(0xFFC084FC))
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // --- SCHEDULER BOARD TIMELINE WRAPPER ---
        if (timetableSlots.isEmpty()) {
            // HIGH STYLE EMPTY STATE PLACEHOLDER OFFERING PRESET AUTO BLUEPRINTS
            Card(
                colors = CardDefaults.cardColors(containerColor = Obsidian),
                border = BorderStroke(1.dp, GlassBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarToday,
                        contentDescription = null,
                        modifier = Modifier.size(44.dp),
                        tint = Color(0xFFC084FC).copy(alpha = 0.6f)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Build Your Goal-Driven Timetable",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Create a structured weekly system to form optimal learning and deployment routines. Choose a pre-coded tactical blueprint below or add individual timetable slots.",
                        color = TextGray,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 17.sp,
                        modifier = Modifier.padding(horizontal = 10.dp)
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = "QUICK START BLUEPRINT MODULES",
                        color = Color(0xFFC084FC),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        modifier = Modifier.align(Alignment.Start)
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    val templates = listOf(
                        Triple("Academic Study Focus", Icons.Default.School, "Designed for rapid assimilation of complex core subjects with alternating practice and coding."),
                        Triple("Deep Work Sprint", Icons.Default.FlashOn, "For creators and engineers requiring high focus morning slots daily with minimal disturbance."),
                        Triple("Weekend Warrior Habit", Icons.Default.Weekend, "Tailored for part-time builders devoting high-intensity blocks on Saturday & Sunday.")
                    )

                    templates.forEach { (title, icon, desc) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0x05FFFFFF))
                                .border(BorderStroke(1.dp, GlassBorder), RoundedCornerShape(10.dp))
                                .clickable { viewModel.generateRoutineSuggestions(title) }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0x0CFFFFFF)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color(0xFFC084FC))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(text = desc, color = TextGray, fontSize = 10.sp, lineHeight = 13.sp)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Icon(imageVector = Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(14.dp), tint = ElectricBlue)
                        }
                    }
                }
            }
        } else {
            // ACTIVE SCHEDULED ITINERARY LIST FOR THE DAY
            Card(
                colors = CardDefaults.cardColors(containerColor = Obsidian),
                border = BorderStroke(1.dp, GlassBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "CHRONOLOGICAL GRID: $selectedDay".uppercase(),
                        color = TextGray,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    if (filteredSlots.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .border(BorderStroke(1.dp, GlassBorder), RoundedCornerShape(10.dp))
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.Schedule,
                                    contentDescription = null,
                                    modifier = Modifier.size(32.dp),
                                    tint = TextGray.copy(alpha = 0.5f)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "Rest or flexible scheduling day",
                                    color = TextGray,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "No fixed execution routines assigned, or tap Add Slot to plan.",
                                    color = TextGray.copy(alpha = 0.7f),
                                    fontSize = 11.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            items(filteredSlots) { slot ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(SpaceBlack)
                                        .border(BorderStroke(1.dp, GlassBorder), RoundedCornerShape(12.dp))
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Custom Left Strip showing theme tint
                                    val paintColor = try { Color(android.graphics.Color.parseColor(slot.colorHex)) } catch (e: Exception) { ElectricBlue }
                                    Box(
                                        modifier = Modifier
                                            .width(4.dp)
                                            .height(38.dp)
                                            .clip(RoundedCornerShape(2.dp))
                                            .background(paintColor)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = slot.activity,
                                            color = Color.White,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.AccessTime,
                                                contentDescription = null,
                                                modifier = Modifier.size(12.dp),
                                                tint = Color(0xFFC084FC)
                                            )
                                            Text(
                                                text = "${slot.startTime} - ${slot.endTime}",
                                                color = Color(0xFFC084FC),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }

                                    IconButton(
                                        onClick = { viewModel.deleteTimetableSlot(slot.id) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete entry",
                                            tint = DangerRed.copy(alpha = 0.8f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Bottom blueprint override options when has slots
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${filteredSlots.size} blocks today • ${timetableSlots.size} weekly active",
                            color = TextGray,
                            fontSize = 11.sp
                        )

                        TextButton(
                            onClick = { viewModel.generateRoutineSuggestions("ClearAll") },
                            colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFC084FC)),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text(text = "Re-initialize Blueprints", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // --- DIALOG MODAL TO APPEND NEW SLOT MANUALLY ---
    if (showAddSlotDialog) {
        AddTimetableSlotDialog(
            defaultDay = selectedDay,
            onDismiss = { showAddSlotDialog = false },
            onConfirm = { day, start, end, task, color ->
                viewModel.addTimetableSlot(day, start, end, task, color)
                showAddSlotDialog = false
            }
        )
    }
}

// --- DIALOG COMPONENT ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTimetableSlotDialog(
    defaultDay: String,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String, String) -> Unit
) {
    var selectedDay by remember { mutableStateOf(defaultDay) }
    var startTime by remember { mutableStateOf("09:00 AM") }
    var endTime by remember { mutableStateOf("10:30 AM") }
    var activityName by remember { mutableStateOf("") }
    
    val premiumColors = listOf(
        Pair("#00F0FF", "Neon Cyan"),
        Pair("#22C55E", "Emerald"),
        Pair("#F59E0B", "Amber"),
        Pair("#C084FC", "Cosmic Grape"),
        Pair("#EF4444", "Sunset Coral")
    )
    var selectedColorHex by remember { mutableStateOf(premiumColors.first().first) }

    var expandedDayDropdown by remember { mutableStateOf(false) }
    val daysList = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Obsidian),
            border = BorderStroke(1.dp, GlassBorder),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                Text(
                    text = "Add Daily Schedule Slot",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Activity Field
                TextField(
                    value = activityName,
                    onValueChange = { activityName = it },
                    label = { Text("Activity Title (e.g., Code Review)", color = TextGray) },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color(0x0CFFFFFF),
                        unfocusedContainerColor = Color(0x0CFFFFFF),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Day Selection Dropdown Button (Material 3 style)
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { expandedDayDropdown = true },
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, GlassBorder),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "Day: $selectedDay", fontSize = 14.sp)
                            Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = null)
                        }
                    }
                    DropdownMenu(
                        expanded = expandedDayDropdown,
                        onDismissRequest = { expandedDayDropdown = false },
                        modifier = Modifier.background(Obsidian).border(BorderStroke(1.dp, GlassBorder))
                    ) {
                        daysList.forEach { dayName ->
                            DropdownMenuItem(
                                text = { Text(text = dayName, color = Color.White) },
                                onClick = {
                                    selectedDay = dayName
                                    expandedDayDropdown = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Start & End Timings inputs with quick helper chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextField(
                        value = startTime,
                        onValueChange = { startTime = it },
                        label = { Text("Start Time", color = TextGray, fontSize = 11.sp) },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color(0x0CFFFFFF),
                            unfocusedContainerColor = Color(0x0CFFFFFF),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.weight(1f)
                    )

                    TextField(
                        value = endTime,
                        onValueChange = { endTime = it },
                        label = { Text("End Time", color = TextGray, fontSize = 11.sp) },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color(0x0CFFFFFF),
                            unfocusedContainerColor = Color(0x0CFFFFFF),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }

                // Quick Timing Shortcuts
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val quickTimes = listOf("08:00 AM", "09:00 AM", "01:00 PM", "04:00 PM")
                    quickTimes.forEach { qt ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0x0BFFFFFF))
                                .clickable {
                                    startTime = qt
                                    // Make end time +1.5h roughly
                                    val isAm = qt.contains("AM")
                                    val num = qt.substringBefore(":").toIntOrNull() ?: 9
                                    val endNum = if (num == 12) 1 else (num + 1)
                                    val minutes = qt.substringAfter(":").substringBefore(" ")
                                    endTime = String.format("%02d:%s %s", endNum, minutes, if (isAm) "AM" else "PM")
                                }
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        ) {
                            Text(text = qt, color = TextGray, fontSize = 9.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Visual Tag Color Picker
                Text(text = "ACCENT COLOR VISUAL TAG", color = TextGray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    premiumColors.forEach { (colorHex, name) ->
                        val colorVal = Color(android.graphics.Color.parseColor(colorHex))
                        val isSelected = selectedColorHex == colorHex
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(colorVal)
                                .border(
                                    BorderStroke(
                                        if (isSelected) 2.dp else 0.dp,
                                        if (isSelected) Color.White else Color.Transparent
                                    ),
                                    CircleShape
                                )
                                .clickable { selectedColorHex = colorHex }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Action Confirm/Dismiss
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(text = "CANCEL", color = TextGray, fontSize = 14.sp)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (activityName.isNotBlank()) {
                                onConfirm(selectedDay, startTime, endTime, activityName, selectedColorHex)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(text = "CONFIRM SLOT", color = Color.Black, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// --- Add Task Dialog Component Room ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var estimatedTime by remember { mutableStateOf("") }
    var selectedDifficulty by remember { mutableStateOf("Medium") }
    var selectedPriority by remember { mutableStateOf("Medium") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Obsidian),
            border = BorderStroke(1.dp, GlassBorder),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                Text(
                    text = "Add Action Task",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))

                TextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Task Title") },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color(0x0CFFFFFF),
                        unfocusedContainerColor = Color(0x0CFFFFFF),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                TextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color(0x0CFFFFFF),
                        unfocusedContainerColor = Color(0x0CFFFFFF),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                TextField(
                    value = estimatedTime,
                    onValueChange = { estimatedTime = it },
                    label = { Text("Estimated Time (e.g., 2 hours)") },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color(0x0CFFFFFF),
                        unfocusedContainerColor = Color(0x0CFFFFFF),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Selectors row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Difficulty Trigger
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Difficulty", color = TextGray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        listOf("Easy", "Medium", "Hard").forEach { opt ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedDifficulty = opt }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = selectedDifficulty == opt, onClick = { selectedDifficulty = opt })
                                Text(text = opt, color = Color.White, fontSize = 12.sp)
                            }
                        }
                    }

                    // Priority Trigger
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Priority", color = TextGray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        listOf("Low", "Medium", "High").forEach { opt ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedPriority = opt }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = selectedPriority == opt, onClick = { selectedPriority = opt })
                                Text(text = opt, color = Color.White, fontSize = 12.sp)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(text = "Cancel", color = TextGray)
                    }

                    Button(
                        onClick = {
                            if (title.isNotEmpty()) {
                                onConfirm(title, description, estimatedTime.ifEmpty { "N/A" }, selectedDifficulty, selectedPriority)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = Color.Black),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(text = "Append", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// --- Task Helper Color Resolvers ---

fun getTaskPriorityColor(p: String): Color {
    return when (p) {
        "High" -> DangerRed
        "Medium" -> WarningGold
        else -> ElectricBlue
    }
}

fun getTaskBorderColor(p: String): Color {
    return when (p) {
        "High" -> DangerRed
        "Medium" -> WarningGold
        else -> ElectricBlue
    }
}

fun getTaskMutedTagBackground(p: String): Color {
    return when (p) {
        "High" -> Color(0x26EF4444)
        "Medium" -> Color(0x26F59E0B)
        else -> Color(0x264F8CFF)
    }
}

// --- Recommendation Visual Helpers ---

fun getRecommendationColor(t: String): Color {
    return when (t) {
        "Warning" -> WarningGold
        "Optimization" -> ElectricBlue
        else -> SuccessGreen
    }
}

fun getRecBorderColor(t: String): Color {
    return when (t) {
        "Warning" -> Color(0x33F59E0B)
        "Optimization" -> Color(0x334F8CFF)
        else -> Color(0x3322C55E)
    }
}

fun getRecommendationIcon(t: String): ImageVector {
    return when (t) {
        "Warning" -> Icons.Default.Warning
        "Optimization" -> Icons.Default.FlashOn
        else -> Icons.Default.TrendingUp
    }
}

// --- Tab: AI Copilot Interactive Mentorship Console ---

@Composable
fun CopilotTab(goal: Goal, viewModel: GoalViewModel) {
    val chatMessagesMap by viewModel.chatMessages.collectAsStateWithLifecycle()
    val isChatLoading by viewModel.isChatLoading.collectAsStateWithLifecycle()
    val useAdvancedModel by viewModel.useAdvancedModel.collectAsStateWithLifecycle()
    val isAutoBugRepairEnabled by viewModel.isAutoBugRepairEnabled.collectAsStateWithLifecycle()
    val healingLogs by viewModel.healingLogs.collectAsStateWithLifecycle()
    val healingCount by viewModel.healingCount.collectAsStateWithLifecycle()
    
    val currentMessages = chatMessagesMap[goal.id] ?: emptyList()
    var userMessageText by remember { mutableStateOf("") }
    val lazyListState = rememberLazyListState()

    // Auto-scroll to lowest item on messages updates
    LaunchedEffect(currentMessages.size, isChatLoading) {
        if (currentMessages.isNotEmpty()) {
            lazyListState.animateScrollToItem(currentMessages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Core Header indicating AI Cortex configuration status
        Card(
            colors = CardDefaults.cardColors(containerColor = Obsidian),
            border = BorderStroke(1.dp, GlassBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(if (useAdvancedModel) Color(0x33A855F7) else Color(0x334F8CFF)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = if (useAdvancedModel) Color(0xFFC084FC) else ElectricBlue,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "GEVIXA ADVISORY ENGINE",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = if (useAdvancedModel) "Advanced Brain (gemini-3.1-pro-preview)" else "Standard Brain (gemini-3.5-flash)",
                            color = if (useAdvancedModel) Color(0xFFC084FC) else TextGray,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                
                // Toggle Advanced Brain dynamic switch inside copilot
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "PRO BRAIN",
                        color = if (useAdvancedModel) Color(0xFFC084FC) else TextGray,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(end = 6.dp)
                    )
                    Switch(
                        checked = useAdvancedModel,
                        onCheckedChange = { viewModel.setUseAdvancedModel(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color(0xFFC084FC),
                            checkedTrackColor = Color(0x4DA855F7),
                            uncheckedThumbColor = TextGray,
                            uncheckedTrackColor = Color(0x1AFFFFFF)
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Gevixa Autonomous Auto-Repair UI Core Panel
        var isDiagnosticsExpanded by remember { mutableStateOf(false) }
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0x12C084FC)),
            border = BorderStroke(1.dp, Color(0x4DC084FC)),
            modifier = Modifier.fillMaxWidth().testTag("auto_repair_banner_card")
        ) {
            Column(
                modifier = Modifier.padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(if (isAutoBugRepairEnabled) Color(0x3322C55E) else Color(0x33EF4444)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isAutoBugRepairEnabled) Icons.Default.Shield else Icons.Default.Cancel,
                                contentDescription = null,
                                tint = if (isAutoBugRepairEnabled) Color(0xFF22C55E) else Color(0xFFEF4444),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "AUTONOMOUS BUG REPAIR ENGINE",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (isAutoBugRepairEnabled) "ONLINE & SHIELD ACTIVE" else "DISABLED",
                                    color = if (isAutoBugRepairEnabled) Color(0xFF22C55E) else Color(0xFFEF4444),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                if (isAutoBugRepairEnabled && healingCount > 0) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(Color(0xFFC084FC).copy(alpha = 0.2f))
                                            .padding(horizontal = 4.dp, vertical = 1.dp)
                                    ) {
                                        Text(
                                            text = "HEALED: $healingCount",
                                            color = Color(0xFFC084FC),
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                    
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { isDiagnosticsExpanded = !isDiagnosticsExpanded },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = if (isDiagnosticsExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = "Toggle logs",
                                tint = TextGray,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Switch(
                            checked = isAutoBugRepairEnabled,
                            onCheckedChange = { viewModel.setAutoBugRepairEnabled(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color(0xFF22C55E),
                                checkedTrackColor = Color(0x3322C55E),
                                uncheckedThumbColor = TextGray,
                                uncheckedTrackColor = Color(0x1AFFFFFF)
                            ),
                            modifier = Modifier.scale(0.8f)
                        )
                    }
                }

                if (isDiagnosticsExpanded) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "DIAGNOSTIC LOG MONITOR:",
                        color = TextGray,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF0F172A))
                            .border(BorderStroke(1.dp, GlassBorder), RoundedCornerShape(6.dp))
                            .padding(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (healingLogs.isEmpty()) {
                            Text(
                                text = "No diagnostic events registered.",
                                color = TextGray,
                                fontSize = 9.sp,
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                            )
                        } else {
                            healingLogs.forEach { log ->
                                Text(
                                    text = log,
                                    color = if (log.contains("Auto-Heal")) Color(0xFFC084FC) else Color(0xFF4CC9F0),
                                    fontSize = 9.sp,
                                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Chat Message display Lazy Column
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0x0AFFFFFF))
                .border(BorderStroke(1.dp, GlassBorder), RoundedCornerShape(12.dp))
                .padding(8.dp)
        ) {
            if (currentMessages.isEmpty()) {
                // Empty chat message context suggestions
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Forum,
                        contentDescription = null,
                        tint = ElectricBlue.copy(alpha = 0.6f),
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Consult Your Action Agent",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Ask Gevixa how to accomplish tasks, request checklists, resource guides, or dynamic execution strategies.",
                        color = TextGray,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    
                    // Direct dynamic trigger chips
                    val suggestions = listOf(
                        "Give me a step-by-step checklist to start",
                        "Optimize my execution roadmap budget",
                        "Explain key risk mitigation bottlenecks"
                    )
                    
                    suggestions.forEach { prompt ->
                        Button(
                            onClick = { viewModel.sendChatMessage(prompt) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0x1F4F8CFF)),
                            border = BorderStroke(1.dp, Color(0x334F8CFF)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = prompt,
                                color = ElectricBlue,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    state = lazyListState,
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(currentMessages) { message ->
                        val isUser = message.sender == "User"
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.85f)
                                    .clip(
                                        RoundedCornerShape(
                                            topStart = 12.dp,
                                            topEnd = 12.dp,
                                            bottomStart = if (isUser) 12.dp else 0.dp,
                                            bottomEnd = if (isUser) 0.dp else 12.dp
                                        )
                                    )
                                    .background(if (isUser) Color(0x1A4F8CFF) else Obsidian)
                                    .border(
                                        BorderStroke(
                                            1.dp,
                                            if (isUser) Color(0x404F8CFF) else GlassBorder
                                        ),
                                        RoundedCornerShape(
                                            topStart = 12.dp,
                                            topEnd = 12.dp,
                                            bottomStart = if (isUser) 12.dp else 0.dp,
                                            bottomEnd = if (isUser) 0.dp else 12.dp
                                        )
                                    )
                                    .padding(12.dp)
                            ) {
                                Column {
                                    Text(
                                        text = if (isUser) "YOU" else "GEVIXA CO-PILOT",
                                        color = if (isUser) ElectricBlue else Color(0xFFC084FC),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = message.text,
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        lineHeight = 16.sp
                                    )
                                }
                            }
                        }
                    }
                    
                    if (isChatLoading) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(8.dp),
                                horizontalArrangement = Arrangement.Start,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = Color(0xFFC084FC)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = "Gevixa is thinking...", color = TextGray, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // TextInput for conversational triggers
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TextField(
                value = userMessageText,
                onValueChange = { userMessageText = it },
                placeholder = { Text("Consult Gevixa about this mission...", fontSize = 12.sp, color = TextGray) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("copilot_chat_input"),
                colors = TextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedContainerColor = Obsidian,
                    unfocusedContainerColor = Obsidian,
                    disabledContainerColor = Obsidian,
                    cursorColor = ElectricBlue,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                shape = RoundedCornerShape(12.dp),
                maxLines = 3
            )

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF0F172A))
                    .border(BorderStroke(1.dp, GlassBorder), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                IconButton(
                    onClick = {
                        if (userMessageText.isNotBlank()) {
                            viewModel.sendChatMessage(userMessageText)
                            userMessageText = ""
                        }
                    },
                    enabled = !isChatLoading
                ) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = "Send message icon",
                        tint = if (userMessageText.isNotBlank() && !isChatLoading) ElectricBlue else TextGray,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
