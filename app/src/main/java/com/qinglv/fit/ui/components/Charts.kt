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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qinglv.fit.domain.FitnessAnalytics
import com.qinglv.fit.domain.TrendPoint
import com.qinglv.fit.ui.theme.AppleCard
import com.qinglv.fit.ui.theme.AppleFillSoft
import com.qinglv.fit.ui.theme.AppleSecondary
import com.qinglv.fit.ui.theme.AppleSeparator
import com.qinglv.fit.ui.theme.AppleTertiary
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
    onScrubChange: ((TrendPoint?) -> Unit)? = null,
    onScrubActiveChange: ((Boolean) -> Unit)? = null
) {
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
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
                .height(190.dp)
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

    Column(modifier = modifier.fillMaxWidth()) {
        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
        ) {
            Column(
                modifier = Modifier
                    .width(38.dp)
                    .height(190.dp)
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End
            ) {
                val mid = (chartMax + chartMin) / 2.0
                Text(text = FitnessAnalytics.formatMetricValue(chartMax), fontSize = 11.sp, color = AppleTertiary)
                Text(text = FitnessAnalytics.formatMetricValue(mid), fontSize = 11.sp, color = AppleTertiary)
                Text(text = FitnessAnalytics.formatMetricValue(chartMin), fontSize = 11.sp, color = AppleTertiary)
            }

            Spacer(modifier = Modifier.width(8.dp))

            var canvasSize by remember { mutableStateOf(Size.Zero) }
            val padX = with(density) { 12.dp.toPx() }
            val padY = with(density) { 12.dp.toPx() }

            val targetCursor = remember(selectedIdx, canvasSize, points, chartMin, span) {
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
                    .pointerInput(points) {
                        detectTapGestures { offset ->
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
                listOf(0f, 0.5f, 1f).forEach { frac ->
                    val y = padY + chartH * frac
                    drawLine(
                        color = AppleSeparator.copy(alpha = 0.75f),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = dashEffect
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
                                    accentColor.copy(alpha = 0.34f),
                                    accentColor.copy(alpha = 0.025f)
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

                // Subtle nodes for points + pronounced last node
                coords.forEachIndexed { idx, pt ->
                    val isLast = idx == coords.lastIndex
                    if ((coords.size <= 7 || idx == 0 || isLast) && pt.x <= size.width * reveal.value + 12f) {
                        if (isLast) {
                            drawCircle(accentColor.copy(alpha = 0.15f), 12.dp.toPx(), pt)
                        }
                        drawCircle(
                            color = AppleCard,
                            radius = if (isLast) 7.dp.toPx() else 4.dp.toPx(),
                            center = pt
                        )
                        drawCircle(
                            color = accentColor,
                            radius = if (isLast) 4.8.dp.toPx() else 2.5.dp.toPx(),
                            center = pt
                        )
                    }
                }

                // Spring-gliding crosshair & glowing knob
                if (targetCursor != null) {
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
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 46.dp, end = 6.dp, top = 4.dp),
            horizontalArrangement = if (points.size == 1) Arrangement.Center else Arrangement.SpaceBetween
        ) {
            Text(text = DateUtils.shortDate(points.first().dateEpochDay), fontSize = 11.sp, color = AppleTertiary)
            if (points.size >= 3) {
                Text(text = DateUtils.shortDate(points[points.size / 2].dateEpochDay), fontSize = 11.sp, color = AppleTertiary)
            }
            if (points.size >= 2) {
                Text(text = DateUtils.shortDate(points.last().dateEpochDay), fontSize = 11.sp, color = AppleTertiary)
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
