package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.CallLog
import com.example.data.Contact
import com.example.data.Message
import com.example.ui.YooViewModel
import kotlinx.coroutines.flow.firstOrNull
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: YooViewModel,
    onChatClick: (contactId: String) -> Unit,
    onSettingsClick: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Chats, 1: Status, 2: Calls, 3: Friends
    var showAddFriendDialog by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var searchResultContact by remember { mutableStateOf<Contact?>(null) }
    var isSearching by remember { mutableStateOf(false) }
    var searchError by remember { mutableStateOf(false) }

    val friends by viewModel.friends.collectAsState()
    val allContacts by viewModel.allContacts.collectAsState()
    val callLogs by viewModel.callLogs.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()

    // Colors
    val greenPrimary = Color(0xFF00A884)
    val darkBg = Color(0xFF111B21)
    val cardBg = Color(0xFF202C33)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (userProfile?.avatarUrl?.isNotBlank() == true) {
                                AsyncImage(
                                    model = userProfile?.avatarUrl,
                                    contentDescription = "الملف الشخصي",
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .border(1.5.dp, greenPrimary, CircleShape)
                                        .clickable { onSettingsClick() }
                                        .testTag("home_user_avatar"),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.AccountCircle,
                                    contentDescription = "الملف الشخصي",
                                    tint = greenPrimary,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .clickable { onSettingsClick() }
                                        .testTag("home_user_avatar_placeholder")
                                )
                            }
                            Column {
                                Text(
                                    text = "يوو مسنجر",
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontSize = 18.sp
                                )
                                userProfile?.let {
                                    Text(
                                        text = it.username,
                                        color = Color.LightGray,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Normal
                                    )
                                }
                            }
                        }
                        IconButton(
                            onClick = onSettingsClick,
                            modifier = Modifier.testTag("home_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "الإعدادات والخصوصية",
                                tint = greenPrimary
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1F2C34)
                )
            )
        },
        bottomBar = {
            // High-fidelity bottom navigation
            NavigationBar(
                containerColor = Color(0xFF1F2C34),
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Chat, contentDescription = "الدردشات") },
                    label = { Text("الدردشات", fontSize = 12.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = Color.White,
                        indicatorColor = greenPrimary,
                        unselectedIconColor = Color.LightGray,
                        unselectedTextColor = Color.LightGray
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.PhotoCamera, contentDescription = "الحالة") },
                    label = { Text("الحالة", fontSize = 12.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = Color.White,
                        indicatorColor = greenPrimary,
                        unselectedIconColor = Color.LightGray,
                        unselectedTextColor = Color.LightGray
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Call, contentDescription = "المكالمات") },
                    label = { Text("المكالمات", fontSize = 12.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = Color.White,
                        indicatorColor = greenPrimary,
                        unselectedIconColor = Color.LightGray,
                        unselectedTextColor = Color.LightGray
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.People, contentDescription = "الأصدقاء") },
                    label = { Text("الأصدقاء", fontSize = 12.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = Color.White,
                        indicatorColor = greenPrimary,
                        unselectedIconColor = Color.LightGray,
                        unselectedTextColor = Color.LightGray
                    )
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddFriendDialog = true },
                containerColor = greenPrimary,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.testTag("fab_add_friend")
            ) {
                Icon(
                    imageVector = if (selectedTab == 2) Icons.Default.Call else Icons.Default.PersonAdd,
                    contentDescription = "إضافة"
                )
            }
        },
        containerColor = darkBg
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(darkBg)
        ) {
            when (selectedTab) {
                0 -> ChatsTab(viewModel = viewModel, friends = friends, onChatClick = onChatClick)
                1 -> StatusTab()
                2 -> CallsTab(viewModel = viewModel, callLogs = callLogs, allContacts = allContacts)
                3 -> FriendsTab(viewModel = viewModel, friends = friends, onChatClick = onChatClick)
            }
        }

        // Add/Search Friend Dialog
        if (showAddFriendDialog) {
            AlertDialog(
                onDismissRequest = {
                    showAddFriendDialog = false
                    searchQuery = ""
                    searchResultContact = null
                    searchError = false
                },
                title = {
                    Text(
                        text = "البحث وإضافة الأصدقاء برقم الهاتف",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "أدخل رقم الهاتف المحمول (مع رمز الدولة، مثلاً: +966501234567) أو اسم المستخدم للبحث والربط المشفر بالخادم.",
                            fontSize = 13.sp,
                            color = Color.LightGray,
                            textAlign = TextAlign.Right,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )

                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("مثال: +966501234567", color = Color.Gray) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = greenPrimary,
                                unfocusedBorderColor = Color.Gray,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("search_friend_input"),
                            singleLine = true
                        )

                        if (isSearching) {
                            CircularProgressIndicator(
                                color = greenPrimary,
                                modifier = Modifier
                                    .padding(16.dp)
                                    .align(Alignment.CenterHorizontally)
                            )
                        }

                        searchResultContact?.let { result ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF1F2C34)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 16.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .padding(12.dp)
                                        .fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AsyncImage(
                                        model = result.avatarUrl,
                                        contentDescription = null,
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(result.name, fontWeight = FontWeight.Bold, color = Color.White)
                                        Text(result.phoneNumber, fontSize = 12.sp, color = Color.Gray)
                                    }
                                    Button(
                                        onClick = {
                                            viewModel.searchAndAddFriend(result.id, {
                                                showAddFriendDialog = false
                                                searchQuery = ""
                                                searchResultContact = null
                                            }, {})
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = greenPrimary)
                                    ) {
                                        Text("مراسلة", fontSize = 12.sp)
                                    }
                                }
                            }
                        }

                        if (searchError) {
                            Text(
                                text = "لم يتم العثور على مستخدم بالرقم المدخل.",
                                color = Color.Red,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (searchQuery.isNotEmpty()) {
                                isSearching = true
                                searchError = false
                                viewModel.searchAndAddFriend(searchQuery, { contact ->
                                    isSearching = false
                                    searchResultContact = contact
                                }, {
                                    isSearching = false
                                    searchError = true
                                })
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = greenPrimary)
                    ) {
                        Text("بحث بالخادم")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showAddFriendDialog = false
                            searchQuery = ""
                            searchResultContact = null
                            searchError = false
                        }
                    ) {
                        Text("إلغاء", color = Color.LightGray)
                    }
                },
                containerColor = cardBg
            )
        }
    }
}

@Composable
fun ChatsTab(
    viewModel: YooViewModel,
    friends: List<Contact>,
    onChatClick: (String) -> Unit
) {
    var chatToDelete by remember { mutableStateOf<Contact?>(null) }

    if (chatToDelete != null) {
        AlertDialog(
            onDismissRequest = { chatToDelete = null },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null, tint = Color.Red)
                    Text("حذف المحادثة بالكامل؟", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
            },
            text = {
                Text(
                    "هل أنت متأكد من رغبتك في حذف محادثتك مع ${chatToDelete?.name}؟ سيتم حذف كافة الرسائل المتبادلة بشكل نهائي من قاعدة البيانات المحلية.",
                    color = Color.LightGray,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        chatToDelete?.let { viewModel.deleteMessagesForContact(it.id) }
                        chatToDelete = null
                    }
                ) {
                    Text("حذف نهائي", color = Color.Red, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { chatToDelete = null }) {
                    Text("إلغاء", color = Color(0xFF00A884), fontWeight = FontWeight.Bold)
                }
            },
            containerColor = Color(0xFF111B21),
            shape = RoundedCornerShape(16.dp)
        )
    }

    if (friends.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                Icon(Icons.Default.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(64.dp), tint = Color.Gray)
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "لا توجد دردشات نشطة بعد",
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 18.sp
                )
                Text(
                    text = "انقر على زر الإضافة بالأسفل للبحث عن الأصدقاء برقم الهاتف وبدء تواصل فوري مشفر.",
                    color = Color.LightGray,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    } else {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(friends) { contact ->
                val latestMessageState = viewModel.getLatestMessage(contact.id).collectAsState(initial = null)
                val latestMessage = latestMessageState.value

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onChatClick(contact.id) }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Avatar with live status indicator
                    Box {
                        AsyncImage(
                            model = contact.avatarUrl,
                            contentDescription = contact.name,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                        if (contact.isBot || contact.lastSeen == "نشط الآن") {
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF00E676))
                                    .align(Alignment.BottomEnd)
                                    .background(Color(0xFF111B21))
                                    .padding(2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = contact.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = Color.White
                                )
                                if (contact.isBot) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(Color(0xFF00A884).copy(alpha = 0.2f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "ذكاء اصطناعي",
                                            fontSize = 9.sp,
                                            color = Color(0xFF00A884),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            Text(
                                text = if (latestMessage != null) {
                                    val sdf = SimpleDateFormat("h:mm a", Locale.getDefault())
                                    sdf.format(Date(latestMessage.timestamp))
                                } else "",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = latestMessage?.content ?: contact.bio,
                            fontSize = 14.sp,
                            color = Color.LightGray,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IconButton(
                        onClick = {
                            chatToDelete = contact
                        },
                        modifier = Modifier.testTag("delete_chat_btn_${contact.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "حذف المحادثة",
                            tint = Color.Gray.copy(alpha = 0.6f)
                        )
                    }
                }
                HorizontalDivider(color = Color(0xFF202C33), thickness = 0.5.dp, modifier = Modifier.padding(start = 88.dp))
            }
        }
    }
}

@Composable
fun StatusTab() {
    // Elegant WhatsApp style Stories
    val stories = listOf(
        Pair("يوو مسنجر", "تحديثات الخصوصية والنسخ الاحتياطي السحابي التلقائي نشطة بالكامل لحماية بياناتك."),
        Pair("عمر الخالدي", "صورة جميلة من جبال عسير اليوم! ✨🌄"),
        Pair("سارة (ذكاء اصطناعي)", "مستعدة دائماً لمشاركتكم الحديث والتحليل النفسي البناء.")
    )

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("حالتي", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 16.sp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(contentAlignment = Alignment.BottomEnd) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(Color.Gray),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = Color.LightGray)
                }
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF00A884)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text("إضافة حالة جديدة", fontWeight = FontWeight.Bold, color = Color.White)
                Text("شارك اللحظات السعيدة مع جهات الاتصال الخاصة بك", fontSize = 12.sp, color = Color.Gray)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("الحالات المستجدة", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)

        LazyColumn(modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
            items(stories) { story ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(Brush.sweepGradient(listOf(Color(0xFF00A884), Color(0xFF00E676), Color(0xFF00A884))))
                            .padding(2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(Color(0xFF111B21)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.AccountCircle, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(44.dp))
                        }
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(story.first, fontWeight = FontWeight.Bold, color = Color.White)
                        Text(story.second, fontSize = 13.sp, color = Color.LightGray, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

@Composable
fun CallsTab(
    viewModel: YooViewModel,
    callLogs: List<CallLog>,
    allContacts: List<Contact>
) {
    if (callLogs.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(64.dp), tint = Color.Gray)
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "سجل المكالمات فارغ",
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 18.sp
                )
                Text(
                    text = "جميع مكالمات الصوت والفيديو في يوو مشفرة تشفيراً كاملاً من طرف إلى طرف لحمايتك.",
                    color = Color.LightGray,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    } else {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(callLogs) { log ->
                val contact = allContacts.find { it.id == log.contactId } ?: Contact(log.contactId, "مستخدم مجهول", "", "")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = contact.avatarUrl,
                        contentDescription = null,
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(contact.name, fontWeight = FontWeight.Bold, color = Color.White)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (log.isIncoming) Icons.Default.CallReceived else Icons.Default.CallMade,
                                contentDescription = null,
                                tint = if (!log.didAnswer) Color.Red else Color(0xFF00E676),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (log.didAnswer) "تم الرد (${log.durationSeconds} ثانية)" else "لم يتم الرد",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }
                    }
                    IconButton(onClick = { viewModel.placeCall(contact.id, log.callType == "video") }) {
                        Icon(
                            imageVector = if (log.callType == "video") Icons.Default.Videocam else Icons.Default.Call,
                            contentDescription = null,
                            tint = Color(0xFF00A884)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FriendsTab(
    viewModel: YooViewModel,
    friends: List<Contact>,
    onChatClick: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }

    val filteredFriends = remember(friends, searchQuery) {
        if (searchQuery.isBlank()) {
            friends
        } else {
            friends.filter {
                it.name.contains(searchQuery, ignoreCase = true) ||
                it.phoneNumber.contains(searchQuery, ignoreCase = true) ||
                it.bio.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "جهات الاتصال والأصدقاء",
            fontWeight = FontWeight.Bold,
            color = Color.White,
            fontSize = 18.sp,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Real-time Search Box
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("ابحث في جهات الاتصال...", color = Color.Gray) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    tint = Color.LightGray
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "مسح البحث",
                            tint = Color.LightGray
                        )
                    }
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFF00A884),
                unfocusedBorderColor = Color(0xFF202C33),
                focusedContainerColor = Color(0xFF1F2C34),
                unfocusedContainerColor = Color(0xFF1F2C34),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .testTag("contacts_search_input"),
            singleLine = true
        )

        if (filteredFriends.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "لم يتم العثور على أي نتائج",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 16.sp
                    )
                    Text(
                        text = "جرب إدخال اسم أو رقم هاتف آخر للبحث عنه.",
                        color = Color.Gray,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredFriends) { friend ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1F2C34)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onChatClick(friend.id) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Avatar section with online indicator
                            Box(modifier = Modifier.size(52.dp)) {
                                AsyncImage(
                                    model = friend.avatarUrl,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                                // Active status badge
                                val isActive = friend.lastSeen == "نشط الآن"
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .align(Alignment.BottomEnd)
                                        .clip(CircleShape)
                                        .background(Color(0xFF111B21))
                                        .padding(2.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(CircleShape)
                                            .background(if (isActive) Color(0xFF00E676) else Color.Gray)
                                    )
                                }
                            }

                            // Info details
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = friend.name,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        fontSize = 15.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    if (friend.isBot) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(Color(0xFF00A884).copy(alpha = 0.15f))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "مساعد ذكي",
                                                color = Color(0xFF00E676),
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    } else {
                                        val isActive = friend.lastSeen == "نشط الآن"
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(if (isActive) Color(0xFF00E676).copy(alpha = 0.12f) else Color.White.copy(alpha = 0.05f))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(6.dp)
                                                    .clip(CircleShape)
                                                    .background(if (isActive) Color(0xFF00E676) else Color.Gray)
                                            )
                                            Text(
                                                text = if (isActive) "متصل" else "غير متصل",
                                                color = if (isActive) Color(0xFF00E676) else Color.Gray,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (friend.isBot) friend.bio else friend.phoneNumber,
                                    fontSize = 12.sp,
                                    color = Color.Gray,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            // Quick Action Buttons
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // 1. Chat/Text Message Button
                                IconButton(
                                    onClick = { onChatClick(friend.id) },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF00A884).copy(alpha = 0.15f))
                                        .testTag("quick_chat_button_${friend.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Chat,
                                        contentDescription = "مراسلة فورية",
                                        tint = Color(0xFF00E676),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                // 2. Video Call Button
                                IconButton(
                                    onClick = { viewModel.placeCall(friend.id, true) },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF00B0FF).copy(alpha = 0.15f))
                                        .testTag("quick_videocam_button_${friend.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Videocam,
                                        contentDescription = "مكالمة فيديو",
                                        tint = Color(0xFF00B0FF),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                // 3. Voice Call Button
                                IconButton(
                                    onClick = { viewModel.placeCall(friend.id, false) },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.08f))
                                        .testTag("quick_call_button_${friend.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Call,
                                        contentDescription = "اتصال صوتي",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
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
