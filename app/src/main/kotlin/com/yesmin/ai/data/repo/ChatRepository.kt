package com.yesmin.ai.data.repo

import com.yesmin.ai.data.local.ConversationDao
import com.yesmin.ai.data.local.ConversationEntity
import com.yesmin.ai.data.local.MessageDao
import com.yesmin.ai.data.local.MessageEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChatRepository @Inject constructor(
    private val conversations: ConversationDao,
    private val messages: MessageDao
) {
    fun observeConversations(): Flow<List<ConversationEntity>> = conversations.observeAll()
    fun observeMessages(id: Long): Flow<List<MessageEntity>> = messages.observe(id)
    suspend fun list(id: Long): List<MessageEntity> = messages.list(id)

    suspend fun createConversation(title: String): Long {
        val now = System.currentTimeMillis()
        return conversations.insert(
            ConversationEntity(title = title.ifBlank { "New chat" }, createdAt = now, updatedAt = now)
        )
    }

    suspend fun addMessage(cid: Long, role: String, text: String): Long {
        val now = System.currentTimeMillis()
        val id = messages.insert(MessageEntity(conversationId = cid, role = role, text = text, createdAt = now))
        conversations.touch(cid, now)
        return id
    }

    suspend fun deleteMessage(id: Long) = messages.delete(id)
    suspend fun deleteFrom(cid: Long, id: Long) = messages.deleteFrom(cid, id)
    suspend fun deleteConversation(id: Long) = conversations.delete(id)
    suspend fun deleteAll() = conversations.deleteAll()
}
