package com.travelmemo.domain.repository

import com.travelmemo.domain.model.Memory

interface MemoryRepository {
    suspend fun saveMemory(memory: Memory): Long
    suspend fun getAllMemories(): List<Memory>
    suspend fun getMemoryById(id: Long): Memory?
    suspend fun deleteMemory(memory: Memory)
}
