package com.qinglv.fit.ui.components

import android.content.Context
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalContext
import com.qinglv.fit.ui.theme.ApplePink
import com.qinglv.fit.ui.theme.EditorialCrimson
import org.json.JSONObject

private data class MuscleViewData(
    val minX: Float,
    val minY: Float,
    val width: Float,
    val height: Float,
    val parts: List<Pair<String, List<Path>>>
)

private data class MuscleMapAsset(
    val front: MuscleViewData,
    val back: MuscleViewData
)

private object MuscleMapCache {
    @Volatile
    private var cached: MuscleMapAsset? = null

    fun get(context: Context): MuscleMapAsset? {
        cached?.let { return it }
        return synchronized(this) {
            cached ?: loadFromAssets(context)?.also { cached = it }
        }
    }

    private fun loadFromAssets(context: Context): MuscleMapAsset? {
        return try {
            val raw = context.assets.open("muscle_map.json").bufferedReader().use { it.readText() }
            val root = JSONObject(raw)
            MuscleMapAsset(
                front = parseView(root.getJSONObject("front")),
                back = parseView(root.getJSONObject("back"))
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun parseView(obj: JSONObject): MuscleViewData {
        val vb = obj.getString("vb").trim().split(Regex("\\s+")).map { it.toFloat() }
        val pObj = obj.getJSONObject("p")
        val parts = mutableListOf<Pair<String, List<Path>>>()
        val keys = pObj.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val arr = pObj.getJSONArray(key)
            val pathList = mutableListOf<Path>()
            for (i in 0 until arr.length()) {
                try {
                    pathList.add(PathParser().parsePathString(arr.getString(i)).toPath())
                } catch (_: Exception) {
                }
            }
            if (pathList.isNotEmpty()) {
                parts.add(key to pathList)
            }
        }
        return MuscleViewData(
            minX = vb[0],
            minY = vb[1],
            width = vb[2],
            height = vb[3],
            parts = parts
        )
    }
}

private val INERT_PARTS = setOf(
    "head", "hair", "neck", "hands", "knees", "ankles", "feet", "tibialis"
)

private val PrimaryMusclePinkRed = ApplePink
private val SecondaryMuscleSoft = Color(0xFFE78EA4)
private val InactiveMuscleGray = Color(0xFFDCE4E3)
private val InertBodyGray = Color(0xFFEDF2F1)
private val HairColor = Color(0xFF283B3F)
private val AnatomyOutline = Color(0xFF8C9B9D)

@Composable
fun FlippingMuscleDiagram(
    primaryMuscles: Set<String>,
    secondaryMuscles: Set<String>,
    showBack: Boolean,
    modifier: Modifier = Modifier
) {
    val rotation by animateFloatAsState(
        targetValue = if (showBack) 180f else 0f,
        animationSpec = AppleMotion.smooth(),
        label = "muscleFlip3D"
    )
    val displayBack = rotation > 90f

    Box(
        modifier = modifier.graphicsLayer {
            cameraDistance = 12f * density
            rotationY = if (displayBack) rotation - 180f else rotation
        }
    ) {
        AnatomicalMuscleDiagram(
            primaryMuscles = primaryMuscles,
            secondaryMuscles = secondaryMuscles,
            showBack = displayBack,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun AnatomicalMuscleDiagram(
    primaryMuscles: Set<String>,
    secondaryMuscles: Set<String>,
    showBack: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val asset by produceState<MuscleMapAsset?>(null, context) {
        value = withContext(Dispatchers.Default) { MuscleMapCache.get(context.applicationContext) }
    }

    Canvas(modifier = modifier) {
        val view = (if (showBack) asset?.back else asset?.front) ?: return@Canvas
        val pad = size.minDimension * 0.04f
        val availW = (size.width - pad * 2).coerceAtLeast(1f)
        val availH = (size.height - pad * 2).coerceAtLeast(1f)
        val scale = minOf(availW / view.width, availH / view.height)
        val drawW = view.width * scale
        val drawH = view.height * scale
        val offsetX = (size.width - drawW) / 2f - view.minX * scale
        val offsetY = (size.height - drawH) / 2f - view.minY * scale
        val strokeW = (1.5f / scale).coerceAtLeast(1.1f)

        withTransform({
            translate(left = offsetX, top = offsetY)
            scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
        }) {
            view.parts.forEach { (partName, paths) ->
                val fill = when {
                    partName == "hair" -> HairColor
                    partName in primaryMuscles && partName !in INERT_PARTS -> PrimaryMusclePinkRed
                    partName in secondaryMuscles && partName !in INERT_PARTS -> SecondaryMuscleSoft
                    partName in INERT_PARTS -> InertBodyGray
                    else -> InactiveMuscleGray
                }
                val outlineColor = when {
                    partName in primaryMuscles && partName !in INERT_PARTS -> EditorialCrimson
                    partName == "hair" -> HairColor
                    else -> AnatomyOutline
                }
                paths.forEach { path ->
                    drawPath(path = path, color = fill, style = Fill)
                    drawPath(path = path, color = outlineColor, style = Stroke(width = strokeW))
                }
            }
        }
    }
}
