package com.qinglv.fit.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateOffsetAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qinglv.fit.domain.FitnessAnalytics
import com.qinglv.fit.domain.TrendPoint
import com.qinglv.fit.ui.theme.AppleCard
import com.qinglv.fit.ui.theme.AppleFillSoft
import com.qinglv.fit.ui.theme.AppleSecondary
import com.qinglv.fit.ui.theme.AppleSeparator
import com.qinglv.fit.ui.theme.AppleTertiary
import com.qinglv.fit.ui.theme.InkCharcoal
import com.qinglv.fit.ui.theme.TabularNumberStyle
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun MiniSparkline(
    values: List<Double>,
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    if (values.size < 2) {
        Box(modifier = modifier)
        return
    }
    val reveal = remember { Animatable(0f) }
    LaunchedEffect(values, lineColor) {
        reveal.snapTo(0f)
        reveal.animateTo(1f, AppleMotion.smooth())
    }

    Canvas(modifier = modifier) {
        val pad = 4.dp.toPx()
        val w = size.width - pad * 2
        val h = size.height - pad * 2
        val minVal = values.minOrNull() ?: 0.0
        val maxVal = values.maxOrNull() ?: 1.0
        val span = (maxVal - minVal).takeIf { it > 0.0001 } ?: 1.0

        val pts = values.mapIndexed { idx, v ->
            val x = pad + w * (idx.toFloat() / (values.size - 1))
            val norm = ((v - minVal) / span).toFloat()
            val y = pad + h * (1f - norm)
            Offset(x, y)
        }

        val linePath = buildSmoothPath(pts)
        val fillPath = Path().apply {
            addPath(linePath)
            lineTo(pts.last().x, size.height)
            lineTo(pts.first().x, size.height)
            close()
        }

        clipRect(right = size.width * reveal.value) {
            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(lineColor.copy(alpha = 0.24f), Color.Transparent),
                    startY = pad,
                    endY = size.height
                )
            )
            drawPath(
                path = linePath,
                color = lineColor,
                style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
        if (reveal.value > 0.9f) {
            drawCircle(color = AppleCard, radius = 4.5.dp.toPx(), center = pts.last())
            drawCircle(color = lineColor, radius = 3.dp.toPx(), center = pts.last())
        }
    }
}

@Composable
fun TrendLineChart(
    points: List<TrendPoint>,
    unit: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
    chartHeight: Dp = 190.dp,
    averageValue: Double? = null,
    detailed: Boolean = false,
    onChartTap: (() -> Unit)? = null,
    onScrubChange: ((TrendPoint?) -> Unit)? = null,
    onScrubActiveChange: ((Boolean) -> Unit)? = null
) {
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()
    val reveal = remember { Animatable(0f) }
    var selectedIdx by remember(points) { mutableStateOf<Int?>(null) }

    LaunchedEffect(points, accentColor) {
        reveal.snapTo(0f)
        reveal.animateTo(
            targetValue = 1f,
            animationSpec = AppleMotion.smooth()
        )
    }

    if (points.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(chartHeight)
                .clip(RoundedCornerShape(16.dp))
                .background(AppleFillSoft),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "当前时间段暂无记录",
                color = AppleSecondary,
                fontSize = 13.sp
            )
        }
        return
    }

    val rawMin = points.minOf { it.value }
    val rawMax = points.maxOf { it.value }
    val (chartMin, chartMax) = FitnessAnalytics.axisBounds(rawMin, rawMax)
    val span = chartMax - chartMin

    val yAxisWidth = if (detailed) 42.dp else 38.dp
    val yFractions = if (detailed) listOf(0f, 0.25f, 0.5f, 0.75f, 1f) else listOf(0f, 0.5f, 1f)
    val maxIdx = remember(points) { points.indices.maxByOrNull { points[it].value } ?: 0 }
    val minIdx = remember(points) { points.indices.minByOrNull { points[it].value } ?: 0 }

    val badgeStyle = remember {
        TextStyle(fontSize = 10.sp, fontWeight = FontWeight.SemiBold, fontFeatureSettings = "tnum")
    }
    val tooltipStyle = remember {
        TextStyle(color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, fontFeatureSettings = "tnum")
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(chartHeight)
        ) {
            Column(
                modifier = Modifier
                    .width(yAxisWidth)
                    .height(chartHeight)
                    .padding(vertical = if (detailed) 18.dp else 8.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End
            ) {
                yFractions.forEach { frac ->
                    val tick = chartMax - span * frac
                    Text(
                        text = FitnessAnalytics.formatMetricValue(tick),
                        style = TabularNumberStyle.copy(fontSize = 11.sp, color = AppleTertiary)
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            var canvasSize by remember { mutableStateOf(Size.Zero) }
            val padX = with(density) { (if (detailed) 14.dp else 12.dp).toPx() }
            val padY = with(density) { (if (detailed) 24.dp else 12.dp).toPx() }

            val targetCursor = remember(selectedIdx, canvasSize, points, chartMin, span, padX, padY) {
                val idx = selectedIdx
                if (idx == null || canvasSize.width <= 0f || points.isEmpty()) {
                    null
                } else {
                    val chartW = (canvasSize.width - padX * 2).coerceAtLeast(1f)
                    val chartH = (canvasSize.height - padY * 2).coerceAtLeast(1f)
                    val x = if (points.size == 1) padX + chartW / 2f else padX + chartW * (idx.toFloat() / (points.size - 1))
                    val norm = ((points[idx].value - chartMin) / span).toFloat().coerceIn(0f, 1f)
                    Offset(x, padY + chartH * (1f - norm))
                }
            }

            val smoothCursor by animateOffsetAsState(
                targetValue = targetCursor ?: Offset.Zero,
                animationSpec = AppleMotion.snappy(),
                label = "cursorGlide"
            )

            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .semantics {
                        val current = points[selectedIdx ?: points.lastIndex]
                        contentDescription = "${DateUtils.shortDate(current.dateEpochDay)}，${FitnessAnalytics.formatMetricValue(current.value)} $unit"
                    }
                    .pointerInput(points, onChartTap != null) {
                        detectTapGestures { offset ->
                            if (onChartTap != null) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onChartTap()
                                return@detectTapGestures
                            }
                            val idx = findNearestIndex(offset.x - padX, size.width - 2 * padX, points.size)
                            val next = if (selectedIdx == idx) null else idx
                            if (next != selectedIdx) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            selectedIdx = next
                            onScrubChange?.invoke(next?.let { points[it] })
                        }
                    }
                    .pointerInput(points) {
                        detectHorizontalDragGestures(
                            onDragStart = { startOffset ->
                                onScrubActiveChange?.invoke(true)
                                val idx = findNearestIndex(startOffset.x - padX, size.width - 2 * padX, points.size)
                                selectedIdx = idx
                                onScrubChange?.invoke(points[idx])
                            },
                            onDragEnd = {
                                onScrubActiveChange?.invoke(false)
                                selectedIdx = null
                                onScrubChange?.invoke(null)
                            },
                            onDragCancel = {
                                onScrubActiveChange?.invoke(false)
                                selectedIdx = null
                                onScrubChange?.invoke(null)
                            },
                            onHorizontalDrag = { change, _ ->
                                change.consume()
                                val idx = findNearestIndex(change.position.x - padX, size.width - 2 * padX, points.size)
                                if (idx != selectedIdx) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selectedIdx = idx
                                    onScrubChange?.invoke(points[idx])
                                }
                            }
                        )
                    }
            ) {
                canvasSize = size
                val chartW = (size.width - padX * 2).coerceAtLeast(1f)
                val chartH = (size.height - padY * 2).coerceAtLeast(1f)

                val dashEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 10f), 0f)
                yFractions.forEach { frac ->
                    val y = padY + chartH * frac
                    drawLine(
                        color = AppleSeparator.copy(alpha = 0.78f),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = dashEffect
                    )
                }

                var meanY: Float? = null
                if (averageValue != null && averageValue in chartMin..chartMax) {
                    val avgNorm = ((averageValue - chartMin) / span).toFloat().coerceIn(0f, 1f)
                    val y = padY + chartH * (1f - avgNorm)
                    meanY = y
                    drawLine(
                        color = accentColor.copy(alpha = 0.45f),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                    )
                }

                val coords = points.mapIndexed { idx, p ->
                    val x = if (points.size == 1) {
                        padX + chartW / 2f
                    } else {
                        padX + chartW * (idx.toFloat() / (points.size - 1))
                    }
                    val norm = ((p.value - chartMin) / span).toFloat().coerceIn(0f, 1f)
                    val y = padY + chartH * (1f - norm)
                    Offset(x, y)
                }

                if (coords.size >= 2) {
                    val linePath = buildSmoothPath(coords, followSlope = true)
                    val fillPath = Path().apply {
                        addPath(linePath)
                        lineTo(coords.last().x, padY + chartH)
                        lineTo(coords.first().x, padY + chartH)
                        close()
                    }

                    clipRect(right = size.width * reveal.value) {
                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    accentColor.copy(alpha = if (detailed) 0.30f else 0.34f),
                                    accentColor.copy(alpha = 0.02f)
                                ),
                                startY = coords.minOf { it.y },
                                endY = padY + chartH
                            )
                        )
                        drawPath(
                            path = linePath,
                            color = accentColor,
                            style = Stroke(
                                width = 3.5.dp.toPx(),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    }
                }

                // Data nodes
                val sampleStride = if (coords.size > 45) ((coords.size + 29) / 30) else 1
                coords.forEachIndexed { idx, pt ->
                    val isLast = idx == coords.lastIndex
                    val isKey = idx == 0 || isLast || (detailed && (idx == minIdx || idx == maxIdx || idx % sampleStride == 0))
                    val showNode = if (detailed) isKey else (coords.size <= 7 || idx == 0 || isLast)
                    if (showNode && pt.x <= size.width * reveal.value + 12f) {
                        if (isLast) {
                            drawCircle(accentColor.copy(alpha = 0.16f), 12.dp.toPx(), pt)
                        }
                        drawCircle(
                            color = AppleCard,
                            radius = when {
                                isLast -> 7.dp.toPx()
                                detailed -> 4.2.dp.toPx()
                                else -> 4.dp.toPx()
                            },
                            center = pt
                        )
                        drawCircle(
                            color = accentColor,
                            radius = when {
                                isLast -> 4.8.dp.toPx()
                                detailed -> 2.4.dp.toPx()
                                else -> 2.5.dp.toPx()
                            },
                            center = pt
                        )
                    }
                }

                // Detailed mode on-chart annotations
                if (detailed && reveal.value > 0.85f) {
                    val edgePad = 4.dp.toPx()
                    val pillHPad = 6.dp.toPx()
                    val pillVPad = 2.5.dp.toPx()
                    var meanPillRectTop: Float? = null
                    var meanPillLeft: Float? = null

                    // Mean pill label anchored on the right of the dashed line
                    if (averageValue != null && meanY != null) {
                        val label = "均值 ${FitnessAnalytics.formatMetricValue(averageValue)}"
                        val result = textMeasurer.measure(label, style = badgeStyle.copy(color = accentColor))
                        val w = result.size.width + pillHPad * 2
                        val h = result.size.height + pillVPad * 2
                        val x = (size.width - w - edgePad).coerceAtLeast(edgePad)
                        val y = (meanY - h - 4.dp.toPx()).coerceIn(edgePad, (size.height - h - edgePad).coerceAtLeast(edgePad))
                        meanPillRectTop = y
                        meanPillLeft = x
                        drawRoundRect(
                            color = AppleCard.copy(alpha = 0.94f),
                            topLeft = Offset(x, y),
                            size = Size(w, h),
                            cornerRadius = CornerRadius(h / 2f)
                        )
                        drawRoundRect(
                            color = accentColor.copy(alpha = 0.28f),
                            topLeft = Offset(x, y),
                            size = Size(w, h),
                            cornerRadius = CornerRadius(h / 2f),
                            style = Stroke(0.8.dp.toPx())
                        )
                        drawText(result, topLeft = Offset(x + pillHPad, y + pillVPad))
                    }

                    // High / Low callouts when not actively scrubbing
                    if (targetCursor == null && points.size >= 2 && rawMax > rawMin) {
                        fun drawCallout(pt: Offset, label: String, preferAbove: Boolean) {
                            val result = textMeasurer.measure(
                                label,
                                style = badgeStyle.copy(color = InkCharcoal)
                            )
                            val w = result.size.width + pillHPad * 2
                            val h = result.size.height + pillVPad * 2
                            val x = (pt.x - w / 2f).coerceIn(edgePad, (size.width - w - edgePad).coerceAtLeast(edgePad))
                            val rawY = if (preferAbove) pt.y - h - 8.dp.toPx() else pt.y + 8.dp.toPx()
                            val y = rawY.coerceIn(edgePad, (size.height - h - edgePad).coerceAtLeast(edgePad))
                            val overlapsMean = meanPillRectTop != null && meanPillLeft != null &&
                                abs(y - meanPillRectTop) < h + 4.dp.toPx() &&
                                (x + w) > meanPillLeft - 4.dp.toPx()
                            val finalY = if (overlapsMean) {
                                if (preferAbove) (pt.y + 8.dp.toPx()).coerceAtMost(size.height - h - edgePad)
                                else (pt.y - h - 8.dp.toPx()).coerceAtLeast(edgePad)
                            } else y
                            drawRoundRect(
                                color = AppleCard.copy(alpha = 0.94f),
                                topLeft = Offset(x, finalY),
                                size = Size(w, h),
                                cornerRadius = CornerRadius(h / 2f)
                            )
                            drawRoundRect(
                                color = AppleSeparator,
                                topLeft = Offset(x, finalY),
                                size = Size(w, h),
                                cornerRadius = CornerRadius(h / 2f),
                                style = Stroke(0.8.dp.toPx())
                            )
                            drawText(result, topLeft = Offset(x + pillHPad, finalY + pillVPad))
                        }

                        drawCallout(
                            coords[maxIdx],
                            "高 ${FitnessAnalytics.formatMetricValue(rawMax)}",
                            preferAbove = coords[maxIdx].y > 30.dp.toPx()
                        )
                        drawCallout(
                            coords[minIdx],
                            "低 ${FitnessAnalytics.formatMetricValue(rawMin)}",
                            preferAbove = coords[minIdx].y > size.height - 30.dp.toPx()
                        )
                    }
                }

                // Spring-gliding crosshair & glowing knob (+ floating tooltip in detailed mode)
                if (targetCursor != null && selectedIdx != null) {
                    drawLine(
                        color = accentColor.copy(alpha = 0.35f),
                        start = Offset(smoothCursor.x, padY),
                        end = Offset(smoothCursor.x, padY + chartH),
                        strokeWidth = 1.4.dp.toPx(),
                        pathEffect = dashEffect
                    )
                    drawCircle(
                        color = accentColor.copy(alpha = 0.22f),
                        radius = 12.dp.toPx(),
                        center = smoothCursor
                    )
                    drawCircle(
                        color = AppleCard,
                        radius = 6.dp.toPx(),
                        center = smoothCursor
                    )
                    drawCircle(
                        color = accentColor,
                        radius = 4.dp.toPx(),
                        center = smoothCursor
                    )

                    if (detailed) {
                        val activePoint = points[selectedIdx!!]
                        val tipText = "${DateUtils.shortDate(activePoint.dateEpochDay)}  ${FitnessAnalytics.formatMetricValue(activePoint.value)} $unit"
                        val result = textMeasurer.measure(tipText, style = tooltipStyle)
                        val hPad = 9.dp.toPx()
                        val vPad = 4.dp.toPx()
                        val w = result.size.width + hPad * 2
                        val h = result.size.height + vPad * 2
                        val edgePad = 4.dp.toPx()
                        val x = (smoothCursor.x - w / 2f).coerceIn(edgePad, (size.width - w - edgePad).coerceAtLeast(edgePad))
                        val aboveY = smoothCursor.y - h - 14.dp.toPx()
                        val y = if (aboveY >= edgePad) aboveY else (smoothCursor.y + 14.dp.toPx()).coerceAtMost(size.height - h - edgePad)
                        drawRoundRect(
                            color = InkCharcoal,
                            topLeft = Offset(x, y),
                            size = Size(w, h),
                            cornerRadius = CornerRadius(h / 2f)
                        )
                        drawText(result, topLeft = Offset(x + hPad, y + vPad))
                    }
                }
            }
        }

        // X-axis dates
        val xIndices = remember(points, detailed) {
            when {
                points.size == 1 -> listOf(0)
                detailed && points.size >= 5 -> {
                    val last = points.lastIndex
                    listOf(0, last / 4, last / 2, (last * 3) / 4, last).distinct()
                }
                detailed -> points.indices.toList()
                points.size >= 3 -> listOf(0, points.size / 2, points.lastIndex)
                else -> listOf(0, points.lastIndex)
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = yAxisWidth + 8.dp, end = 6.dp, top = 4.dp),
            horizontalArrangement = if (xIndices.size == 1) Arrangement.Center else Arrangement.SpaceBetween
        ) {
            xIndices.forEach { idx ->
                Text(
                    text = DateUtils.shortDate(points[idx].dateEpochDay),
                    style = TabularNumberStyle.copy(fontSize = 11.sp, color = AppleTertiary)
                )
            }
        }
    }
}

private fun findNearestIndex(x: Float, width: Float, count: Int): Int {
    if (count <= 1 || width <= 0f) return 0
    val frac = (x / width).coerceIn(0f, 1f)
    return (frac * (count - 1)).roundToInt().coerceIn(0, count - 1)
}

private fun buildSmoothPath(points: List<Offset>, followSlope: Boolean = false): Path {
    // 等间距采样，在拐点使用水平切线，避免插值越过真实极值。
    fun tangent(i: Int): Float {
        if (i == 0) return points[1].y - points[0].y
        if (i == points.lastIndex) return points[i].y - points[i - 1].y
        val left = points[i].y - points[i - 1].y
        val right = points[i + 1].y - points[i].y
        return if (left * right <= 0f) 0f else 2f * left * right / (left + right)
    }
    val path = Path()
    if (points.isEmpty()) return path
    path.moveTo(points.first().x, points.first().y)
    for (i in 0 until points.size - 1) {
        val p0 = points[i]
        val p1 = points[i + 1]
        if (followSlope) {
            val dx = (p1.x - p0.x) / 3f
            path.cubicTo(p0.x + dx, p0.y + tangent(i) / 3f,
                p1.x - dx, p1.y - tangent(i + 1) / 3f, p1.x, p1.y)
            continue
        }
        val controlX = (p0.x + p1.x) / 2f
        path.cubicTo(controlX, p0.y, controlX, p1.y, p1.x, p1.y)
    }
    return path
}
