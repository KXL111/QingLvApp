package com.qinglv.fit.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qinglv.fit.ui.theme.AppleObsidian

@Composable
fun FocusBanner(
    headline: String,
    action: String?,
    progress: Float? = null,
    onAction: () -> Unit
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress?.coerceIn(0f, 1f) ?: 0f,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "bannerProgress"
    )
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.horizontalGradient(listOf(Color(0xFF79DFC6), Color(0xFFC8F0DA))))
            .drawWithCache {
                val w = size.width
                val h = size.height
                val stroke = Stroke(0.9.dp.toPx())
                val curves = List(10) { index ->
                    val t = index / 9f
                    Path().apply {
                        moveTo(w * (0.12f + t * 0.48f), h * 1.2f)
                        cubicTo(w * 0.61f, h * (0.95f - t), w * 0.83f, h * (1.42f - t), w * 1.05f, h * (0.34f - t))
                    }
                }
                val tint = Color.White.copy(alpha = 0.32f)
                onDrawBehind {
                    curves.forEach { drawPath(it, tint, style = stroke) }
                }
            }
    ) {
        Row(Modifier.fillMaxWidth().padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(headline, color = Color(0xFF083F36), fontSize = 20.sp, lineHeight = 26.sp, fontWeight = FontWeight.Bold)
                if (progress != null) {
                    Spacer(Modifier.height(9.dp))
                    Box(
                        Modifier
                            .fillMaxWidth(0.9f)
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(Color.White.copy(alpha = 0.65f))
                    ) {
                        Box(
                            Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(animatedProgress)
                                .clip(RoundedCornerShape(3.dp))
                                .background(AppleObsidian)
                        )
                    }
                }
            }
            if (action != null) {
                Spacer(Modifier.width(8.dp))
                PressablePillButton(
                    text = action,
                    onClick = onAction,
                    containerColor = AppleObsidian,
                    contentColor = Color.White,
                    height = 46.dp
                )
            }
        }
    }
}
