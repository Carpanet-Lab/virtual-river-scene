package com.carpanetlab.virtualriver

import org.junit.Assert.assertEquals
import org.junit.Test

class RowingModelsTest {
    @Test
    fun speedIsDerivedFromPace() {
        assertEquals(5f, RowingMetrics(paceSecondsPer500m = 100f).speedMs, 0.0001f)
        assertEquals(4f, RowingMetrics(paceSecondsPer500m = 125f).speedMs, 0.0001f)
    }

    @Test
    fun invalidPaceProducesZeroSpeed() {
        assertEquals(0f, RowingMetrics(paceSecondsPer500m = 0f).speedMs, 0f)
        assertEquals(0f, RowingMetrics(paceSecondsPer500m = Float.NaN).speedMs, 0f)
    }

    @Test
    fun movingAverageSmoothsAndExpiresOldSamples() {
        val average = SpeedMovingAverage(windowSeconds = 1f)
        assertEquals(0f, average.add(0f, 0f), 0.0001f)
        assertEquals(2f, average.add(0.5f, 4f), 0.0001f)
        assertEquals(4f, average.add(1f, 8f), 0.0001f)
        assertEquals(9f, average.add(1.6f, 10f), 0.0001f)
    }

    @Test
    fun rowingValuesAreFormattedForHud() {
        assertEquals("1:48", RowingFormat.pace(108f))
        assertEquals("01:01", RowingFormat.elapsed(61L))
        assertEquals("1:01:01", RowingFormat.elapsed(3661L))
        assertEquals("1.25 km", RowingFormat.distance(1250f))
        assertEquals("+12m", RowingFormat.signedDistance(12f))
        assertEquals("-5m", RowingFormat.signedDistance(-5f))
    }
}
