package com.qinglv.fit.data.model

data class BodyMetric(
    val id: String,
    val name: String,
    val unit: String,
    val colorHex: Long,
    val lowerIsBetter: Boolean,
    val isBuiltIn: Boolean,
    val sortOrder: Int
)

data class BodyRecord(
    val id: Long = 0L,
    val metricId: String,
    val dateEpochDay: Long,
    val value: Double,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

data class TreadmillSession(
    val id: Long = 0L,
    val dateEpochDay: Long,
    val distanceKm: Double,
    val durationMin: Int,
    val caloriesKcal: Int,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

data class CheckInRecord(
    val dateEpochDay: Long,
    val mask: Int,
    val note: String = ""
) {
    val hasManual: Boolean get() = (mask and MASK_MANUAL) != 0
    val hasStrength: Boolean get() = (mask and MASK_STRENGTH) != 0
    val hasCardio: Boolean get() = (mask and MASK_CARDIO) != 0
    val isChecked: Boolean get() = mask != 0

    companion object {
        const val MASK_MANUAL = 1
        const val MASK_STRENGTH = 2
        const val MASK_CARDIO = 4
    }
}

enum class BodyPart(
    val id: String,
    val label: String,
    val musclesHint: String
) {
    CHEST("chest", "胸", "胸大肌"),
    BACK("back", "背", "背阔肌 · 后束"),
    SHOULDERS("shoulders", "肩", "三角肌"),
    BICEPS("biceps", "二头", "肱二头肌 · 前臂"),
    TRICEPS("triceps", "三头", "肱三头肌"),
    LEGS("legs", "臀腿", "股四 · 臀 · 腘绳 · 小腿")
}

data class SplitPreset(
    val id: String,
    val name: String,
    val plan: Map<SplitDay, Set<BodyPart>>
)

enum class SplitDay(
    val id: String,
    val shortTitle: String,
    val title: String,
    val subtitle: String,
    val musclesSummary: String
) {
    PUSH(
        id = "push",
        shortTitle = "推日",
        title = "推日 · 胸肩三头",
        subtitle = "站姿与地面推举组合",
        musclesSummary = "胸大肌 · 三角肌前中束 · 肱三头肌"
    ),
    PULL(
        id = "pull",
        shortTitle = "拉日",
        title = "拉日 · 背部二头",
        subtitle = "俯身与站姿拉举组合",
        musclesSummary = "背阔肌 · 后束斜方 · 肱二头肌"
    ),
    LEGS(
        id = "legs",
        shortTitle = "腿日",
        title = "腿日 · 下肢臀腿",
        subtitle = "全站姿负重蹲拉组合",
        musclesSummary = "股四头肌 · 臀大肌 · 腘绳肌 · 小腿"
    )
}

data class ExerciseGuide(
    val id: String,
    val splitDay: SplitDay,
    val bodyPart: BodyPart,
    val nameZh: String,
    val nameEn: String,
    val targetMuscle: String,
    val postureTag: String,
    val quickTip: String,
    val steps: List<String>,
    val breathing: String,
    val cautions: String,
    val primaryMuscles: List<String> = emptyList(),
    val secondaryMuscles: List<String> = emptyList(),
    val preferBackView: Boolean = false,
    val bodyweight: Boolean = false,
    val countSteps: Boolean = false,
    val countSeconds: Boolean = false
) {
    val singleFrame: Boolean get() = countSteps || countSeconds
    val startAsset: String get() = if (singleFrame) peakAsset else "exercises/$id-start.webp"
    val peakAsset: String get() = if (singleFrame) "exercises/$id-main.webp" else "exercises/$id-peak.webp"
}

data class MetricPreset(
    val name: String,
    val unit: String,
    val colorHex: Long,
    val lowerIsBetter: Boolean
)

data class ExerciseLoad(val sets: Int, val reps: Int, val kgPerDumbbell: Double) {
    companion object {
        fun parse(sets: String, reps: String, weight: String): ExerciseLoad? {
            val count = sets.toIntOrNull()?.takeIf { it in 1..99 } ?: return null
            val repetitions = reps.toIntOrNull()?.takeIf { it in 1..999 } ?: return null
            if (!weight.matches(Regex("[0-9]{1,3}([.,][0-9]{1,2})?"))) return null
            return ExerciseLoad(count, repetitions, weight.replace(',', '.').toDouble())
        }
    }
}

data class TrainingEntry(val day: Long, val load: ExerciseLoad)
