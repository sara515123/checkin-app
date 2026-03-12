package com.kidscheckin.game.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kidscheckin.game.data.local.entity.CheckInRecord
import com.kidscheckin.game.data.local.entity.CheckInType
import com.kidscheckin.game.data.repository.CheckInRepository
import com.kidscheckin.game.data.repository.CheckInStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.YearWeek
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import javax.inject.Inject

@HiltViewModel
class CheckInViewModel @Inject constructor(
    private val repository: CheckInRepository
) : ViewModel() {

    // 游戏时间
    val gameTimeMinutes: StateFlow<Int> = repository.gameTimeMinutes
        .stateIn(viewModelScope, SharingStarted.Eagerly, 60)

    // 打卡记录
    val allRecords: StateFlow<List<CheckInRecord>> = repository.getAllRecords()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // 今日打卡状态
    private val _todayCheckInStatus = MutableStateFlow(CheckInStatus(false, false, null, null))
    val todayCheckInStatus: StateFlow<CheckInStatus> = _todayCheckInStatus.asStateFlow()

    // 打卡结果弹窗
    private val _checkInResult = MutableStateFlow<CheckInResultState?>(null)
    val checkInResult: StateFlow<CheckInResultState?> = _checkInResult.asStateFlow()

    // 本周统计
    private val _weekStats = MutableStateFlow(WeekStats())
    val weekStats: StateFlow<WeekStats> = _weekStats.asStateFlow()

    // 打卡时间配置
    companion object {
        const val MORNING_TARGET_TIME = "07:10"  // 起床打卡目标时间
        const val OUTSIDE_TARGET_TIME = "07:55"  // 出门打卡目标时间
        private val morningTarget = LocalTime.of(7, 10)
        private val outsideTarget = LocalTime.of(7, 55)
    }

    init {
        checkWeeklyReset()
        loadTodayStatus()
        loadWeekStats()
    }

    // 检查每周是否需要重置
    private fun checkWeeklyReset() {
        viewModelScope.launch {
            val today = LocalDate.now()
            val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            val currentWeekStart = monday.toEpochDay()

            // 检查当前周是否有记录，没有则重置
            val weekStart = getWeekStartDate(today)
            val weekEnd = weekStart.plusDays(6)

            repository.getRecordsBetweenDates(weekStart, weekEnd).collect { records ->
                if (records.isEmpty() && today.dayOfWeek == DayOfWeek.MONDAY && today == LocalDate.now()) {
                    // 新的一周开始了
                    repository.resetGameTime()
                }
            }
        }
    }

    // 获取本周开始日期
    private fun getWeekStartDate(date: LocalDate): LocalDate {
        return date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    }

    // 加载今日打卡状态
    fun loadTodayStatus() {
        viewModelScope.launch {
            val status = repository.getTodayCheckInStatus(LocalDate.now())
            _todayCheckInStatus.value = status
        }
    }

    // 加载本周统计
    fun loadWeekStats() {
        viewModelScope.launch {
            val today = LocalDate.now()
            val weekStart = getWeekStartDate(today)
            val weekEnd = weekStart.plusDays(6)

            repository.getRecordsBetweenDates(weekStart, weekEnd).collect { records ->
                val totalChange = records.sumOf { it.gameTimeChange }
                val morningRecords = records.filter { it.checkInType == CheckInType.MORNING }
                val outsideRecords = records.filter { it.checkInType == CheckInType.OUTSIDE }

                _weekStats.value = WeekStats(
                    weekStart = weekStart,
                    weekEnd = weekEnd,
                    totalRecords = records.size,
                    morningCheckIns = morningRecords.size,
                    outsideCheckIns = outsideRecords.size,
                    totalTimeChange = totalChange,
                    currentGameTime = gameTimeMinutes.value,
                    records = records
                )
            }
        }
    }

    // 执行起床打卡
    fun doMorningCheckIn() {
        viewModelScope.launch {
            performCheckIn(CheckInType.MORNING, MORNING_TARGET_TIME, morningTarget)
        }
    }

    // 执行出门打卡
    fun doOutsideCheckIn() {
        viewModelScope.launch {
            performCheckIn(CheckInType.OUTSIDE, OUTSIDE_TARGET_TIME, outsideTarget)
        }
    }

    // 执行打卡
    private suspend fun performCheckIn(type: CheckInType, targetTimeStr: String, targetTime: LocalTime) {
        val now = LocalDateTime.now()
        val today = LocalDate.now()
        val currentTime = now.toLocalTime()

        // 计算时间差
        val diffMinutes = java.time.Duration.between(targetTime, currentTime).toMinutes()
        val gameTimeChange = diffMinutes.toInt() // 提前为正，迟到为负

        val record = CheckInRecord(
            date = today,
            checkInType = type,
            checkInTime = now,
            targetTime = targetTimeStr,
            timeDiffMinutes = gameTimeChange,
            gameTimeChange = gameTimeChange
        )

        val result = repository.checkIn(record)

        // 显示打卡结果弹窗
        val timeStr = now.format(DateTimeFormatter.ofPattern("HH:mm"))
        _checkInResult.value = CheckInResultState(
            type = type,
            success = result.success,
            message = result.message,
            gameTimeChange = result.gameTimeChange,
            checkInTime = timeStr,
            isPositive = result.gameTimeChange >= 0
        )

        // 刷新状态
        loadTodayStatus()
        loadWeekStats()
    }

    // 清除打卡结果弹窗
    fun clearCheckInResult() {
        _checkInResult.value = null
    }
}

data class CheckInResultState(
    val type: CheckInType,
    val success: Boolean,
    val message: String,
    val gameTimeChange: Int,
    val checkInTime: String,
    val isPositive: Boolean
)

data class WeekStats(
    val weekStart: LocalDate = LocalDate.now(),
    val weekEnd: LocalDate = LocalDate.now(),
    val totalRecords: Int = 0,
    val morningCheckIns: Int = 0,
    val outsideCheckIns: Int = 0,
    val totalTimeChange: Int = 0,
    val currentGameTime: Int = 60,
    val records: List<CheckInRecord> = emptyList()
)
