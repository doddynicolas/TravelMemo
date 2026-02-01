package com.travelmemo.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.travelmemo.data.local.dao.MemoryDao
import com.travelmemo.data.local.entity.MemoryEntity

@Database(entities = [MemoryEntity::class], version = 1, exportSchema = false)
abstract class MemoryDatabase : RoomDatabase() {
    abstract fun memoryDao(): MemoryDao
}
