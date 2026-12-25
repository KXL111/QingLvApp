package com.qinglv.fit

import com.qinglv.fit.data.model.BodyRecord
import com.qinglv.fit.data.model.ExerciseLoad
import com.qinglv.fit.domain.FitnessAnalytics
import com.qinglv.fit.domain.TrendPoint
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FitnessAnalyticsTest {

    @Test
    fun calculateStreaks_emptySet() {
        val result = FitnessAnalytics.calculateStreaks(emptySet(), todayEpochDay = 100L)
        assertEquals(0, result.currentStreak)
        assertEquals(0, result.bestStreak)
        assertEquals(0, result.totalDays)
        assertFalse(result.checkedToday)
    }

    @Test
    fun calculateStreaks_activeYesterdayCountsAsCurrent() {
        val days = setOf(95L, 97L, 98L, 99L) // missed today (100), checked 3 days ending yesterday
        val result = FitnessAnalytics.calculateStreaks(days, todayEpochDay = 100L)
        assertEquals(3, result.currentStreak)
        assertEquals(3, result.bestStreak)
        assertEquals(4, result.totalDays)
        assertFalse(result.checkedToday)
    }

    @Test
    fun calculateStreaks_brokenStreakAndBestStreak() {
        val days = setOf(80L, 81L, 82L, 83L, 84L, 99L, 100L) // best 5, current 2
        val result = FitnessAnalytics.calculateStreaks(days, todayEpochDay = 100L)
        assertEquals(2, result.currentStreak)
        assertEquals(5, result.bestStreak)
        assertEquals(7, result.totalDays)
        assertTrue(result.checkedToday)
    }

    @Test
    fun calculateStreaks_gapOfTwoDaysResetsCurrent() {
        val days = setOf(97L, 98L) // today is 100, yesterday 99 missing
        val result = FitnessAnalytics.calculateStreaks(days, todayEpochDay = 100L)
        assertEquals(0, result.currentStreak)
        assertEquals(2, result.bestStreak)
        assertFalse(result.checkedToday)
    }

    @Test
    fun calculateMetricStats_filtersRangeAndKeepsLatestPerDay() {
        val records = listOf(
            BodyRecord(id = 1, metricId = "weight", dateEpochDay = 80L, value = 75.0, createdAt = 100L),
            BodyRecord(id = 2, metricId = "weight", dateEpochDay = 95L, value = 73.5, createdAt = 200L),
            BodyRecord(id = 3, metricId = "weight", dateEpochDay = 95L, value = 73.2, createdAt = 300L), // newer same day
            BodyRecord(id = 4, metricId = "weight", dateEpochDay = 100L, value = 72.0, createdAt = 400L)
        )
        val last7 = FitnessAnalytics.calculateMetricStats(records, rangeDays = 7, todayEpochDay = 100L)
        assertEquals(2, last7.points.size)
        assertEquals(73.2, last7.points.first().value, 0.001)
        assertEquals(72.0, last7.latestValue ?: 0.0, 0.001)
        assertEquals(-1.2, last7.delta ?: 0.0, 0.001)

        val all = FitnessAnalytics.calculateMetricStats(records, rangeDays = null, todayEpochDay = 100L)
        assertEquals(3, all.points.size)
        assertEquals(-3.0, all.delta ?: 0.0, 0.001)
    }

    @Test
    fun calculateMetricStats_singlePointHasNullDelta() {
        val records = listOf(
            BodyRecord(id = 1, metricId = "body_fat", dateEpochDay = 100L, value = 21.5, createdAt = 100L)
        )
        val stats = FitnessAnalytics.calculateMetricStats(records, rangeDays = 30, todayEpochDay = 100L)
        assertEquals(21.5, stats.latestValue ?: 0.0, 0.001)
        assertNull(stats.delta)
    }

    @Test
    fun formatPace_validAndInvalidInputs() {
        assertEquals("6'00\"/km", FitnessAnalytics.formatPace(5.0, 30))
        assertEquals("6'40\"/km", FitnessAnalytics.formatPace(4.5, 30))
        assertEquals("--'--\"/km", FitnessAnalytics.formatPace(0.0, 30))
        assertEquals("--'--\"/km", FitnessAnalytics.formatPace(5.0, 0))
    }

    @Test
    fun estimateTreadmillCalories_reasonableBounds() {
        assertEquals(0, FitnessAnalytics.estimateTreadmillCalories(0.0, 0, 70.0))
        val kcal = FitnessAnalytics.estimateTreadmillCalories(5.0, 30, 70.0)
        assertTrue("Expected kcal in 280..400, got $kcal", kcal in 280..400)
    }

    @Test
    fun chartBoundsKeepSmallChangesAndIncludeAllPoints() {
        assertEquals(71.0 to 75.0, FitnessAnalytics.axisBounds(71.1, 74.2))
        for ((a, b) in listOf(71.1 to 74.2, 20.01 to 20.02, 1.0 to 1.0, 0.0 to 0.0)) {
            val (low, high) = FitnessAnalytics.axisBounds(a, b)
            assertTrue(low <= a && high >= b && low < high)
        }
        val (low, high) = FitnessAnalytics.axisBounds(70.1, 70.5)
        assertTrue(high - low < 1.0)
    }

    @Test
    fun loadRequiresCompleteValuesAndAcceptsDecimalComma() {
        assertEquals(ExerciseLoad(4, 10, 12.5), ExerciseLoad.parse("4", "10", "12,5"))
        assertNull(ExerciseLoad.parse("0", "10", "5"))
        assertNull(ExerciseLoad.parse("3", "0", "5"))
        assertNull(ExerciseLoad.parse("3", "10", "-1"))
        assertNull(ExerciseLoad.parse("3", "10", ""))
        assertNull(ExerciseLoad.parse("3", "10", "12.555"))
    }

    @Test
    fun metricDetail_emptyAndSinglePoint() {
        val empty = FitnessAnalytics.calculateMetricDetail(emptyList())
        assertEquals(0, empty.count)
        assertNull(empty.averageValue)
        assertNull(empty.minPoint)
        assertNull(empty.maxPoint)
        assertNull(empty.weeklyRate)

        val single = FitnessAnalytics.calculateMetricDetail(listOf(TrendPoint(100L, 71.5)))
        assertEquals(1, single.count)
        assertEquals(71.5, single.averageValue!!, 0.001)
        assertEquals(71.5, single.minPoint!!.value, 0.001)
        assertEquals(71.5, single.maxPoint!!.value, 0.001)
        assertEquals(0.0, single.amplitude!!, 0.001)
        assertNull(single.percentChange)
        assertNull(single.weeklyRate)
    }

    @Test
    fun metricDetail_multiPointComputesMeanMinMaxAndWeeklyRate() {
        val pts = listOf(
            TrendPoint(100L, 74.0),
            TrendPoint(107L, 72.5),
            TrendPoint(114L, 71.0)
        )
        val detail = FitnessAnalytics.calculateMetricDetail(pts)
        assertEquals(3, detail.count)
        assertEquals(72.5, detail.averageValue!!, 0.001)
        assertEquals(71.0, detail.minPoint!!.value, 0.001)
        assertEquals(74.0, detail.maxPoint!!.value, 0.001)
        assertEquals(3.0, detail.amplitude!!, 0.001)
        assertEquals(-4.054, detail.percentChange!!, 0.01)
        assertEquals(-1.5, detail.weeklyRate!!, 0.001)
    }
}
