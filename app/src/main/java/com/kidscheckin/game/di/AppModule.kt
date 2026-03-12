package com.kidscheckin.game.di

import android.content.Context
import androidx.room.Room
import com.kidscheckin.game.data.local.AppDatabase
import com.kidscheckin.game.data.local.dao.CheckInRecordDao
import com.kidscheckin.game.data.preferences.GameTimePreferences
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
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "kids_checkin_database"
        ).build()
    }

    @Provides
    @Singleton
    fun provideCheckInRecordDao(database: AppDatabase): CheckInRecordDao {
        return database.checkInRecordDao()
    }

    @Provides
    @Singleton
    fun provideGameTimePreferences(@ApplicationContext context: Context): GameTimePreferences {
        return GameTimePreferences(context)
    }
}
