const cloud = require('wx-server-sdk')

cloud.init({
  env: cloud.DYNAMIC_CURRENT_ENV
})

exports.main = async (event, context) => {
  const wxContext = cloud.getWXContext()
  const db = cloud.database()
  
  try {
    // 获取当前时间
    const now = new Date()
    const dayOfWeek = now.getDay()
    
    // 只在周一执行初始化（0是周日，1是周一）
    if (dayOfWeek !== 1) {
      return {
        success: false,
        message: '今天不是周一，不需要初始化'
      }
    }
    
    // 获取用户信息
    const userRes = await db.collection('users').doc(wxContext.OPENID).get()
    const userData = userRes.data
    
    // 获取本周开始日期
    const weekStart = getWeekStartDate()
    
    // 如果最后初始化日期不是本周，则初始化游戏时间
    if (!userData.lastInitDate || userData.lastInitDate < weekStart) {
      await db.collection('users').doc(wxContext.OPENID).update({
        data: {
          gameTime: 60,
          lastInitDate: weekStart
        }
      })
      
      return {
        success: true,
        message: '游戏时间已初始化为60分钟'
      }
    }
    
    return {
      success: false,
      message: '本周已初始化'
    }
  } catch (error) {
    console.error('初始化失败', error)
    return {
      success: false,
      message: '初始化失败',
      error: error.message
    }
  }
}

// 获取本周开始日期（周一）
function getWeekStartDate() {
  const now = new Date()
  const day = now.getDay()
  const diff = day === 0 ? -6 : 1 - day // 调整为周一为一周开始
  now.setDate(now.getDate() + diff)
  now.setHours(0, 0, 0, 0)
  return now
}