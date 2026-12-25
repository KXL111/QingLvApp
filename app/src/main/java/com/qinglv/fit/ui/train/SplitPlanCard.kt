package com.qinglv.fit.ui.train

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qinglv.fit.data.ExerciseCatalog
import com.qinglv.fit.data.model.BodyPart
import com.qinglv.fit.data.model.SplitDay
import com.qinglv.fit.ui.components.FocusCard
import com.qinglv.fit.ui.components.PressablePillButton
import com.qinglv.fit.ui.components.applePressable
import com.qinglv.fit.ui.theme.AppleGreen
import com.qinglv.fit.ui.theme.AppleGreenSoft
import com.qinglv.fit.ui.theme.AppleObsidian
import com.qinglv.fit.ui.theme.HairlineSand
import com.qinglv.fit.ui.theme.InkCharcoal
import com.qinglv.fit.ui.theme.InkMist
import com.qinglv.fit.ui.theme.InkSlate
import com.qinglv.fit.ui.theme.PureIvory
import com.qinglv.fit.ui.theme.SoftCoral
import com.qinglv.fit.ui.theme.SoftLinen

private fun SplitDay.chipLabel(): String = when (this) {
    SplitDay.PUSH -> "日一"
    SplitDay.PULL -> "日二"
    SplitDay.LEGS -> "日三"
}

@Composable
internal fun SplitPlanCard(
    currentPlan: Map<SplitDay, Set<BodyPart>>,
    onDismiss: () -> Unit,
    onSave: (Map<SplitDay, Set<BodyPart>>) -> Unit
) {
    var assignment by remember(currentPlan) {
        mutableStateOf(
            BodyPart.entries.associateWith { part ->
                SplitDay.entries.firstOrNull { part in currentPlan[it].orEmpty() }
                    ?: SplitDay.entries.first { part in ExerciseCatalog.defaultSplitPlan.getValue(it) }
            }
        )
    }

    val draftPlan = SplitDay.entries.associateWith { day ->
        BodyPart.entries.filter { assignment[it] == day }.toSet()
    }
    val canSave = ExerciseCatalog.isValidSplitPlan(draftPlan)

    FocusCard(onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = "搭配三分化部位",
                        fontSize = 19.sp,
                        lineHeight = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkCharcoal
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "点按切换每个部位所属训练日",
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        color = InkSlate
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

            // Presets row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ExerciseCatalog.splitPresets.forEach { preset ->
                    val isSelected = SplitDay.entries.all { draftPlan[it] == preset.plan[it] }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) AppleGreenSoft else SoftLinen)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) AppleGreen else HairlineSand,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                assignment = BodyPart.entries.associateWith { part ->
                                    SplitDay.entries.first { part in preset.plan.getValue(it) }
                                }
                            }
                            .padding(horizontal = 6.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = preset.name,
                            fontSize = 11.5.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (isSelected) AppleObsidian else InkSlate,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Live 3-day preview strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SplitDay.entries.forEach { day ->
                    val parts = BodyPart.entries.filter { assignment[it] == day }
                    val exerciseCount = parts.sumOf { ExerciseCatalog.exerciseCountForPart(it) }
                    val isEmpty = parts.isEmpty()
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isEmpty) SoftCoral.copy(alpha = 0.08f) else PureIvory)
                            .border(
                                width = 0.8.dp,
                                color = if (isEmpty) SoftCoral.copy(alpha = 0.45f) else HairlineSand,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 9.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (canSave) ExerciseCatalog.dayTitle(day, draftPlan) else when (day) {
                                SplitDay.PUSH -> "分化一"
                                SplitDay.PULL -> "分化二"
                                SplitDay.LEGS -> "分化三"
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = InkCharcoal,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (isEmpty) "未分配" else parts.joinToString("·") { it.label },
                            fontSize = 11.sp,
                            color = if (isEmpty) SoftCoral else InkSlate,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "$exerciseCount 动作",
                            fontSize = 10.sp,
                            color = InkMist
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 6 body-part assignment rows
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(SoftLinen.copy(alpha = 0.55f))
                    .border(0.8.dp, HairlineSand, RoundedCornerShape(18.dp))
            ) {
                BodyPart.entries.forEachIndexed { idx, part ->
                    val selectedDay = assignment[part] ?: SplitDay.PUSH
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(
                                text = part.label,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = InkCharcoal
                            )
                            Text(
                                text = "${ExerciseCatalog.exerciseCountForPart(part)} 动作",
                                fontSize = 11.sp,
                                color = InkMist
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            SplitDay.entries.forEach { day ->
                                val active = selectedDay == day
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (active) AppleObsidian else PureIvory)
                                        .border(
                                            width = 0.8.dp,
                                            color = if (active) AppleObsidian else HairlineSand,
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .clickable {
                                            assignment = assignment + (part to day)
                                        }
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = day.chipLabel(),
                                        fontSize = 12.sp,
                                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                                        color = if (active) PureIvory else InkSlate
                                    )
                                }
                            }
                        }
                    }
                    if (idx < BodyPart.entries.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            thickness = 0.6.dp,
                            color = HairlineSand
                        )
                    }
                }
            }

            if (!canSave) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "每个训练日至少保留 1 个部位",
                    fontSize = 12.sp,
                    color = SoftCoral
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = {
                        assignment = BodyPart.entries.associateWith { part ->
                            SplitDay.entries.first { part in ExerciseCatalog.defaultSplitPlan.getValue(it) }
                        }
                    }
                ) {
                    Text("恢复默认", color = InkSlate)
                }
                Spacer(modifier = Modifier.width(10.dp))
                PressablePillButton(
                    text = "保存搭配",
                    onClick = { if (canSave) onSave(draftPlan) },
                    containerColor = if (canSave) AppleObsidian else SoftLinen,
                    contentColor = if (canSave) PureIvory else InkMist,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
