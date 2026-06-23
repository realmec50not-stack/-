package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.screens.*

const val ROUTE_HOME = "home"
const val ROUTE_CHAT = "chat"
const val ROUTE_SETTINGS = "settings"

@Composable
fun YooApp(
    viewModel: YooViewModel = viewModel()
) {
    val userProfile by viewModel.userProfile.collectAsState()
    val isAppLocked by viewModel.isAppLocked.collectAsState()
    val activeCall by viewModel.activeCall.collectAsState()
    val autoBackupStatus by viewModel.autoBackupStatus.collectAsState()

    val navController = rememberNavController()

    // Determine current visual state
    if (userProfile == null || !userProfile!!.isRegistered) {
        // Step 1: Authentication / Phone Registration
        AuthScreen(
            onRegisterSuccess = { phone, username, bio ->
                viewModel.register(phone, username, bio)
            }
        )
    } else if (isAppLocked) {
        // Step 2: Security App Lock if active
        AppLockScreen(
            onUnlockSuccess = {
                viewModel.unlockApp()
            }
        )
    } else {
        // Step 3: Fully Functional NavHost
        NavHost(
            navController = navController,
            startDestination = ROUTE_HOME,
            modifier = Modifier.fillMaxSize()
        ) {
            composable(ROUTE_HOME) {
                HomeScreen(
                    viewModel = viewModel,
                    onChatClick = { contactId ->
                        navController.navigate("$ROUTE_CHAT/$contactId")
                    },
                    onSettingsClick = {
                        navController.navigate(ROUTE_SETTINGS)
                    }
                )
            }

            composable(
                route = "$ROUTE_CHAT/{contactId}",
                arguments = listOf(navArgument("contactId") { type = NavType.StringType })
            ) { backStackEntry ->
                val contactId = backStackEntry.arguments?.getString("contactId") ?: ""
                ChatScreen(
                    viewModel = viewModel,
                    contactId = contactId,
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }

            composable(ROUTE_SETTINGS) {
                PrivacySettingsScreen(
                    viewModel = viewModel,
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }

    // Overlaying Calling Screen on top of everything if a call is active!
    activeCall?.let { callState ->
        AnimatedVisibility(
            visible = true,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            CallScreen(
                callState = callState,
                onAnswerClick = {
                    viewModel.answerCall()
                },
                onEndClick = {
                    viewModel.endCall()
                }
            )
        }
    }

    // Global floating notification banner for automatic cloud backup activity
    autoBackupStatus?.let { statusText ->
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.BottomCenter
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF005C4B)),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                modifier = Modifier
                    .padding(bottom = 56.dp, start = 16.dp, end = 16.dp)
                    .fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (statusText.contains("جاري")) Icons.Default.Sync else Icons.Default.Cloud,
                        contentDescription = "حالة النسخ الاحتياطي السحابي التلقائي",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = statusText,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
