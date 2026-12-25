package com.qinglv.fit.ui.components

import android.os.Build
import com.qinglv.fit.ui.theme.AppleGreen
import androidx.compose.material3.*
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.window.DialogWindowProvider
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.qinglv.fit.ui.theme.AppleBg

private val LocalModalDepth = staticCompositionLocalOf<MutableIntState?> { null }
private val supportsBlur = Build.VERSION.SDK_INT >= 31
private val sheetScrim = Color(0xFF13252C).copy(alpha = if (supportsBlur) 0.13f else 0.22f)

@Composable
private fun ModalBackdrop() {
    val depth = LocalModalDepth.current ?: return
    DisposableEffect(depth) {
        depth.intValue++
        onDispose { depth.intValue-- }
    }
}

@Composable
private fun Modifier.defocus(open: () -> Boolean): Modifier {
    if (!supportsBlur) {
        val active = open()
        val opacity = animateFloatAsState(if (active) 0.86f else 1f, tween(if (active) 100 else 65), label = "modalFade")
        return graphicsLayer { alpha = opacity.value }
    }
    // 遮罩自身有淡入淡出动画。背景固定半径，避免每帧重建全屏滤镜。
    val radius = with(LocalDensity.current) { 3.dp.toPx() }
    val effect = remember(radius) { BlurEffect(radius, radius, TileMode.Clamp) }
    return graphicsLayer { renderEffect = if (open()) effect else null }
}

@Composable
fun BackdropHost(content: @Composable () -> Unit) {
    val depth = remember { mutableIntStateOf(0) }
    CompositionLocalProvider(LocalModalDepth provides depth) {
        PanelHost(
            gripColor = AppleGreen.copy(alpha = 0.48f),
            scrim = sheetScrim,
            panelModifier = Modifier.defocus { depth.intValue > 0 }
        ) { open ->
            Box(Modifier.fillMaxSize().background(AppleBg)) {
                Box(Modifier.fillMaxSize().defocus { open() || depth.intValue > 0 }) { content() }
            }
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
