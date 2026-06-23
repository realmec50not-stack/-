package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ContactDao {
    @Query("SELECT * FROM contacts")
    fun getAllContacts(): Flow<List<Contact>>

    @Query("SELECT * FROM contacts WHERE isFriend = 1 AND isBlocked = 0")
    fun getFriends(): Flow<List<Contact>>

    @Query("SELECT * FROM contacts WHERE id = :id")
    suspend fun getContactById(id: String): Contact?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContact(contact: Contact)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContacts(contacts: List<Contact>)

    @Query("UPDATE contacts SET isFriend = :isFriend WHERE id = :id")
    suspend fun updateContactFriendStatus(id: String, isFriend: Boolean)

    @Query("UPDATE contacts SET disappearingMessagesDurationSec = :durationSec WHERE id = :id")
    suspend fun updateDisappearingMessagesDuration(id: String, durationSec: Int)

    @Query("UPDATE contacts SET isBlocked = :isBlocked WHERE id = :id")
    suspend fun updateBlockedStatus(id: String, isBlocked: Boolean)

    @Query("SELECT * FROM contacts WHERE isBlocked = 1")
    fun getBlockedContacts(): Flow<List<Contact>>
}

@Dao
interface MessageDao {
    @Query("SELECT * FROM messages WHERE contactId = :contactId ORDER BY timestamp ASC")
    fun getMessagesForContact(contactId: String): Flow<List<Message>>

    @Query("SELECT * FROM messages WHERE contactId = :contactId ORDER BY timestamp DESC LIMIT 1")
    fun getLatestMessageForContact(contactId: String): Flow<Message?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: Message)

    @Query("UPDATE messages SET isRead = 1 WHERE contactId = :contactId AND isFromMe = 0")
    suspend fun markMessagesAsRead(contactId: String)

    @Query("DELETE FROM messages WHERE id = :id")
    suspend fun deleteMessage(id: Int)

    @Query("DELETE FROM messages WHERE contactId = :contactId")
    suspend fun deleteMessagesForContact(contactId: String)
}

@Dao
interface CallLogDao {
    @Query("SELECT * FROM call_logs ORDER BY timestamp DESC")
    fun getAllCallLogs(): Flow<List<CallLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCallLog(log: CallLog)
}

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile LIMIT 1")
    fun getUserProfile(): Flow<UserProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProfile(profile: UserProfile)

    @Query("UPDATE user_profile SET lastBackupTime = :lastBackupTime WHERE phoneNumber = :phoneNumber")
    suspend fun updateBackupStatus(phoneNumber: String, lastBackupTime: Long)

    @Query("UPDATE user_profile SET backupEnabled = :enabled WHERE phoneNumber = :phoneNumber")
    suspend fun updateBackupEnabled(phoneNumber: String, enabled: Boolean)

    @Query("UPDATE user_profile SET biometricLockEnabled = :enabled WHERE phoneNumber = :phoneNumber")
    suspend fun updateBiometricLock(phoneNumber: String, enabled: Boolean)
}
