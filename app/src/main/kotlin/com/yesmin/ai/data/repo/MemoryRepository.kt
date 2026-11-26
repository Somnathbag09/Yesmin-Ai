package com.yesmin.ai.data.repo

import com.yesmin.ai.data.local.MemoryDao
import com.yesmin.ai.data.local.MemoryEntity
import com.yesmin.ai.domain.command.SensitiveGuard
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MemoryRepository @Inject constructor(private val dao: MemoryDao) {
    fun observeAll(): Flow<List<MemoryEntity>> = dao.observeAll()

    /** Returns false (and saves nothing) when the text looks like a password/OTP/card/key. */
    suspend fun add(text: String): Boolean {
        val t = text.trim()
        if (t.isEmpty() || SensitiveGuard.looksSensitive(t)) return false
        dao.insert(MemoryEntity(content = t.take(500), createdAt = System.currentTimeMillis()))
        return true
    }

    suspend fun update(id: Long, text: String): Boolean {
        val t = text.trim()
        if (t.isEmpty() || SensitiveGuard.looksSensitive(t)) return false
        dao.update(id, t.take(500))
        return true
    }

    suspend fun delete(id: Long) = dao.delete(id)
    suspend fun deleteAll() = dao.deleteAll()
}
