package com.kidscheckin.game.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.kidscheckin.game.data.local.dao.CheckInRecordDao
import com.kidscheckin.game.data.local.entity.CheckInRecord

@Database(
    entities = [CheckInRecord::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun checkInRecordDao(): CheckInRecordDao
}
