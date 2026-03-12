package com.kidscheckin.game.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * 打卡记录实体类
 * @param id 记录ID
 * @param date 打卡日期
 * @param checkInType 打卡类型：MORNING(起床打卡)、OUTSIDE(出门打卡)
 * @param checkInTime 实际打卡时间
 * @param targetTime 目标时间（7:10或7:55）
 * @param timeDiffMinutes 提前或延后的分钟数（正数=提前，负数=迟到）
 * @param gameTimeChange 游戏时间变化（分钟）
 * @param createdAt 记录创建时间
 */
@Entity(tableName = "check_in_records")
data class CheckInRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: LocalDate,
    val checkInType: CheckInType,
    val checkInTime: LocalDateTime,
    val targetTime: String,  // 目标时间字符串 "07:10" 或 "07:55"
    val timeDiffMinutes: Int,  // 提前为正，延后为负
    val gameTimeChange: Int,  // 时间增减分钟数
    val createdAt: LocalDateTime = LocalDateTime.now()
)

enum class CheckInType {
    MORNING,  // 起床打卡
    OUTSIDE   // 出门打卡
}
