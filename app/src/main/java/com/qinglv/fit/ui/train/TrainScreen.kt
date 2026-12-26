package com.qinglv.fit.ui.train

import com.qinglv.fit.ui.components.FocusCard
import com.qinglv.fit.ui.components.FocusSheet
import com.qinglv.fit.ui.components.FocusDialog
import com.qinglv.fit.ui.components.FocusBanner
import com.qinglv.fit.data.model.ExerciseLoad
import com.qinglv.fit.ui.theme.AppleObsidian
import androidx.compose.material3.TextButton
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qinglv.fit.data.ExerciseCatalog
import com.qinglv.fit.data.model.BodyPart
import com.qinglv.fit.data.model.ExerciseGuide
import com.qinglv.fit.data.model.SplitDay
import com.qinglv.fit.data.model.TreadmillSession
import com.qinglv.fit.domain.FitnessAnalytics
import com.qinglv.fit.ui.MainUiState
import com.qinglv.fit.ui.components.AppleCheckCircle
import com.qinglv.fit.ui.components.AssetExerciseImage
import com.qinglv.fit.ui.components.CollapsibleSection
import com.qinglv.fit.ui.components.DateUtils
import com.qinglv.fit.ui.components.FlippingMuscleDiagram
import com.qinglv.fit.ui.components.PressablePillButton
import com.qinglv.fit.ui.components.SegmentedPillToggle
import com.qinglv.fit.ui.components.SoftCard
import com.qinglv.fit.ui.components.StatusPill
import com.qinglv.fit.ui.components.applePressable
import com.qinglv.fit.ui.theme.AppleGreen
import com.qinglv.fit.ui.theme.AppleGreenSoft
import com.qinglv.fit.ui.theme.AmberSoft
import com.qinglv.fit.ui.theme.AmberTerracotta
import com.qinglv.fit.ui.theme.HairlineSand
import com.qinglv.fit.ui.theme.InkCharcoal
import com.qinglv.fit.ui.theme.InkMist
import com.qinglv.fit.ui.theme.InkSlate
import com.qinglv.fit.ui.theme.PureIvory
import com.qinglv.fit.ui.theme.SageGreen
import com.qinglv.fit.ui.theme.SageSoft
import com.qinglv.fit.ui.theme.SoftCoral
import com.qinglv.fit.ui.theme.SoftLinen
import com.qinglv.fit.ui.theme.TabularNumberStyle
import com.qinglv.fit.ui.theme.WarmPorcelain
import kotlinx.coroutines.delay

@Composable
fun TrainScreen(
    uiState: MainUiState,
    onChooseExercises: (SplitDay, Set<String>) -> Unit,
    onSaveSplitPlan: (Map<SplitDay, Set<BodyPart>>) -> Unit,
    onSaveLoad: (String, ExerciseLoad) -> Unit,
    onToggleExercise: (SplitDay, String) -> Unit,
    onCompleteSplitCheckIn: (SplitDay) -> Unit,
    onAddTreadmillSession: (Long, Double, Int, Int, String, Boolean) -> Unit,
    onDeleteTreadmillSession: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var modeIndex by rememberSaveable { mutableIntStateOf(0) } // 0 = 无氧, 1 = 有氧
    var selectedSplit by rememberSaveable { mutableStateOf(SplitDay.PUSH) }
    var editLoad by remember { mutableStateOf<Pair<SplitDay, ExerciseGuide>?>(null) }
    var activeExercise by remember { mutableStateOf<Pair<SplitDay, ExerciseGuide>?>(null) }
    var showSplitPlanCard by remember { mutableStateOf(false) }
    var showAddCardioSheet by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(WarmPorcelain)
            .padding(top = 16.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "今日训练",
                    style = MaterialTheme.typography.headlineMedium,
                    color = InkCharcoal
                )
                Box(contentAlignment = Alignment.CenterEnd) {
                    androidx.compose.animation.AnimatedVisibility(
                        visible = modeIndex == 0,
                        enter = fadeIn(tween(160)) + scaleIn(tween(160), initialScale = 0.92f),
                        exit = fadeOut(tween(120)) + scaleOut(tween(120), targetScale = 0.92f)
                    ) {
                        Row(
                            modifier = Modifier
                                .applePressable(scaleDown = 0.94f) { showSplitPlanCard = true }
                                .clip(CircleShape)
                                .background(PureIvory)
                                .border(1.dp, HairlineSand, CircleShape)
                                .padding(horizontal = 13.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = "搭配三分化部位",
                                tint = InkCharcoal,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "搭配部位",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = InkCharcoal
                            )
                        }
                    }
                    androidx.compose.animation.AnimatedVisibility(
                        visible = modeIndex == 1,
                        enter = fadeIn(tween(160)) + scaleIn(tween(160), initialScale = 0.92f),
                        exit = fadeOut(tween(120)) + scaleOut(tween(120), targetScale = 0.92f)
                    ) {
                        Row(
                            modifier = Modifier
                                .applePressable(scaleDown = 0.94f) { showAddCardioSheet = true }
                                .clip(CircleShape)
                                .background(AppleObsidian)
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "记录跑步",
                                tint = PureIvory,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "记跑步",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = PureIvory
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            SegmentedPillToggle(
                options = listOf("力量训练", "跑步机"),
                selectedIndex = modeIndex,
                activeTextColor = AppleObsidian,
                onSelect = { modeIndex = it },
                height = 44.dp
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        AnimatedContent(
            targetState = modeIndex,
            transitionSpec = {
                val direction = if (targetState > initialState) 1 else -1
                slideInHorizontally(tween(240)) { it * direction } togetherWith
                    slideOutHorizontally(tween(240)) { -it * direction }
            },
            label = "trainModeTransition",
            modifier = Modifier.weight(1f)
        ) { mode ->
            if (mode == 0) {
                StrengthSplitContent(
                    uiState = uiState,
                    selectedSplit = selectedSplit,
                    onChooseExercises = onChooseExercises,
                    onSelectSplit = { selectedSplit = it },
                    onEditLoad = { editLoad = selectedSplit to it },
                    onOpenExercise = { activeExercise = selectedSplit to it },
                    onToggleExercise = onToggleExercise,
                    onCompleteSplit = onCompleteSplitCheckIn
                )
            } else {
                CardioContent(
                    uiState = uiState,
                    onDeleteSession = onDeleteTreadmillSession
                )
            }
        }
    }

    activeExercise?.let { (splitDay, guide) ->
        val doneSet = uiState.completedIdsFor(splitDay)
        ExerciseDetailSheet(
            guide = guide,
            isCompleted = guide.id in doneSet,
            covered = editLoad != null,
            load = uiState.plans[guide.id],
            onEditLoad = { editLoad = splitDay to guide },
            onToggleComplete = {
                onToggleExercise(splitDay, guide.id)
                activeExercise = null
            },
            onDismiss = { activeExercise = null }
        )
    }

    editLoad?.let { (splitDay, guide) ->
        LoadDialog(guide, uiState.plans[guide.id], uiState.trainingHistory[guide.id].orEmpty(),
            guide.id in uiState.completedIdsFor(splitDay), uiState.todayEpochDay,
            onDismiss = { editLoad = null },
            onSave = { onSaveLoad(guide.id, it); editLoad = null })
    }

    if (showSplitPlanCard) {
        SplitPlanCard(
            currentPlan = uiState.splitPlan,
            onDismiss = { showSplitPlanCard = false },
            onSave = { plan ->
                onSaveSplitPlan(plan)
                showSplitPlanCard = false
            }
        )
    }

    if (showAddCardioSheet) {
        AddTreadmillSheet(
            todayEpochDay = uiState.todayEpochDay,
            latestWeightKg = uiState.latestWeightKg(),
            onDismiss = { showAddCardioSheet = false },
            onSave = { day, dist, mins, kcal, note, sync ->
                onAddTreadmillSession(day, dist, mins, kcal, note, sync)
                showAddCardioSheet = false
            }
        )
    }
}

private fun SplitDay.compactMuscles(): String = when (this) {
    SplitDay.PUSH -> "胸肩三头"
    SplitDay.PULL -> "背二头"
    SplitDay.LEGS -> "臀腿"
}

@Composable
private fun StrengthSplitContent(
    uiState: MainUiState,
    selectedSplit: SplitDay,
    onChooseExercises: (SplitDay, Set<String>) -> Unit,
    onSelectSplit: (SplitDay) -> Unit,
    onEditLoad: (ExerciseGuide) -> Unit,
    onOpenExercise: (ExerciseGuide) -> Unit,
    onToggleExercise: (SplitDay, String) -> Unit,
    onCompleteSplit: (SplitDay) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val doneIds = uiState.completedIdsFor(selectedSplit)
    val exercises = ExerciseCatalog.exercisesFor(selectedSplit, uiState.choices, doneIds, uiState.splitPlan)
    var choosing by remember(selectedSplit, uiState.splitPlan) { mutableStateOf(false) }
    if (choosing) {
        ExerciseChoiceSheet(selectedSplit, uiState.splitPlan, uiState.choices, doneIds,
            onDismiss = { choosing = false },
            onSave = {
                onChooseExercises(selectedSplit, it)
                choosing = false
            })
    }
    val doneCount = exercises.count { it.id in doneIds }
    val remaining = exercises.size - doneCount
    val nextExercise = exercises.firstOrNull { it.id !in doneIds }
    val selectedTitle = ExerciseCatalog.dayTitle(selectedSplit, uiState.splitPlan)
    var confirmAll by remember(selectedSplit) { mutableStateOf(false) }
    if (confirmAll) {
        FocusDialog(
            onDismissRequest = { confirmAll = false },
            title = { Text("完成今日${selectedTitle}？") },
            text = { Text("将剩余 $remaining 个动作全部标为完成，并记一次今日力量打卡。") },
            confirmButton = {
                TextButton(onClick = {
                    confirmAll = false
                    onCompleteSplit(selectedSplit)
                }) { Text("全部完成并打卡") }
            },
            dismissButton = { TextButton(onClick = { confirmAll = false }) { Text("继续训练") } },
            containerColor = PureIvory
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Compact Push / Pull / Legs selector
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SplitDay.entries.forEach { split ->
                    val isSelected = split == selectedSplit
                    val bg by animateColorAsState(
                        targetValue = if (isSelected) AppleGreenSoft else Color.Transparent,
                        animationSpec = tween(180),
                        label = "splitPillBg"
                    )
                    val fg by animateColorAsState(
                        targetValue = if (isSelected) AppleObsidian else InkSlate,
                        animationSpec = tween(180),
                        label = "splitPillFg"
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(bg)
                            .border(
                                1.dp,
                                if (isSelected) AppleGreen else Color.Transparent,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { onSelectSplit(split) }
                            .padding(vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = ExerciseCatalog.dayTitle(split, uiState.splitPlan),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = fg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = ExerciseCatalog.daySubtitle(split, uiState.splitPlan),
                            fontSize = 12.sp,
                            color = if (isSelected) AppleObsidian else InkMist,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }
                }
            }
        }

        item {
            FocusBanner(
                headline = ExerciseCatalog.bannerTitle(selectedSplit, uiState.splitPlan),
                count = "$doneCount / ${exercises.size}",
                progress = doneCount.toFloat() / exercises.size.coerceAtLeast(1),
                action = when {
                    nextExercise == null -> null
                    doneCount == 0 -> "开始训练"
                    else -> "继续训练"
                }
            ) { nextExercise?.let(onOpenExercise) }
            Row(Modifier.fillMaxWidth().padding(top = 2.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween) {
                Text("动作清单", fontSize = 16.sp, color = InkCharcoal, fontWeight = FontWeight.Bold)
                Text("换动作", fontSize = 14.sp, color = AppleObsidian, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { choosing = true }.padding(horizontal = 12.dp, vertical = 10.dp))
                Spacer(Modifier.weight(1f))
                if (remaining > 0) {
                    Text("全部完成", fontSize = 14.sp, color = AppleObsidian,
                        modifier = Modifier.clickable { confirmAll = true }.padding(vertical = 10.dp))
                }
            }
        }

        items(exercises.size, key = { exercises[it].id }) { idx ->
            val guide = exercises[idx]
            val isDone = guide.id in doneIds
            ExerciseGuideCard(
                guide = guide,
                isCompleted = isDone,
                load = uiState.plans[guide.id],
                onEditLoad = { onEditLoad(guide) },
                onOpen = { onOpenExercise(guide) },
                onToggleCheck = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onToggleExercise(selectedSplit, guide.id)
                }
            )
        }
    }
}

@Composable
private fun ExerciseGuideCard(
    guide: ExerciseGuide,
    isCompleted: Boolean,
    load: ExerciseLoad?,
    onEditLoad: () -> Unit,
    onOpen: () -> Unit,
    onToggleCheck: () -> Unit
) {
    SoftCard(
        modifier = Modifier
            .fillMaxWidth()
            .applePressable(scaleDown = 0.975f, onClick = onOpen),
        containerColor = if (isCompleted) AppleGreenSoft.copy(alpha = 0.55f) else PureIvory,
        cornerRadius = 16.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(PureIvory)
            ) {
                AssetExerciseImage(
                    assetPath = guide.peakAsset,
                    contentDescription = guide.nameZh,
                    contentScale = ContentScale.Fit,
                    fallbackColor = PureIvory,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = guide.nameZh,
                    fontSize = 16.sp, lineHeight = 21.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = InkCharcoal
                )
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = guide.targetMuscle,
                    fontSize = 12.sp, lineHeight = 16.sp,
                    color = InkSlate
                )
                LoadLink(guide, load, onEditLoad)
            }

            Spacer(modifier = Modifier.width(8.dp))

            AppleCheckCircle(
                checked = isCompleted,
                activeColor = AppleGreen,
                onToggle = onToggleCheck,
                size = 34.dp
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExerciseDetailSheet(
    guide: ExerciseGuide,
    isCompleted: Boolean,
    covered: Boolean,
    load: ExerciseLoad?,
    onEditLoad: () -> Unit,
    onToggleComplete: () -> Unit,
    onDismiss: () -> Unit
) {
    var showPeak by remember { mutableStateOf(false) }
    var isPlaying by remember(guide.id) { mutableStateOf(!guide.singleFrame) }
    var showBackAnatomy by remember(guide.id) { mutableStateOf(guide.preferBackView) }
    var stepsExpanded by remember(guide.id) { mutableStateOf(false) }

    LaunchedEffect(isPlaying, covered) {
        while (isPlaying && !covered) {
            delay(1350L)
            showPeak = !showPeak
        }
    }

    FocusCard(onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = guide.nameZh,
                        fontSize = 19.sp,
                        lineHeight = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkCharcoal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${guide.targetMuscle} · ${guide.postureTag}",
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        color = InkSlate,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(SoftLinen)
                        .applePressable(scaleDown = 0.9f, onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "关闭卡片",
                        tint = InkSlate,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Side-by-side white studio card: Monochrome animated pose + 3D flipping MuscleMap
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(252.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(PureIvory)
                    .border(0.8.dp, HairlineSand, RoundedCornerShape(22.dp))
            ) {
                Box(
                    modifier = Modifier
                        .weight(0.64f)
                        .fillMaxHeight()
                        .padding(8.dp)
                ) {
                    Crossfade(
                        targetState = showPeak,
                        animationSpec = tween(durationMillis = 200),
                        label = "poseCrossfade",
                        modifier = Modifier.fillMaxSize()
                    ) { peak ->
                        AssetExerciseImage(
                            assetPath = if (peak) guide.peakAsset else guide.startAsset,
                            contentDescription = guide.nameZh,
                            contentScale = ContentScale.Fit,
                            fallbackColor = PureIvory,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    if (!guide.singleFrame) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(4.dp)
                                .applePressable(scaleDown = 0.9f) { isPlaying = !isPlaying }
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(SoftLinen),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isPlaying) "暂停演示" else "自动演示",
                                tint = InkCharcoal,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(4.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(SoftLinen.copy(alpha = 0.92f))
                                .padding(horizontal = 9.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (showPeak) "顶峰" else "起始",
                                fontSize = 11.sp,
                                lineHeight = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = InkSlate
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .width(0.8.dp)
                        .fillMaxHeight()
                        .padding(vertical = 18.dp)
                        .background(HairlineSand)
                )

                // Right 36%: 3D flipping anatomical muscle highlight diagram
                Box(
                    modifier = Modifier
                        .weight(0.36f)
                        .fillMaxHeight()
                        .applePressable(scaleDown = 0.96f) { showBackAnatomy = !showBackAnatomy }
                        .padding(top = 10.dp, bottom = 10.dp, start = 6.dp, end = 6.dp)
                ) {
                    FlippingMuscleDiagram(
                        primaryMuscles = guide.primaryMuscles.toSet(),
                        secondaryMuscles = guide.secondaryMuscles.toSet(),
                        showBack = showBackAnatomy,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = 18.dp)
                    )
                    Text(
                        text = if (showBackAnatomy) "背面 · 翻转" else "正面 · 翻转",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = InkMist,
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            val loadPrompt = when {
                guide.countSeconds -> "设置组数与秒数"
                guide.bodyweight -> "设置组次"
                guide.countSteps -> "设置步数与重量"
                else -> "设置组次与重量"
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(SoftLinen)
                    .clickable(onClick = onEditLoad)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = load?.summary(guide) ?: loadPrompt,
                    fontSize = 13.sp,
                    fontWeight = if (load == null) FontWeight.Medium else FontWeight.SemiBold,
                    color = if (load == null) InkSlate else InkCharcoal
                )
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = "编辑训练负荷",
                    tint = InkSlate,
                    modifier = Modifier.size(15.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Single concise key cue always visible
            Text(
                text = guide.quickTip,
                fontSize = 13.5.sp,
                lineHeight = 19.sp,
                color = InkCharcoal
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Default-collapsed detailed steps & breathing
            CollapsibleSection(
                title = "动作步骤与呼吸",
                expanded = stepsExpanded,
                onToggle = { stepsExpanded = !stepsExpanded },
                containerColor = SoftLinen.copy(alpha = 0.65f),
                borderColor = HairlineSand,
                cornerRadius = 16.dp
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    guide.steps.forEachIndexed { idx, step ->
                        Row(verticalAlignment = Alignment.Top) {
                            Text(
                                text = "${idx + 1}.",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = SageGreen,
                                modifier = Modifier.width(20.dp)
                            )
                            Text(
                                text = step,
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                                color = InkCharcoal,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "呼吸：${guide.breathing}",
                        fontSize = 12.sp,
                        color = InkSlate
                    )
                    Text(
                        text = "注意：${guide.cautions}",
                        fontSize = 12.sp,
                        color = InkSlate
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            PressablePillButton(
                text = if (isCompleted) "取消完成" else "完成动作并返回",
                onClick = onToggleComplete,
                leadingIcon = Icons.Rounded.Check,
                containerColor = if (isCompleted) AppleGreenSoft else AppleObsidian,
                contentColor = if (isCompleted) AppleGreen else PureIvory,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun CardioContent(
    uiState: MainUiState,
    onDeleteSession: (Long) -> Unit
) {
    val weekly = remember(uiState.treadmillSessions, uiState.todayEpochDay) {
        FitnessAnalytics.calculateWeeklyCardio(uiState.treadmillSessions, uiState.todayEpochDay)
    }
    var pendingSession by remember { mutableStateOf<TreadmillSession?>(null) }
    pendingSession?.let { session ->
        FocusDialog(
            onDismissRequest = { pendingSession = null },
            title = { Text("删除跑步记录？") },
            text = { Text("${DateUtils.relativeOrDateLabel(session.dateEpochDay, uiState.todayEpochDay)} · ${session.distanceKm} km，删除后无法恢复。") },
            confirmButton = { TextButton(onClick = {
                pendingSession = null
                onDeleteSession(session.id)
            }) { Text("删除", color = SoftCoral) } },
            dismissButton = { TextButton(onClick = { pendingSession = null }) { Text("取消") } },
            containerColor = PureIvory
        )
    }
    var showAllHistory by remember { mutableStateOf(false) }
    var expandedSessionId by remember { mutableStateOf<Long?>(null) }

    val visibleSessions = remember(uiState.treadmillSessions, showAllHistory) {
        if (showAllHistory) uiState.treadmillSessions else uiState.treadmillSessions.take(2)
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Compact 7-day 3-metric overview card
        item {
            SoftCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
                    Text(
                        text = "近 7 天",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = InkMist
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        CardioStatCell(
                            label = "距离",
                            value = FitnessAnalytics.formatMetricValue(weekly.totalDistanceKm),
                            unit = "km",
                            modifier = Modifier.weight(1f)
                        )
                        CardioStatCell(
                            label = "时长",
                            value = "${weekly.totalDurationMin}",
                            unit = "分钟",
                            modifier = Modifier.weight(1f)
                        )
                        CardioStatCell(
                            label = "消耗",
                            value = "${weekly.totalCaloriesKcal}",
                            unit = "kcal",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        if (uiState.treadmillSessions.isEmpty()) {
            item {
                SoftCard(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 28.dp, horizontal = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "暂无记录，点右上角「+ 记跑步」开始",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSlate
                        )
                    }
                }
            }
        } else {
            items(visibleSessions, key = { it.id }) { session ->
                CompactTreadmillRow(
                    session = session,
                    todayEpochDay = uiState.todayEpochDay,
                    expanded = expandedSessionId == session.id,
                    onToggle = {
                        expandedSessionId = if (expandedSessionId == session.id) null else session.id
                    },
                    onDelete = { pendingSession = session }
                )
            }

            if (uiState.treadmillSessions.size > 2) {
                item {
                    val rot by animateFloatAsState(
                        targetValue = if (showAllHistory) 180f else 0f,
                        label = "cardioExpandArrow"
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { showAllHistory = !showAllHistory }
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (showAllHistory) "收起历史记录" else "展开全部 ${uiState.treadmillSessions.size} 条记录",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = InkSlate
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Rounded.ExpandMore,
                            contentDescription = null,
                            tint = InkSlate,
                            modifier = Modifier
                                .size(18.dp)
                                .rotate(rot)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CardioStatCell(
    label: String,
    value: String,
    unit: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.Start) {
        Text(text = label, fontSize = 11.sp, color = InkMist)
        Spacer(modifier = Modifier.height(3.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = value,
                style = TabularNumberStyle.copy(
                    fontSize = 24.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = InkCharcoal
                )
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = unit,
                fontSize = 11.sp,
                color = InkSlate,
                modifier = Modifier.padding(bottom = 3.dp)
            )
        }
    }
}

@Composable
private fun CompactTreadmillRow(
    session: TreadmillSession,
    todayEpochDay: Long,
    expanded: Boolean,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    val pace = FitnessAnalytics.formatPace(session.distanceKm, session.durationMin)
    SoftCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatusPill(
                        text = DateUtils.relativeOrDateLabel(session.dateEpochDay, todayEpochDay),
                        textColor = AmberTerracotta,
                        backgroundColor = AmberSoft
                    )
                    Text(
                        text = "${FitnessAnalytics.formatMetricValue(session.distanceKm)} km",
                        style = TabularNumberStyle.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = InkCharcoal
                        )
                    )
                }

                Text(
                    text = "${session.durationMin} 分钟 · ${session.caloriesKcal} kcal",
                    style = TabularNumberStyle.copy(
                        fontSize = 13.sp,
                        color = InkSlate
                    )
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(tween(220)) + fadeIn(tween(180)),
                exit = shrinkVertically(tween(180)) + fadeOut(tween(130))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 10.dp, bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "平均配速 $pace",
                            fontSize = 12.sp,
                            color = InkSlate
                        )
                        if (session.note.isNotBlank()) {
                            Text(
                                text = session.note,
                                fontSize = 12.sp,
                                color = InkMist
                            )
                        }
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "删除记录",
                            tint = SoftCoral,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddTreadmillSheet(
    todayEpochDay: Long,
    latestWeightKg: Double?,
    onDismiss: () -> Unit,
    onSave: (Long, Double, Int, Int, String, Boolean) -> Unit
) {
    var selectedDay by remember { mutableLongStateOf(todayEpochDay) }
    var distanceText by remember { mutableStateOf("") }
    var durationText by remember { mutableStateOf("") }
    var caloriesText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var syncCheckIn by remember { mutableStateOf(true) }

    val distanceVal = distanceText.toDoubleOrNull() ?: 0.0
    val durationVal = durationText.toIntOrNull() ?: 0
    val estimatedKcal = remember(distanceVal, durationVal, latestWeightKg) {
        FitnessAnalytics.estimateTreadmillCalories(distanceVal, durationVal, latestWeightKg)
    }
    val caloriesVal = caloriesText.toIntOrNull() ?: estimatedKcal
    val pacePreview = FitnessAnalytics.formatPace(distanceVal, durationVal)

    FocusSheet(onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(text = "记录跑步机数据", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(12.dp))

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
                    fontWeight = FontWeight.SemiBold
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
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = distanceText,
                    onValueChange = { if (it.isEmpty() || it.matches(Regex("^\\d*\\.?\\d{0,2}$"))) distanceText = it },
                    label = { Text("距离 (km)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AmberTerracotta,
                        unfocusedBorderColor = HairlineSand
                    ),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = durationText,
                    onValueChange = { if (it.isEmpty() || it.matches(Regex("^\\d{0,3}$"))) durationText = it },
                    label = { Text("时长 (分钟)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AmberTerracotta,
                        unfocusedBorderColor = HairlineSand
                    ),
                    modifier = Modifier.weight(1f)
                )
            }

            if (distanceVal > 0 && durationVal > 0) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "配速 $pacePreview",
                    fontSize = 12.sp,
                    color = AmberTerracotta,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = caloriesText,
                onValueChange = { if (it.isEmpty() || it.matches(Regex("^\\d{0,4}$"))) caloriesText = it },
                label = { Text("消耗 (kcal)") },
                placeholder = { Text(if (estimatedKcal > 0) "估算 $estimatedKcal" else "") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AmberTerracotta,
                    unfocusedBorderColor = HairlineSand
                ),
                modifier = Modifier.fillMaxWidth()
            )
            if (estimatedKcal > 0 && caloriesText.isEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "填入参考估算 $estimatedKcal kcal",
                    fontSize = 11.sp,
                    color = InkSlate,
                    modifier = Modifier.clickable { caloriesText = estimatedKcal.toString() }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = note,
                onValueChange = { if (it.length <= 40) note = it },
                label = { Text("备注（可选）") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AmberTerracotta,
                    unfocusedBorderColor = HairlineSand
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "同步所选日期的有氧打卡", fontSize = 14.sp, color = InkCharcoal)
                Switch(
                    checked = syncCheckIn,
                    onCheckedChange = { syncCheckIn = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = PureIvory,
                        checkedTrackColor = AmberTerracotta
                    )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            val canSave = distanceVal > 0.0 && durationVal > 0
            PressablePillButton(
                text = "保存",
                onClick = {
                    if (canSave) onSave(selectedDay, distanceVal, durationVal, caloriesVal.coerceAtLeast(1), note, syncCheckIn)
                },
                containerColor = if (canSave) AppleObsidian else SoftLinen,
                contentColor = if (canSave) PureIvory else InkMist,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
