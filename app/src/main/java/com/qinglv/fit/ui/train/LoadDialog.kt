package com.qinglv.fit.ui.train

import com.qinglv.fit.ui.components.FocusDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qinglv.fit.data.model.ExerciseGuide
import com.qinglv.fit.data.model.ExerciseLoad
import com.qinglv.fit.data.model.TrainingEntry
import com.qinglv.fit.domain.FitnessAnalytics
import com.qinglv.fit.ui.components.DateUtils
import com.qinglv.fit.ui.theme.*

internal fun ExerciseLoad.summary(guide: ExerciseGuide): String {
    val unit = when {
        guide.countSeconds -> "秒"
        guide.countSteps -> "步"
        else -> "次"
    }
    val weight = if (guide.bodyweight) "" else " · ${FitnessAnalytics.formatMetricValue(kgPerDumbbell)} kg/只"
    return "${sets}组 × $reps$unit$weight"
}

@Composable
internal fun LoadLink(guide: ExerciseGuide, load: ExerciseLoad?, onEdit: () -> Unit) {
    val prompt = when {
        guide.countSeconds -> "＋ 设置组数与秒数"
        guide.bodyweight -> "＋ 设置组次"
        guide.countSteps -> "＋ 设置步数与重量"
        else -> "＋ 设置组次与重量"
    }
    Text(load?.summary(guide) ?: prompt, fontSize = 13.sp, lineHeight = 17.sp,
        fontWeight = if (load == null) FontWeight.Medium else FontWeight.SemiBold, color = AppleObsidian,
        modifier = Modifier.fillMaxWidth().clickable(onClick = onEdit).padding(vertical = 4.dp))
}

@Composable
internal fun LoadDialog(
    guide: ExerciseGuide, load: ExerciseLoad?, history: List<TrainingEntry>,
    completed: Boolean, today: Long, onDismiss: () -> Unit, onSave: (ExerciseLoad) -> Unit
) {
    var sets by rememberSaveable(guide.id) { mutableStateOf((load?.sets ?: 4).toString()) }
    var reps by rememberSaveable(guide.id) { mutableStateOf((load?.reps ?: if (guide.countSeconds) 45 else 10).toString()) }
    var weight by rememberSaveable(guide.id) {
        mutableStateOf(load?.kgPerDumbbell?.let { java.math.BigDecimal.valueOf(it).stripTrailingZeros().toPlainString() }.orEmpty())
    }
    val parsed = ExerciseLoad.parse(sets, reps, if (guide.bodyweight) "0" else weight)
    FocusDialog(
        onDismissRequest = onDismiss, containerColor = PureIvory,
        title = { Text(guide.nameZh, fontSize = 19.sp, fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(if (completed) "保存会更新今日完成记录，下次自动沿用。" else "完成动作时记入当天，下次自动沿用。", color = InkSlate)
                LoadStepper("组数", sets, LoadStep.SETS) { sets = it }
                LoadStepper(
                    when {
                        guide.countSeconds -> "每组秒数"
                        guide.countSteps -> "每组步数"
                        else -> "每组次数"
                    },
                    reps,
                    LoadStep.REPS
                ) { reps = it }
                if (!guide.bodyweight) {
                    LoadStepper("单只重量（kg）", weight, LoadStep.WEIGHT) { weight = it }
                }
                if (parsed == null && sets.isNotBlank() && reps.isNotBlank() && (guide.bodyweight || weight.isNotBlank())) {
                    Text(if (guide.bodyweight) "组数和次数须大于零。" else "组次须大于零，重量请填写完整数字。", color = SoftCoral)
                }
                if (history.isNotEmpty()) {
                    Text("最近训练", fontWeight = FontWeight.Bold, color = InkCharcoal)
                    history.forEach { entry ->
                        Text("${DateUtils.relativeOrDateLabel(entry.day, today)}   ${entry.load.summary(guide)}", fontSize = 13.sp)
                    }
                }
            }
        },
        confirmButton = { TextButton(enabled = parsed != null, onClick = { parsed?.let(onSave) }) { Text("保存") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } }
    )
}

@Composable
private fun LoadStepper(label: String, value: String, kind: LoadStep, update: (String) -> Unit) {
    val less = kind.adjust(value, false)
    val more = kind.adjust(value, true)
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        StepButton("−", "减少$label", less != null) { less?.let(update) }
        OutlinedTextField(
            value = value,
            onValueChange = { if (kind.accepts(it)) update(it) },
            modifier = Modifier.weight(1f),
            singleLine = true,
            label = { Text(label, fontSize = 13.sp) },
            placeholder = { if (kind == LoadStep.WEIGHT) Text("填写重量", fontSize = 13.sp) },
            textStyle = TabularNumberStyle.copy(fontSize = 20.sp, fontWeight = FontWeight.Bold,
                color = InkCharcoal, textAlign = TextAlign.Center),
            shape = RoundedCornerShape(16.dp),
            keyboardOptions = KeyboardOptions(keyboardType =
                if (kind == LoadStep.WEIGHT) KeyboardType.Decimal else KeyboardType.Number)
        )
        StepButton("+", "增加$label", more != null) { more?.let(update) }
    }
}

@Composable
private fun StepButton(symbol: String, description: String, enabled: Boolean, click: () -> Unit) {
    FilledTonalIconButton(
        onClick = click, enabled = enabled,
        modifier = Modifier.size(48.dp).semantics { contentDescription = description },
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = AppleGreenSoft, contentColor = AppleObsidian)
    ) { Text(symbol, fontSize = 24.sp, lineHeight = 26.sp) }
}
