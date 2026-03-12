package com.kidscheckin.game.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.kidscheckin.game.data.local.entity.CheckInRecord
import com.kidscheckin.game.data.local.entity.CheckInType
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface CheckInRecordDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: CheckInRecord): Long

    @Query("SELECT * FROM check_in_records WHERE date = :date AND checkInType = :type LIMIT 1")
    suspend fun getRecordByDateAndType(date: LocalDate, type: CheckInType): CheckInRecord?

    @Query("SELECT * FROM check_in_records WHERE date = :date ORDER BY checkInTime DESC")
    fun getRecordsByDate(date: LocalDate): Flow<List<CheckInRecord>>

    @Query("SELECT * FROM check_in_records WHERE date BETWEEN :startDate AND :endDate ORDER BY date DESC, checkInTime DESC")
    fun getRecordsBetweenDates(startDate: LocalDate, endDate: LocalDate): Flow<List<CheckInRecord>>

    @Query("SELECT * FROM check_in_records ORDER BY date DESC, checkInTime DESC")
    fun getAllRecords(): Flow<List<CheckInRecord>>

    @Query("SELECT SUM(gameTimeChange) FROM check_in_records WHERE date BETWEEN :startDate AND :endDate")
    suspend fun getTotalTimeChangeBetweenDates(startDate: LocalDate, endDate: LocalDate): Int?

    @Query("DELETE FROM check_in_records")
    suspend fun deleteAll()
}
