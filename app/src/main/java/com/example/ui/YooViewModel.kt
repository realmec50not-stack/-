package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ActiveCallState(
    val contact: Contact,
    val isVideo: Boolean,
    val isIncoming: Boolean,
    val status: String, // "ringing", "connected", "ended"
    val durationSeconds: Int = 0
)

class YooViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val repository = ChatRepository(
        contactDao = db.contactDao(),
        messageDao = db.messageDao(),
        callLogDao = db.callLogDao(),
        userProfileDao = db.userProfileDao(),
        repositoryScope = viewModelScope
    )

    val userProfile: StateFlow<UserProfile?> = repository.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val friends: StateFlow<List<Contact>> = repository.friends
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allContacts: StateFlow<List<Contact>> = repository.allContacts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val callLogs: StateFlow<List<CallLog>> = repository.callLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val blockedContacts: StateFlow<List<Contact>> = repository.blockedContacts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Encryption & Server Keys Info
    private val _encryptionStatus = MutableStateFlow("مفتاح تشفير 256-بت نشط تماماً للأمان الطرفي (End-to-End)")
    val encryptionStatus: StateFlow<String> = _encryptionStatus.asStateFlow()

    // Backup State
    private val _backupProgress = MutableStateFlow<Float?>(null)
    val backupProgress: StateFlow<Float?> = _backupProgress.asStateFlow()

    private val _isBackingUp = MutableStateFlow(false)
    val isBackingUp: StateFlow<Boolean> = _isBackingUp.asStateFlow()

    // Active Call Overlay State
    private val _activeCall = MutableStateFlow<ActiveCallState?>(null)
    val activeCall: StateFlow<ActiveCallState?> = _activeCall.asStateFlow()

    // Security Verification / App Lock
    private val _isAppLocked = MutableStateFlow(false)
    val isAppLocked: StateFlow<Boolean> = _isAppLocked.asStateFlow()

    // Auto Backup Status Notification Banner
    private val _autoBackupStatus = MutableStateFlow<String?>(null)
    val autoBackupStatus: StateFlow<String?> = _autoBackupStatus.asStateFlow()

    init {
        // Automatically check user lock settings when profile loaded
        viewModelScope.launch {
            userProfile.collect { profile ->
                if (profile != null && profile.biometricLockEnabled) {
                    _isAppLocked.value = true
                }
            }
        }

        // Automatic periodic cloud backup: Runs a backup loop every 45 seconds if enabled
        viewModelScope.launch {
            delay(15000) // warm-up delay
            while (true) {
                val profile = userProfile.value
                if (profile != null && profile.backupEnabled && !_isBackingUp.value) {
                    runSilentCloudBackup()
                }
                delay(45000) // check every 45 seconds
            }
        }

        // Periodic cleaner for self-disappearing messages
        viewModelScope.launch {
            while (true) {
                delay(1000)
                try {
                    val contacts = repository.allContacts.first()
                    val activeDisappearingContacts = contacts.filter { it.disappearingMessagesDurationSec > 0 }
                    for (contact in activeDisappearingContacts) {
                        val durationMs = contact.disappearingMessagesDurationSec * 1000L
                        val messagesList = repository.getMessagesForContact(contact.id).first()
                        val now = System.currentTimeMillis()
                        for (message in messagesList) {
                            val elapsed = now - message.timestamp
                            if (elapsed >= durationMs) {
                                repository.deleteMessage(message.id)
                            }
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    fun updateDisappearingMessagesDuration(contactId: String, durationSec: Int) {
        viewModelScope.launch {
            repository.updateDisappearingMessagesDuration(contactId, durationSec)
        }
    }

    fun deleteMessage(messageId: Int) {
        viewModelScope.launch {
            repository.deleteMessage(messageId)
        }
    }

    fun deleteMessagesForContact(contactId: String) {
        viewModelScope.launch {
            repository.deleteMessagesForContact(contactId)
        }
    }

    fun updateBlockedStatus(contactId: String, isBlocked: Boolean) {
        viewModelScope.launch {
            repository.updateBlockedStatus(contactId, isBlocked)
        }
    }

    fun unlockApp() {
        _isAppLocked.value = false
    }

    fun register(phoneNumber: String, username: String, bio: String) {
        viewModelScope.launch {
            repository.registerUser(phoneNumber, username, bio)
        }
    }

    fun getMessages(contactId: String): Flow<List<Message>> {
        return repository.getMessagesForContact(contactId)
    }

    fun getLatestMessage(contactId: String): Flow<Message?> {
        return repository.getLatestMessageForContact(contactId)
    }

    fun sendMessage(contactId: String, content: String) {
        repository.sendMessage(contactId, content)
        viewModelScope.launch {
            delay(500)
            triggerAutoBackupIfNeeded()
        }
    }

    fun sendVoiceNote(contactId: String, durationSec: Int) {
        viewModelScope.launch {
            val voiceContent = "🎤 رسالة صوتية (${durationSec} ثانية)"
            repository.saveMessage(Message(
                contactId = contactId,
                content = voiceContent,
                isFromMe = true,
                isRead = true,
                type = "audio"
            ))
            triggerAutoBackupIfNeeded()
            
            // Trigger automated response
            delay(1000)
            repository.sendMessage(contactId, "لقد تلقيت رسالتك الصوتية بوضوح تام!")
            delay(500)
            triggerAutoBackupIfNeeded()
        }
    }

    fun sendImageAttachment(contactId: String) {
        viewModelScope.launch {
            repository.saveMessage(Message(
                contactId = contactId,
                content = "🖼️ صورة مشتركة",
                isFromMe = true,
                isRead = true,
                type = "image"
            ))
            triggerAutoBackupIfNeeded()
            delay(1000)
            repository.sendMessage(contactId, "صورة جميلة جداً! شكراً لك على المشاركة 🌸")
            delay(500)
            triggerAutoBackupIfNeeded()
        }
    }

    fun markMessagesAsRead(contactId: String) {
        viewModelScope.launch {
            repository.markMessagesAsRead(contactId)
        }
    }

    fun searchAndAddFriend(phoneOrUsername: String, onSuccess: (Contact) -> Unit, onFailure: () -> Unit) {
        viewModelScope.launch {
            val contact = repository.addFriendByPhoneOrUsername(phoneOrUsername)
            if (contact != null) {
                onSuccess(contact)
            } else {
                onFailure()
            }
        }
    }

    fun setBackupEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateBackupEnabled(enabled)
        }
    }

    // Backup to simulated Cloud
    fun runCloudBackup() {
        if (_isBackingUp.value) return
        _isBackingUp.value = true
        _backupProgress.value = 0.0f
        viewModelScope.launch {
            for (i in 1..10) {
                delay(150)
                _backupProgress.value = i / 10.0f
            }
            repository.updateBackupStatus()
            _isBackingUp.value = false
            _backupProgress.value = null
            _autoBackupStatus.value = "تم إكمال النسخ الاحتياطي السحابي اليدوي بنجاح!"
            delay(3000)
            if (_autoBackupStatus.value == "تم إكمال النسخ الاحتياطي السحابي اليدوي بنجاح!") {
                _autoBackupStatus.value = null
            }
        }
    }

    fun runSilentCloudBackup() {
        if (_isBackingUp.value) return
        _isBackingUp.value = true
        _backupProgress.value = 0.0f
        viewModelScope.launch {
            _autoBackupStatus.value = "جاري الحفظ والنسخ الاحتياطي التلقائي للسحاب... ☁"
            for (i in 1..10) {
                delay(120)
                _backupProgress.value = i / 10.0f
            }
            repository.updateBackupStatus()
            _isBackingUp.value = false
            _backupProgress.value = null
            _autoBackupStatus.value = "تم تأمين محادثاتك تلقائياً بالسحاب بنجاح! ☁"
            delay(4000)
            if (_autoBackupStatus.value == "تم تأمين محادثاتك تلقائياً بالسحاب بنجاح! ☁") {
                _autoBackupStatus.value = null
            }
        }
    }

    fun triggerAutoBackupIfNeeded() {
        val profile = userProfile.value
        if (profile != null && profile.backupEnabled && !_isBackingUp.value) {
            runSilentCloudBackup()
        }
    }

    fun setBiometricLock(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateBiometricLock(enabled)
        }
    }

    // Call Actions
    fun placeCall(contactId: String, isVideo: Boolean) {
        viewModelScope.launch {
            val contact = db.contactDao().getContactById(contactId) ?: return@launch
            _activeCall.value = ActiveCallState(
                contact = contact,
                isVideo = isVideo,
                isIncoming = false,
                status = "ringing"
            )

            // Start a timer/simulation
            delay(3000)
            if (_activeCall.value?.status == "ringing") {
                _activeCall.value = _activeCall.value?.copy(status = "connected")
                startCallTimer()
            }
        }
    }

    fun receiveIncomingCall(contactId: String, isVideo: Boolean) {
        viewModelScope.launch {
            val contact = db.contactDao().getContactById(contactId) ?: return@launch
            _activeCall.value = ActiveCallState(
                contact = contact,
                isVideo = isVideo,
                isIncoming = true,
                status = "ringing"
            )
        }
    }

    fun answerCall() {
        val current = _activeCall.value ?: return
        _activeCall.value = current.copy(status = "connected")
        startCallTimer()
    }

    fun endCall() {
        val current = _activeCall.value ?: return
        _activeCall.value = current.copy(status = "ended")
        viewModelScope.launch {
            // Log call history
            val duration = current.durationSeconds
            repository.insertCallLog(
                CallLog(
                    contactId = current.contact.id,
                    callType = if (current.isVideo) "video" else "voice",
                    durationSeconds = duration,
                    isIncoming = current.isIncoming,
                    didAnswer = current.status != "ringing"
                )
            )
            delay(1000)
            _activeCall.value = null
        }
    }

    private fun startCallTimer() {
        viewModelScope.launch {
            while (_activeCall.value?.status == "connected") {
                delay(1000)
                val current = _activeCall.value
                if (current != null && current.status == "connected") {
                    _activeCall.value = current.copy(durationSeconds = current.durationSeconds + 1)
                } else {
                    break
                }
            }
        }
    }

    fun updateProfile(username: String, bio: String, avatarUrl: String) {
        viewModelScope.launch {
            val profile = userProfile.value ?: return@launch
            val updated = profile.copy(username = username, bio = bio, avatarUrl = avatarUrl)
            db.userProfileDao().insertUserProfile(updated)
            triggerAutoBackupIfNeeded()
        }
    }

    fun generateNewEncryptionKeys() {
        viewModelScope.launch {
            val profile = userProfile.value ?: return@launch
            val newPrivateKey = "yoo_sec_key_" + System.currentTimeMillis()
            val newPublicKey = "yoo_pub_key_" + System.currentTimeMillis()
            val updated = profile.copy(privateKey = newPrivateKey, publicKey = newPublicKey)
            db.userProfileDao().insertUserProfile(updated)
            _encryptionStatus.value = "تم تجديد بصمة مفاتيح التشفير الطرفية بنجاح وحماية الخوادم!"
            delay(3000)
            _encryptionStatus.value = "مفتاح تشفير 256-بت نشط تماماً للأمان الطرفي (End-to-End)"
        }
    }
}
