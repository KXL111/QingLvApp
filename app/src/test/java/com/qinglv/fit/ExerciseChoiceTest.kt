package com.qinglv.fit

import com.qinglv.fit.data.ExerciseCatalog
import com.qinglv.fit.data.model.SplitDay
import java.io.File
import org.junit.Assert.*
import org.junit.Test

class ExerciseChoiceTest {
    @Test fun catalogueHasMatchingAlternativesAndLocalImages() {
        assertEquals(30, ExerciseCatalog.exercises.map { it.id }.distinct().size)
        for (day in SplitDay.entries) {
            val pairs = ExerciseCatalog.pairs(day)
            assertEquals(5, pairs.size)
            pairs.forEach { (base, alt) ->
                assertEquals(day, alt.splitDay)
                assertTrue(base.primaryMuscles.intersect(alt.primaryMuscles.toSet()).isNotEmpty())
                for (guide in listOf(base, alt)) {
                    assertTrue(File("src/main/assets", guide.startAsset).isFile)
                    assertTrue(File("src/main/assets", guide.peakAsset).isFile)
                }
            }
        }
    }

    @Test fun switchingPreservesDoneSlotsUntilNextDay() {
        for (day in SplitDay.entries) {
            val pairs = ExerciseCatalog.pairs(day)
            val options = pairs.map { it.second.id }.toSet()
            val original = pairs.map { it.first }
            val swapped = pairs.map { it.second }
            assertEquals(original, ExerciseCatalog.exercisesFor(day))
            assertEquals(swapped, ExerciseCatalog.exercisesFor(day, options))
            assertEquals(original, ExerciseCatalog.exercisesFor(day, options, original.map { it.id }.toSet()))
            assertEquals(swapped, ExerciseCatalog.exercisesFor(day, emptySet(), options))
            val oneDone = setOf(original.first().id)
            assertEquals(listOf(original.first()) + swapped.drop(1),
                ExerciseCatalog.exercisesFor(day, options, oneDone))
        }
    }
}
