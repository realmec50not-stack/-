package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "contacts")
data class Contact(
    @PrimaryKey val id: String, // Phone number or bot username
    val name: String,
    val phoneNumber: String,
    val avatarUrl: String,
    val bio: String = "مرحباً! أنا أستخدم يوو.",
    val isBot: Boolean = false,
    val isFriend: Boolean = false,
    val lastSeen: String = "نشط الآن",
    val disappearingMessagesDurationSec: Int = 0,
    val isBlocked: Boolean = false
)

@Entity(tableName = "messages")
data class Message(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val contactId: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isFromMe: Boolean,
    val isRead: Boolean = false,
    val type: String = "text" // "text", "audio", "video", "image"
)

@Entity(tableName = "call_logs")
data class CallLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val contactId: String,
    val callType: String, // "voice" or "video"
    val timestamp: Long = System.currentTimeMillis(),
    val durationSeconds: Int = 0,
    val isIncoming: Boolean,
    val didAnswer: Boolean = true
)

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val phoneNumber: String,
    val username: String,
    val bio: String = "مرحباً! أنا أستخدم يوو.",
    val isRegistered: Boolean = false,
    val privateKey: String = "",
    val publicKey: String = "",
    val backupEnabled: Boolean = true,
    val lastBackupTime: Long = 0L,
    val biometricLockEnabled: Boolean = false,
    val avatarUrl: String = ""
)
