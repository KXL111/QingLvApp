package com.qinglv.fit.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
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
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.dismiss
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogWindowProvider
import com.qinglv.fit.ui.theme.AppleBg
import com.qinglv.fit.ui.theme.AppleGreen

private val sheetScrim = Color(0xFF092723).copy(alpha = 0.26f)
private val cardScrim = Color(0xFF092723).copy(alpha = 0.36f)

private class FloatingCard(
    val dismiss: () -> Unit,
    val body: @Composable ColumnScope.() -> Unit
) {
    var closing by mutableStateOf(false)
}

private val LocalFloatingCard = staticCompositionLocalOf<MutableState<FloatingCard?>?> { null }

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
fun BackdropHost(content: @Composable () -> Unit) {
    val cardSlot = remember { mutableStateOf<FloatingCard?>(null) }
    val card = cardSlot.value
    CompositionLocalProvider(LocalFloatingCard provides cardSlot) {
        Box(Modifier.fillMaxSize().background(AppleBg)) {
            Box(if (card != null) Modifier.clearAndSetSemantics { } else Modifier) {
                PanelHost(
                    gripColor = AppleGreen.copy(alpha = 0.48f),
                    scrim = sheetScrim,
                    content = content
                )
            }
            if (card != null) key(card) { FloatingCardOverlay(card) }
        }
    }
}

@Composable
private fun FloatingCardOverlay(card: FloatingCard) {
    val progress = remember { Animatable(0f) }
    val closing = card.closing
    fun close() { card.closing = true }

    BackHandler { close() }
    LaunchedEffect(closing) {
        if (closing) {
            progress.animateTo(0f, tween(110))
            card.dismiss()
        } else {
            progress.animateTo(1f, tween(160, easing = LinearOutSlowInEasing))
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
                    scaleX = 0.96f + 0.04f * p
                    scaleY = scaleX
                    translationY = (1f - p) * 12.dp.toPx()
                }
                .semantics {
                    paneTitle = "详情卡片"
                    dismiss { close(); true }
                },
            shape = RoundedCornerShape(28.dp),
            color = Color.White,
            shadowElevation = 4.dp,
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.85f))
        ) {
            Column(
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
    AlertDialog(
        onDismissRequest = onDismissRequest,
        containerColor = containerColor,
        title = {
            val window = (LocalView.current.parent as? DialogWindowProvider)?.window
            DisposableEffect(window) {
                window?.setDimAmount(0.32f)
                onDispose { }
            }
            title()
        },
        text = text,
        confirmButton = confirmButton,
        dismissButton = dismissButton
    )
}
