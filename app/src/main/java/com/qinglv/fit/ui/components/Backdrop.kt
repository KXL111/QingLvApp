package com.qinglv.fit.ui.components

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.dismiss
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogWindowProvider
import com.qinglv.fit.ui.theme.AppleBg
import com.qinglv.fit.ui.theme.AppleGreen

private val LocalModalDepth = staticCompositionLocalOf<MutableIntState?> { null }
private val supportsBlur = Build.VERSION.SDK_INT >= 31
private val sheetScrim = Color(0xFF13252C).copy(alpha = if (supportsBlur) 0.13f else 0.22f)
private val cardScrim = Color(0xFF13252C).copy(alpha = if (supportsBlur) 0.18f else 0.36f)

private class FloatingCard(
    val dismiss: () -> Unit,
    val body: @Composable ColumnScope.() -> Unit
) {
    var closing by mutableStateOf(false)
}

private val LocalFloatingCard = staticCompositionLocalOf<MutableState<FloatingCard?>?> { null }

@Composable
private fun ModalBackdrop() {
    val depth = LocalModalDepth.current ?: return
    DisposableEffect(depth) {
        depth.intValue++
        onDispose { depth.intValue-- }
    }
}

@Composable
fun FocusCard(onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    val slot = LocalFloatingCard.current ?: return
    val latestDismiss by rememberUpdatedState(onDismiss)
    val latestContent by rememberUpdatedState(content)
    DisposableEffect(slot) {
        val card = FloatingCard({ latestDismiss() }) { latestContent() }
        slot.value = card
        onDispose { if (slot.value === card) slot.value = null }
    }
}

@Composable
private fun Modifier.defocus(
    open: () -> Boolean,
    blurRadius: Dp = 3.dp
): Modifier {
    if (!supportsBlur) {
        val active = open()
        val opacity = animateFloatAsState(
            if (active) 0.86f else 1f,
            tween(if (active) 100 else 65),
            label = "modalFade"
        )
        return graphicsLayer { alpha = opacity.value }
    }
    // 遮罩自身有淡入淡出动画。背景固定半径，避免每帧重建全屏滤镜。
    val radius = with(LocalDensity.current) { blurRadius.toPx() }
    val effect = remember(radius) { BlurEffect(radius, radius, TileMode.Clamp) }
    return graphicsLayer { renderEffect = if (open()) effect else null }
}

@Composable
fun BackdropHost(content: @Composable () -> Unit) {
    val depth = remember { mutableIntStateOf(0) }
    val cardSlot = remember { mutableStateOf<FloatingCard?>(null) }
    val card = cardSlot.value
    CompositionLocalProvider(
        LocalModalDepth provides depth,
        LocalFloatingCard provides cardSlot
    ) {
        Box(Modifier.fillMaxSize()) {
            val cardActive = card != null && !card.closing
            Box(
                Modifier
                    .fillMaxSize()
                    .then(if (card != null) Modifier.clearAndSetSemantics { } else Modifier)
                    .defocus(open = { cardActive }, blurRadius = 6.dp)
            ) {
                PanelHost(
                    gripColor = AppleGreen.copy(alpha = 0.48f),
                    scrim = sheetScrim,
                    panelModifier = Modifier.defocus(open = { depth.intValue > 0 }, blurRadius = 3.dp)
                ) { open ->
                    Box(Modifier.fillMaxSize().background(AppleBg)) {
                        Box(
                            Modifier
                                .fillMaxSize()
                                .defocus(open = { open() || depth.intValue > 0 }, blurRadius = 3.dp)
                        ) {
                            content()
                        }
                    }
                }
            }
            if (card != null) key(card) {
                FloatingCardOverlay(card, depth)
            }
        }
    }
}

@Composable
private fun FloatingCardOverlay(card: FloatingCard, depth: MutableIntState) {
    val progress = remember { Animatable(0f) }
    val closing = card.closing
    fun close() { card.closing = true }

    BackHandler { close() }
    LaunchedEffect(closing) {
        if (closing) {
            progress.animateTo(0f, tween(140))
            card.dismiss()
        } else {
            progress.animateTo(1f, tween(210, easing = LinearOutSlowInEasing))
        }
    }

    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .drawBehind { drawRect(cardScrim, alpha = progress.value) }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClickLabel = "关闭卡片",
                    onClick = ::close
                )
        )
        Surface(
            modifier = Modifier
                .align(Alignment.Center)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .graphicsLayer {
                    val p = progress.value
                    alpha = p
                    scaleX = 0.90f + 0.10f * p
                    scaleY = scaleX
                    translationY = (1f - p) * 24.dp.toPx()
                }
                .semantics {
                    paneTitle = "详情卡片"
                    dismiss { close(); true }
                },
            shape = RoundedCornerShape(28.dp),
            color = Color.White,
            shadowElevation = 18.dp,
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.85f))
        ) {
            Column(
                modifier = Modifier.defocus(open = { depth.intValue > 0 }, blurRadius = 3.dp),
                content = card.body
            )
        }
    }
}

@Composable
fun FocusDialog(
    onDismissRequest: () -> Unit,
    containerColor: Color,
    title: @Composable () -> Unit,
    text: @Composable () -> Unit,
    confirmButton: @Composable () -> Unit,
    dismissButton: (@Composable () -> Unit)? = null
) {
    ModalBackdrop()
    AlertDialog(
        onDismissRequest = onDismissRequest,
        containerColor = containerColor,
        title = {
            val window = (LocalView.current.parent as? DialogWindowProvider)?.window
            DisposableEffect(window) {
                window?.setDimAmount(if (supportsBlur) 0.19f else 0.32f)
                onDispose { }
            }
            title()
        },
        text = text,
        confirmButton = confirmButton,
        dismissButton = dismissButton
    )
}
