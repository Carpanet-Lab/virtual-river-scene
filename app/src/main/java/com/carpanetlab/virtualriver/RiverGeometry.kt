package com.carpanetlab.virtualriver

import kotlin.math.abs

internal data class GhostPlacement(
    val y: Float,
    val isClamped: Boolean
)

internal fun calculateGhostPlacement(
    deltaMeters: Float,
    pixelsPerMeter: Float,
    boatY: Float,
    canvasHeight: Float,
    verticalMargin: Float
): GhostPlacement {
    val safeDelta = if (deltaMeters.isFinite()) deltaMeters else 0f
    val rawY = boatY - safeDelta * pixelsPerMeter
    val minimumY = verticalMargin.coerceAtMost(canvasHeight / 2f)
    val maximumY = (canvasHeight - verticalMargin).coerceAtLeast(canvasHeight / 2f)
    val clampedY = rawY.coerceIn(minimumY, maximumY)
    return GhostPlacement(clampedY, abs(rawY - clampedY) > 0.5f)
}

internal fun targetProgress(distanceMeters: Float, target: TargetDistance): Float {
    val targetMeters = target.distanceMeters ?: return 0f
    if (!distanceMeters.isFinite() || distanceMeters <= 0f) return 0f
    return (distanceMeters / targetMeters).coerceIn(0f, 1f)
}
