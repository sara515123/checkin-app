Page({
  data: {
    records: []
  },

  onShow() {
    this.getRecords()
  },

  // 获取打卡记录（本地存储）
  getRecords() {
    try {
      const records = wx.getStorageSync('checkin_records') || []
      
      // 按日期分组
      const groupedRecords = this.groupRecordsByDate(records)
      
      this.setData({
        records: groupedRecords
      })
    } catch (error) {
      wx.showToast({
        title: '获取记录失败',
        icon: 'none'
      })
    }
  },

  // 按日期分组记录
  groupRecordsByDate(records) {
    const grouped = {}
    const daysOfWeek = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']

    records.forEach(record => {
      if (!grouped[record.date]) {
        const date = new Date(record.date)
        grouped[record.date] = {
          date: record.date,
          dayOfWeek: daysOfWeek[date.getDay()],
          dayNumber: date.getDate(),
          wakeUpTime: '',
          goOutTime: '',
          wakeUpChange: 0,
          goOutChange: 0,
          totalChange: 0
        }
      }

      if (record.type === 'wakeUp') {
        grouped[record.date].wakeUpTime = record.checkTime
        grouped[record.date].wakeUpChange = record.timeChange
      } else if (record.type === 'goOut') {
        grouped[record.date].goOutTime = record.checkTime
        grouped[record.date].goOutChange = record.timeChange
      }
    })

    // 计算每日总计
    Object.values(grouped).forEach(item => {
      item.totalChange = item.wakeUpChange + item.goOutChange
    })

    // 转换为数组并排序（按日期降序）
    return Object.values(grouped).sort((a, b) => {
      return new Date(b.date) - new Date(a.date)
    })
  }
})