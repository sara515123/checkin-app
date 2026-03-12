const app = getApp()

Page({
  data: {
    gameTime: 60,
    hasCheckedIn: {
      wakeUp: false,
      goOut: false
    },
    wakeUpTime: '',
    goOutTime: '',
    todaySummary: null,
    showToast: false,
    toastText: '',
    currentTime: '',
    currentDate: '',
    currentWeekDay: ''
  },

  timer: null,

  onLoad() {
    this.startClock()
  },

  onShow() {
    this.initPage()
    this.startClock()
  },

  onHide() {
    this.stopClock()
  },

  onUnload() {
    this.stopClock()
  },

  // 启动时钟
  startClock() {
    this.updateClock()
    this.timer = setInterval(() => {
      this.updateClock()
    }, 1000)
  },

  // 停止时钟
  stopClock() {
    if (this.timer) {
      clearInterval(this.timer)
      this.timer = null
    }
  },

  // 更新时钟显示
  updateClock() {
    const now = new Date()
    const hours = String(now.getHours()).padStart(2, '0')
    const minutes = String(now.getMinutes()).padStart(2, '0')
    const seconds = String(now.getSeconds()).padStart(2, '0')
    
    const year = now.getFullYear()
    const month = String(now.getMonth() + 1).padStart(2, '0')
    const day = String(now.getDate()).padStart(2, '0')
    
    const weekDays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
    const weekDay = weekDays[now.getDay()]
    
    this.setData({
      currentTime: `${hours}:${minutes}:${seconds}`,
      currentDate: `${year}-${month}-${day}`,
      currentWeekDay: weekDay
    })
  },

  // 初始化页面数据（本地模式）
  initPage() {
    try {
      // 检查是否需要初始化本周游戏时间（每周一0点）
      this.checkWeeklyInit()
      
      // 获取当前游戏时间
      this.getGameTime()
      
      // 获取今日打卡记录
      this.getTodayRecords()
    } catch (error) {
      // 初始化失败
    }
  },

  // 检查是否需要每周初始化
  checkWeeklyInit() {
    const userData = wx.getStorageSync('user_data') || {}
    const weekStartDate = app.getWeekStartDate()

    // 如果最后初始化日期不是本周，则初始化游戏时间
    if (!userData.lastInitDate || new Date(userData.lastInitDate) < weekStartDate) {
      const newUserData = {
        gameTime: 60,
        lastInitDate: weekStartDate
      }
      wx.setStorageSync('user_data', newUserData)
    }
  },

  // 获取游戏时间（根据本周统计计算）
  getGameTime() {
    const currentGameTime = this.calculateCurrentGameTime()
    this.setData({
      gameTime: currentGameTime
    })
  },

  // 计算当前游戏时间（累加制：初始60，可增可减，最小0）
  calculateCurrentGameTime() {
    const records = wx.getStorageSync('checkin_records') || []
    return this.calculateWeeklyGameTime(records)
  },

  // 计算本周游戏时间（累加制）
  calculateWeeklyGameTime(records) {
    const weekStart = app.getWeekStartDate()
    const today = new Date()
    let totalChange = 0
    let missedCount = 0
    
    // 按日期分组记录
    const recordsByDate = {}
    records.forEach(record => {
      const recordDate = new Date(record.createTime)
      if (recordDate >= weekStart) {
        if (!recordsByDate[record.date]) {
          recordsByDate[record.date] = {}
        }
        recordsByDate[record.date][record.type] = record
      }
    })
    
    // 遍历本周每天（周一到今天）
    const daysToCheck = today.getDay() === 0 ? 6 : today.getDay() - 1
    
    for (let i = 0; i <= daysToCheck; i++) {
      const checkDate = new Date(weekStart)
      checkDate.setDate(checkDate.getDate() + i)
      const dateStr = this.formatDate(checkDate)
      
      const dayRecord = recordsByDate[dateStr] || {}
      
      // 起床打卡（累加所有变化，正数加分，负数减分）
      if (dayRecord.wakeUp) {
        totalChange += dayRecord.wakeUp.timeChange
      } else {
        missedCount++
      }
      
      // 出门打卡
      if (dayRecord.goOut) {
        totalChange += dayRecord.goOut.timeChange
      } else {
        missedCount++
      }
    }
    
    // 未打卡惩罚（超过2次，每次额外扣10分钟）
    if (missedCount > 2) {
      totalChange -= (missedCount - 2) * 10
    }
    
    // 当前游戏时间 = 60 + 总变化（最小为0）
    const currentTime = Math.max(0, 60 + totalChange)
    return currentTime
  },

  // 获取今日打卡记录
  getTodayRecords() {
    const records = wx.getStorageSync('checkin_records') || []
    const today = this.getTodayDateString()
    
    const todayRecords = records.filter(record => record.date === today)
    
    const hasCheckedIn = {
      wakeUp: false,
      goOut: false
    }
    const times = {
      wakeUp: '',
      goOut: ''
    }
    let todaySummary = null

    todayRecords.forEach(record => {
      if (record.type === 'wakeUp') {
        hasCheckedIn.wakeUp = true
        times.wakeUp = record.checkTime
      } else if (record.type === 'goOut') {
        hasCheckedIn.goOut = true
        times.goOut = record.checkTime
      }
    })

    // 如果有打卡记录，计算今日总结
    if (todayRecords.length > 0) {
      todaySummary = this.calculateTodaySummary(todayRecords)
    }

    this.setData({
      hasCheckedIn,
      wakeUpTime: times.wakeUp,
      goOutTime: times.goOut,
      todaySummary
    })
  },

  // 计算今日总结
  calculateTodaySummary(records) {
    let wakeUpChange = 0
    let goOutChange = 0

    records.forEach(record => {
      if (record.type === 'wakeUp') {
        wakeUpChange = record.timeChange
      } else if (record.type === 'goOut') {
        goOutChange = record.timeChange
      }
    })

    return {
      wakeUpChange,
      goOutChange,
      totalChange: wakeUpChange + goOutChange
    }
  },

  // 打卡
  checkIn(e) {
    const type = e.currentTarget.dataset.type
    
    // 检查是否已打卡
    if (this.data.hasCheckedIn[type]) {
      wx.showToast({
        title: '今日已打卡',
        icon: 'none'
      })
      return
    }

    const now = new Date()
    const checkTime = this.formatTime(now)
    const timeChange = this.calculateTimeChange(type, now)
    
    try {
      // 保存打卡记录
      this.saveCheckInRecord(type, checkTime, timeChange)
      
      // 更新游戏时间
      this.updateGameTime(timeChange)
      
      // 显示打卡成功提示
      this.showCheckInToast(timeChange)
      
      // 刷新页面数据
      this.initPage()
    } catch (error) {
      wx.showToast({
        title: '打卡失败，请重试',
        icon: 'none'
      })
    }
  },

  // 计算时间变化
  calculateTimeChange(type, checkDate) {
    const hours = checkDate.getHours()
    const minutes = checkDate.getMinutes()
    const currentMinutes = hours * 60 + minutes

    let targetMinutes
    if (type === 'wakeUp') {
      targetMinutes = 7 * 60 + 10 // 7:10
    } else {
      targetMinutes = 7 * 60 + 55 // 7:55
    }

    const diffMinutes = targetMinutes - currentMinutes
    
    // 如果提前打卡，增加游戏时间；如果迟到，减少游戏时间
    return diffMinutes
  },

  // 保存打卡记录（本地存储）
  saveCheckInRecord(type, checkTime, timeChange) {
    const records = wx.getStorageSync('checkin_records') || []
    const date = this.getTodayDateString()
    
    const newRecord = {
      userId: 'local_user',
      type,
      date,
      checkTime,
      timeChange,
      createTime: new Date()
    }
    
    records.push(newRecord)
    wx.setStorageSync('checkin_records', records)
  },

  // 更新游戏时间（游戏时间是实时计算的）
  updateGameTime(timeChange) {
    // 游戏时间已实时计算，无需额外操作
  },

  // 显示打卡成功提示
  showCheckInToast(timeChange) {
    const text = timeChange >= 0 ? `+${timeChange}分钟` : `${timeChange}分钟`
    
    this.setData({
      showToast: true,
      toastText: text
    })

    // 3秒后隐藏提示
    setTimeout(() => {
      this.setData({
        showToast: false
      })
    }, 3000)
  },

  // 获取今日日期字符串
  getTodayDateString() {
    const date = new Date()
    const year = date.getFullYear()
    const month = String(date.getMonth() + 1).padStart(2, '0')
    const day = String(date.getDate()).padStart(2, '0')
    return `${year}-${month}-${day}`
  },

  // 格式化时间
  formatTime(date) {
    const hours = String(date.getHours()).padStart(2, '0')
    const minutes = String(date.getMinutes()).padStart(2, '0')
    return `${hours}:${minutes}`
  },

  // 格式化日期
  formatDate(date) {
    const year = date.getFullYear()
    const month = String(date.getMonth() + 1).padStart(2, '0')
    const day = String(date.getDate()).padStart(2, '0')
    return `${year}-${month}-${day}`
  }
})