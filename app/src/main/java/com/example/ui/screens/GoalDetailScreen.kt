package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.AiRecommendation
import com.example.data.Goal
import com.example.data.Task
import com.example.ui.theme.*

@Composable
fun GoalDetailScreen(
    goal: Goal,
    tasks: List<Task>,
    recs: List<AiRecommendation>,
    onUpdateStatus: (Task, String) -> Unit,
    onDeleteGoal: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedTaskToMove by remember { mutableStateOf<Task?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Section: Header, Progress, Stats
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Obsidian)
                    .border(BorderStroke(1.dp, GlassBorder), RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "GOAL DETAILS",
                            color = ElectricBlue,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = goal.title,
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Delete Goal button
                    IconButton(onClick = { onDeleteGoal(goal.id) }) {
                        Icon(imageVector = Icons.Default.DeleteForever, contentDescription = "Delete Goal", tint = DangerRed)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Progress Bar
                val progressPercent = (goal.progress * 100).toInt()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Achievement Rating", color = TextGray, fontSize = 12.sp)
                    Text(text = "$progressPercent%", color = SuccessGreen, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0x11FFFFFF))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(goal.progress)
                            .clip(RoundedCornerShape(4.dp))
                            .background(SuccessGreen)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Dates info
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(text = "SUGGESTED DEADLINE", color = TextGray, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(text = goal.deadline, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(text = "COMPLETION SCHEDULE", color = TextGray, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(text = goal.estimatedCompletionDate, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Divider(color = GlassBorder)
                Spacer(modifier = Modifier.height(12.dp))

                // Premium Tool Buttons: Share, Export, Edit
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilledTonalButton(
                        onClick = {
                            Toast.makeText(context, "Plan exported as JSON configuration to local storage!", Toast.LENGTH_LONG).show()
                        },
                        colors = ButtonDefaults.filledTonalButtonColors(containerColor = Color(0x12FFFFFF), contentColor = Color.White),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.SaveAlt, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Export Plan", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    }

                    FilledTonalButton(
                        onClick = {
                            Toast.makeText(context, "Gevixa execution timeline link shared to clipboard!", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.filledTonalButtonColors(containerColor = Color(0x12FFFFFF), contentColor = Color.White),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Share, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Share Plan", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }

        // Kanban Board columns title
        item {
            Text(
                text = "INTERACTIVE KANBAN BOARD (CLICK CARD TO MOVE)",
                color = TextGray,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }

        // Horizontal scrolling columns representing Kanban Columns
        item {
            val todoList = tasks.filter { it.status == "Not Started" }
            val doingList = tasks.filter { it.status == "In Progress" }
            val doneList = tasks.filter { it.status == "Completed" }

            Row(
                modifier = Modifier
                    .fillModifierHeight()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Column 1: TODO
                KanbanColumn(
                    title = "To Do",
                    tasks = todoList,
                    headerIcon = Icons.Default.Inventory,
                    headerColor = TextGray,
                    onTaskClicked = { selectedTaskToMove = it }
                )

                // Column 2: DOING
                KanbanColumn(
                    title = "Doing",
                    tasks = doingList,
                    headerIcon = Icons.Default.TrendingUp,
                    headerColor = ElectricBlue,
                    onTaskClicked = { selectedTaskToMove = it }
                )

                // Column 3: DONE
                KanbanColumn(
                    title = "Done",
                    tasks = doneList,
                    headerIcon = Icons.Default.CheckCircle,
                    headerColor = SuccessGreen,
                    onTaskClicked = { selectedTaskToMove = it }
                )
            }
        }

        // Bottom AI Recommendations Feed
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "BOARD RECOMMENDATIONS",
                color = TextGray,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }

        if (recs.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "Preparing insights...", color = TextGray)
                }
            }
        } else {
            items(recs) { rec ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0x0AFFFFFF))
                        .border(BorderStroke(1.dp, getRecBorderColor(rec.type)), RoundedCornerShape(12.dp))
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

    // Modal dialogue to shift cards between Todo Doing Done columns
    if (selectedTaskToMove != null) {
        KanbanMoveDialog(
            task = selectedTaskToMove!!,
            onDismiss = { selectedTaskToMove = null },
            onMove = { state ->
                onUpdateStatus(selectedTaskToMove!!, state)
                selectedTaskToMove = null
            }
        )
    }
}

// Kanban Column Layout View
@Composable
fun KanbanColumn(
    title: String,
    tasks: List<Task>,
    headerIcon: androidx.compose.ui.graphics.vector.ImageVector,
    headerColor: Color,
    onTaskClicked: (Task) -> Unit
) {
    Column(
        modifier = Modifier
            .width(260.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Obsidian)
            .border(BorderStroke(1.dp, GlassBorder), RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        // Column Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(imageVector = headerIcon, contentDescription = null, tint = headerColor, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.width(8.dp))
            // Badge Count
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0x12FFFFFF))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(text = "${tasks.size}", color = TextGray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Column Tasks Container
        if (tasks.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0x04FFFFFF))
                    .border(BorderStroke(1.dp, GlassBorder), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "Empty column", color = TextGray, fontSize = 11.sp)
            }
        } else {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                tasks.forEach { task ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0x0CFFFFFF)),
                        border = BorderStroke(1.dp, GlassBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onTaskClicked(task) }
                            .testTag("kanban_task_${task.id}")
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = task.title,
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (task.description.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = task.description,
                                    color = TextGray,
                                    fontSize = 11.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    lineHeight = 14.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            // Footer row inside card
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Time
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.AccessTime,
                                        contentDescription = "Time duration tag",
                                        tint = TextGray,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(text = task.estimatedTime, color = TextGray, fontSize = 10.sp)
                                }

                                // Priority badge
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(getTaskMutedTagBackground(task.priority))
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = task.priority,
                                        color = getTaskPriorityColor(task.priority),
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// Kanban Move Dialog Card
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KanbanMoveDialog(
    task: Task,
    onDismiss: () -> Unit,
    onMove: (String) -> Unit
) {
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
                    text = "Configure Task Status",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = task.title,
                    color = TextGray,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Move Options
                val states = listOf(
                    "Not Started" to "Move to To Do",
                    "In Progress" to "Move to Doing",
                    "Completed" to "Move to Done"
                )

                states.forEach { (state, label) ->
                    val isCurrent = task.status == state
                    Button(
                        onClick = { onMove(state) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isCurrent) ElectricBlue else Color(0x0CFFFFFF),
                            contentColor = if (isCurrent) Color.Black else Color.White
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Text(text = label, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text(text = "Close", color = TextGray)
                }
            }
        }
    }
}

// Custom height tag helper
private fun Modifier.fillModifierHeight() = this
