package com.qinglv.fit

import com.qinglv.fit.data.ExerciseCatalog
import com.qinglv.fit.data.model.BodyPart
import com.qinglv.fit.data.model.SplitDay
import java.io.File
import org.junit.Assert.*
import org.junit.Test

class ExerciseChoiceTest {
    @Test fun catalogueHasMatchingAlternativesAndLocalImages() {
        assertEquals(39, ExerciseCatalog.exercises.map { it.id }.distinct().size)
        for (guide in ExerciseCatalog.exercises) {
            assertTrue("Missing startAsset: ${guide.startAsset}", File("src/main/assets", guide.startAsset).isFile)
            assertTrue("Missing peakAsset: ${guide.peakAsset}", File("src/main/assets", guide.peakAsset).isFile)
        }
        for (day in SplitDay.entries) {
            val pairs = ExerciseCatalog.pairs(day)
            assertEquals(5, pairs.size)
            assertEquals(8, ExerciseCatalog.exercisesFor(day).size)
            pairs.forEach { (base, alt) ->
                assertEquals(day, alt.splitDay)
                assertTrue(base.primaryMuscles.intersect(alt.primaryMuscles.toSet()).isNotEmpty())
            }
        }
    }

    @Test fun switchingPreservesDoneSlotsUntilNextDay() {
        for (day in SplitDay.entries) {
            val pairs = ExerciseCatalog.pairs(day)
            val options = pairs.map { it.second.id }.toSet()
            val original = pairs.map { it.first }
            val swapped = pairs.map { it.second }
            val defaultList = ExerciseCatalog.exercisesFor(day)
            val defaultIds = defaultList.map { it.id }.toSet()
            val extraIds = defaultIds - original.map { it.id }.toSet()
            val swappedList = ExerciseCatalog.exercisesFor(day, options)
            assertEquals(original.map { it.id }.toSet() + extraIds, defaultIds)
            assertEquals(swapped.map { it.id }.toSet() + extraIds, swappedList.map { it.id }.toSet())
            assertEquals(defaultList, ExerciseCatalog.exercisesFor(day, options, original.map { it.id }.toSet()))
            assertEquals(swappedList, ExerciseCatalog.exercisesFor(day, emptySet(), options))
            val firstOrig = original.first().id
            val firstAlt = swapped.first().id
            val oneDone = ExerciseCatalog.exercisesFor(day, options, setOf(firstOrig)).map { it.id }.toSet()
            assertTrue(firstOrig in oneDone)
            assertFalse(firstAlt in oneDone)
            assertEquals((swapped.map { it.id }.toSet() - firstAlt) + firstOrig + extraIds, oneDone)
        }
    }

    @Test fun customSplitPlansPartitionAllExercisesAndPreserveSwaps() {
        assertEquals(3, ExerciseCatalog.splitPresets.size)
        for (preset in ExerciseCatalog.splitPresets) {
            assertTrue(preset.name, ExerciseCatalog.isValidSplitPlan(preset.plan))
            val allGuides = SplitDay.entries.flatMap { day ->
                ExerciseCatalog.exercisesFor(day, splitPlan = preset.plan)
            }
            assertEquals(24, allGuides.size)
            assertEquals(24, allGuides.map { it.id }.distinct().size)
        }

        // Default: 8/8/8, Arnold: 8/8/8, Classic: 5/8/11
        val arnold = ExerciseCatalog.splitPresets.first { it.id == "arnold" }.plan
        assertEquals(listOf(8, 8, 8), SplitDay.entries.map { ExerciseCatalog.exercisesFor(it, splitPlan = arnold).size })
        val classic = ExerciseCatalog.splitPresets.first { it.id == "classic" }.plan
        assertEquals(listOf(5, 8, 11), SplitDay.entries.map { ExerciseCatalog.exercisesFor(it, splitPlan = classic).size })

        // Invalid plans: empty day, missing part, duplicate part
        assertFalse(ExerciseCatalog.isValidSplitPlan(mapOf(
            SplitDay.PUSH to setOf(BodyPart.CHEST, BodyPart.BACK, BodyPart.SHOULDERS, BodyPart.BICEPS, BodyPart.TRICEPS, BodyPart.LEGS),
            SplitDay.PULL to emptySet(),
            SplitDay.LEGS to emptySet()
        )))
        assertFalse(ExerciseCatalog.isValidSplitPlan(mapOf(
            SplitDay.PUSH to setOf(BodyPart.CHEST),
            SplitDay.PULL to setOf(BodyPart.BACK),
            SplitDay.LEGS to setOf(BodyPart.LEGS)
        )))
        assertFalse(ExerciseCatalog.isValidSplitPlan(mapOf(
            SplitDay.PUSH to setOf(BodyPart.CHEST, BodyPart.SHOULDERS, BodyPart.TRICEPS),
            SplitDay.PULL to setOf(BodyPart.BACK, BodyPart.BICEPS, BodyPart.CHEST),
            SplitDay.LEGS to setOf(BodyPart.LEGS)
        )))

        // Swaps & completion locking under Arnold Day 1 (CHEST + BACK)
        val day1Pairs = ExerciseCatalog.pairs(SplitDay.PUSH, arnold)
        assertEquals(listOf(BodyPart.CHEST, BodyPart.BACK), ExerciseCatalog.partsFor(SplitDay.PUSH, arnold))
        val altIds = day1Pairs.map { it.second.id }.toSet()
        val lockedBase = day1Pairs.first().first.id
        val lockedAlt = day1Pairs.first().second.id
        val resolved = ExerciseCatalog.exercisesFor(SplitDay.PUSH, altIds, setOf(lockedBase), arnold).map { it.id }.toSet()
        assertTrue(lockedBase in resolved)
        assertFalse(lockedAlt in resolved)
        assertTrue(day1Pairs.drop(1).all { it.second.id in resolved })
    }
}
