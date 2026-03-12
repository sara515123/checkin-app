package com.kidscheckin.game.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.tooling.preview.Preview
import com.kidscheckin.game.data.local.entity.CheckInType
import com.kidscheckin.game.ui.theme.*
import com.kidscheckin.game.ui.viewmodel.CheckInResultState
import com.kidscheckin.game.ui.viewmodel.CheckInViewModel
import java.time.LocalDateTime

@Composable
fun HomeScreen(
    viewModel: CheckInViewModel,
    onNavigateToRecords: () -> Unit,
    onNavigateToStats: () -> Unit
) {
    val gameTime by viewModel.gameTimeMinutes.collectAsState()
    val checkInStatus by viewModel.todayCheckInStatus.collectAsState()
    val checkInResult by viewModel.checkInResult.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        BackgroundCream,
                        BackgroundWhite
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 顶部标题
            Text(
                text = "今日打卡",
                style = MaterialTheme.typography.headlineLarge,
                color = TextPrimary,
                modifier = Modifier.padding(top = 16.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            // 游戏时间卡片
            GameTimeCard(gameTime = gameTime)

            Spacer(modifier = Modifier.height(32.dp))

            // 打卡状态和按钮
            CheckInSection(
                hasMorningCheckIn = checkInStatus.hasMorningCheckIn,
                hasOutsideCheckIn = checkInStatus.hasOutsideCheckIn,
                morningRecord = checkInStatus.morningRecord,
                outsideRecord = checkInStatus.outsideRecord,
                onMorningCheckIn = { viewModel.doMorningCheckIn() },
                onOutsideCheckIn = { viewModel.doOutsideCheckIn() }
            )

            Spacer(modifier = Modifier.weight(1f))

            // 底部导航按钮
            BottomNavigationButtons(
                onNavigateToRecords = onNavigateToRecords,
                onNavigateToStats = onNavigateToStats
            )
        }

        // 打卡结果弹窗
        checkInResult?.let { result ->
            CheckInResultDialog(
                result = result,
                onDismiss = { viewModel.clearCheckInResult() }
            )
        }
    }
}

@Composable
fun GameTimeCard(gameTime: Int) {
    val progress by remember { mutableFloatStateOf((gameTime.toFloat() / 120f).coerceIn(0f, 1f)) }
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(1000),
        label = "progress"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            // 进度圈
            CircularProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier.size(160.dp),
                strokeWidth = 12.dp,
                trackColor = BackgroundCream,
                color = if (gameTime > 30) PrimaryGreen else WarningYellow
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.SportsEsports,
                    contentDescription = "游戏时间",
                    modifier = Modifier.size(40.dp),
                    tint = PrimaryGreen
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "$gameTime",
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryGreen
                )
                Text(
                    text = "分钟",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
fun CheckInSection(
    hasMorningCheckIn: Boolean,
    hasOutsideCheckIn: Boolean,
    morningRecord: com.kidscheckin.game.data.local.entity.CheckInRecord?,
    outsideRecord: com.kidscheckin.game.data.local.entity.CheckInRecord?,
    onMorningCheckIn: () -> Unit,
    onOutsideCheckIn: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 起床打卡
        CheckInButton(
            icon = Icons.Default.WbSunny,
            title = "起床打卡",
            targetTime = "07:10",
            isChecked = hasMorningCheckIn,
            checkInTime = morningRecord?.checkInTime?.toLocalTime()?.toString(),
            timeChange = morningRecord?.gameTimeChange,
            onClick = onMorningCheckIn,
            isEnabled = !hasMorningCheckIn
        )

        Spacer(modifier = Modifier.height(20.dp))

        // 出门打卡
        CheckInButton(
            icon = Icons.Default.DirectionsWalk,
            title = "出门打卡",
            targetTime = "07:55",
            isChecked = hasOutsideCheckIn,
            checkInTime = outsideRecord?.checkInTime?.toLocalTime()?.toString(),
            timeChange = outsideRecord?.gameTimeChange,
            onClick = onOutsideCheckIn,
            isEnabled = !hasOutsideCheckIn
        )
    }
}

@Composable
fun CheckInButton(
    icon: ImageVector,
    title: String,
    targetTime: String,
    isChecked: Boolean,
    checkInTime: String?,
    timeChange: Int?,
    onClick: () -> Unit,
    isEnabled: Boolean
) {
    val buttonColor = if (isChecked) SuccessGreen else PrimaryGreen

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isChecked) SuccessGreen.copy(alpha = 0.1f) else Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        onClick = { if (isEnabled) onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 图标
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(buttonColor.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    modifier = Modifier.size(32.dp),
                    tint = buttonColor
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // 文字信息
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "目标时间: $targetTime",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                if (isChecked && checkInTime != null && timeChange != null) {
                    Text(
                        text = "打卡时间: $checkInTime",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PrimaryGreen
                    )
                    Text(
                        text = if (timeChange >= 0) "+${timeChange}分钟" else "${timeChange}分钟",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (timeChange >= 0) SuccessGreen else ErrorRed
                    )
                }
            }

            // 状态图标
            if (isChecked) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "已完成",
                    modifier = Modifier.size(40.dp),
                    tint = SuccessGreen
                )
            } else {
                Icon(
                    imageVector = Icons.Default.RadioButtonUnchecked,
                    contentDescription = "未打卡",
                    modifier = Modifier.size(40.dp),
                    tint = TextSecondary
                )
            }
        }
    }
}

@Composable
fun BottomNavigationButtons(
    onNavigateToRecords: () -> Unit,
    onNavigateToStats: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        OutlinedButton(
            onClick = onNavigateToRecords,
            modifier = Modifier.weight(1f).padding(end = 8.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = PrimaryGreen
            )
        ) {
            Icon(Icons.Default.List, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("打卡记录")
        }

        OutlinedButton(
            onClick = onNavigateToStats,
            modifier = Modifier.weight(1f).padding(start = 8.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = PrimaryGreen
            )
        ) {
            Icon(Icons.Default.BarChart, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("本周统计")
        }
    }
}

@Composable
fun CheckInResultDialog(
    result: CheckInResultState,
    onDismiss: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (result != null) 1f else 0f,
        animationSpec = tween(300),
        label = "scale"
    )

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .scale(scale)
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 图标动画
                AnimatedVisibility(
                    visible = true,
                    enter = scaleIn() + fadeIn(),
                    exit = scaleOut() + fadeOut()
                ) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(
                                if (result.isPositive) SuccessGreen.copy(alpha = 0.2f)
                                else ErrorRed.copy(alpha = 0.2f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (result.isPositive) Icons.Default.Add else Icons.Default.Remove,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = if (result.isPositive) SuccessGreen else ErrorRed
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // 时间变化显示
                Text(
                    text = if (result.gameTimeChange >= 0) "+${result.gameTimeChange}" else "${result.gameTimeChange}",
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (result.isPositive) SuccessGreen else ErrorRed
                )
                Text(
                    text = "分钟",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 打卡类型
                Text(
                    text = if (result.type == CheckInType.MORNING) "起床打卡" else "出门打卡",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                Text(
                    text = "打卡时间: ${result.checkInTime}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                ) {
                    Text(
                        text = "知道了",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }
        }
    }
}

// 预览函数
@Preview(showBackground = true, device = "spec:width=411dp,height=891dp,dpi=420")
@Composable
fun HomeScreenPreview() {
    KidsCheckInTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "今日打卡",
                    style = MaterialTheme.typography.headlineLarge,
                    color = TextPrimary,
                    modifier = Modifier.padding(top = 16.dp)
                )

                Spacer(modifier = Modifier.height(32.dp))

                // 游戏时间卡片预览
                GameTimeCard(gameTime = 75)

                Spacer(modifier = Modifier.height(32.dp))

                // 打卡区域预览
                CheckInSection(
                    hasMorningCheckIn = true,
                    hasOutsideCheckIn = false,
                    morningRecord = com.kidscheckin.game.data.local.entity.CheckInRecord(
                        id = 1,
                        date = java.time.LocalDateTime.now().toLocalDate(),
                        type = CheckInType.MORNING,
                        checkInTime = java.time.LocalDateTime.now(),
                        gameTimeChange = 15
                    ),
                    outsideRecord = null,
                    onMorningCheckIn = {},
                    onOutsideCheckIn = {}
                )

                Spacer(modifier = Modifier.weight(1f))

                // 底部导航
                BottomNavigationButtons(
                    onNavigateToRecords = {},
                    onNavigateToStats = {}
                )
            }
        }
    }
}
