package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.YooViewModel
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacySettingsScreen(
    viewModel: YooViewModel,
    onBackClick: () -> Unit
) {
    val userProfile by viewModel.userProfile.collectAsState()
    val isBackingUp by viewModel.isBackingUp.collectAsState()
    val backupProgress by viewModel.backupProgress.collectAsState()
    val encryptionStatus by viewModel.encryptionStatus.collectAsState()
    val blockedContacts by viewModel.blockedContacts.collectAsState()

    val greenPrimary = Color(0xFF00A884)
    val cardBg = Color(0xFF202C33)

    var readReceiptsEnabled by remember { mutableStateOf(true) }
    var disappearingMessagesEnabled by remember { mutableStateOf(false) }

    // User Profile Editable State variables
    var usernameInput by remember(userProfile) { mutableStateOf(userProfile?.username ?: "") }
    var bioInput by remember(userProfile) { mutableStateOf(userProfile?.bio ?: "") }
    var avatarUrlInput by remember(userProfile) { mutableStateOf(userProfile?.avatarUrl ?: "") }
    var showSaveSuccess by remember { mutableStateOf(false) }

    val presets = listOf(
        "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=150&q=80",
        "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=150&q=80",
        "https://images.unsplash.com/photo-1570295999919-56ceb5ecca61?auto=format&fit=crop&w=150&q=80",
        "https://images.unsplash.com/photo-1438761681033-6461ffad8d80?auto=format&fit=crop&w=150&q=80",
        "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=150&q=80"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("الخصوصية وحماية البيانات السحابية", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1F2C34))
            )
        },
        containerColor = Color(0xFF111B21)
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Welcome Section
            Card(
                colors = CardDefaults.cardColors(containerColor = cardBg),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = greenPrimary, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = "حالة الخصوصية: ممتازة وآمنة",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "جميع بياناتك مشفرة ومحفوظة بمفاتيح خادم غير قابلة للتسريب.",
                            fontSize = 12.sp,
                            color = Color.LightGray
                        )
                    }
                }
            }

            // SECTION 0: Profile Editing Section
            Text(
                text = "الملف الشخصي والحساب",
                color = greenPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = cardBg),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Profile Image Preview with circular container
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF111B21))
                            .border(2.dp, greenPrimary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (avatarUrlInput.isNotBlank()) {
                            AsyncImage(
                                model = avatarUrlInput,
                                contentDescription = "الصورة الشخصية",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "صورة افتراضية",
                                tint = Color.Gray,
                                modifier = Modifier.size(48.dp)
                            )
                        }
                    }

                    // Selection of preset avatars
                    Text(
                        text = "اختر صورة شخصية جاهزة:",
                        color = Color.LightGray,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.align(Alignment.Start)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        presets.forEach { presetUrl ->
                            val isSelected = avatarUrlInput == presetUrl
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .border(
                                        width = if (isSelected) 3.dp else 1.dp,
                                        color = if (isSelected) greenPrimary else Color.Gray,
                                        shape = CircleShape
                                    )
                                    .clickable {
                                        avatarUrlInput = presetUrl
                                    }
                            ) {
                                AsyncImage(
                                    model = presetUrl,
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }
                    }

                    // Avatar URL Input Field
                    OutlinedTextField(
                        value = avatarUrlInput,
                        onValueChange = { avatarUrlInput = it },
                        label = { Text("رابط صورة مخصصة (اختياري)", color = Color.Gray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = greenPrimary,
                            unfocusedBorderColor = Color(0xFF111B21),
                            focusedContainerColor = Color(0xFF111B21),
                            unfocusedContainerColor = Color(0xFF111B21),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_avatar_url_input"),
                        singleLine = true
                    )

                    // Nickname/Name Input
                    OutlinedTextField(
                        value = usernameInput,
                        onValueChange = { usernameInput = it },
                        label = { Text("اسم المستخدم (اللقب)", color = Color.Gray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = greenPrimary,
                            unfocusedBorderColor = Color(0xFF111B21),
                            focusedContainerColor = Color(0xFF111B21),
                            unfocusedContainerColor = Color(0xFF111B21),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_username_input"),
                        singleLine = true
                    )

                    // Short Bio Input
                    OutlinedTextField(
                        value = bioInput,
                        onValueChange = { bioInput = it },
                        label = { Text("النبذة التعريفية القصيرة", color = Color.Gray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = greenPrimary,
                            unfocusedBorderColor = Color(0xFF111B21),
                            focusedContainerColor = Color(0xFF111B21),
                            unfocusedContainerColor = Color(0xFF111B21),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_bio_input"),
                        singleLine = false,
                        maxLines = 3
                    )

                    // Save Button
                    Button(
                        onClick = {
                            viewModel.updateProfile(usernameInput, bioInput, avatarUrlInput)
                            showSaveSuccess = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = greenPrimary),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_save_button")
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("حفظ التغييرات الشخصية", fontWeight = FontWeight.Bold, color = Color.White)
                    }

                    // Success Message
                    AnimatedVisibility(visible = showSaveSuccess) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(greenPrimary.copy(alpha = 0.15f))
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF00E676))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "تم حفظ الملف الشخصي بنجاح!",
                                color = Color(0xFF00E676),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                        LaunchedEffect(showSaveSuccess) {
                            delay(3000)
                            showSaveSuccess = false
                        }
                    }
                }
            }

            // SECTION 1: Cryptocurrency / Server Encryption keys
            Text(
                text = "مفاتيح التشفير وأمان الخادم",
                color = greenPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = cardBg),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = encryptionStatus,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )

                    userProfile?.let { profile ->
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            // Public Key Display
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF111B21))
                                    .padding(8.dp)
                            ) {
                                Text("مفتاح التشفير العام للقرين (E2EE Public Fingerprint):", fontSize = 11.sp, color = Color.Gray)
                                Text(
                                    text = profile.publicKey,
                                    fontSize = 12.sp,
                                    color = Color.LightGray,
                                    fontFamily = FontFamily.Monospace,
                                    maxLines = 1
                                )
                            }

                            // Private Key Display
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF111B21))
                                    .padding(8.dp)
                            ) {
                                Text("مفتاح التشفير الخاص السحابي (E2EE Private Security Key):", fontSize = 11.sp, color = Color.Gray)
                                Text(
                                    text = profile.privateKey.take(16) + "****************",
                                    fontSize = 12.sp,
                                    color = Color.LightGray,
                                    fontFamily = FontFamily.Monospace,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Button(
                        onClick = { viewModel.generateNewEncryptionKeys() },
                        colors = ButtonDefaults.buttonColors(containerColor = greenPrimary),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().testTag("regenerate_keys_button")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("تجديد وتوليد مفاتيح خادم جديدة", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // SECTION 2: Cloud Backup
            Text(
                text = "النسخ الاحتياطي السحابي الآمن",
                color = greenPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = cardBg),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val isAutoBackupEnabled = userProfile?.backupEnabled == true

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("النسخ الاحتياطي السحابي التلقائي", fontWeight = FontWeight.Bold, color = Color.White)
                            userProfile?.let { profile ->
                                val dateStr = if (profile.lastBackupTime > 0L) {
                                    val sdf = SimpleDateFormat("yyyy-MM-dd h:mm a", Locale.getDefault())
                                    sdf.format(Date(profile.lastBackupTime))
                                } else "لا يوجد"
                                Text("آخر نسخة سحابية: $dateStr", fontSize = 12.sp, color = Color.Gray)
                            }
                        }
                        Switch(
                            checked = isAutoBackupEnabled,
                            onCheckedChange = { viewModel.setBackupEnabled(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = greenPrimary,
                                uncheckedThumbColor = Color.Gray,
                                uncheckedTrackColor = Color(0xFF111B21)
                            ),
                            modifier = Modifier.testTag("auto_backup_toggle")
                        )
                    }

                    // Auto backup explanations and visual feedback
                    AnimatedVisibility(visible = isAutoBackupEnabled) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF111B21))
                                .padding(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = greenPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "النسخ السحابي التلقائي واللحظي نشط",
                                    color = greenPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "يقوم يوو الآن بتأمين كافة محادثاتك تلقائياً وبشكل مشفر بمجرد إرسال أو استقبال أي رسائل، لضمان استردادها دائماً وتفادي أي فقدان للمعلومات.",
                                color = Color.LightGray,
                                fontSize = 11.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }

                    AnimatedVisibility(visible = isBackingUp) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            backupProgress?.let { progress ->
                                LinearProgressIndicator(
                                    progress = { progress },
                                    color = greenPrimary,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text(
                                    text = "جاري ضغط وتشفير قاعدة بيانات يوو المحمية... ${(progress * 100).toInt()}%",
                                    fontSize = 11.sp,
                                    color = greenPrimary
                                )
                            }
                        }
                    }

                    Button(
                        onClick = { viewModel.runCloudBackup() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF005C4B)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().testTag("backup_now_button"),
                        enabled = !isBackingUp
                    ) {
                        Icon(Icons.Default.Backup, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("النسخ الاحتياطي السحابي الفوري الآن", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // SECTION 3: App Security & Toggles
            Text(
                text = "خيارات الحماية وقفل التطبيق",
                color = greenPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = cardBg),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(8.dp)
                ) {
                    // Biometric Lock
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("القفل البيومتري الآمن (بصمة الإصبع)", fontWeight = FontWeight.Bold, color = Color.White)
                            Text("يتطلب التحقق بالبصمة قبل فك تشفير وفتح واجهة دردشة يوو.", fontSize = 12.sp, color = Color.Gray)
                        }
                        userProfile?.let { profile ->
                            Switch(
                                checked = profile.biometricLockEnabled,
                                onCheckedChange = { viewModel.setBiometricLock(it) },
                                colors = SwitchDefaults.colors(checkedThumbColor = greenPrimary)
                            )
                        }
                    }

                    HorizontalDivider(color = Color(0xFF111B21), thickness = 0.5.dp)

                    // Read Receipts
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("مؤشرات قراءة الرسائل (الصحين الأزرق)", fontWeight = FontWeight.Bold, color = Color.White)
                            Text("عند تعطيلها، لن تتمكن من رؤية مؤشرات قراءة الآخرين لرسائلك.", fontSize = 12.sp, color = Color.Gray)
                        }
                        Switch(
                            checked = readReceiptsEnabled,
                            onCheckedChange = { readReceiptsEnabled = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = greenPrimary)
                        )
                    }

                    HorizontalDivider(color = Color(0xFF111B21), thickness = 0.5.dp)

                    // Disappearing messages
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("الرسائل ذاتية الاختفاء (محو البيانات)", fontWeight = FontWeight.Bold, color = Color.White)
                            Text("حذف رسائل الدردشة تلقائياً وتطهير الخادم بعد 24 ساعة.", fontSize = 12.sp, color = Color.Gray)
                        }
                        Switch(
                            checked = disappearingMessagesEnabled,
                            onCheckedChange = { disappearingMessagesEnabled = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = greenPrimary)
                        )
                    }
                }
            }

            // SECTION 4: Blocked Contacts List Section
            Text(
                text = "إعدادات الحظر والخصوصية المتقدمة",
                color = greenPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 8.dp)
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = cardBg),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Block, contentDescription = null, tint = Color.Red, modifier = Modifier.size(24.dp))
                        Text("قائمة المستخدمين المحظورين", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 16.sp)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    if (blockedContacts.isEmpty()) {
                        Text(
                            text = "لا توجد جهات اتصال محظورة حالياً.",
                            color = Color.Gray,
                            fontSize = 13.sp
                        )
                    } else {
                        blockedContacts.forEachIndexed { index, contact ->
                            if (index > 0) {
                                HorizontalDivider(color = Color(0xFF111B21), thickness = 0.5.dp, modifier = Modifier.padding(vertical = 8.dp))
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    AsyncImage(
                                        model = contact.avatarUrl,
                                        contentDescription = null,
                                        modifier = Modifier.size(36.dp).clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(contact.name, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                                        Text("محظور", color = Color.Red, fontSize = 11.sp)
                                    }
                                }
                                TextButton(
                                    onClick = { viewModel.updateBlockedStatus(contact.id, false) }
                                ) {
                                    Text("إلغاء الحظر", color = greenPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
