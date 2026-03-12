App({
  onLaunch() {
    // 初始化本地数据
    this.initLocalData()
  },

  globalData: {
    userInfo: null,
    gameTime: 60, // 初始游戏时间（分钟）
  },

  // 初始化本地数据（预览模式）
  initLocalData() {
    const userData = wx.getStorageSync('user_data') || { gameTime: 60 }
    this.globalData.gameTime = userData.gameTime
  },

  // 获取本周开始日期（周一）
  getWeekStartDate() {
    const now = new Date()
    const day = now.getDay()
    const diff = day === 0 ? -6 : 1 - day // 调整为周一为一周开始
    now.setDate(now.getDate() + diff)
    now.setHours(0, 0, 0, 0)
    return now
  }
})