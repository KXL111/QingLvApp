package com.qinglv.fit.ui.progress

import com.qinglv.fit.ui.components.FocusCard
import com.qinglv.fit.ui.components.FocusDialog
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalUriHandler
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qinglv.fit.data.model.BodyMetric
import com.qinglv.fit.data.model.CheckInRecord
import com.qinglv.fit.domain.FitnessAnalytics
import com.qinglv.fit.domain.MetricDetailSummary
import com.qinglv.fit.domain.MetricTrendStats
import com.qinglv.fit.domain.TrendPoint
import com.qinglv.fit.ui.MainUiState
import com.qinglv.fit.ui.components.AnimatedMetricNumber
import com.qinglv.fit.ui.components.AppleActivityRing
import com.qinglv.fit.ui.components.AppleMotion
import com.qinglv.fit.ui.components.AppleStaggeredAppear
import com.qinglv.fit.ui.components.DateUtils
import com.qinglv.fit.ui.components.PressablePillButton
import com.qinglv.fit.ui.components.SegmentedPillToggle
import com.qinglv.fit.ui.components.SoftCard
import com.qinglv.fit.ui.components.TrendLineChart
import com.qinglv.fit.ui.theme.AppleGreen
import com.qinglv.fit.ui.theme.AppleGreenSoft
import com.qinglv.fit.ui.theme.AppleObsidian
import com.qinglv.fit.ui.theme.AppleOrange
import com.qinglv.fit.ui.theme.accentColor
import com.qinglv.fit.ui.theme.AppleGreenLight
import com.qinglv.fit.ui.theme.AmberTerracotta
import com.qinglv.fit.ui.theme.HairlineSand
import com.qinglv.fit.ui.theme.InkCharcoal
import com.qinglv.fit.ui.theme.InkMist
import com.qinglv.fit.ui.theme.InkSlate
import com.qinglv.fit.ui.theme.PureIvory
import com.qinglv.fit.ui.theme.SageGreen
import com.qinglv.fit.ui.theme.SageSoft
import com.qinglv.fit.ui.theme.SoftCoral
import com.qinglv.fit.ui.theme.SoftCoralBg
import com.qinglv.fit.ui.theme.SoftLinen
import com.qinglv.fit.ui.theme.TabularNumberStyle
import com.qinglv.fit.ui.theme.WarmPorcelain
import java.time.LocalDate
import java.time.YearMonth
import kotlin.math.abs

@Composable
fun ProgressScreen(
    uiState: MainUiState,
    onToggleTodayCheckIn: () -> Unit,
    onToggleManualDayCheckIn: (Long) -> Unit,
    onLoadSampleData: () -> Unit,
    onClearAllData: () -> Unit,
    onChartScrubActiveChange: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var menuExpanded by remember { mutableStateOf(false) }
    var showAttributionDialog by remember { mutableStateOf(false) }
    var showSampleConfirm by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }
    var showExpandedChart by remember { mutableStateOf(false) }

    var selectedMetricId by rememberSaveable { mutableStateOf(uiState.metrics.firstOrNull()?.id ?: "weight") }
    var rangeIndex by rememberSaveable { mutableIntStateOf(1) } // 0=7天, 1=30天, 2=90天, 3=全部
    val rangeOptions = remember { listOf("7天" to 7, "30天" to 30, "90天" to 90, "全部" to null) }

    var calendarExpanded by remember { mutableStateOf(false) }
    var scrubbedPoint by remember(selectedMetricId, rangeIndex, uiState.records) { mutableStateOf<TrendPoint?>(null) }
    var currentMonth by remember { mutableStateOf(YearMonth.from(LocalDate.ofEpochDay(uiState.todayEpochDay))) }
    var selectedCalendarDay by remember { mutableStateOf<Long?>(uiState.todayEpochDay) }

    LaunchedEffect(uiState.metrics) {
        if (uiState.metrics.isNotEmpty() && uiState.metrics.none { it.id == selectedMetricId }) {
            selectedMetricId = uiState.metrics.first().id
        }
    }

    DisposableEffect(showExpandedChart) {
        if (showExpandedChart) onChartScrubActiveChange(true)
        onDispose { if (showExpandedChart) onChartScrubActiveChange(false) }
    }

    val activeMetric: BodyMetric? = uiState.metrics.firstOrNull { it.id == selectedMetricId }
        ?: uiState.metrics.firstOrNull()
    val trendStats = remember(uiState.records, activeMetric?.id, rangeIndex, uiState.todayEpochDay) {
        val metricRecords = activeMetric?.let { uiState.recordsFor(it.id) } ?: emptyList()
        FitnessAnalytics.calculateMetricStats(
            records = metricRecords,
            rangeDays = rangeOptions[rangeIndex].second,
            todayEpochDay = uiState.todayEpochDay
        )
    }

    val streak = uiState.streakSummary
    val calArrowRot by animateFloatAsState(
        targetValue = if (calendarExpanded) 180f else 0f,
        label = "calArrow"
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(WarmPorcelain),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Minimal Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "数据趋势",
                    style = MaterialTheme.typography.headlineMedium,
                    color = InkCharcoal
                )

                Box {
                    IconButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(PureIvory)
                            .border(1.dp, HairlineSand, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreHoriz,
                            contentDescription = "更多选项",
                            tint = InkCharcoal
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        modifier = Modifier.background(PureIvory)
                    ) {
                        DropdownMenuItem(
                            text = { Text("加载 30 天示例数据") },
                            onClick = {
                                menuExpanded = false
                                showSampleConfirm = true
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("清空全部记录", color = SoftCoral) },
                            onClick = {
                                menuExpanded = false
                                showClearConfirm = true
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("素材署名与隐私说明") },
                            onClick = {
                                menuExpanded = false
                                showAttributionDialog = true
                            }
                        )
                    }
                }
            }
        }

        item {
            val tint = activeMetric?.accentColor() ?: AppleGreen
            SoftCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                Column(Modifier.background(Brush.verticalGradient(
                    listOf(tint.copy(alpha = 0.085f), Color.Transparent, Color.Transparent)
                )).padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            uiState.metrics.forEach { metric ->
                                val isSelected = metric.id == activeMetric?.id
                                val bg by animateColorAsState(
                                    targetValue = if (isSelected) {
                                        if (metric.isBuiltIn) metric.accentColor() else AppleObsidian
                                    } else SoftLinen,
                                    animationSpec = tween(160),
                                    label = "metricChipBg"
                                )
                                val fg by animateColorAsState(
                                    targetValue = if (isSelected) PureIvory else InkCharcoal,
                                    animationSpec = tween(160),
                                    label = "metricChipFg"
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(bg)
                                        .clickable { selectedMetricId = metric.id }
                                        .padding(horizontal = 13.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = metric.name,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = fg
                                    )
                                }
                            }
                        }
                        if (activeMetric != null) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(SoftLinen)
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        scrubbedPoint = null
                                        showExpandedChart = true
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.OpenInFull,
                                    contentDescription = "放大趋势图",
                                    tint = InkSlate,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    SegmentedPillToggle(
                        options = rangeOptions.map { it.first },
                        selectedIndex = rangeIndex,
                        activeTextColor = AppleObsidian,
                        onSelect = { rangeIndex = it },
                        height = 36.dp
                    )

                    if (activeMetric != null) {
                        val accent = activeMetric.accentColor()
                        val displayVal = scrubbedPoint?.value ?: trendStats.latestValue
                        val shown = scrubbedPoint ?: trendStats.points.lastOrNull()
                        val change = trendStats.delta
                        if (shown != null && displayVal != null) {
                            Row(Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 4.dp),
                                verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    val date = DateUtils.relativeOrDateLabel(shown.dateEpochDay, uiState.todayEpochDay)
                                    Text(if (scrubbedPoint == null) "最近记录 · $date" else date,
                                        fontSize = 12.sp, color = InkSlate)
                                    Row(verticalAlignment = Alignment.Bottom) {
                                        AnimatedMetricNumber(
                                            value = displayVal,
                                            formatter = FitnessAnalytics::formatMetricValue,
                                            style = TabularNumberStyle.copy(fontSize = 42.sp, lineHeight = 48.sp,
                                                fontWeight = FontWeight.Bold, letterSpacing = (-1.3).sp, color = InkCharcoal)
                                        )
                                        Text(activeMetric.unit, color = InkSlate, fontWeight = FontWeight.Medium,
                                            fontSize = 15.sp, modifier = Modifier.padding(start = 5.dp, bottom = 6.dp))
                                    }
                                }
                                if (change != null) {
                                    val flat = abs(change) < 0.001
                                    val improved = !flat && (change < 0) == activeMetric.lowerIsBetter
                                    val deltaUnit = if (activeMetric.id == "body_fat") "百分点" else activeMetric.unit
                                    val ink = if (improved) AppleGreen else InkSlate
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("区间变化", fontSize = 12.sp, color = InkSlate)
                                        Spacer(Modifier.height(5.dp))
                                        Row(Modifier.clip(RoundedCornerShape(14.dp))
                                            .background(if (improved) AppleGreenSoft else SoftLinen)
                                            .padding(horizontal = 12.dp, vertical = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically) {
                                            Text(if (flat) "持平" else FitnessAnalytics.formatDelta(change, deltaUnit),
                                                fontSize = 17.sp, fontWeight = FontWeight.Bold, color = ink)
                                        }
                                    }
                                }
                            }
                        }

                        TrendLineChart(
                            points = trendStats.points,
                            unit = activeMetric.unit,
                            accentColor = accent,
                            onChartTap = {
                                scrubbedPoint = null
                                showExpandedChart = true
                            },
                            onScrubChange = { scrubbedPoint = it },
                            onScrubActiveChange = onChartScrubActiveChange
                        )
                    }
                }
            }
        }

        // Compact Check-In Streak Card with Apple Fitness Activity Ring + default-collapsed calendar
        item {
            val last7Checked = remember(uiState.checkIns, uiState.todayEpochDay) {
                val start = uiState.todayEpochDay - 6L
                uiState.checkIns.values.count { it.isChecked && it.dateEpochDay in start..uiState.todayEpochDay }
            }
            AppleStaggeredAppear(index = 0) {
                SoftCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(50.dp)) {
                                        AppleActivityRing(
                                            progress = (last7Checked / 7f).coerceIn(0f, 1f),
                                            startColor = AppleGreen,
                                            endColor = AppleGreenLight,
                                            trackColor = AppleGreenSoft,
                                            strokeWidth = 7.dp,
                                            pulseKey = streak.checkedToday,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        Text(
                                            text = "$last7Checked/7",
                                            style = TabularNumberStyle.copy(
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = AppleGreen
                                            )
                                        )
                                    }
    
                                    Text("近7天", color = InkSlate, fontSize = 11.sp)
                                }
                                Column {
                                    Row(verticalAlignment = Alignment.Bottom) {
                                        Text("连续 ", fontSize = 13.sp, color = InkSlate, modifier = Modifier.padding(bottom = 5.dp))
                                        AnimatedMetricNumber(
                                            value = streak.currentStreak.toDouble(),
                                            formatter = { "${kotlin.math.round(it).toInt()}" },
                                            style = TabularNumberStyle.copy(
                                                fontSize = 34.sp,
                                                lineHeight = 38.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = InkCharcoal
                                            )
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = "天",
                                            fontSize = 13.sp,
                                            color = InkSlate,
                                            modifier = Modifier.padding(bottom = 5.dp)
                                        )
                                    }
                                    Text(
                                        text = if (!streak.checkedToday && streak.currentStreak > 0) "截至昨天" else "截至今天",
                                        fontSize = 12.sp,
                                        color = InkMist
                                    )
                                }
                            }

                            PressablePillButton(
                                text = if (streak.checkedToday) "已打卡" else "打卡",
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    if (streak.checkedToday) {
                                        currentMonth = YearMonth.from(LocalDate.ofEpochDay(uiState.todayEpochDay))
                                        selectedCalendarDay = uiState.todayEpochDay
                                        calendarExpanded = !calendarExpanded
                                    } else onToggleTodayCheckIn()
                                },
                                leadingIcon = if (streak.checkedToday) Icons.Rounded.Check else null,
                                containerColor = if (streak.checkedToday) AppleGreenSoft else AppleObsidian,
                                contentColor = if (streak.checkedToday) AppleGreen else PureIvory,
                                height = 40.dp
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(0.6.dp)
                                .background(HairlineSand)
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { calendarExpanded = !calendarExpanded }
                                .padding(horizontal = 20.dp, vertical = 11.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "打卡日历 · 累计 ${streak.totalDays} 天 · 最长 ${streak.bestStreak} 天",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = InkSlate
                            )
                            Icon(
                                imageVector = Icons.Rounded.ExpandMore,
                                contentDescription = if (calendarExpanded) "收起日历" else "展开日历",
                                tint = InkMist,
                                modifier = Modifier
                                    .size(18.dp)
                                    .rotate(calArrowRot)
                            )
                        }

                        AnimatedVisibility(
                            visible = calendarExpanded,
                            enter = expandVertically(AppleMotion.smooth()) + fadeIn(tween(200)),
                            exit = shrinkVertically(AppleMotion.smooth()) + fadeOut(tween(150))
                        ) {
                            MonthlyCheckInCalendarContent(
                                yearMonth = currentMonth,
                                todayEpochDay = uiState.todayEpochDay,
                                checkIns = uiState.checkIns,
                                selectedDay = selectedCalendarDay,
                                onPrevMonth = { currentMonth = currentMonth.minusMonths(1) },
                                onNextMonth = {
                                    if (currentMonth < YearMonth.from(LocalDate.ofEpochDay(uiState.todayEpochDay))) {
                                        currentMonth = currentMonth.plusMonths(1)
                                    }
                                },
                                onResetMonth = {
                                    currentMonth = YearMonth.from(LocalDate.ofEpochDay(uiState.todayEpochDay))
                                },
                                onSelectDay = { selectedCalendarDay = it },
                                onToggleManualForDay = onToggleManualDayCheckIn
                            )
                        }
                    }
                }
            }
        }

        if (!uiState.hasAnyUserData) {
            item {
                SoftCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = SoftLinen,
                    borderColor = HairlineSand,
                    cornerRadius = 18.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "加载 30 天示例数据体验？",
                            fontSize = 13.sp,
                            color = InkSlate
                        )
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(PureIvory)
                                .clickable { showSampleConfirm = true }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "加载示例",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = SageGreen
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSampleConfirm) {
        FocusDialog(
            onDismissRequest = { showSampleConfirm = false },
            title = { Text("加载 30 天示例数据？") },
            text = { Text("将清空现有身体记录、跑步记录、打卡、训练参数及动作进度，再写入示例数据。此操作无法撤销。") },
            confirmButton = { TextButton(onClick = {
                showSampleConfirm = false
                onLoadSampleData()
            }) { Text("覆盖并加载", color = SoftCoral) } },
            dismissButton = { TextButton(onClick = { showSampleConfirm = false }) { Text("取消") } },
            containerColor = PureIvory
        )
    }

    if (showClearConfirm) {
        FocusDialog(
            onDismissRequest = { showClearConfirm = false },
            containerColor = PureIvory,
            title = { Text("清空全部记录？", fontWeight = FontWeight.SemiBold) },
            text = { Text("将清除所有身体数据、自定义指标、跑步记录、训练参数、动作选择与打卡历史。") },
            confirmButton = {
                TextButton(onClick = {
                    onClearAllData()
                    showClearConfirm = false
                }) {
                    Text("确认清空", color = SoftCoral, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text("取消", color = InkSlate)
                }
            }
        )
    }

    if (showExpandedChart && activeMetric != null) {
        val detail = remember(trendStats.points) {
            FitnessAnalytics.calculateMetricDetail(trendStats.points)
        }
        FocusCard(onDismiss = { showExpandedChart = false }) {
            ExpandedTrendCardContent(
                activeMetric = activeMetric,
                rangeLabel = rangeOptions[rangeIndex].first,
                trendStats = trendStats,
                detail = detail,
                todayEpochDay = uiState.todayEpochDay,
                onClose = { showExpandedChart = false }
            )
        }
    }

    if (showAttributionDialog) {
        val links = LocalUriHandler.current
        val context = LocalContext.current
        FocusDialog(
            onDismissRequest = { showAttributionDialog = false },
            containerColor = PureIvory,
            title = { Text("关于「轻律」", fontWeight = FontWeight.SemiBold) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Text("训练和身体记录保存在本机。下方链接通过浏览器打开。")
                    Text("Exercise data by RepDB (repdb.co)", color = AppleObsidian,
                        modifier = Modifier.clickable {
                            try {
                                links.openUri("https://repdb.co")
                            } catch (_: IllegalArgumentException) {
                                Toast.makeText(context, "未找到可用浏览器", Toast.LENGTH_SHORT).show()
                            }
                        }.padding(vertical = 12.dp))
                    Text("动作示范图来自 RepDB 免费版。居家动作选型参考 openGym 文字目录，未使用其授权图片和动画。肌群轮廓来自 MuscleMap（MIT）。")
                }
            },
            confirmButton = {
                TextButton(onClick = { showAttributionDialog = false }) {
                    Text("知道了", color = SageGreen, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }
}

@Composable
private fun ExpandedTrendCardContent(
    activeMetric: BodyMetric,
    rangeLabel: String,
    trendStats: MetricTrendStats,
    detail: MetricDetailSummary,
    todayEpochDay: Long,
    onClose: () -> Unit
) {
    val accent = activeMetric.accentColor()
    val deltaUnit = if (activeMetric.id == "body_fat") "百分点" else activeMetric.unit
    var expandedScrub by remember(activeMetric.id, rangeLabel, trendStats.points) {
        mutableStateOf<TrendPoint?>(null)
    }

    val scrubDelta = remember(expandedScrub, trendStats.points) {
        val current = expandedScrub ?: return@remember null
        val idx = trendStats.points.indexOfFirst { it.dateEpochDay == current.dateEpochDay }
        if (idx > 0) current.value - trendStats.points[idx - 1].value else null
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(accent.copy(alpha = 0.085f), Color.Transparent, Color.Transparent)
                )
            )
            .padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 22.dp)
    ) {
        // Minimal header: current metric + range label & close button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(accent)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${activeMetric.name} · $rangeLabel",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = InkCharcoal
                )
            }
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(SoftLinen)
                    .clickable(onClick = onClose),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "关闭",
                    tint = InkCharcoal,
                    modifier = Modifier.size(17.dp)
                )
            }
        }

        // Hero value + interval change
        val displayVal = expandedScrub?.value ?: trendStats.latestValue
        val shown = expandedScrub ?: trendStats.points.lastOrNull()
        val change = trendStats.delta
        if (shown != null && displayVal != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    val date = DateUtils.relativeOrDateLabel(shown.dateEpochDay, todayEpochDay)
                    val dateLine = when {
                        expandedScrub == null -> "最近记录 · $date"
                        scrubDelta != null && abs(scrubDelta) >= 0.001 ->
                            "$date · 较前次 ${FitnessAnalytics.formatDelta(scrubDelta, deltaUnit)}"
                        else -> date
                    }
                    Text(
                        text = dateLine,
                        style = TabularNumberStyle.copy(fontSize = 12.sp, color = InkSlate)
                    )
                    Row(verticalAlignment = Alignment.Bottom) {
                        AnimatedMetricNumber(
                            value = displayVal,
                            formatter = FitnessAnalytics::formatMetricValue,
                            style = TabularNumberStyle.copy(
                                fontSize = 36.sp,
                                lineHeight = 42.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-1.1).sp,
                                color = InkCharcoal
                            )
                        )
                        Text(
                            text = activeMetric.unit,
                            color = InkSlate,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(start = 5.dp, bottom = 5.dp)
                        )
                    }
                }
                if (change != null) {
                    val flat = abs(change) < 0.001
                    val improved = !flat && (change < 0) == activeMetric.lowerIsBetter
                    val ink = if (improved) AppleGreen else InkSlate
                    Column(horizontalAlignment = Alignment.End) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (improved) AppleGreenSoft else SoftLinen)
                                .padding(horizontal = 11.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = if (flat) "持平" else FitnessAnalytics.formatDelta(change, deltaUnit),
                                style = TabularNumberStyle.copy(
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ink
                                )
                            )
                        }
                        if (detail.percentChange != null && !flat) {
                            Spacer(modifier = Modifier.height(4.dp))
                            val pct = FitnessAnalytics.formatDelta(detail.percentChange, "%").replace(" %", "%")
                            Text(
                                text = "较起点 $pct",
                                style = TabularNumberStyle.copy(fontSize = 11.sp, color = InkMist)
                            )
                        }
                    }
                }
            }
        }

        // Pure expanded interactive chart with on-chart Mean, High/Low, all nodes & scrub tooltip
        TrendLineChart(
            points = trendStats.points,
            unit = activeMetric.unit,
            accentColor = accent,
            chartHeight = 300.dp,
            averageValue = detail.averageValue,
            detailed = true,
            onScrubChange = { expandedScrub = it }
        )
    }
}

@Composable
private fun MonthlyCheckInCalendarContent(
    yearMonth: YearMonth,
    todayEpochDay: Long,
    checkIns: Map<Long, CheckInRecord>,
    selectedDay: Long?,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onResetMonth: () -> Unit,
    onSelectDay: (Long) -> Unit,
    onToggleManualForDay: (Long) -> Unit
) {
    val firstDay = yearMonth.atDay(1)
    val startOffset = firstDay.dayOfWeek.value - 1
    val totalDays = yearMonth.lengthOfMonth()
    val maxMonth = YearMonth.from(LocalDate.ofEpochDay(todayEpochDay))

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 18.dp, end = 18.dp, bottom = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                LegendDot(color = AppleGreen, label = "无氧/打卡")
                LegendDot(color = AppleOrange, label = "有氧")
                LegendDot(color = InkCharcoal, label = "双练")
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (yearMonth < maxMonth) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(SoftLinen)
                            .clickable(onClick = onResetMonth)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "本月",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = AppleObsidian
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                }
                IconButton(onClick = onPrevMonth, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Rounded.ChevronLeft, contentDescription = "上个月", tint = InkCharcoal)
                }
                Text(
                    text = DateUtils.monthTitle(yearMonth),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = InkCharcoal
                )
                IconButton(
                    onClick = onNextMonth,
                    enabled = yearMonth < maxMonth,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        Icons.Rounded.ChevronRight,
                        contentDescription = "下个月",
                        tint = if (yearMonth < maxMonth) InkCharcoal else InkMist
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            listOf("一", "二", "三", "四", "五", "六", "日").forEach { w ->
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Text(text = w, fontSize = 11.sp, color = InkMist)
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))

        val totalCells = startOffset + totalDays
        val rows = (totalCells + 6) / 7
        for (r in 0 until rows) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp)
            ) {
                for (c in 0 until 7) {
                    val cellIdx = r * 7 + c
                    val dayNum = cellIdx - startOffset + 1
                    if (dayNum < 1 || dayNum > totalDays) {
                        Spacer(modifier = Modifier.weight(1f))
                    } else {
                        val date = yearMonth.atDay(dayNum)
                        val epochDay = date.toEpochDay()
                        val isFuture = epochDay > todayEpochDay
                        val isToday = epochDay == todayEpochDay
                        val isSelected = epochDay == selectedDay
                        val record = checkIns[epochDay]

                        val bgColor = when {
                            record == null -> Color.Transparent
                            record.hasStrength && record.hasCardio -> InkCharcoal
                            record.hasCardio -> AppleOrange
                            record.isChecked -> AppleGreen
                            else -> Color.Transparent
                        }
                        val textColor = when {
                            record != null && record.isChecked -> PureIvory
                            isFuture -> InkMist.copy(alpha = 0.55f)
                            else -> InkCharcoal
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .padding(3.dp)
                                .clip(CircleShape)
                                .background(bgColor)
                                .then(
                                    when {
                                        isSelected -> Modifier.border(2.dp, SageGreen, CircleShape)
                                        isToday && bgColor == Color.Transparent -> Modifier.border(1.dp, InkSlate.copy(alpha = 0.45f), CircleShape)
                                        else -> Modifier
                                    }
                                )
                                .clickable(enabled = !isFuture) { onSelectDay(epochDay) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$dayNum",
                                fontSize = 12.sp,
                                fontWeight = if (isToday || record != null) FontWeight.SemiBold else FontWeight.Normal,
                                color = textColor
                            )
                        }
                    }
                }
            }
        }

        selectedDay?.takeIf { it <= todayEpochDay }?.let { day ->
            val rec = checkIns[day]
            val tags = buildList {
                if (rec?.hasStrength == true) add("无氧")
                if (rec?.hasCardio == true) add("跑步机")
                if (rec?.hasManual == true) add("手动")
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(SoftLinen)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${DateUtils.relativeOrDateLabel(day, todayEpochDay)} · ${if (tags.isEmpty()) "未打卡" else tags.joinToString("/")}",
                    fontSize = 12.sp,
                    color = InkCharcoal
                )
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (rec?.hasManual == true) PureIvory else SageGreen)
                        .clickable { onToggleManualForDay(day) }
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = if (rec?.hasManual == true) "取消手动打卡" else if (day == todayEpochDay) "手动打卡" else "补卡",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (rec?.hasManual == true) InkSlate else PureIvory
                    )
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(text = label, fontSize = 11.sp, color = InkSlate)
    }
}
