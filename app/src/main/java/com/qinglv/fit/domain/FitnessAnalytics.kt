package com.qinglv.fit.domain

import com.qinglv.fit.data.model.BodyRecord
import com.qinglv.fit.data.model.TreadmillSession
import kotlin.math.abs
import kotlin.math.roundToInt

data class StreakSummary(
    val currentStreak: Int,
    val bestStreak: Int,
    val totalDays: Int,
    val checkedToday: Boolean
)

data class TrendPoint(
    val dateEpochDay: Long,
    val value: Double
)

data class MetricTrendStats(
    val points: List<TrendPoint>,
    val latestValue: Double?,
    val delta: Double?,
    val minValue: Double?,
    val maxValue: Double?
)

data class MetricDetailSummary(
    val count: Int,
    val averageValue: Double?,
    val minPoint: TrendPoint?,
    val maxPoint: TrendPoint?,
    val amplitude: Double?,
    val percentChange: Double?,
    val weeklyRate: Double?
)

data class WeeklyCardioSummary(
    val totalDistanceKm: Double,
    val totalDurationMin: Int,
    val totalCaloriesKcal: Int,
    val sessionCount: Int
)

object FitnessAnalytics {
    // 三条等距网格线与实际坐标共用同一组边界，微小变化保留小数。
    fun axisBounds(low: Double, high: Double): Pair<Double, Double> {
        val range = high - low
        val step = when {
            range >= 2 -> 1.0
            range >= 0.2 -> 0.1
            else -> 0.01
        }
        val center = kotlin.math.round((low + range / 2) / step) * step
        val radius = if (range == 0.0) maxOf(0.1, kotlin.math.ceil(abs(low) * 0.01))
            else kotlin.math.ceil((maxOf(center - low, high - center) + range * 0.02) / step) * step
        return (center - radius) to (center + radius)
    }


    fun calculateStreaks(checkedEpochDays: Set<Long>, todayEpochDay: Long): StreakSummary {
        if (checkedEpochDays.isEmpty()) {
            return StreakSummary(
                currentStreak = 0,
                bestStreak = 0,
                totalDays = 0,
                checkedToday = false
            )
        }

        val sorted = checkedEpochDays.sorted()
        var best = 1
        var run = 1
        for (i in 1 until sorted.size) {
            if (sorted[i] == sorted[i - 1] + 1L) {
                run += 1
                if (run > best) best = run
            } else {
                run = 1
            }
        }

        val checkedToday = todayEpochDay in checkedEpochDays
        val anchor = when {
            checkedToday -> todayEpochDay
            (todayEpochDay - 1L) in checkedEpochDays -> todayEpochDay - 1L
            else -> null
        }

        var current = 0
        if (anchor != null) {
            var cursor = anchor
            while (cursor in checkedEpochDays) {
                current += 1
                cursor -= 1L
            }
        }

        return StreakSummary(
            currentStreak = current,
            bestStreak = best,
            totalDays = checkedEpochDays.size,
            checkedToday = checkedToday
        )
    }

    /**
     * Groups records by day (keeping the latest record created on each day),
     * filters by the trailing [rangeDays] window when provided, and calculates summary stats.
     */
    fun calculateMetricStats(
        records: List<BodyRecord>,
        rangeDays: Int?,
        todayEpochDay: Long
    ): MetricTrendStats {
        if (records.isEmpty()) {
            return MetricTrendStats(
                points = emptyList(),
                latestValue = null,
                delta = null,
                minValue = null,
                maxValue = null
            )
        }

        val minEpochDay = if (rangeDays != null) todayEpochDay - (rangeDays - 1L) else Long.MIN_VALUE

        val latestPerDay = records
            .filter { it.dateEpochDay >= minEpochDay }
            .groupBy { it.dateEpochDay }
            .mapNotNull { (day, dayRecords) ->
                val latest = dayRecords.maxByOrNull { it.createdAt } ?: return@mapNotNull null
                TrendPoint(dateEpochDay = day, value = latest.value)
            }
            .sortedBy { it.dateEpochDay }

        if (latestPerDay.isEmpty()) {
            return MetricTrendStats(
                points = emptyList(),
                latestValue = null,
                delta = null,
                minValue = null,
                maxValue = null
            )
        }

        val latest = latestPerDay.last().value
        val delta = if (latestPerDay.size >= 2) latest - latestPerDay.first().value else null
        val minValue = latestPerDay.minOf { it.value }
        val maxValue = latestPerDay.maxOf { it.value }

        return MetricTrendStats(
            points = latestPerDay,
            latestValue = latest,
            delta = delta,
            minValue = minValue,
            maxValue = maxValue
        )
    }

    fun calculateMetricDetail(points: List<TrendPoint>): MetricDetailSummary {
        if (points.isEmpty()) {
            return MetricDetailSummary(
                count = 0,
                averageValue = null,
                minPoint = null,
                maxPoint = null,
                amplitude = null,
                percentChange = null,
                weeklyRate = null
            )
        }
        val avg = points.map { it.value }.average()
        val minPoint = points.minByOrNull { it.value }
        val maxPoint = points.maxByOrNull { it.value }
        val amplitude = if (minPoint != null && maxPoint != null) maxPoint.value - minPoint.value else null
        val first = points.first()
        val last = points.last()
        val percentChange = if (points.size >= 2 && abs(first.value) > 0.0001) {
            (last.value - first.value) / abs(first.value) * 100.0
        } else null
        val spanDays = last.dateEpochDay - first.dateEpochDay
        val weeklyRate = if (points.size >= 2 && spanDays >= 3L) {
            (last.value - first.value) * 7.0 / spanDays
        } else null

        return MetricDetailSummary(
            count = points.size,
            averageValue = avg,
            minPoint = minPoint,
            maxPoint = maxPoint,
            amplitude = amplitude,
            percentChange = percentChange,
            weeklyRate = weeklyRate
        )
    }

    fun calculateLatestDelta(records: List<BodyRecord>): Pair<Double?, Double?> {
        val sortedByDay = records
            .groupBy { it.dateEpochDay }
            .mapValues { (_, list) -> list.maxByOrNull { it.createdAt }!! }
            .toSortedMap()
            .values
            .toList()

        if (sortedByDay.isEmpty()) return null to null
        val latest = sortedByDay.last().value
        val delta = if (sortedByDay.size >= 2) latest - sortedByDay[sortedByDay.size - 2].value else null
        return latest to delta
    }

    fun calculateWeeklyCardio(
        sessions: List<TreadmillSession>,
        todayEpochDay: Long
    ): WeeklyCardioSummary {
        val windowStart = todayEpochDay - 6L
        val weekSessions = sessions.filter { it.dateEpochDay in windowStart..todayEpochDay }
        return WeeklyCardioSummary(
            totalDistanceKm = weekSessions.sumOf { it.distanceKm },
            totalDurationMin = weekSessions.sumOf { it.durationMin },
            totalCaloriesKcal = weekSessions.sumOf { it.caloriesKcal },
            sessionCount = weekSessions.size
        )
    }

    fun formatPace(distanceKm: Double, durationMin: Int): String {
        if (distanceKm <= 0.0 || durationMin <= 0) return "--'--\"/km"
        val totalSeconds = (durationMin * 60.0 / distanceKm).roundToInt()
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format("%d'%02d\"/km", minutes, seconds)
    }

    /**
     * Estimates treadmill energy expenditure using distance & body weight (fallback ~68 kg).
     */
    fun estimateTreadmillCalories(
        distanceKm: Double,
        durationMin: Int,
        latestWeightKg: Double?
    ): Int {
        if (distanceKm <= 0.0 && durationMin <= 0) return 0
        val weight = (latestWeightKg ?: 68.0).coerceIn(35.0, 160.0)
        val byDistance = if (distanceKm > 0.0) distanceKm * weight * 1.03 else 0.0
        val byDuration = if (durationMin > 0) durationMin * weight * 0.12 else 0.0
        val estimate = when {
            distanceKm > 0.0 && durationMin > 0 -> byDistance * 0.75 + byDuration * 0.25
            distanceKm > 0.0 -> byDistance
            else -> byDuration
        }
        return estimate.roundToInt().coerceAtLeast(1)
    }

    fun formatMetricValue(value: Double): String {
        val rounded = (value * 100.0).roundToInt() / 100.0
        return when {
            abs(rounded % 1.0) < 0.001 -> String.format("%.0f", rounded)
            abs((rounded * 10.0) % 1.0) < 0.001 -> String.format("%.1f", rounded)
            else -> String.format("%.2f", rounded)
        }
    }

    fun formatDelta(delta: Double, unit: String): String {
        val absVal = formatMetricValue(abs(delta))
        val sign = when {
            delta > 0.0001 -> "+"
            delta < -0.0001 -> "-"
            else -> ""
        }
        return "$sign$absVal $unit"
    }
}
