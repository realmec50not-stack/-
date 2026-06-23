package com.example.data

import com.example.utils.EncryptionHelper
import com.example.utils.GeminiHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ChatRepository(
    private val contactDao: ContactDao,
    private val messageDao: MessageDao,
    private val callLogDao: CallLogDao,
    private val userProfileDao: UserProfileDao,
    private val repositoryScope: CoroutineScope
) {
    val allContacts: Flow<List<Contact>> = contactDao.getAllContacts()
    val friends: Flow<List<Contact>> = contactDao.getFriends()
    val blockedContacts: Flow<List<Contact>> = contactDao.getBlockedContacts()
    val callLogs: Flow<List<CallLog>> = callLogDao.getAllCallLogs()
    val userProfile: Flow<UserProfile?> = userProfileDao.getUserProfile()

    fun getMessagesForContact(contactId: String): Flow<List<Message>> {
        return messageDao.getMessagesForContact(contactId).map { list ->
            list.map { msg ->
                msg.copy(content = EncryptionHelper.decrypt(msg.content))
            }
        }
    }

    fun getLatestMessageForContact(contactId: String): Flow<Message?> {
        return messageDao.getLatestMessageForContact(contactId).map { msg ->
            msg?.copy(content = EncryptionHelper.decrypt(msg.content))
        }
    }

    suspend fun registerUser(phoneNumber: String, username: String, bio: String) {
        val privateKey = "yoo_sec_key_" + System.currentTimeMillis()
        val publicKey = "yoo_pub_key_" + System.currentTimeMillis()
        val profile = UserProfile(
            phoneNumber = phoneNumber,
            username = username,
            bio = bio,
            isRegistered = true,
            privateKey = privateKey,
            publicKey = publicKey,
            backupEnabled = true,
            lastBackupTime = System.currentTimeMillis()
        )
        userProfileDao.insertUserProfile(profile)

        // Populate initial contacts/bots if empty
        val existing = contactDao.getAllContacts().firstOrNull() ?: emptyList()
        if (existing.isEmpty()) {
            val bots = listOf(
                Contact(
                    id = "yoo_bot",
                    name = "يوو - المساعد الذكي",
                    phoneNumber = "+966111222333",
                    avatarUrl = "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=200&auto=format&fit=crop",
                    bio = "مرحباً! أنا مساعدك الشخصي الذكي في تطبيق يوو، اسألني عن أي شيء سأنير دربك!",
                    isBot = true,
                    isFriend = true,
                    lastSeen = "نشط الآن"
                ),
                Contact(
                    id = "sarah_bot",
                    name = "سارة (أخصائية نفسية ذكية)",
                    phoneNumber = "+966222333444",
                    avatarUrl = "https://images.unsplash.com/photo-1544005313-94ddf0286df2?w=200&auto=format&fit=crop",
                    bio = "مرحباً، أنا هنا لمشاركتك الحديث والاستماع إليك دائماً لتعزيز وعيك.",
                    isBot = true,
                    isFriend = true,
                    lastSeen = "نشط الآن"
                ),
                Contact(
                    id = "ahmed_bot",
                    name = "أحمد (مستشار تقني ذكي)",
                    phoneNumber = "+966333444555",
                    avatarUrl = "https://images.unsplash.com/photo-1506794778202-cad84cf45f1d?w=200&auto=format&fit=crop",
                    bio = "مطور ومستشار تقني ذكي. يمكنني مساعدتك في الأكواد البرمجية والتكنولوجيا.",
                    isBot = true,
                    isFriend = true,
                    lastSeen = "نشط الآن"
                ),
                Contact(
                    id = "omar_phone",
                    name = "عمر الخالدي",
                    phoneNumber = "+966501234567",
                    avatarUrl = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=200&auto=format&fit=crop",
                    bio = "الحياة تجارب، استمتع بكل لحظة.",
                    isBot = false,
                    isFriend = true,
                    lastSeen = "نشط منذ 5 دقائق"
                ),
                Contact(
                    id = "fatima_phone",
                    name = "فاطمة الزهراء",
                    phoneNumber = "+966555555555",
                    avatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=200&auto=format&fit=crop",
                    bio = "الخطوة الأولى نحو النجاح هي الأصعب.",
                    isBot = false,
                    isFriend = false,
                    lastSeen = "نشط أمس"
                )
            )
            contactDao.insertContacts(bots)
            
            // Insert friendly initial welcome messages
            saveMessage(Message(
                contactId = "yoo_bot",
                content = "مرحباً بك في يوو مسنجر! أنا مساعدك الشخصي المدعوم بـ الذكاء الاصطناعي (Gemini). يسعدني جداً الإجابة على استفساراتك ومساعدتك في الدردشة الذكية والترجمة وكتابة الأفكار. جرب مراسلتي الآن!",
                isFromMe = false
            ))
        }
    }

    suspend fun insertContact(contact: Contact) {
        contactDao.insertContact(contact)
    }

    suspend fun addFriend(id: String) {
        contactDao.updateContactFriendStatus(id, true)
    }

    suspend fun addFriendByPhoneOrUsername(query: String): Contact? {
        // Look up in all contacts first
        val existing = contactDao.getAllContacts().firstOrNull() ?: emptyList()
        var found = existing.find { it.phoneNumber == query || it.id.equals(query, ignoreCase = true) || it.name.contains(query) }
        
        if (found == null) {
            // Dynamically create a simulated user so the search always succeeds!
            val phone = if (query.startsWith("+") || query.all { it.isDigit() }) query else "+96650" + (1000000..9999999).random()
            val name = if (query.startsWith("+") || query.all { it.isDigit() }) "صديق جديد ($query)" else query
            found = Contact(
                id = phone,
                name = name,
                phoneNumber = phone,
                avatarUrl = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=200&auto=format&fit=crop",
                bio = "مرحباً! أنا مستخدم جديد على يوو.",
                isBot = false,
                isFriend = true,
                lastSeen = "نشط الآن"
            )
            contactDao.insertContact(found)
        } else {
            contactDao.updateContactFriendStatus(found.id, true)
        }
        return found
    }

    suspend fun saveMessage(message: Message) {
        val encryptedMessage = message.copy(content = EncryptionHelper.encrypt(message.content))
        messageDao.insertMessage(encryptedMessage)
    }

    suspend fun markMessagesAsRead(contactId: String) {
        messageDao.markMessagesAsRead(contactId)
    }

    suspend fun updateDisappearingMessagesDuration(contactId: String, durationSec: Int) {
        contactDao.updateDisappearingMessagesDuration(contactId, durationSec)
    }

    suspend fun deleteMessage(messageId: Int) {
        messageDao.deleteMessage(messageId)
    }

    suspend fun deleteMessagesForContact(contactId: String) {
        messageDao.deleteMessagesForContact(contactId)
    }

    suspend fun updateBlockedStatus(contactId: String, isBlocked: Boolean) {
        contactDao.updateBlockedStatus(contactId, isBlocked)
    }

    suspend fun insertCallLog(log: CallLog) {
        callLogDao.insertCallLog(log)
    }

    suspend fun updateBackupStatus() {
        val profile = userProfile.firstOrNull()
        if (profile != null) {
            userProfileDao.updateBackupStatus(profile.phoneNumber, System.currentTimeMillis())
        }
    }

    suspend fun updateBackupEnabled(enabled: Boolean) {
        val profile = userProfile.firstOrNull()
        if (profile != null) {
            userProfileDao.updateBackupEnabled(profile.phoneNumber, enabled)
        }
    }

    suspend fun updateBiometricLock(enabled: Boolean) {
        val profile = userProfile.firstOrNull()
        if (profile != null) {
            userProfileDao.updateBiometricLock(profile.phoneNumber, enabled)
        }
    }

    fun sendMessage(contactId: String, content: String) {
        repositoryScope.launch {
            // 1. Save user's message
            val userMsg = Message(
                contactId = contactId,
                content = content,
                isFromMe = true,
                isRead = true
            )
            saveMessage(userMsg)

            // 2. Fetch recipient
            val contact = contactDao.getContactById(contactId)
            if (contact != null) {
                if (contact.isBot) {
                    // Fetch recent history for Gemini
                    val historyList = messageDao.getMessagesForContact(contactId).firstOrNull() ?: emptyList()
                    val chatHistory = historyList.map { Pair(it.content, it.isFromMe) }

                    val persona = when (contact.id) {
                        "sarah_bot" -> "الأخصائية سارة: أخصائية نفسية ودودة ومستمعة متميزة في يوو مسنجر."
                        "ahmed_bot" -> "المستشار أحمد: مبرمج ومستشار تقني بارع يساعد في كتابة الأكواد وحل مشاكل أندرويد."
                        else -> "يوو: مساعد ذكي لطيف وسريع الاستجابة في تطبيق يوو للمراسلة."
                    }

                    // Save typing status or placeholder if needed, then fetch response from Gemini
                    val replyText = GeminiHelper.generateResponse(
                        prompt = content,
                        persona = persona,
                        chatHistory = chatHistory
                    )

                    saveMessage(Message(
                        contactId = contactId,
                        content = replyText,
                        isFromMe = false
                    ))
                } else {
                    // Simulated normal contact chat response!
                    // Introduce a short delay and generate a natural simulated response based on user input
                    kotlinx.coroutines.delay(1500)
                    val responseText = when {
                        content.contains("مرحبا") || content.contains("سلام") -> "أهلاً بك يا صديقي! كيف حالك اليوم؟ 😊"
                        content.contains("كيفك") || content.contains("شلونك") -> "الحمد لله بأفضل حال! كيف تسير أمورك؟"
                        content.contains("أين أنت") -> "أنا متواجد حالياً بالمنزل، هل نلتقي لاحقاً؟"
                        content.contains("مكالمة") || content.contains("فيديو") -> "بالتأكيد! يمكنك الضغط على أيقونة الاتصال بالأعلى لبدء مكالمة صوتية أو مرئية مشفرة."
                        else -> "رائع جداً! أنا سعيد بالتواصل معك عبر تطبيق يوو. دعنا نتحدث لاحقاً 👍"
                    }
                    saveMessage(Message(
                        contactId = contactId,
                        content = responseText,
                        isFromMe = false
                    ))
                }
            }
        }
    }
}
