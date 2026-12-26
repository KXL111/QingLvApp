package com.qinglv.fit.ui.record

import com.qinglv.fit.ui.components.FocusSheet
import com.qinglv.fit.ui.components.FocusDialog
import com.qinglv.fit.ui.theme.accentColor
import com.qinglv.fit.ui.components.FocusBanner
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qinglv.fit.data.ExerciseCatalog
import com.qinglv.fit.data.model.BodyMetric
import com.qinglv.fit.data.model.BodyRecord
import com.qinglv.fit.domain.FitnessAnalytics
import com.qinglv.fit.ui.MainUiState
import com.qinglv.fit.ui.components.AnimatedMetricNumber
import com.qinglv.fit.ui.components.AppleRulerPicker
import com.qinglv.fit.ui.components.AppleStaggeredAppear
import com.qinglv.fit.ui.components.CollapsibleSection
import com.qinglv.fit.ui.components.DateUtils
import com.qinglv.fit.ui.components.MiniSparkline
import com.qinglv.fit.ui.components.PressablePillButton
import com.qinglv.fit.ui.components.SegmentedPillToggle
import com.qinglv.fit.ui.components.SoftCard
import com.qinglv.fit.ui.components.StatusPill
import com.qinglv.fit.ui.components.applePressable
import com.qinglv.fit.ui.theme.AppleGreen
import com.qinglv.fit.ui.theme.AppleGreenSoft
import com.qinglv.fit.ui.theme.AppleObsidian
import com.qinglv.fit.ui.theme.AppleRed
import com.qinglv.fit.ui.theme.AppleRedSoft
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
import kotlin.math.abs

@Composable
fun RecordScreen(
    uiState: MainUiState,
    onAddMetric: (String, String, Long, Boolean) -> Unit,
    onDeleteMetric: (BodyMetric) -> Unit,
    onAddBodyRecords: (List<Pair<String, Double>>, Long, String) -> Unit,
    onUpdateBodyRecord: (BodyRecord, Double, Long, String) -> Unit,
    onDeleteBodyRecord: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddMetricSheet by remember { mutableStateOf(false) }
    var logMetricTarget by remember { mutableStateOf<BodyMetric?>(null) }
    var showBatchLogSheet by remember { mutableStateOf(false) }
    var editingRecord by remember { mutableStateOf<BodyRecord?>(null) }
    var metricPendingDelete by remember { mutableStateOf<BodyMetric?>(null) }
    var pendingRecord by remember { mutableStateOf<BodyRecord?>(null) }
    var historyExpanded by remember { mutableStateOf(false) }

    val metricMap = remember(uiState.metrics) {
        uiState.metrics.associateBy { it.id }
    }

    val groupedHistory = remember(uiState.records) {
        uiState.records
            .groupBy { it.dateEpochDay }
            .toSortedMap(compareByDescending { it })
            .entries
            .take(14)
            .toList()
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(WarmPorcelain),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween) {
                Text("身体记录", style = MaterialTheme.typography.headlineMedium, color = InkCharcoal)
                Text(DateUtils.todayLabel(uiState.todayEpochDay), fontSize = 14.sp, color = InkSlate)
            }
        }
        item {
            val logged = uiState.records.asSequence().filter { it.dateEpochDay == uiState.todayEpochDay }
                .map { it.metricId }.toSet()
            val missing = uiState.metrics.filterNot { it.id in logged }
            FocusBanner(
                headline = if (uiState.metrics.isEmpty()) "添加首个指标"
                    else "今日记录",
                count = if (uiState.metrics.isEmpty()) null else "${uiState.metrics.size - missing.size} / ${uiState.metrics.size}",
                progress = if (uiState.metrics.isEmpty()) null else
                    (uiState.metrics.size - missing.size).toFloat() / uiState.metrics.size,
                action = if (uiState.metrics.isEmpty()) "添加指标" else "批量记录"
            ) {
                if (uiState.metrics.isEmpty()) showAddMetricSheet = true else showBatchLogSheet = true
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween) {
                Text("单项记录", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = InkCharcoal)
                Text("+ 添加指标", color = AppleObsidian, fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp, modifier = Modifier.clip(RoundedCornerShape(10.dp))
                        .clickable { showAddMetricSheet = true }
                        .padding(horizontal = 10.dp, vertical = 8.dp))
            }
        }

        items(uiState.metrics.size, key = { uiState.metrics[it].id }) { idx ->
            val metric = uiState.metrics[idx]
            val metricRecords = uiState.recordsFor(metric.id)
            AppleStaggeredAppear(index = idx) {
                MetricSummaryCard(
                    metric = metric,
                    records = metricRecords,
                    today = uiState.todayEpochDay,
                    onClick = { logMetricTarget = metric }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(2.dp))
            CollapsibleSection(
                title = "近期记录",
                subtitle = if (uiState.records.isEmpty()) "暂无" else "${groupedHistory.sumOf { it.value.size }} 条",
                expanded = historyExpanded,
                onToggle = { historyExpanded = !historyExpanded }
            ) {
                if (groupedHistory.isEmpty()) {
                    Text(
                        text = "还没有记录，点「批量记录」或任意指标卡片即可添加。",
                        fontSize = 13.sp,
                        color = InkSlate
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        groupedHistory.forEachIndexed { dayIdx, (epochDay, dayRecords) ->
                            if (dayIdx > 0) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(1.dp)
                                        .background(HairlineSand)
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = DateUtils.relativeOrDateLabel(epochDay, uiState.todayEpochDay),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = InkSlate
                                )
                                dayRecords.forEach { record ->
                                    val metric = metricMap[record.metricId]
                                    val accent = metric?.accentColor() ?: SageGreen
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { editingRecord = record }
                                            .padding(horizontal = 6.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(accent)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = metric?.name ?: "已删除指标",
                                                fontSize = 14.sp,
                                                color = InkCharcoal
                                            )
                                            if (record.note.isNotBlank()) {
                                                Text(
                                                    text = record.note,
                                                    fontSize = 11.sp,
                                                    color = InkMist,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                        Text(
                                            text = "${FitnessAnalytics.formatMetricValue(record.value)} ${metric?.unit ?: ""}",
                                            style = TabularNumberStyle.copy(
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = InkCharcoal
                                            )
                                        )
                                        IconButton(
                                            onClick = { editingRecord = record },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Edit,
                                                contentDescription = "编辑",
                                                tint = InkMist,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = { pendingRecord = record },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = "删除",
                                                tint = InkMist,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    pendingRecord?.let { record ->
        val metric = metricMap[record.metricId]
        FocusDialog(
            onDismissRequest = { pendingRecord = null },
            title = { Text("删除这条记录？") },
            text = { Text("${DateUtils.relativeOrDateLabel(record.dateEpochDay, uiState.todayEpochDay)} · ${metric?.name.orEmpty()} ${FitnessAnalytics.formatMetricValue(record.value)} ${metric?.unit.orEmpty()}") },
            confirmButton = { TextButton(onClick = {
                pendingRecord = null
                onDeleteBodyRecord(record.id)
            }) { Text("删除", color = SoftCoral) } },
            dismissButton = { TextButton(onClick = { pendingRecord = null }) { Text("取消") } },
            containerColor = PureIvory
        )
    }

    if (showAddMetricSheet) {
        AddMetricSheet(
            onDismiss = { showAddMetricSheet = false },
            onConfirm = { name, unit, colorHex, lowerIsBetter ->
                onAddMetric(name, unit, colorHex, lowerIsBetter)
                showAddMetricSheet = false
            }
        )
    }

    if (showBatchLogSheet) {
        LogBodyRecordSheet(
            metrics = uiState.metrics,
            focusMetric = null,
            todayEpochDay = uiState.todayEpochDay,
            onDismiss = { showBatchLogSheet = false },
            onDeleteFocusMetric = null,
            onSave = { entries, day, note ->
                onAddBodyRecords(entries, day, note)
                showBatchLogSheet = false
            }
        )
    }

    logMetricTarget?.let { target ->
        val latestVal = uiState.recordsFor(target.id).firstOrNull()?.value
        RulerLogSheet(
            metric = target,
            initialValue = latestVal,
            todayEpochDay = uiState.todayEpochDay,
            onDismiss = { logMetricTarget = null },
            onDeleteMetric = if (!target.isBuiltIn) {
                {
                    logMetricTarget = null
                    metricPendingDelete = target
                }
            } else null,
            onSave = { value, day, note ->
                onAddBodyRecords(listOf(target.id to value), day, note)
                logMetricTarget = null
            }
        )
    }

    editingRecord?.let { record ->
        val metric = metricMap[record.metricId]
        if (metric != null) {
            EditRecordDialog(
                record = record,
                metric = metric,
                todayEpochDay = uiState.todayEpochDay,
                onDismiss = { editingRecord = null },
                onSave = { newVal, newDay, newNote ->
                    onUpdateBodyRecord(record, newVal, newDay, newNote)
                    editingRecord = null
                },
                onDelete = {
                    pendingRecord = record
                    editingRecord = null
                }
            )
        }
    }

    metricPendingDelete?.let { metric ->
        FocusDialog(
            onDismissRequest = { metricPendingDelete = null },
            containerColor = PureIvory,
            title = { Text("删除指标「${metric.name}」？", fontWeight = FontWeight.SemiBold) },
            text = { Text("将同时移除该指标的历史记录，体重和体脂率不受影响。") },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteMetric(metric)
                    metricPendingDelete = null
                }) {
                    Text("删除", color = SoftCoral, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { metricPendingDelete = null }) {
                    Text("取消", color = InkSlate)
                }
            }
        )
    }
}

@Composable
private fun MetricSummaryCard(
    metric: BodyMetric,
    records: List<BodyRecord>,
    today: Long,
    onClick: () -> Unit
) {
    val accent = metric.accentColor()
    val (latestValue, delta) = remember(records) { FitnessAnalytics.calculateLatestDelta(records) }
    val sparkValues = remember(records) {
        records
            .groupBy { it.dateEpochDay }
            .mapValues { (_, list) -> list.maxByOrNull { it.createdAt }!!.value }
            .toSortedMap()
            .values
            .toList()
            .takeLast(7)
    }

    SoftCard(
        modifier = Modifier
            .fillMaxWidth()
            .applePressable(scaleDown = 0.975f, onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(accent)
                    )
                    Text(
                        text = metric.name,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = InkCharcoal
                    )
                    Text(
                        text = records.firstOrNull()?.let { DateUtils.relativeOrDateLabel(it.dateEpochDay, today) } ?: "点击记录",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = InkSlate
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(verticalAlignment = Alignment.Bottom) {
                    if (latestValue != null) {
                        AnimatedMetricNumber(
                            value = latestValue,
                            formatter = { FitnessAnalytics.formatMetricValue(it) },
                            style = TabularNumberStyle.copy(
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-0.8).sp,
                                color = InkCharcoal
                            )
                        )
                    } else {
                        Text(
                            text = "--",
                            style = TabularNumberStyle.copy(
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkCharcoal
                            )
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = metric.unit,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = InkSlate,
                        modifier = Modifier.padding(bottom = 5.dp)
                    )
                    if (delta != null) {
                        Spacer(modifier = Modifier.width(10.dp))
                        val isGood = if (metric.lowerIsBetter) delta <= 0.0 else delta >= 0.0
                        val badgeColor = if (abs(delta) < 0.001) InkSlate else if (isGood) AppleGreen else AppleRed
                        val badgeBg = if (abs(delta) < 0.001) SoftLinen else if (isGood) AppleGreenSoft else AppleRedSoft
                        StatusPill(
                            text = "${FitnessAnalytics.formatDelta(delta, metric.unit)}",
                            textColor = badgeColor,
                            backgroundColor = badgeBg,
                            modifier = Modifier.padding(bottom = 5.dp)
                        )
                    }
                }
            }

            MiniSparkline(
                values = sparkValues,
                lineColor = accent,
                modifier = Modifier
                    .width(92.dp)
                    .height(42.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddMetricSheet(
    onDismiss: () -> Unit,
    onConfirm: (String, String, Long, Boolean) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("cm") }
    var selectedColor by remember { mutableLongStateOf(ExerciseCatalog.metricColorPalette[2]) }
    var directionIndex by remember { mutableStateOf(0) }

    FocusSheet(onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(text = "添加身体指标", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ExerciseCatalog.metricPresets.forEach { preset ->
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(SoftLinen)
                            .clickable {
                                name = preset.name
                                unit = preset.unit
                                selectedColor = preset.colorHex
                                directionIndex = if (preset.lowerIsBetter) 0 else 1
                            }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "${preset.name} (${preset.unit})",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = InkCharcoal
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 12) name = it },
                    label = { Text("指标名称") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SageGreen,
                        unfocusedBorderColor = HairlineSand
                    ),
                    modifier = Modifier.weight(1.4f)
                )
                OutlinedTextField(
                    value = unit,
                    onValueChange = { if (it.length <= 6) unit = it },
                    label = { Text("单位") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SageGreen,
                        unfocusedBorderColor = HairlineSand
                    ),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            SegmentedPillToggle(
                options = listOf("下降更理想", "上升更理想"),
                selectedIndex = directionIndex,
                onSelect = { directionIndex = it }
            )

            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                ExerciseCatalog.metricColorPalette.forEach { hex ->
                    val isSelected = selectedColor == hex
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(hex))
                            .then(
                                if (isSelected) Modifier.border(3.dp, InkCharcoal, CircleShape)
                                else Modifier
                            )
                            .clickable { selectedColor = hex }
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))
            val canSubmit = name.trim().isNotEmpty() && unit.trim().isNotEmpty()
            PressablePillButton(
                text = "确认添加",
                onClick = { if (canSubmit) onConfirm(name, unit, selectedColor, directionIndex == 0) },
                containerColor = if (canSubmit) AppleObsidian else SoftLinen,
                contentColor = if (canSubmit) PureIvory else InkMist,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LogBodyRecordSheet(
    metrics: List<BodyMetric>,
    focusMetric: BodyMetric?,
    todayEpochDay: Long,
    onDismiss: () -> Unit,
    onDeleteFocusMetric: (() -> Unit)?,
    onSave: (List<Pair<String, Double>>, Long, String) -> Unit
) {
    var selectedDay by remember { mutableLongStateOf(todayEpochDay) }
    var note by remember { mutableStateOf("") }
    val inputs = remember { mutableStateMapOf<String, String>() }

    FocusSheet(onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = focusMetric?.let { "记录${it.name}" } ?: "记录身体数据",
                    style = MaterialTheme.typography.titleLarge
                )
                if (onDeleteFocusMetric != null) {
                    IconButton(onClick = onDeleteFocusMetric) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "删除指标",
                            tint = SoftCoral
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SoftLinen)
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { selectedDay -= 1L }) {
                    Icon(Icons.Rounded.ChevronLeft, contentDescription = "前一天", tint = InkCharcoal)
                }
                Text(
                    text = "${DateUtils.relativeOrDateLabel(selectedDay, todayEpochDay)} · ${DateUtils.shortDate(selectedDay)}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = InkCharcoal
                )
                IconButton(
                    onClick = { if (selectedDay < todayEpochDay) selectedDay += 1L },
                    enabled = selectedDay < todayEpochDay
                ) {
                    Icon(
                        Icons.Rounded.ChevronRight,
                        contentDescription = "后一天",
                        tint = if (selectedDay < todayEpochDay) InkCharcoal else InkMist
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            metrics.forEach { metric ->
                val raw = inputs[metric.id] ?: ""
                OutlinedTextField(
                    value = raw,
                    onValueChange = { str ->
                        if (str.isEmpty() || metricInput.matches(str)) {
                            inputs[metric.id] = str
                        }
                    },
                    label = { Text("${metric.name} (${metric.unit})") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = metric.accentColor(),
                        unfocusedBorderColor = HairlineSand
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                )
            }

            OutlinedTextField(
                value = note,
                onValueChange = { if (it.length <= 40) note = it },
                label = { Text("备注（可选）") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SageGreen,
                    unfocusedBorderColor = HairlineSand
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(18.dp))
            val validEntries = metrics.mapNotNull { m ->
                val v = inputs[m.id]?.toDoubleOrNull()
                if (v != null && v > 0.0) m.id to v else null
            }
            PressablePillButton(
                enabled = validEntries.isNotEmpty(),
                text = if (validEntries.size > 1) "保存 ${validEntries.size} 项" else "保存",
                onClick = { if (validEntries.isNotEmpty()) onSave(validEntries, selectedDay, note) },
                containerColor = if (validEntries.isNotEmpty()) AppleObsidian else SoftLinen,
                contentColor = if (validEntries.isNotEmpty()) PureIvory else InkMist,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RulerLogSheet(
    metric: BodyMetric,
    initialValue: Double?,
    todayEpochDay: Long,
    onDismiss: () -> Unit,
    onDeleteMetric: (() -> Unit)?,
    onSave: (Double, Long, String) -> Unit
) {
    val accent = metric.accentColor()
    val (minVal, maxVal, defaultVal, stepVal) = remember(metric.id, metric.unit, initialValue) {
        when {
            metric.id == "weight" -> listOf(30.0, 160.0, initialValue ?: 68.0, 0.1)
            metric.id == "body_fat" -> listOf(4.0, 50.0, initialValue ?: 20.0, 0.1)
            metric.unit == "bpm" -> listOf(35.0, 160.0, initialValue ?: 65.0, 1.0)
            metric.unit == "cm" -> listOf(20.0, 160.0, initialValue ?: 80.0, 0.5)
            else -> listOf(0.0, 200.0, initialValue ?: 50.0, 0.1)
        }
    }
    var selectedDay by remember { mutableLongStateOf(todayEpochDay) }
    var currentVal by remember { mutableStateOf(defaultVal.coerceIn(minVal, maxVal)) }
    var manualMode by remember { mutableStateOf(false) }
    var manualText by remember { mutableStateOf(TextFieldValue()) }
    val focusRequester = remember { FocusRequester() }
    val haptic = LocalHapticFeedback.current
    fun adjust(direction: Int) {
        currentVal = stepMetric(currentVal, stepVal, direction, minVal, maxVal)
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }
    var note by remember { mutableStateOf("") }

    FocusSheet(onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "记录${metric.name}",
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleLarge
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (onDeleteMetric != null) {
                        IconButton(onClick = onDeleteMetric) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "删除指标",
                                tint = SoftCoral
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.09f))
                            .clickable { selectedDay = if (selectedDay == todayEpochDay) todayEpochDay - 1L else todayEpochDay }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = DateUtils.relativeOrDateLabel(selectedDay, todayEpochDay),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = accent
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (!manualMode) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    MetricStepButton("−", "减少", currentVal > minVal, accent) { adjust(-1) }
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.weight(1f).clip(RoundedCornerShape(16.dp))
                            .clickable(onClickLabel = "输入数值") {
                                val value = FitnessAnalytics.formatMetricValue(currentVal).replace(',', '.')
                                manualText = TextFieldValue(value, selection = TextRange(0, value.length))
                                manualMode = true
                            }
                            .padding(vertical = 6.dp)
                    ) {
                        val display = FitnessAnalytics.formatMetricValue(currentVal)
                        Text(
                            text = display,
                            maxLines = 1,
                            style = TabularNumberStyle.copy(
                                fontSize = if (display.length > 5) 34.sp else 42.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-1.2).sp,
                                color = InkCharcoal
                            )
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = metric.unit,
                            fontSize = 15.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = FontWeight.Medium,
                            color = accent,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                    MetricStepButton("+", "增加", currentVal < maxVal, accent) { adjust(1) }
                }

                Spacer(modifier = Modifier.height(10.dp))

                AppleRulerPicker(
                    value = currentVal,
                    minValue = minVal,
                    maxValue = maxVal,
                    step = stepVal,
                    accentColor = accent,
                    onValueChange = { currentVal = it }
                )
            } else {
                LaunchedEffect(focusRequester) { focusRequester.requestFocus() }
                OutlinedTextField(
                    value = manualText,
                    onValueChange = { if (metricInput.matches(it.text)) manualText = it },
                    label = { Text("${metric.name} (${metric.unit})") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AppleObsidian,
                        unfocusedBorderColor = HairlineSand
                    ),
                    modifier = Modifier.fillMaxWidth().focusRequester(focusRequester)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "返回刻度尺",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = accent,
                    modifier = Modifier.clickable {
                        manualText.text.toDoubleOrNull()?.let { currentVal = it.coerceIn(minVal, maxVal) }
                        manualMode = false
                    }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = note,
                onValueChange = { if (it.length <= 40) note = it },
                label = { Text("备注（可选）") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AppleObsidian,
                    unfocusedBorderColor = HairlineSand
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(18.dp))
            val finalValue = if (manualMode) manualText.text.toDoubleOrNull() else currentVal
            val canSave = finalValue != null && finalValue > 0.0
            PressablePillButton(
                text = "保存记录",
                enabled = canSave,
                onClick = { if (canSave && finalValue != null) onSave(finalValue, selectedDay, note) },
                containerColor = if (canSave) AppleObsidian else SoftLinen,
                contentColor = if (canSave) PureIvory else InkMist,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun EditRecordDialog(
    record: BodyRecord,
    metric: BodyMetric,
    todayEpochDay: Long,
    onDismiss: () -> Unit,
    onSave: (Double, Long, String) -> Unit,
    onDelete: () -> Unit
) {
    var valueText by remember { mutableStateOf(FitnessAnalytics.formatMetricValue(record.value)) }
    var note by remember { mutableStateOf(record.note) }
    var day by remember { mutableLongStateOf(record.dateEpochDay) }

    FocusDialog(
        onDismissRequest = onDismiss,
        containerColor = PureIvory,
        title = { Text("编辑${metric.name}", fontWeight = FontWeight.SemiBold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SoftLinen),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { day -= 1L }) {
                        Icon(Icons.Rounded.ChevronLeft, contentDescription = "前一天")
                    }
                    Text(
                        text = DateUtils.relativeOrDateLabel(day, todayEpochDay),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    IconButton(
                        onClick = { if (day < todayEpochDay) day += 1L },
                        enabled = day < todayEpochDay
                    ) {
                        Icon(
                            Icons.Rounded.ChevronRight,
                            contentDescription = "后一天",
                            tint = if (day < todayEpochDay) InkCharcoal else InkMist
                        )
                    }
                }
                OutlinedTextField(
                    value = valueText,
                    onValueChange = { if (it.isEmpty() || metricInput.matches(it)) valueText = it },
                    label = { Text("数值 (${metric.unit})") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(14.dp)
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { if (it.length <= 40) note = it },
                    label = { Text("备注") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val parsed = valueText.toDoubleOrNull()
                if (parsed != null && parsed > 0.0) onSave(parsed, day, note)
            }) {
                Text("保存", color = SageGreen, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = onDelete) { Text("删除", color = SoftCoral) }
                TextButton(onClick = onDismiss) { Text("取消", color = InkSlate) }
            }
        }
    )
}

private val metricInput = Regex("""^\d*\.?\d{0,2}$""")

@Composable
private fun MetricStepButton(
    symbol: String, action: String, enabled: Boolean, accent: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    FilledTonalIconButton(
        onClick = onClick, enabled = enabled,
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = accent.copy(alpha = 0.09f), contentColor = accent
        ),
        modifier = Modifier.size(48.dp).semantics { contentDescription = action }
    ) { Text(symbol, fontSize = 24.sp) }
}
