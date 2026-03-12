package com.kidscheckin.game.data.repository

import com.kidscheckin.game.data.local.dao.CheckInRecordDao
import com.kidscheckin.game.data.local.entity.CheckInRecord
import com.kidscheckin.game.data.local.entity.CheckInType
import com.kidscheckin.game.data.preferences.GameTimePreferences
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CheckInRepository @Inject constructor(
    private val checkInRecordDao: CheckInRecordDao,
    private val gameTimePreferences: GameTimePreferences
) {
    // 游戏时间
    val gameTimeMinutes: Flow<Int> = gameTimePreferences.gameTimeMinutes

    // 打卡记录
    fun getAllRecords(): Flow<List<CheckInRecord>> = checkInRecordDao.getAllRecords()

    fun getRecordsByDate(date: LocalDate): Flow<List<CheckInRecord>> =
        checkInRecordDao.getRecordsByDate(date)

    fun getRecordsBetweenDates(startDate: LocalDate, endDate: LocalDate): Flow<List<CheckInRecord>> =
        checkInRecordDao.getRecordsBetweenDates(startDate, endDate)

    // 检查今日是否已打卡
    suspend fun getTodayCheckInStatus(date: LocalDate): CheckInStatus {
        val morningRecord = checkInRecordDao.getRecordByDateAndType(date, CheckInType.MORNING)
        val outsideRecord = checkInRecordDao.getRecordByDateAndType(date, CheckInType.OUTSIDE)
        return CheckInStatus(
            hasMorningCheckIn = morningRecord != null,
            hasOutsideCheckIn = outsideRecord != null,
            morningRecord = morningRecord,
            outsideRecord = outsideRecord
        )
    }

    // 插入打卡记录并更新游戏时间
    suspend fun checkIn(record: CheckInRecord): CheckInResult {
        // 检查是否已经打过这个卡
        val existingRecord = checkInRecordDao.getRecordByDateAndType(record.date, record.checkInType)
        if (existingRecord != null) {
            return CheckInResult(
                success = false,
                message = "今日已打过此卡",
                gameTimeChange = 0,
                newGameTime = 0
            )
        }

        // 插入记录
        checkInRecordDao.insert(record)

        // 更新游戏时间
        gameTimePreferences.updateGameTime(record.gameTimeChange)

        // 获取新的游戏时间
        var newTime = 0
        gameTimePreferences.gameTimeMinutes.collect { newTime = it }

        return CheckInResult(
            success = true,
            message = if (record.gameTimeChange >= 0) {
                "恭喜！获得${record.gameTimeChange}分钟游戏时间"
            } else {
                "打卡晚了，扣除了${-record.gameTimeChange}分钟游戏时间"
            },
            gameTimeChange = record.gameTimeChange,
            newGameTime = newTime
        )
    }

    // 重置游戏时间（每周一）
    suspend fun resetGameTime() {
        gameTimePreferences.resetGameTime()
    }

    // 获取本周时间变化总计
    suspend fun getWeekTimeChange(startDate: LocalDate, endDate: LocalDate): Int {
        return checkInRecordDao.getTotalTimeChangeBetweenDates(startDate, endDate) ?: 0
    }
}

data class CheckInStatus(
    val hasMorningCheckIn: Boolean,
    val hasOutsideCheckIn: Boolean,
    val morningRecord: CheckInRecord?,
    val outsideRecord: CheckInRecord?
)

data class CheckInResult(
    val success: Boolean,
    val message: String,
    val gameTimeChange: Int,
    val newGameTime: Int
)
