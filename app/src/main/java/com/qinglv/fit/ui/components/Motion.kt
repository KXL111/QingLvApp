package com.qinglv.fit.ui.components

import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.qinglv.fit.ui.theme.AppleCard
import com.qinglv.fit.ui.theme.AppleFill
import com.qinglv.fit.ui.theme.AppleTertiary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

object AppleMotion {
    fun <T> snappy(): SpringSpec<T> = spring(
        dampingRatio = 0.78f,
        stiffness = 520f
    )

    fun <T> bouncy(): SpringSpec<T> = spring(
        dampingRatio = 0.56f,
        stiffness = 400f
    )

    fun <T> smooth(): SpringSpec<T> = spring(
        dampingRatio = 0.86f,
        stiffness = 280f
    )
}

fun Modifier.applePressable(
    enabled: Boolean = true,
    scaleDown: Float = 0.965f,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) scaleDown else 1f,
        animationSpec = AppleMotion.snappy(),
        label = "applePressScale"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled,
            onClick = onClick
        )
}

@Composable
fun AppleStaggeredAppear(
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val alpha = remember { Animatable(0f) }
    val offsetY = remember { Animatable(24f) }

    LaunchedEffect(Unit) {
        val delayMs = (index * 36L).coerceAtMost(216L)
        if (delayMs > 0L) delay(delayMs)
        launch {
            alpha.animateTo(1f, tween(260))
        }
        launch {
            offsetY.animateTo(0f, AppleMotion.smooth())
        }
    }

    Box(
        modifier = modifier.graphicsLayer {
            this.alpha = alpha.value
            this.translationY = offsetY.value
        }
    ) {
        content()
    }
}

@Composable
fun AppleActivityRing(
    progress: Float,
    startColor: Color,
    endColor: Color,
    trackColor: Color,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 6.dp,
    pulseKey: Any? = null
) {
    val clamped = progress.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = clamped,
        animationSpec = AppleMotion.smooth(),
        label = "activityRingSweep"
    )
    val pulseRadius = remember { Animatable(0f) }
    val pulseAlpha = remember { Animatable(0f) }

    LaunchedEffect(pulseKey) {
        if (pulseKey != null && pulseKey != false && pulseKey != 0) {
            pulseRadius.snapTo(0.85f)
            pulseAlpha.snapTo(0.42f)
            launch { pulseRadius.animateTo(1.38f, tween(520)) }
            launch { pulseAlpha.animateTo(0f, tween(520)) }
        }
    }

    Canvas(modifier = modifier) {
        val strokePx = strokeWidth.toPx()
        val diameter = size.minDimension - strokePx
        val topLeft = Offset(
            (size.width - diameter) / 2f,
            (size.height - diameter) / 2f
        )
        val arcSize = Size(diameter, diameter)
        val center = Offset(size.width / 2f, size.height / 2f)

        // Subtle celebratory ripple ring + 10 radial micro-particles when completed
        if (pulseAlpha.value > 0.01f) {
            drawCircle(
                color = startColor.copy(alpha = pulseAlpha.value),
                radius = (size.minDimension / 2f) * pulseRadius.value,
                center = center,
                style = Stroke(width = strokePx * 0.65f)
            )
            val baseR = size.minDimension / 2f
            val particleDist = baseR * (0.92f + (pulseRadius.value - 0.85f) * 1.15f)
            for (i in 0 until 10) {
                val angle = Math.toRadians((i * 36.0) - 90.0)
                val px = center.x + (particleDist * cos(angle)).toFloat()
                val py = center.y + (particleDist * sin(angle)).toFloat()
                val dotColor = if (i % 2 == 0) startColor else endColor
                drawCircle(
                    color = dotColor.copy(alpha = (pulseAlpha.value * 1.6f).coerceAtMost(0.85f)),
                    radius = (if (i % 2 == 0) 2.6.dp else 1.8.dp).toPx(),
                    center = Offset(px, py)
                )
            }
        }

        // Background track
        drawArc(
            color = trackColor,
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokePx, cap = StrokeCap.Round)
        )

        if (animatedProgress > 0.005f) {
            val sweep = animatedProgress * 360f
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(startColor, endColor, startColor),
                    center = center
                ),
                startAngle = -90f,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            // Specular leading tip highlight dot
            val endAngleRad = Math.toRadians((-90f + sweep).toDouble())
            val r = diameter / 2f
            val tip = Offset(
                center.x + (r * cos(endAngleRad)).toFloat(),
                center.y + (r * sin(endAngleRad)).toFloat()
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.55f),
                radius = strokePx * 0.22f,
                center = tip
            )
        }
    }
}

@Composable
fun AppleCheckCircle(
    checked: Boolean,
    activeColor: Color,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 32.dp
) {
    val scale = remember { Animatable(1f) }
    val ringScale = remember { Animatable(0.8f) }
    val ringAlpha = remember { Animatable(0f) }

    LaunchedEffect(checked) {
        if (checked) {
            launch {
                scale.snapTo(0.82f)
                scale.animateTo(1f, AppleMotion.bouncy())
            }
            launch {
                ringScale.snapTo(0.9f)
                ringAlpha.snapTo(0.5f)
                launch { ringScale.animateTo(1.55f, tween(380)) }
                launch { ringAlpha.animateTo(0f, tween(380)) }
            }
        } else {
            scale.animateTo(1f, AppleMotion.snappy())
        }
    }

    val bg by animateColorAsState(
        targetValue = if (checked) activeColor else Color.Transparent,
        animationSpec = tween(180),
        label = "appleCheckBg"
    )

    Box(
        modifier = modifier
            .size(48.dp)
            .semantics { contentDescription = if (checked) "已完成，点击取消" else "标记完成" }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onToggle
            ),
        contentAlignment = Alignment.Center
    ) {
        if (ringAlpha.value > 0.01f) {
            Box(
                modifier = Modifier
                    .size(size)
                    .scale(ringScale.value)
                    .clip(CircleShape)
                    .background(activeColor.copy(alpha = ringAlpha.value))
            )
        }
        Box(
            modifier = Modifier
                .size(size)
                .scale(scale.value)
                .clip(CircleShape)
                .background(bg)
                .border(
                    width = if (checked) 0.dp else 1.8.dp,
                    color = if (checked) Color.Transparent else AppleTertiary.copy(alpha = 0.55f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (checked) Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = AppleCard,
                modifier = Modifier.size(size * 0.56f)
            )
        }
    }
}

@Composable
fun AnimatedMetricNumber(
    value: Double,
    formatter: (Double) -> String,
    style: TextStyle,
    modifier: Modifier = Modifier
) {
    val animatedValue by animateFloatAsState(
        targetValue = value.toFloat(),
        animationSpec = AppleMotion.smooth(),
        label = "animatedMetricNumber"
    )
    Text(
        text = formatter(animatedValue.toDouble()),
        style = style,
        modifier = modifier
    )
}
