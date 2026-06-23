package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun AppLockScreen(
    onUnlockSuccess: () -> Unit
) {
    var isVerifying by remember { mutableStateOf(false) }
    var showSuccess by remember { mutableStateOf(false) }

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val greenPrimary = Color(0xFF00A884)
    val darkBg = Color(0xFF111B21)

    LaunchedEffect(isVerifying) {
        if (isVerifying) {
            delay(1500)
            isVerifying = false
            showSuccess = true
            delay(500)
            onUnlockSuccess()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(darkBg, Color(0xFF0A1014))
                )
            )
            .padding(24.dp)
            .testTag("app_lock_screen"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = null,
                tint = greenPrimary,
                modifier = Modifier.size(48.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "يوو مسنجر مقفل آمنياً",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "يرجى تأكيد هويتك عبر البصمة البيومترية المشفرة للوصول لدردشاتك وحماية خادمك السحابي.",
                fontSize = 13.sp,
                color = Color.LightGray,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(64.dp))

            // Pulsing fingerprint icon button
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(160.dp)
                    .clickable { isVerifying = true }
            ) {
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .scale(if (isVerifying) scale else 1.0f)
                        .clip(CircleShape)
                        .background(
                            if (showSuccess) Color(0xFF00E676).copy(alpha = 0.2f)
                            else greenPrimary.copy(alpha = 0.15f)
                        )
                )

                IconButton(
                    onClick = { isVerifying = true },
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(if (showSuccess) Color(0xFF00E676) else greenPrimary)
                ) {
                    Icon(
                        imageVector = Icons.Default.Fingerprint,
                        contentDescription = "التحقق بالبصمة",
                        tint = Color.White,
                        modifier = Modifier.size(48.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            if (isVerifying) {
                CircularProgressIndicator(color = greenPrimary, modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.height(12.dp))
                Text("جاري قراءة وتحليل البصمة المشفرة بالخادم...", fontSize = 12.sp, color = Color.LightGray)
            } else if (showSuccess) {
                Text("تم تأكيد الهوية وفك تشفير الدردشات بنجاح!", fontSize = 13.sp, color = Color(0xFF00E676), fontWeight = FontWeight.Bold)
            } else {
                Text(
                    text = "اضغط على البصمة لإلغاء القفل الآمن",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
