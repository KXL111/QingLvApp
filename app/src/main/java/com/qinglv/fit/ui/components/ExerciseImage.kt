package com.qinglv.fit.ui.components

import android.content.Context
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.key
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import com.qinglv.fit.data.ExerciseCatalog
import com.qinglv.fit.data.homeAlternatives
import com.qinglv.fit.ui.theme.AppleFillSoft
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext

// 与原有灰阶示范图统一，仅在绘制时映射亮度，保留原始 WebP。
private val repDbExtraIds = setOf(
    "concentration-curl",
    "bulgarian-split-squat",
    "reverse-lunge",
    "wall-sit"
)
private val flatImages = (homeAlternatives.values + ExerciseCatalog.exercises.filter { it.id in repDbExtraIds })
    .flatMap { listOf(it.startAsset, it.peakAsset) }
    .toSet()
private val illustrationFilter = ColorFilter.colorMatrix(ColorMatrix(floatArrayOf(
    0.31f, 0.65f, 0.16f, 0f, 0f,
    0.31f, 0.65f, 0.16f, 0f, 0f,
    0.31f, 0.65f, 0.16f, 0f, 0f,
    0f, 0f, 0f, 1f, 0f
)))

private object ExerciseBitmapCache {
    private val cache = LruCache<String, ImageBitmap>(80)

    fun cached(path: String) = cache.get(path)

    fun get(context: Context, assetPath: String): ImageBitmap? {
        cache.get(assetPath)?.let { return it }
        return try {
            context.assets.open(assetPath).use { stream ->
                val bmp = BitmapFactory.decodeStream(stream)?.asImageBitmap()
                if (bmp != null) {
                    cache.put(assetPath, bmp)
                }
                bmp
            }
        } catch (_: Exception) {
            null
        }
    }
}

@Composable
fun AssetExerciseImage(
    assetPath: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    fallbackColor: Color = AppleFillSoft
) {
    val context = LocalContext.current
    val cached = remember(assetPath) { ExerciseBitmapCache.cached(assetPath) }
    val loaded by key(assetPath) {
        produceState(cached) {
            value = cached ?: withContext(Dispatchers.IO) {
                ExerciseBitmapCache.get(context.applicationContext, assetPath)
            }
        }
    }
    val imageBitmap = loaded
    if (imageBitmap != null) {
        Image(
            bitmap = imageBitmap,
            colorFilter = if (assetPath in flatImages) illustrationFilter else null,
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
    } else {
        Box(
            modifier = modifier
                .background(fallbackColor)
        )
    }
}
