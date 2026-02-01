package com.travelmemo.di

import android.content.Context
import androidx.room.Room
import com.travelmemo.data.local.MemoryDatabase
import com.travelmemo.data.local.dao.MemoryDao
import com.travelmemo.data.remote.WeatherApi
import com.travelmemo.data.remote.WeatherService
import com.travelmemo.data.repository.MemoryRepositoryImpl
import com.travelmemo.domain.repository.MemoryRepository
import com.travelmemo.util.LocationManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideMemoryDatabase(@ApplicationContext context: Context): MemoryDatabase {
        return Room.databaseBuilder(
            context,
            MemoryDatabase::class.java,
            "travel_memo_db"
        ).build()
    }

    @Provides
    @Singleton
    fun provideMemoryDao(database: MemoryDatabase): MemoryDao {
        return database.memoryDao()
    }

    @Provides
    @Singleton
    fun provideWeatherApi(): WeatherApi {
        return WeatherService.create()
    }

    @Provides
    @Singleton
    fun provideMemoryRepository(repository: MemoryRepositoryImpl): MemoryRepository {
        return repository
    }

    @Provides
    @Singleton
    fun provideLocationManager(@ApplicationContext context: Context): LocationManager {
        return LocationManager(context)
    }
}
