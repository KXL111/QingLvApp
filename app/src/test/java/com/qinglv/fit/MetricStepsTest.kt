package com.qinglv.fit

import com.qinglv.fit.ui.record.stepMetric
import org.junit.Assert.assertEquals
import org.junit.Test

class MetricStepsTest {
    @Test fun repeatAndReverse() {
        var value = 71.15
        repeat(10) { value = stepMetric(value, 0.1, 1, 30.0, 160.0) }
        assertEquals(72.15, value, 0.0)
        repeat(10) { value = stepMetric(value, 0.1, -1, 30.0, 160.0) }
        assertEquals(71.15, value, 0.0)
    }

    @Test fun rangeAndUnits() {
        assertEquals(30.0, stepMetric(30.05, 0.1, -1, 30.0, 160.0), 0.0)
        assertEquals(50.0, stepMetric(49.97, 0.1, 1, 4.0, 50.0), 0.0)
        assertEquals(80.5, stepMetric(80.0, 0.5, 1, 20.0, 160.0), 0.0)
        assertEquals(64.0, stepMetric(65.0, 1.0, -1, 35.0, 160.0), 0.0)
    }
}
