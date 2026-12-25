package com.carpanetlab.virtualriver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RiverGeometryTest {
    @Test
    fun positiveGhostDeltaPlacesBoatAhead() {
        val placement = calculateGhostPlacement(
            deltaMeters = 12f,
            pixelsPerMeter = 5f,
            boatY = 600f,
            canvasHeight = 1000f,
            verticalMargin = 72f
        )
        assertEquals(540f, placement.y, 0.0001f)
        assertFalse(placement.isClamped)
    }

    @Test
    fun negativeGhostDeltaPlacesBoatBehind() {
        val placement = calculateGhostPlacement(
            deltaMeters = -5f,
            pixelsPerMeter = 5f,
            boatY = 600f,
            canvasHeight = 1000f,
            verticalMargin = 72f
        )
        assertEquals(625f, placement.y, 0.0001f)
        assertFalse(placement.isClamped)
    }

    @Test
    fun distantGhostIsClampedAndMarkedForBadge() {
        val ahead = calculateGhostPlacement(1000f, 5f, 600f, 1000f, 72f)
        val behind = calculateGhostPlacement(-1000f, 5f, 600f, 1000f, 72f)
        assertEquals(72f, ahead.y, 0.0001f)
        assertEquals(928f, behind.y, 0.0001f)
        assertTrue(ahead.isClamped)
        assertTrue(behind.isClamped)
    }

    @Test
    fun targetProgressIsBoundedAndFreeRowHasNoProgress() {
        assertEquals(0.5f, targetProgress(1000f, TargetDistance.TWO_THOUSAND), 0.0001f)
        assertEquals(1f, targetProgress(3000f, TargetDistance.TWO_THOUSAND), 0.0001f)
        assertEquals(0f, targetProgress(1000f, TargetDistance.FREE), 0.0001f)
    }
}
