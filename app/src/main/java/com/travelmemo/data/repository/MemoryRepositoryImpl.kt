package com.travelmemo.data.repository

import com.travelmemo.data.local.dao.MemoryDao
import com.travelmemo.data.local.entity.MemoryEntity
import com.travelmemo.domain.model.Memory
import com.travelmemo.domain.repository.MemoryRepository
import javax.inject.Inject

class MemoryRepositoryImpl @Inject constructor(
    private val memoryDao: MemoryDao
) : MemoryRepository {

    override suspend fun saveMemory(memory: Memory): Long {
        return memoryDao.insert(memory.toEntity())
    }

    override suspend fun getAllMemories(): List<Memory> {
        return memoryDao.getAllMemories().map { it.toDomain() }
    }

    override suspend fun getMemoryById(id: Long): Memory? {
        return memoryDao.getMemoryById(id)?.toDomain()
    }

    override suspend fun deleteMemory(memory: Memory) {
        memoryDao.delete(memory.toEntity())
    }

    private fun Memory.toEntity(): MemoryEntity {
        return MemoryEntity(
            id = id,
            photoPath = photoPath,
            latitude = latitude,
            longitude = longitude,
            locationName = locationName,
            weather = weather,
            temperature = temperature,
            timestamp = timestamp,
            description = description
        )
    }

    private fun MemoryEntity.toDomain(): Memory {
        return Memory(
            id = id,
            photoPath = photoPath,
            latitude = latitude,
            longitude = longitude,
            locationName = locationName,
            weather = weather,
            temperature = temperature,
            timestamp = timestamp,
            description = description
        )
    }
}
