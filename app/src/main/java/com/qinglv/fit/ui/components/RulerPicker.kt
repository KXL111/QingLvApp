package com.qinglv.fit.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qinglv.fit.ui.theme.AppleFillSoft
import com.qinglv.fit.ui.theme.AppleObsidian
import com.qinglv.fit.ui.theme.AppleTertiary
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Apple Health-style precision horizontal sliding ruler dial with tactile tick haptics.
 */
@Composable
fun AppleRulerPicker(
    value: Double,
    minValue: Double,
    maxValue: Double,
    step: Double = 0.1,
    accentColor: Color = AppleObsidian,
    onValueChange: (Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val updateValue by rememberUpdatedState(onValueChange)
    val tickSpacingDp = 12.dp
    var internalValue by remember(minValue, maxValue, step) {
        mutableFloatStateOf(value.coerceIn(minValue, maxValue).toFloat())
    }
    var lastTickIndex by remember {
        mutableIntStateOf((value / step).roundToInt())
    }

    // Keep synced when caller changes value externally (e.g. keyboard toggle)
    if (abs(internalValue - value.toFloat()) > (step * 0.51).toFloat()) {
        internalValue = value.coerceIn(minValue, maxValue).toFloat()
        lastTickIndex = (value / step).roundToInt()
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(AppleFillSoft)
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp)
                .pointerInput(minValue, maxValue, step) {
                    detectTapGestures { tap ->
                        val offset = (tap.x - size.width / 2f) / tickSpacingDp.toPx()
                        val index = (internalValue / step + offset).roundToInt()
                            .coerceIn((minValue / step).roundToInt(), (maxValue / step).roundToInt())
                        val next = ((index * step * 100.0).roundToInt() / 100.0).coerceIn(minValue, maxValue)
                        internalValue = next.toFloat()
                        if (index != lastTickIndex) {
                            lastTickIndex = index
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            updateValue(next)
                        }
                    }
                }
                .pointerInput(minValue, maxValue, step) {
                    val pxPerStep = tickSpacingDp.toPx()
                    detectHorizontalDragGestures { change, dragAmount ->
                        change.consume()
                        val deltaSteps = -dragAmount / pxPerStep
                        val nextRaw = (internalValue + deltaSteps * step).coerceIn(minValue, maxValue)
                        internalValue = nextRaw.toFloat()
                        val snappedIndex = (nextRaw / step).roundToInt()
                        if (snappedIndex != lastTickIndex) {
                            lastTickIndex = snappedIndex
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            val snappedVal = (snappedIndex * step * 100.0).roundToInt() / 100.0
                            updateValue(snappedVal.coerceIn(minValue, maxValue))
                        }
                    }
                }
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val centerX = size.width / 2f
                val baseLineY = size.height * 0.72f
                val pxPerStep = tickSpacingDp.toPx()
                val currentIdxFloat = (internalValue / step).toFloat()
                val visibleHalfSteps = (size.width / 2f / pxPerStep).toInt() + 2
                val minIdx = (minValue / step).roundToInt()
                val maxIdx = (maxValue / step).roundToInt()
                val startIdx = (currentIdxFloat.toInt() - visibleHalfSteps).coerceAtLeast(minIdx)
                val endIdx = (currentIdxFloat.toInt() + visibleHalfSteps).coerceAtMost(maxIdx)

                for (idx in startIdx..endIdx) {
                    val x = centerX + (idx - currentIdxFloat) * pxPerStep
                    val distRatio = (abs(x - centerX) / (size.width / 2f)).coerceIn(0f, 1f)
                    val alpha = (1f - distRatio * distRatio).coerceIn(0.08f, 1f)
                    val isMajor = idx % 10 == 0
                    val isMid = idx % 5 == 0 && !isMajor
                    val tickHeight = when {
                        isMajor -> 28.dp.toPx()
                        isMid -> 18.dp.toPx()
                        else -> 11.dp.toPx()
                    }
                    val tickColor = when {
                        isMajor -> AppleObsidian.copy(alpha = 0.78f * alpha)
                        isMid -> AppleObsidian.copy(alpha = 0.45f * alpha)
                        else -> AppleTertiary.copy(alpha = 0.7f * alpha)
                    }
                    drawLine(
                        color = tickColor,
                        start = Offset(x, baseLineY - tickHeight),
                        end = Offset(x, baseLineY),
                        strokeWidth = if (isMajor) 1.8.dp.toPx() else 1.2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                // Baseline
                drawLine(
                    color = AppleTertiary.copy(alpha = 0.28f),
                    start = Offset(0f, baseLineY),
                    end = Offset(size.width, baseLineY),
                    strokeWidth = 1.dp.toPx()
                )

                // Soft fade masks on left and right edges
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(AppleFillSoft, Color.Transparent),
                        startX = 0f,
                        endX = size.width * 0.16f
                    )
                )
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.Transparent, AppleFillSoft),
                        startX = size.width * 0.84f,
                        endX = size.width
                    )
                )

                // Center fixed indicator needle
                drawLine(
                    color = accentColor,
                    start = Offset(centerX, baseLineY - 40.dp.toPx()),
                    end = Offset(centerX, baseLineY + 6.dp.toPx()),
                    strokeWidth = 2.6.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawCircle(
                    color = accentColor,
                    radius = 3.5.dp.toPx(),
                    center = Offset(centerX, baseLineY - 40.dp.toPx())
                )
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "点按刻度或左右滑动 · 点数字输入",
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = AppleTertiary
        )
    }
}
