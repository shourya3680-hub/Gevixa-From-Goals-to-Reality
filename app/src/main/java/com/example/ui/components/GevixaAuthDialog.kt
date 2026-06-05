package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.GoalViewModel
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GevixaAuthDialog(
    viewModel: GoalViewModel,
    onDismiss: () -> Unit
) {
    val userEmail by viewModel.userEmail.collectAsState()
    val userDisplayName by viewModel.userDisplayName.collectAsState()
    val isSynced by viewModel.isCloudSynced.collectAsState()
    val isSyncLoading by viewModel.isSyncLoading.collectAsState()

    var isRegisterMode by remember { mutableStateOf(false) }
    var emailInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var nameInput by remember { mutableStateOf("") }
    var errorLabel by remember { mutableStateOf<String?>(null) }
    var successLabel by remember { mutableStateOf<String?>(null) }
    var showPassword by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = { if (!isSyncLoading) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Obsidian),
            border = BorderStroke(1.dp, GlassBorder),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .widthIn(max = 440.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CloudQueue,
                            contentDescription = null,
                            tint = ElectricBlue,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "GEVIXA CLOUD SYNC",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        enabled = !isSyncLoading,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close dialog",
                            tint = TextGray,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (userEmail != null) {
                    // --- LOGGED IN CONTROLS & BACKUP PANEL ---
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(Color(0x1F22C55E)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = null,
                                tint = SuccessGreen,
                                modifier = Modifier.size(40.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = userDisplayName ?: "Noble Commander",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = userEmail!!,
                            color = TextGray,
                            fontSize = 13.sp
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        // Cloud status card
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0x0CFFFFFF))
                                .border(BorderStroke(1.dp, GlassBorder), RoundedCornerShape(12.dp))
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isSynced) Icons.Default.CloudDone else Icons.Default.SyncProblem,
                                contentDescription = null,
                                tint = if (isSynced) SuccessGreen else WarningGold,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isSynced) "Account is fully backed up" else "Local changes pending backup",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isSynced) "Data is safe on Gevixa nodes" else "Click backup to secure your roadmaps",
                                    color = TextGray,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        if (isSyncLoading) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                            ) {
                                CircularProgressIndicator(color = ElectricBlue, modifier = Modifier.size(28.dp))
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Synchronizing with cloud node...",
                                    color = ElectricBlue,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        } else {
                            // Sync buttons
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { viewModel.backupMissionsToCloud() },
                                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = Color.Black),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(imageVector = Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Backup Now", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }

                                FilledTonalButton(
                                    onClick = { viewModel.restoreMissionsFromCloudBackup() },
                                    colors = ButtonDefaults.filledTonalButtonColors(containerColor = Color(0x14FFFFFF), contentColor = Color.White),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(imageVector = Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Restore Backup", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                        Divider(color = GlassBorder)
                        Spacer(modifier = Modifier.height(12.dp))

                        // Logout trigger
                        OutlinedButton(
                            onClick = { 
                                viewModel.logoutUser() 
                                onDismiss()
                            },
                            border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.5f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRed),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(imageVector = Icons.Default.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Logout Session", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    // --- LOGIN / REGISTER FORM ---
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = if (isRegisterMode) "Create Gevixa Account" else "Welcome Back",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isRegisterMode) 
                                "Secure your tactical achievements with instant cloud restorations." 
                            else 
                                "Log in to retrieve or resume cloud-saved missions.",
                            color = TextGray,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
                        )

                        // Error indicators
                        if (errorLabel != null) {
                            Text(
                                text = errorLabel!!,
                                color = DangerRed,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0x1AEF4444))
                                    .padding(10.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        if (successLabel != null) {
                            Text(
                                text = successLabel!!,
                                color = SuccessGreen,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0x1A22C55E))
                                    .padding(10.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        // Input fields
                        if (isRegisterMode) {
                            Text(text = "DISPLAY NAME", color = TextGray, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            TextField(
                                value = nameInput,
                                onValueChange = { nameInput = it; errorLabel = null },
                                placeholder = { Text("Noble Commander", color = Color(0x40FFFFFF)) },
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color(0x0CFFFFFF),
                                    unfocusedContainerColor = Color(0x0CFFFFFF),
                                    focusedIndicatorColor = ElectricBlue,
                                    unfocusedIndicatorColor = Color.Transparent,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth().testTag("auth_name_field"),
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        Text(text = "EMAIL ADDRESS", color = TextGray, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        TextField(
                            value = emailInput,
                            onValueChange = { emailInput = it; errorLabel = null },
                            placeholder = { Text("commander@domain.com", color = Color(0x40FFFFFF)) },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color(0x0CFFFFFF),
                                unfocusedContainerColor = Color(0x0CFFFFFF),
                                focusedIndicatorColor = ElectricBlue,
                                unfocusedIndicatorColor = Color.Transparent,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().testTag("auth_email_field"),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Text(text = "MASTER SECURITY PASSWORD", color = TextGray, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        TextField(
                            value = passwordInput,
                            onValueChange = { passwordInput = it; errorLabel = null },
                            placeholder = { Text("••••••••", color = Color(0x40FFFFFF)) },
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { showPassword = !showPassword }) {
                                    Icon(
                                        imageVector = if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = "Toggle password visibility",
                                        tint = TextGray
                                    )
                                }
                            },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color(0x0CFFFFFF),
                                unfocusedContainerColor = Color(0x0CFFFFFF),
                                focusedIndicatorColor = ElectricBlue,
                                unfocusedIndicatorColor = Color.Transparent,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().testTag("auth_password_field"),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        // Submit Button
                        Button(
                            onClick = {
                                errorLabel = null
                                successLabel = null
                                if (isRegisterMode) {
                                    val err = viewModel.registerAndLogin(emailInput, nameInput, passwordInput)
                                    if (err != null) {
                                        errorLabel = err
                                    } else {
                                        successLabel = "Registration Successful! Logged in as $nameInput."
                                        // Auto backup current missions to preserve local data automatically for the user
                                        viewModel.backupMissionsToCloud()
                                        onDismiss()
                                    }
                                } else {
                                    val err = viewModel.loginUser(emailInput, passwordInput)
                                    if (err != null) {
                                        errorLabel = err
                                    } else {
                                        successLabel = "Successful Log in!"
                                        onDismiss()
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = Color.Black),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("auth_submit_button")
                        ) {
                            Text(
                                text = if (isRegisterMode) "Register Account" else "Authenticate Sessions",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Switch mode layout links
                        Text(
                            text = if (isRegisterMode) "Already have an account? Log in" else "Need an account? Sign up here",
                            color = ElectricBlue,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    isRegisterMode = !isRegisterMode
                                    errorLabel = null
                                    successLabel = null
                                }
                                .padding(6.dp)
                        )
                    }
                }
            }
        }
    }
}
