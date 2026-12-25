package com.qinglv.fit

import com.qinglv.fit.ui.train.LoadStep
import org.junit.Assert.*
import org.junit.Test

class LoadStepsTest {
    @Test fun countBoundaries() {
        assertNull(LoadStep.SETS.adjust("1", false))
        assertNull(LoadStep.SETS.adjust("99", true))
        assertEquals("5", LoadStep.SETS.adjust("4", true))
        assertEquals("9", LoadStep.REPS.adjust("10", false))
        assertEquals("1", LoadStep.REPS.adjust("", true))
        assertFalse(LoadStep.REPS.accepts("5.5"))
    }

    @Test fun weightCanBeEnteredOrStepped() {
        assertNull(LoadStep.WEIGHT.adjust("", false))
        assertEquals("0.5", LoadStep.WEIGHT.adjust("", true))
        assertEquals("12.75", LoadStep.WEIGHT.adjust("12,25", true))
        assertEquals("12", LoadStep.WEIGHT.adjust("12.5", false))
        assertEquals("0", LoadStep.WEIGHT.adjust("0.25", false))
        assertNull(LoadStep.WEIGHT.adjust("999.99", true))
        assertFalse(LoadStep.WEIGHT.accepts("0.001"))
    }
}
