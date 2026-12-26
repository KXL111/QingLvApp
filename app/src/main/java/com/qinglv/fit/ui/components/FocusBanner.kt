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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qinglv.fit.ui.theme.TrainingInk
import com.qinglv.fit.ui.theme.TrainingMint
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius

@Composable
fun FocusBanner(
    headline: String,
    action: String?,
    progress: Float? = null,
    count: String? = null,
    onAction: () -> Unit
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress?.coerceIn(0f, 1f) ?: 0f,
        animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
        label = "bannerProgress"
    )
    Column(
        Modifier.fillMaxWidth().background(TrainingInk, RoundedCornerShape(20.dp)).padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(headline, color = Color.White, fontSize = 17.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold)
                if (count != null) {
                    Text(count, color = TrainingMint, fontSize = 28.sp, lineHeight = 34.sp,
                        fontWeight = FontWeight.Bold, style = com.qinglv.fit.ui.theme.TabularNumberStyle)
                }
            }
            if (action != null) {
                Spacer(Modifier.width(8.dp))
                PressablePillButton(text = action, onClick = onAction,
                    containerColor = TrainingMint, contentColor = TrainingInk, height = 48.dp)
            }
        }
        if (progress != null) {
            Spacer(Modifier.height(16.dp))
            Spacer(Modifier.fillMaxWidth().height(5.dp).drawBehind {
                val radius = CornerRadius(size.height / 2)
                drawRoundRect(Color.White.copy(alpha = 0.22f), cornerRadius = radius)
                drawRoundRect(TrainingMint, size = Size(size.width * animatedProgress, size.height), cornerRadius = radius)
            })
        }
    }
}
