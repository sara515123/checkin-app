const app = getApp()

Page({
  data: {
    weeklyStats: {
      currentTime: 60,
      initialTime: 60,
      deductedTime: 0,
      missedCount: 0,
      missedPenalty: 0,
      weeklyRecords: []
    },
    isFriday: false
  },

  onShow() {
    this.getWeeklyStats()
    this.checkIfFriday()
  },

  // 获取本周统计（本地存储）
  getWeeklyStats() {
    try {
      const records = wx.getStorageSync('checkin_records') || []
      const stats = this.calculateWeeklyStats(records)
      
      this.setData({
        weeklyStats: stats
      })
      
      this.updateGameTime(stats.currentTime)
    } catch (error) {
      wx.showToast({
        title: '获取统计失败',
        icon: 'none'
      })
    }
  },

  // 计算本周统计（累加制：初始60，可增可减，最小0）
  calculateWeeklyStats(records) {
    const weekStart = this.getWeekStartDate()
    const today = new Date()
    const daysOfWeek = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
    
    // 生成本周所有日期（周一到今天）
    const weekDays = []
    const daysToCheck = today.getDay() === 0 ? 6 : today.getDay() - 1
    for (let i = 0; i <= daysToCheck; i++) {
      const date = new Date(weekStart)
      date.setDate(date.getDate() + i)
      weekDays.push({
        date: this.formatDate(date),
        dayOfWeek: daysOfWeek[date.getDay()],
        timestamp: date.getTime()
      })
    }

    // 按日期分组记录（只保留本周的记录）
    const recordsByDate = {}
    records.forEach(record => {
      const recordDate = new Date(record.createTime)
      // 只处理本周的记录
      if (recordDate >= weekStart) {
        if (!recordsByDate[record.date]) {
          recordsByDate[record.date] = {}
        }
        recordsByDate[record.date][record.type] = record
      }
    })

    // 计算每天的状态和统计（累加制）
    let totalChange = 0  // 总变化量（可正可负）
    let earnedTime = 0   // 赚取的时间（正数）
    let lostTime = 0     // 失去的时间（负数绝对值）
    let missedCount = 0
    const weeklyRecords = []

    weekDays.forEach(day => {
      const dayRecord = recordsByDate[day.date] || {}
      const dayData = {
        date: day.date,
        dayOfWeek: day.dayOfWeek,
        wakeUp: {
          checked: false,
          timeChange: 0,
          checkTime: ''
        },
        goOut: {
          checked: false,
          timeChange: 0,
          checkTime: ''
        }
      }

      // 处理起床打卡
      if (dayRecord.wakeUp) {
        dayData.wakeUp.checked = true
        dayData.wakeUp.timeChange = dayRecord.wakeUp.timeChange
        dayData.wakeUp.checkTime = dayRecord.wakeUp.checkTime
        totalChange += dayRecord.wakeUp.timeChange
        if (dayRecord.wakeUp.timeChange > 0) {
          earnedTime += dayRecord.wakeUp.timeChange
        } else if (dayRecord.wakeUp.timeChange < 0) {
          lostTime += Math.abs(dayRecord.wakeUp.timeChange)
        }
      } else {
        // 未打卡
        missedCount++
      }

      // 处理出门打卡
      if (dayRecord.goOut) {
        dayData.goOut.checked = true
        dayData.goOut.timeChange = dayRecord.goOut.timeChange
        dayData.goOut.checkTime = dayRecord.goOut.checkTime
        totalChange += dayRecord.goOut.timeChange
        if (dayRecord.goOut.timeChange > 0) {
          earnedTime += dayRecord.goOut.timeChange
        } else if (dayRecord.goOut.timeChange < 0) {
          lostTime += Math.abs(dayRecord.goOut.timeChange)
        }
      } else {
        // 未打卡
        missedCount++
      }

      weeklyRecords.push(dayData)
    })

    // 计算未打卡惩罚（超过2次未打卡，每次-10分钟）
    let missedPenalty = 0
    if (missedCount > 2) {
      missedPenalty = (missedCount - 2) * 10
      totalChange -= missedPenalty  // 惩罚是负数
      lostTime += missedPenalty
    }

    // 当前游戏时间 = 60 + 总变化（最小为0，可以超过60）
    const currentTime = Math.max(0, 60 + totalChange)

    return {
      currentTime,
      initialTime: 60, // 固定为60
      earnedTime: earnedTime,      // 赚取的时间
      lostTime: lostTime,          // 失去的时间
      totalChange: totalChange,    // 总变化
      missedCount,
      missedPenalty,
      weeklyRecords: weeklyRecords.reverse() // 倒序显示，今天在最上面
    }
  },

  // 更新游戏时间到本地存储
  updateGameTime(gameTime) {
    const userData = wx.getStorageSync('user_data') || {}
    userData.gameTime = gameTime
    wx.setStorageSync('user_data', userData)
    app.globalData.gameTime = gameTime
  },

  // 检查是否是周五
  checkIfFriday() {
    const today = new Date()
    this.setData({
      isFriday: today.getDay() === 5
    })
  },

  // 获取本周开始日期（周一）
  getWeekStartDate() {
    const now = new Date()
    const day = now.getDay()
    const diff = day === 0 ? -6 : 1 - day
    const weekStart = new Date(now)
    weekStart.setDate(now.getDate() + diff)
    weekStart.setHours(0, 0, 0, 0)
    return weekStart
  },

  // 格式化日期
  formatDate(date) {
    const year = date.getFullYear()
    const month = String(date.getMonth() + 1).padStart(2, '0')
    const day = String(date.getDate()).padStart(2, '0')
    return `${year}-${month}-${day}`
  }
})