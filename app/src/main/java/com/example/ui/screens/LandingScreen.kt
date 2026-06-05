package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.GoalViewModel
import com.example.ui.theme.*
import com.example.R
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale

@OptIn(ExperimentalAnimationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun LandingScreen(
    viewModel: GoalViewModel,
    modifier: Modifier = Modifier
) {
    val userInput by viewModel.userGoalInput.collectAsState()
    val exampleIndex by viewModel.rotatingExampleIndex.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMsg by viewModel.errorMessage.collectAsState()
    val allGoals by viewModel.allGoals.collectAsState()
    val showAuthDialog by viewModel.showAuthDialog.collectAsState()

    val currentPlaceholder = viewModel.rotatingExamples[exampleIndex]
    val focusManager = LocalFocusManager.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SpaceBlack)
            .padding(24.dp)
            .navigationBarsPadding()
            .statusBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        // Futuristic background grid simulation
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
        ) {
            // FlowPilot Logo & Sync Badge Row
            val userEmail by viewModel.userEmail.collectAsState()
            val userDisplayName by viewModel.userDisplayName.collectAsState()

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // FlowPilot Logo Visual Badge
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0x0DFFFFFF))
                        .border(BorderStroke(1.dp, GlassBorder), RoundedCornerShape(24.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_gevixa_logo),
                        contentDescription = "Gevixa Logo Badge",
                        modifier = Modifier.size(16.dp).clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "GEVIXA ENGINE",
                        color = ElectricBlue,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }

                // Authentic Sync/Identity badge
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .clip(RoundedCornerShape(24.dp))
                        .background(if (userEmail != null) Color(0x26C084FC) else Color(0x14FFFFFF))
                        .border(
                            BorderStroke(
                                1.dp,
                                if (userEmail != null) Color(0xFFC084FC).copy(alpha = 0.5f) else GlassBorder
                            ),
                            RoundedCornerShape(24.dp)
                        )
                        .clickable { viewModel.setShowAuthDialog(true) }
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = if (userEmail != null) Icons.Default.CloudQueue else Icons.Default.AccountCircle,
                        contentDescription = null,
                        tint = if (userEmail != null) Color(0xFFC084FC) else TextGray,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (userEmail != null) (userDisplayName ?: "PROFILE").uppercase() else "SYNC",
                        color = if (userEmail != null) Color.White else TextGray,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Box(
                modifier = Modifier
                    .size(90.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0x0CFFFFFF))
                    .border(BorderStroke(1.5.dp, GlassBorder), RoundedCornerShape(24.dp))
                    .padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_gevixa_logo),
                    contentDescription = "Gevixa Logo",
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(20.dp)),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Large Hero Header
            Text(
                text = "What do you want\nto achieve?",
                color = Color.White,
                fontSize = 38.sp,
                lineHeight = 44.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Convert any ambitious goal into an automated tactical execution plan, timeline schedules, budget estimators, and task status cards.",
                color = TextGray,
                fontSize = 15.sp,
                lineHeight = 22.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp)
            )

            if (userEmail == null) {
                Spacer(modifier = Modifier.height(20.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0x1F22C55E))
                        .border(
                            BorderStroke(1.dp, Color(0xFFC084FC).copy(alpha = 0.4f)),
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { viewModel.setShowAuthDialog(true) }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CloudQueue,
                        contentDescription = "Cloud backup reminder icon",
                        tint = Color(0xFFC084FC),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Sign in or register your account to keep your roadmaps automatically synchronized and protected against app re-installation.",
                        color = Color.White,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = "Go to Auth",
                        tint = Color(0xFFC084FC),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Elegant centered large input panel simulating Notion or Linear styling
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayerAlpha()
                    .shadow(elevation = 16.dp, shape = RoundedCornerShape(16.dp), ambientColor = ElectricBlue, spotColor = SpaceBlack)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Obsidian)
                    .border(BorderStroke(1.dp, GlassBorder), RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = TextGray,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))

                        // Modern unstyled text field with animated placeholder
                        TextField(
                            value = userInput,
                            onValueChange = { viewModel.updateGoalInput(it) },
                            placeholder = {
                                AnimatedContent(
                                    targetState = currentPlaceholder,
                                    transitionSpec = {
                                        (fadeIn(animationSpec = spring(stiffness = Spring.StiffnessLow)) + slideInVertically { it / 2 }) togetherWith
                                                (fadeOut(animationSpec = spring(stiffness = Spring.StiffnessLow)) + slideOutVertically { -it / 2 })
                                    },
                                    label = "PlaceholderAnimation"
                                ) { text ->
                                    Text(
                                        text = text,
                                        color = Color(0x66FFFFFF),
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Normal,
                                        maxLines = 1
                                    )
                                }
                            },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                disabledContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = {
                                focusManager.clearFocus()
                                if (!isLoading) viewModel.generateNewPlan(userInput)
                            }),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .testTag("goal_input_field"),
                            textStyle = LocalTextStyle.current.copy(fontSize = 16.sp, color = Color.White)
                        )
                    }

                    // Rotating suggestion pills beneath search to fill text beautifully
                    Spacer(modifier = Modifier.height(12.dp))
                    Divider(color = Color(0x1FEEEEEE), thickness = 1.dp)
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Suggestion:",
                            color = Color(0x8CFFFFFF),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0x0BFFFFFF))
                                .clickable {
                                    viewModel.selectRotatingExampleAsInput()
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = currentPlaceholder,
                                color = ElectricBlue,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Dynamic Pro Brain selection switch on landing
            val useAdvancedModel by viewModel.useAdvancedModel.collectAsState()
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Obsidian)
                    .border(BorderStroke(1.dp, if (useAdvancedModel) Color(0xFFC084FC).copy(alpha = 0.4f) else GlassBorder), RoundedCornerShape(12.dp))
                    .clickable { viewModel.setUseAdvancedModel(!useAdvancedModel) }
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (useAdvancedModel) Color(0x26A855F7) else Color(0x1F4F8CFF)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = if (useAdvancedModel) Color(0xFFC084FC) else ElectricBlue,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "GEVIXA PRO ADVISORY CORE",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = if (useAdvancedModel) "Armed with gemini-3.1-pro-preview" else "Activate 10x smarter reasoning core",
                            color = if (useAdvancedModel) Color(0xFFC084FC) else TextGray,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                Switch(
                    checked = useAdvancedModel,
                    onCheckedChange = { viewModel.setUseAdvancedModel(it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color(0xFFC084FC),
                        checkedTrackColor = Color(0x4DA855F7),
                        uncheckedThumbColor = TextGray,
                        uncheckedTrackColor = Color(0x1AFFFFFF)
                    ),
                    modifier = Modifier.scale(0.85f)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Generate Dynamic Plan
                Button(
                    onClick = {
                        focusManager.clearFocus()
                        viewModel.generateNewPlan(userInput.ifBlank { currentPlaceholder })
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricBlue,
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("generate_plan_button"),
                    enabled = !isLoading
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            color = Color.Black,
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "Generate Plan",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Default.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                // Quick picker for rotating example
                FilledTonalButton(
                    onClick = {
                        viewModel.selectRotatingExampleAsInput()
                    },
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = Color(0x14FFFFFF),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("see_examples_button"),
                    enabled = !isLoading
                ) {
                    Text(
                        text = "See Examples",
                        fontWeight = FontWeight.Medium,
                        fontSize = 15.sp
                    )
                }
            }

            // Error Message HUD
            if (errorMsg != null) {
                Spacer(modifier = Modifier.height(18.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0x1AEF4444))
                        .border(BorderStroke(1.dp, DangerRed), RoundedCornerShape(12.dp))
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Error icon",
                        tint = DangerRed,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = errorMsg!!,
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "Dismiss",
                        color = TextGray,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable { viewModel.clearErrorMessage() }
                            .padding(4.dp)
                    )
                }
            }

            // Recent Goals shortcut list (if there are goals)
            if (allGoals.isNotEmpty()) {
                Spacer(modifier = Modifier.height(44.dp))
                Divider(color = GlassBorder, thickness = 1.dp)
                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "RESUME ONGOING MISSIONS",
                    color = TextGray,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.align(Alignment.Start)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    allGoals.take(3).forEach { goal ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Obsidian)
                                .border(BorderStroke(1.dp, GlassBorder), RoundedCornerShape(12.dp))
                                .clickable {
                                    viewModel.selectGoal(goal.id)
                                }
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = goal.title,
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = goal.description,
                                    color = TextGray,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            // Progress pill
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0x1F22C55E))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "${(goal.progress * 100).toInt()}% Done",
                                    color = SuccessGreen,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        if (showAuthDialog) {
            com.example.ui.components.GevixaAuthDialog(
                viewModel = viewModel,
                onDismiss = { viewModel.setShowAuthDialog(false) }
            )
        }
    }
}

// Helper Modifier to make background animations smoother
private fun Modifier.graphicsLayerAlpha() = this
