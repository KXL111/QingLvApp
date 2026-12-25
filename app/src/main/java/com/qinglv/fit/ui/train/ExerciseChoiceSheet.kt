package com.qinglv.fit.ui.train

import com.qinglv.fit.ui.components.FocusSheet
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qinglv.fit.data.ExerciseCatalog
import com.qinglv.fit.data.model.BodyPart
import com.qinglv.fit.data.model.SplitDay
import com.qinglv.fit.ui.components.AssetExerciseImage
import com.qinglv.fit.ui.components.PressablePillButton
import com.qinglv.fit.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ExerciseChoiceSheet(
    day: SplitDay,
    splitPlan: Map<SplitDay, Set<BodyPart>>,
    choices: Set<String>,
    completed: Set<String>,
    onDismiss: () -> Unit,
    onSave: (Set<String>) -> Unit
) {
    val pairs = remember(day, splitPlan) { ExerciseCatalog.pairs(day, splitPlan) }
    val initial = pairs.map { it.second.id }.filter { it in choices }.toSet()
    var pending by remember(day, initial) { mutableStateOf(initial) }
    FocusSheet(onDismiss) {
        Column(Modifier.fillMaxHeight(0.92f).padding(horizontal = 20.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "${ExerciseCatalog.dayTitle(day, splitPlan)} · 换动作",
                    Modifier.weight(1f),
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = { pending = emptySet() }) { Text("恢复默认") }
            }
            Text("每组任选一个，已完成的动作下次再换。", fontSize = 13.sp, color = InkSlate)
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                pairs.forEach { (base, other) ->
                    val done = base.id in completed || other.id in completed
                    Text(other.targetMuscle + if (done) " · 今日已完成" else "",
                        modifier = Modifier.padding(top = 16.dp, bottom = 6.dp),
                        color = InkSlate, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.height(IntrinsicSize.Min)) {
                        listOf(base, other).forEach { guide ->
                            val active = (other.id in pending) == (guide == other)
                            Column(Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(16.dp))
                                .background(if (active) AppleGreenSoft else SoftLinen)
                                .selectable(active, role = Role.RadioButton) {
                                    pending = if (guide == other) pending + other.id else pending - other.id
                                }.padding(10.dp)) {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween) {
                                    AssetExerciseImage(guide.peakAsset, null,
                                        Modifier.size(50.dp).clip(RoundedCornerShape(10.dp)),
                                        contentScale = ContentScale.Fit)
                                    RadioButton(selected = active, onClick = null)
                                }
                                Spacer(Modifier.height(5.dp))
                                Text(guide.nameZh, fontSize = 13.sp, lineHeight = 18.sp,
                                    color = InkCharcoal, fontWeight = FontWeight.SemiBold)
                                Text(if (guide == base) "哑铃 · ${guide.postureTag}" else guide.postureTag,
                                    color = InkSlate, fontSize = 11.sp)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
            Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onDismiss) { Text("取消") }
                Spacer(Modifier.width(12.dp))
                PressablePillButton("保存选择", { onSave(pending) }, modifier = Modifier.weight(1f))
            }
        }
    }
}
