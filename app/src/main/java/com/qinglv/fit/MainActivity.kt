package com.qinglv.fit

import android.os.Bundle
import java.time.LocalDate
import java.time.ZonedDateTime
import java.time.Duration
import kotlinx.coroutines.delay
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.qinglv.fit.ui.MainViewModel
import com.qinglv.fit.ui.components.BackdropHost
import com.qinglv.fit.ui.components.AppTab
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerState
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.CompositingStrategy
import com.qinglv.fit.ui.components.FloatingPillNavBar
import com.qinglv.fit.ui.progress.ProgressScreen
import com.qinglv.fit.ui.record.RecordScreen
import com.qinglv.fit.ui.theme.AppleBg
import com.qinglv.fit.ui.theme.AppleCard
import com.qinglv.fit.ui.theme.AppleObsidian
import com.qinglv.fit.ui.theme.QingLvTheme
import com.qinglv.fit.ui.train.TrainScreen
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.Transparent.toArgb(), Color.Transparent.toArgb()),
            navigationBarStyle = SystemBarStyle.light(Color.Transparent.toArgb(), Color.Transparent.toArgb())
        )
        setContent {
            QingLvTheme {
                BackdropHost { QingLvAppRoot() }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun QingLvAppRoot(viewModel: MainViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val tabs = AppTab.entries
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { tabs.size })
    val tapOffset = remember { Animatable(0f) }
    val snackbarHostState = remember { SnackbarHostState() }
    var chartScrubbing by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.todayEpochDay) {
        while (LocalDate.now().toEpochDay() == uiState.todayEpochDay) {
            val now = ZonedDateTime.now()
            val tomorrow = now.toLocalDate().plusDays(1).atStartOfDay(now.zone)
            delay(Duration.between(now, tomorrow).toMillis().coerceAtLeast(1000))
        }
        viewModel.refreshAll()
    }

    LaunchedEffect(uiState.snackbar?.id) {
        val notice = uiState.snackbar ?: return@LaunchedEffect
        snackbarHostState.currentSnackbarData?.dismiss()
        try {
            snackbarHostState.showSnackbar(message = notice.message, duration = SnackbarDuration.Short)
        } finally {
            viewModel.consumeSnackbar(notice.id)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppleBg)
            .statusBarsPadding()
    ) {
        if (!uiState.isLoading) HorizontalPager(
            state = pagerState,
            userScrollEnabled = !chartScrubbing,
            beyondBoundsPageCount = tabs.lastIndex,
            flingBehavior = PagerDefaults.flingBehavior(pagerState, snapAnimationSpec = tween(130)),
            modifier = Modifier.fillMaxSize().navigationBarsPadding().padding(bottom = 86.dp)
        ) { page ->
            // 横滑时复用整页绘制结果，停止后释放离屏图层。
            val pageModifier = Modifier.graphicsLayer {
                // 点按只移动目标页一小段，手势滑动仍由 Pager 控制。
                translationX = if (!pagerState.isScrollInProgress && page == pagerState.currentPage) {
                    -tapOffset.value.coerceIn(-1f, 1f) * 14.dp.toPx()
                } else 0f
                compositingStrategy = if (pagerState.isScrollInProgress) {
                    CompositingStrategy.Offscreen
                } else CompositingStrategy.Auto
            }
            when (tabs[page]) {
                AppTab.RECORD -> RecordScreen(
                    modifier = pageModifier,
                    uiState = uiState,
                    onAddMetric = viewModel::addMetric,
                    onDeleteMetric = viewModel::deleteMetric,
                    onAddBodyRecords = viewModel::addBodyRecords,
                    onUpdateBodyRecord = viewModel::updateBodyRecord,
                    onDeleteBodyRecord = viewModel::deleteBodyRecord
                )

                AppTab.TRAIN -> TrainScreen(
                    modifier = pageModifier,
                    uiState = uiState,
                    onToggleExercise = viewModel::toggleExercise,
                    onSaveLoad = viewModel::saveLoad,
                    onChooseExercises = viewModel::chooseExercises,
                    onSaveSplitPlan = viewModel::saveSplitPlan,
                    onCompleteSplitCheckIn = viewModel::completeSplitCheckIn,
                    onAddTreadmillSession = viewModel::addTreadmillSession,
                    onDeleteTreadmillSession = viewModel::deleteTreadmillSession
                )

                AppTab.PROGRESS -> ProgressScreen(
                    modifier = pageModifier,
                    uiState = uiState,
                    onToggleTodayCheckIn = viewModel::toggleTodayCheckIn,
                    onToggleManualDayCheckIn = viewModel::toggleManualCheckInForDay,
                    onLoadSampleData = viewModel::loadSampleData,
                    onClearAllData = viewModel::clearAllData,
                    onChartScrubActiveChange = { chartScrubbing = it }
                )
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 86.dp, start = 24.dp, end = 24.dp)
        ) { data ->
            Snackbar(
                snackbarData = data,
                containerColor = AppleObsidian,
                contentColor = AppleCard,
                shape = RoundedCornerShape(16.dp)
            )
        }

        PageNavigation(
            pagerState = pagerState,
            tapOffset = tapOffset,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PageNavigation(
    pagerState: PagerState,
    tapOffset: Animatable<Float, AnimationVector1D>,
    modifier: Modifier
) {
    val scope = rememberCoroutineScope()
    fun position(): Float = pagerState.currentPage + pagerState.currentPageOffsetFraction +
        if (pagerState.isScrollInProgress) 0f else tapOffset.value
    FloatingPillNavBar(
        currentTab = AppTab.entries[pagerState.currentPage],
        continuousPosition = { position() },
        onSelect = { tab ->
            scope.launch {
                if (tab.ordinal == pagerState.currentPage && !pagerState.isScrollInProgress) return@launch
                val from = position()
                pagerState.scrollToPage(tab.ordinal)
                // 连点从指示条当前位置接续，跨页时不显示中间页。
                tapOffset.snapTo(from - tab.ordinal)
                tapOffset.animateTo(0f, tween(125, easing = LinearOutSlowInEasing))
            }
        },
        modifier = modifier
    )
}
