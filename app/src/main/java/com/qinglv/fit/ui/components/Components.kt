package com.qinglv.fit.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qinglv.fit.ui.theme.AppleGreenSoft
import com.qinglv.fit.ui.theme.AppleCard
import com.qinglv.fit.ui.theme.AppleFill
import com.qinglv.fit.ui.theme.AppleLabel
import com.qinglv.fit.ui.theme.AppleObsidian
import com.qinglv.fit.ui.theme.AppleSecondary
import com.qinglv.fit.ui.theme.AppleSeparator

enum class AppTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    RECORD("记录", Icons.Rounded.EditNote, Icons.Outlined.EditNote),
    TRAIN("训练", Icons.Rounded.FitnessCenter, Icons.Outlined.FitnessCenter),
    PROGRESS("趋势", Icons.Rounded.Insights, Icons.Outlined.Insights)
}

@Composable
fun FloatingPillNavBar(
    currentTab: AppTab,
    onSelect: (AppTab) -> Unit,
    modifier: Modifier = Modifier,
    continuousPosition: () -> Float
) {
    val haptic = LocalHapticFeedback.current
    val tabs = AppTab.entries
    Box(
        modifier = modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        // 只虚化底座投影，静止与切页时图标保持清晰。
        Box(
            Modifier.widthIn(max = 304.dp).fillMaxWidth().height(62.dp)
                .offset(y = 5.dp)
                .drawWithCache {
                    // 静态柔光由圆角渐层绘制，不对导航逐帧应用高斯模糊。
                    val width = 2.dp.toPx()
                    val stroke = Stroke(width = width)
                    onDrawBehind {
                        repeat(11) { i ->
                            val spread = i * width
                            val opacity = (11 - i) / 11f
                            drawRoundRect(Color(0xFF254656).copy(alpha = 0.09f * opacity * opacity),
                                Offset(-spread, -spread), Size(size.width + spread * 2, size.height + spread * 2),
                                CornerRadius(size.height / 2 + spread), style = stroke)
                        }
                    }
                }
        )
        Surface(
            modifier = Modifier.widthIn(max = 304.dp).fillMaxWidth().height(62.dp)
                .shadow(7.dp, CircleShape, ambientColor = Color(0x18223F47), spotColor = Color(0x25223F47)),
            shape = CircleShape,
            color = AppleCard.copy(alpha = 0.86f),
            border = BorderStroke(1.dp, Brush.verticalGradient(
                listOf(Color.White, Color.White.copy(alpha = 0.38f))))
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp)
            ) {
                val tabWidth = maxWidth / tabs.size

                Box(
                    modifier = Modifier
                        .graphicsLayer {
                            translationX = tabWidth.toPx() * continuousPosition().coerceIn(0f, tabs.lastIndex.toFloat())
                        }
                        .width(tabWidth)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(27.dp))
                        .background(Brush.verticalGradient(listOf(
                            AppleGreenSoft.copy(alpha = 0.55f), AppleGreenSoft.copy(alpha = 0.94f)
                        )))
                )

                Row(modifier = Modifier.fillMaxSize()) {
                    tabs.forEachIndexed { index, tab ->
                        val isSelected = tab == currentTab
                        val interactionSource = remember { MutableInteractionSource() }
                        val pressed by interactionSource.collectIsPressedAsState()
                        fun proximity() = (1f - kotlin.math.abs(continuousPosition() - index)).coerceIn(0f, 1f)
                        val contentColor = lerp(AppleSecondary, AppleObsidian, proximity())

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .graphicsLayer { scaleX = if (pressed) 0.95f else 1f; scaleY = scaleX }
                                .clip(RoundedCornerShape(27.dp))
                                .semantics { selected = isSelected }
                                .clickable(
                                    interactionSource = interactionSource,
                                    indication = null,
                                    onClick = {
                                        if (!isSelected) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                        onSelect(tab)
                                    }
                                ),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(Modifier.size(23.dp).graphicsLayer {
                                scaleX = 0.95f + proximity() * 0.12f
                                scaleY = scaleX
                                translationY = -1.dp.toPx() * proximity()
                            }) {
                                Icon(tab.unselectedIcon, null, tint = AppleSecondary,
                                    modifier = Modifier.fillMaxSize().graphicsLayer { alpha = 1f - proximity() })
                                Icon(tab.selectedIcon, null, tint = AppleObsidian,
                                    modifier = Modifier.fillMaxSize().graphicsLayer { alpha = proximity() })
                            }
                            Spacer(modifier = Modifier.height(1.dp))
                            Text(
                                text = tab.label,
                                color = contentColor,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SegmentedPillToggle(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 40.dp,
    activeColor: Color = AppleCard,
    activeTextColor: Color = AppleLabel
) {
    val haptic = LocalHapticFeedback.current
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(height / 2))
            .background(AppleFill.copy(alpha = 0.72f))
            .padding(3.dp)
    ) {
        val segmentWidth = maxWidth / options.size
        val offsetX by animateDpAsState(
            targetValue = segmentWidth * selectedIndex.coerceIn(0, options.lastIndex),
            animationSpec = AppleMotion.snappy(),
            label = "segmentOffset"
        )

        Box(
            modifier = Modifier
                .offset(x = offsetX)
                .width(segmentWidth)
                .fillMaxHeight()
                .shadow(
                    elevation = 4.dp,
                    shape = RoundedCornerShape((height - 6.dp) / 2),
                    ambientColor = Color.Black.copy(alpha = 0.08f),
                    spotColor = Color.Black.copy(alpha = 0.08f)
                )
                .clip(RoundedCornerShape((height - 6.dp) / 2))
                .background(activeColor)
        )

        Row(modifier = Modifier.fillMaxSize()) {
            options.forEachIndexed { index, label ->
                val isSelected = index == selectedIndex
                val textColor by animateColorAsState(
                    targetValue = if (isSelected) activeTextColor else AppleSecondary,
                    animationSpec = tween(160),
                    label = "segmentTextColor"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape((height - 6.dp) / 2))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {
                                if (!isSelected) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                onSelect(index)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        fontSize = 13.sp,
                        color = textColor,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun SoftCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    containerColor: Color = AppleCard,
    borderColor: Color = Color.Transparent,
    content: @Composable () -> Unit
) {
    val isWhiteCard = containerColor == AppleCard
    Surface(
        modifier = modifier.shadow(
            elevation = if (isWhiteCard) 8.dp else 0.dp,
            shape = RoundedCornerShape(cornerRadius),
            ambientColor = Color.Black.copy(alpha = 0.035f),
            spotColor = Color.Black.copy(alpha = 0.045f)
        ),
        shape = RoundedCornerShape(cornerRadius),
        color = containerColor,
        border = when {
            borderColor != Color.Transparent -> BorderStroke(0.6.dp, borderColor)
            isWhiteCard -> BorderStroke(0.5.dp, Color.Black.copy(alpha = 0.035f))
            else -> null
        },
        shadowElevation = 0.dp
    ) {
        content()
    }
}

@Composable
fun StatusPill(
    text: String,
    textColor: Color,
    backgroundColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(backgroundColor)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

@Composable
fun PressablePillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = AppleObsidian,
    contentColor: Color = AppleCard,
    borderColor: Color? = null,
    height: Dp = 46.dp,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true
) {
    Row(
        modifier = modifier
            .applePressable(enabled = enabled, scaleDown = 0.955f, onClick = onClick)
            .height(height)
            .clip(RoundedCornerShape(height / 2))
            .background(containerColor)
            .then(
                if (borderColor != null) Modifier.border(1.dp, borderColor, RoundedCornerShape(height / 2))
                else Modifier
            )
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(17.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = text,
            color = contentColor,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

@Composable
fun CollapsibleSection(
    title: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    cornerRadius: Dp = 20.dp,
    containerColor: Color = AppleCard,
    borderColor: Color = Color.Transparent,
    content: @Composable () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val arrowRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = AppleMotion.snappy(),
        label = "collapseArrow"
    )

    SoftCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = cornerRadius,
        containerColor = containerColor,
        borderColor = borderColor
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onToggle()
                        }
                    )
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AppleLabel
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            fontSize = 12.sp,
                            color = AppleSecondary
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "收起" else "展开",
                    tint = AppleSecondary,
                    modifier = Modifier
                        .size(20.dp)
                        .rotate(arrowRotation)
                )
            }
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(animationSpec = AppleMotion.smooth()) + fadeIn(tween(200)),
                exit = shrinkVertically(animationSpec = AppleMotion.smooth()) + fadeOut(tween(150))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 18.dp, bottom = 16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .height(0.6.dp)
                            .background(AppleSeparator)
                    )
                    content()
                }
            }
        }
    }
}
