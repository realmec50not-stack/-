package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.Manifest
import android.content.pm.PackageManager
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.Contact
import com.example.data.Message
import com.example.ui.YooViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    viewModel: YooViewModel,
    contactId: String,
    onBackClick: () -> Unit
) {
    var textMessage by remember { mutableStateOf("") }
    var showAttachmentMenu by remember { mutableStateOf(false) }
    var isRecordingVoice by remember { mutableStateOf(false) }
    var voiceTimerSec by remember { mutableIntStateOf(0) }
    var showMenu by remember { mutableStateOf(false) }
    var showDisappearingDialog by remember { mutableStateOf(false) }
    var showContactProfileDialog by remember { mutableStateOf(false) }
    var messageToDelete by remember { mutableStateOf<Message?>(null) }

    val context = LocalContext.current
    val recordAudioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            isRecordingVoice = true
        } else {
            android.widget.Toast.makeText(context, "يرجى منح صلاحية الميكروفون لتسجيل الرسائل الصوتية", android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    val coroutineScope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    // Load contact info from all contacts
    val allContacts by viewModel.allContacts.collectAsState()
    val contact = allContacts.find { it.id == contactId } ?: Contact(contactId, "مستقبل", "", "")

    // Load messages flow
    val messages by viewModel.getMessages(contactId).collectAsState(initial = emptyList())

    // Colors
    val greenPrimary = Color(0xFF00A884)
    val whatsappGreen = Color(0xFF0B141A)
    val senderBubbleBg = Color(0xFF005C4B)
    val receiverBubbleBg = Color(0xFF202C33)

    // Mark messages as read when screen opens or new messages arrive
    LaunchedEffect(messages.size) {
        viewModel.markMessagesAsRead(contactId)
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    // Simulating active voice recording timer
    LaunchedEffect(isRecordingVoice) {
        if (isRecordingVoice) {
            voiceTimerSec = 0
            while (isRecordingVoice) {
                delay(1000)
                voiceTimerSec++
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { showContactProfileDialog = true }
                    ) {
                        AsyncImage(
                            model = contact.avatarUrl,
                            contentDescription = null,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(contact.name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "محادثة مشفرة تماماً طرف لطرف",
                                    tint = Color(0xFF00E676),
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                            Text(
                                text = if (contact.isBot) "مساعد ذكي نشط" else contact.lastSeen,
                                fontSize = 11.sp,
                                color = if (contact.isBot || contact.lastSeen == "نشط الآن") Color(0xFF00E676) else Color.Gray
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "الرجوع للرئيسية",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.placeCall(contactId, false) }) {
                        Icon(Icons.Default.Call, contentDescription = "اتصال صوتي يوو", tint = Color.White)
                    }
                    IconButton(onClick = { viewModel.placeCall(contactId, true) }) {
                        Icon(Icons.Default.Videocam, contentDescription = "مكالمة فيديو يوو", tint = Color.White)
                    }
                    Box {
                        IconButton(onClick = { showMenu = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "خيارات إضافية", tint = Color.White)
                        }
                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false },
                            modifier = Modifier.background(Color(0xFF1F2C34))
                        ) {
                            DropdownMenuItem(
                                text = { Text("الرسائل ذاتية الاختفاء", color = Color.White) },
                                onClick = {
                                    showMenu = false
                                    showDisappearingDialog = true
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.Timer, contentDescription = null, tint = Color(0xFF00A884))
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1F2C34)
                )
            )
        },
        containerColor = Color(0xFF0B141A) // WhatsApp real Chat Wallpaper background color
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Main Message Feed list
            Column(modifier = Modifier.fillMaxSize()) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(top = 16.dp, bottom = 16.dp)
                ) {
                    item {
                        // End-to-end security tag
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF182229))
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "🔒 الرسائل والمكالمات مشفرة تماماً من طرف إلى طرف. لا يمكن لأحد خارج هذه الدردشة، ولا حتى يوو، قراءتها أو الاستماع إليها.",
                                    fontSize = 11.sp,
                                    color = Color(0xFFFFD54F),
                                    textAlign = TextAlign.Center,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }

                    if (contact.disappearingMessagesDurationSec > 0) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFF182229))
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    val durationText = when (contact.disappearingMessagesDurationSec) {
                                        5 -> "5 ثوانٍ"
                                        10 -> "10 ثوانٍ"
                                        30 -> "30 ثانية"
                                        60 -> "دقيقة واحدة"
                                        3600 -> "ساعة واحدة"
                                        86400 -> "24 ساعة"
                                        else -> "${contact.disappearingMessagesDurationSec} ثانية"
                                    }
                                    Text(
                                        text = "⏱️ ميزة الرسائل ذاتية الاختفاء نشطة. ستختفي الرسائل الجديدة من هذه الدردشة تلقائياً بعد $durationText من إرسالها أو استقبالها.",
                                        fontSize = 11.sp,
                                        color = Color(0xFF00E676),
                                        textAlign = TextAlign.Center,
                                        lineHeight = 16.sp
                                    )
                                }
                            }
                        }
                    }

                    items(messages) { message ->
                        ChatBubble(
                            message = message,
                            disappearingDurationSec = contact.disappearingMessagesDurationSec,
                            senderBg = senderBubbleBg,
                            receiverBg = receiverBubbleBg,
                            onLongClick = { messageToDelete = message }
                        )
                    }
                }

                // Quick smart helper buttons for AI bots
                if (contact.isBot && messages.size < 4) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("مرحباً بك!", "كيف تعمل؟", "اكتب لي قصيدة").forEach { suggestion ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color(0xFF202C33))
                                    .clickable {
                                        viewModel.sendMessage(contactId, suggestion)
                                    }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(suggestion, color = greenPrimary, fontSize = 12.sp)
                            }
                        }
                    }
                }

                // Attachment menu overlay
                AnimatedVisibility(
                    visible = showAttachmentMenu,
                    enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
                ) {
                    AttachmentPanel(
                        onSendImage = {
                            viewModel.sendImageAttachment(contactId)
                            showAttachmentMenu = false
                        },
                        onSendDoc = {
                            viewModel.sendMessage(contactId, "📁 مستند مشفر: عقد_العمل.pdf")
                            showAttachmentMenu = false
                        }
                    )
                }

                // Input Bar Section
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isRecordingVoice) {
                        // Custom premium voice recording interface with control deck and animated audio waves
                        val infiniteTransition = rememberInfiniteTransition(label = "audio_wave")
                        val waveScale1 by infiniteTransition.animateFloat(
                            initialValue = 0.3f, targetValue = 1.0f,
                            animationSpec = infiniteRepeatable(animation = tween(350, easing = LinearEasing), repeatMode = RepeatMode.Reverse),
                            label = "wave1"
                        )
                        val waveScale2 by infiniteTransition.animateFloat(
                            initialValue = 0.5f, targetValue = 0.9f,
                            animationSpec = infiniteRepeatable(animation = tween(450, easing = LinearEasing), repeatMode = RepeatMode.Reverse),
                            label = "wave2"
                        )
                        val waveScale3 by infiniteTransition.animateFloat(
                            initialValue = 0.2f, targetValue = 1.0f,
                            animationSpec = infiniteRepeatable(animation = tween(280, easing = LinearEasing), repeatMode = RepeatMode.Reverse),
                            label = "wave3"
                        )
                        val waveScale4 by infiniteTransition.animateFloat(
                            initialValue = 0.4f, targetValue = 0.8f,
                            animationSpec = infiniteRepeatable(animation = tween(500, easing = LinearEasing), repeatMode = RepeatMode.Reverse),
                            label = "wave4"
                        )

                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(25.dp))
                                .background(Color(0xFF1F2C34))
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Cancel/Delete Button
                            IconButton(
                                onClick = {
                                    isRecordingVoice = false
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "إلغاء التسجيل",
                                    tint = Color.Red
                                )
                            }

                            // Timer & Sound Wave indicators
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(Color.Red)
                                )
                                Text(
                                    text = "جاري التسجيل... $voiceTimerSec ث",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(modifier = Modifier.width(8.dp))

                                // Beautiful Animated Sound Wave Bars
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                    modifier = Modifier.height(24.dp)
                                ) {
                                    Box(modifier = Modifier.width(3.dp).fillMaxHeight(waveScale1).clip(RoundedCornerShape(2.dp)).background(greenPrimary))
                                    Box(modifier = Modifier.width(3.dp).fillMaxHeight(waveScale2).clip(RoundedCornerShape(2.dp)).background(greenPrimary))
                                    Box(modifier = Modifier.width(3.dp).fillMaxHeight(waveScale3).clip(RoundedCornerShape(2.dp)).background(greenPrimary))
                                    Box(modifier = Modifier.width(3.dp).fillMaxHeight(waveScale4).clip(RoundedCornerShape(2.dp)).background(greenPrimary))
                                    Box(modifier = Modifier.width(3.dp).fillMaxHeight(waveScale2).clip(RoundedCornerShape(2.dp)).background(greenPrimary))
                                    Box(modifier = Modifier.width(3.dp).fillMaxHeight(waveScale1).clip(RoundedCornerShape(2.dp)).background(greenPrimary))
                                }
                            }

                            // Send Voice Note Button
                            IconButton(
                                onClick = {
                                    isRecordingVoice = false
                                    viewModel.sendVoiceNote(contactId, voiceTimerSec)
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = "إرسال التسجيل",
                                    tint = greenPrimary
                                )
                            }
                        }
                    } else {
                        // Standard Input Bubble
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(25.dp))
                                .background(Color(0xFF1F2C34))
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { showAttachmentMenu = !showAttachmentMenu }) {
                                Icon(
                                    imageVector = Icons.Default.AttachFile,
                                    contentDescription = "مرفقات مشفرة",
                                    tint = Color.LightGray
                                )
                            }

                            TextField(
                                value = textMessage,
                                onValueChange = { textMessage = it },
                                placeholder = { Text("اكتب رسالة...", color = Color.Gray, fontSize = 15.sp) },
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("chat_text_input")
                            )

                            IconButton(onClick = {
                                if (textMessage.isNotEmpty()) {
                                    viewModel.sendMessage(contactId, textMessage)
                                    textMessage = ""
                                } else {
                                    // Request microphone permission first
                                    val hasPermission = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                                    if (hasPermission) {
                                        isRecordingVoice = true
                                    } else {
                                        recordAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                }
                            }) {
                                Icon(
                                    imageVector = if (textMessage.isNotEmpty()) {
                                        Icons.AutoMirrored.Filled.Send
                                    } else {
                                        Icons.Default.Mic
                                    },
                                    contentDescription = "إرسال",
                                    tint = greenPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDisappearingDialog) {
        val options = listOf(
            Pair("معطلة (افتراضي)", 0),
            Pair("5 ثوانٍ (للتحقق السريع)", 5),
            Pair("10 ثوانٍ", 10),
            Pair("30 ثانية", 30),
            Pair("دقيقة واحدة", 60),
            Pair("ساعة واحدة", 3600),
            Pair("24 ساعة", 86400)
        )
        AlertDialog(
            onDismissRequest = { showDisappearingDialog = false },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Timer, contentDescription = null, tint = greenPrimary)
                    Text(
                        text = "الرسائل ذاتية الاختفاء",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "اختر بعد أي مدة زمنية تختفي رسائل هذه المحادثة تلقائياً لجميع الأطراف بعد إرسالها أو استقبالها.",
                        fontSize = 13.sp,
                        color = Color.LightGray
                    )
                    options.forEach { (label, duration) ->
                        val isSelected = contact.disappearingMessagesDurationSec == duration
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) Color(0xFF1F2C34) else Color.Transparent)
                                .clickable {
                                    viewModel.updateDisappearingMessagesDuration(contactId, duration)
                                    showDisappearingDialog = false
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = label,
                                fontSize = 14.sp,
                                color = if (isSelected) Color.White else Color.LightGray,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                            RadioButton(
                                selected = isSelected,
                                onClick = {
                                    viewModel.updateDisappearingMessagesDuration(contactId, duration)
                                    showDisappearingDialog = false
                                },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = greenPrimary,
                                    unselectedColor = Color.Gray
                                )
                            )
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showDisappearingDialog = false }) {
                    Text("إلغاء", color = greenPrimary, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = Color(0xFF111B21),
            shape = RoundedCornerShape(16.dp)
        )
    }

    if (messageToDelete != null) {
        AlertDialog(
            onDismissRequest = { messageToDelete = null },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null, tint = Color.Red)
                    Text("حذف الرسالة؟", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Text(
                    "هل أنت متأكد من رغبتك في حذف هذه الرسالة؟ سيتم مسحها بشكل نهائي من جهازك.",
                    color = Color.LightGray,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        messageToDelete?.let { viewModel.deleteMessage(it.id) }
                        messageToDelete = null
                    }
                ) {
                    Text("حذف", color = Color.Red, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { messageToDelete = null }) {
                    Text("إلغاء", color = greenPrimary, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = Color(0xFF111B21),
            shape = RoundedCornerShape(16.dp)
        )
    }

    if (showContactProfileDialog) {
        AlertDialog(
            onDismissRequest = { showContactProfileDialog = false },
            title = {
                Text("الملف الشخصي لجهة الاتصال", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    AsyncImage(
                        model = contact.avatarUrl,
                        contentDescription = null,
                        modifier = Modifier
                            .size(100.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = contact.name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (contact.isBot) "مساعد ذكي يوو" else contact.bio,
                            fontSize = 13.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                    }

                    HorizontalDivider(color = Color(0xFF1F2C34), thickness = 0.5.dp)

                    // Contact Details Info
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Default.Phone, contentDescription = null, tint = greenPrimary, modifier = Modifier.size(20.dp))
                            Column {
                                Text("رقم الهاتف / المعرّف", fontSize = 11.sp, color = Color.Gray)
                                Text(contact.id, fontSize = 14.sp, color = Color.White)
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Default.Shield, contentDescription = null, tint = Color(0xFFFFD54F), modifier = Modifier.size(20.dp))
                            Column {
                                Text("تشفير المحادثة", fontSize = 11.sp, color = Color.Gray)
                                Text("مؤمّنة تماماً بالتشفير الكمي E2EE", fontSize = 13.sp, color = Color(0xFFFFD54F))
                            }
                        }
                    }

                    HorizontalDivider(color = Color(0xFF1F2C34), thickness = 0.5.dp)

                    // Block/Unblock action button
                    val isBlocked = contact.isBlocked
                    Button(
                        onClick = {
                            viewModel.updateBlockedStatus(contact.id, !isBlocked)
                            showContactProfileDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isBlocked) Color(0xFF1F2C34) else Color(0xFFE53935)
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(
                            imageVector = if (isBlocked) Icons.Default.LockOpen else Icons.Default.Block,
                            contentDescription = null,
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isBlocked) "إلغاء حظر جهة الاتصال" else "حظر جهة الاتصال",
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showContactProfileDialog = false }) {
                    Text("إغلاق", color = greenPrimary, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = Color(0xFF111B21),
            shape = RoundedCornerShape(16.dp)
        )
    }
}

@Composable
fun ChatBubble(
    message: Message,
    disappearingDurationSec: Int,
    senderBg: Color,
    receiverBg: Color,
    onLongClick: () -> Unit
) {
    var remainingTime by remember(message.id, disappearingDurationSec) {
        val elapsed = (System.currentTimeMillis() - message.timestamp) / 1000L
        mutableStateOf((disappearingDurationSec - elapsed).coerceAtLeast(0L))
    }

    LaunchedEffect(key1 = message.id, key2 = disappearingDurationSec, key3 = remainingTime) {
        if (disappearingDurationSec > 0 && remainingTime > 0) {
            delay(1000)
            val elapsed = (System.currentTimeMillis() - message.timestamp) / 1000L
            remainingTime = (disappearingDurationSec - elapsed).coerceAtLeast(0L)
        }
    }
    val alignEnd = message.isFromMe
    val bubbleShape = if (alignEnd) {
        RoundedCornerShape(12.dp, 0.dp, 12.dp, 12.dp)
    } else {
        RoundedCornerShape(0.dp, 12.dp, 12.dp, 12.dp)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        contentAlignment = if (alignEnd) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = if (alignEnd) senderBg else receiverBg
            ),
            shape = bubbleShape,
            modifier = Modifier
                .widthIn(max = 280.dp)
                .pointerInput(message.id) {
                    detectTapGestures(
                        onLongPress = { onLongClick() }
                    )
                }
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                // Check if message is special content
                when (message.type) {
                    "audio" -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .height(4.dp)
                                    .width(120.dp)
                                    .background(Color.Gray.copy(alpha = 0.5f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .height(4.dp)
                                        .width(50.dp)
                                        .background(Color.White)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(message.content, fontSize = 12.sp, color = Color.White)
                        }
                    }
                    "image" -> {
                        Column {
                            Box(
                                modifier = Modifier
                                    .size(200.dp, 150.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.Gray)
                            ) {
                                // Real asset loading or placeholder with standard painting
                                Icon(
                                    Icons.Default.Image,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .align(Alignment.Center)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(message.content, fontSize = 14.sp, color = Color.White)
                        }
                    }
                    else -> {
                        Text(
                            text = message.content,
                            fontSize = 15.sp,
                            color = Color.White,
                            lineHeight = 20.sp,
                            textAlign = TextAlign.Right
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    if (disappearingDurationSec > 0) {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = "يختفي بعد قليل",
                            tint = Color(0xFFFFD54F),
                            modifier = Modifier.size(10.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "${remainingTime}ث",
                            fontSize = 9.sp,
                            color = Color(0xFFFFD54F),
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "تشفير طرف لآخر نشط",
                        tint = Color(0xFF00E676),
                        modifier = Modifier.size(10.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    val sdf = SimpleDateFormat("h:mm a", Locale.getDefault())
                    Text(
                        text = sdf.format(Date(message.timestamp)),
                        fontSize = 10.sp,
                        color = Color.LightGray
                    )
                    if (message.isFromMe) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.DoneAll,
                            contentDescription = "تمت القراءة",
                            tint = if (message.isRead) Color(0xFF34B7F1) else Color.LightGray,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AttachmentPanel(
    onSendImage: () -> Unit,
    onSendDoc: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1F2C34)),
        shape = RoundedCornerShape(16.dp, 16.dp, 0.dp, 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable { onSendImage() }
            ) {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE91E63)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Image, contentDescription = "معرض الصور", tint = Color.White)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text("المعرض", color = Color.White, fontSize = 12.sp)
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable { onSendDoc() }
            ) {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF9C27B0)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.InsertDriveFile, contentDescription = "مستند مشفر", tint = Color.White)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text("مستند", color = Color.White, fontSize = 12.sp)
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable { onSendDoc() }
            ) {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF009688)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.LocationOn, contentDescription = "الموقع", tint = Color.White)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text("الموقع", color = Color.White, fontSize = 12.sp)
            }
        }
    }
}
