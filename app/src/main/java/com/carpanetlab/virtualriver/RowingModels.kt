package com.carpanetlab.virtualriver

import java.util.ArrayDeque
import java.util.Locale
import kotlin.math.roundToInt

data class RowingMetrics(
    val paceSecondsPer500m: Float = 108f,
    val strokeRateSpm: Float = 22f,
    val watts: Int = 150,
    val distanceMeters: Float = 0f,
    val elapsedSeconds: Long = 0L,
    val ghostDeltaMeters: Float = 0f
) {
    val speedMs: Float
        get() = if (paceSecondsPer500m.isFinite() && paceSecondsPer500m > 0f) {
            500f / paceSecondsPer500m
        } else {
            0f
        }
}

enum class TargetDistance(val distanceMeters: Int?, val label: String) {
    TWO_THOUSAND(2000, "2000m"),
    FIVE_THOUSAND(5000, "5000m"),
    FREE(null, "Free row")
}

object RowingFormat {
    fun pace(secondsPer500m: Float): String {
        if (!secondsPer500m.isFinite() || secondsPer500m <= 0f) return "—"
        val seconds = secondsPer500m.roundToInt()
        return String.format(Locale.US, "%d:%02d", seconds / 60, seconds % 60)
    }

    fun elapsed(totalSeconds: Long): String {
        val seconds = totalSeconds.coerceAtLeast(0L)
        val hours = seconds / 3600
        val minutes = (seconds % 3600) / 60
        val remainder = seconds % 60
        return if (hours > 0) {
            String.format(Locale.US, "%d:%02d:%02d", hours, minutes, remainder)
        } else {
            String.format(Locale.US, "%02d:%02d", minutes, remainder)
        }
    }

    fun distance(meters: Float): String {
        val safeMeters = if (meters.isFinite()) meters.coerceAtLeast(0f) else 0f
        return if (safeMeters >= 1000f) {
            String.format(Locale.US, "%.2f km", safeMeters / 1000f)
        } else {
            "${safeMeters.roundToInt()} m"
        }
    }

    fun signedDistance(meters: Float): String {
        val safeMeters = if (meters.isFinite()) meters else 0f
        val rounded = safeMeters.roundToInt()
        return if (rounded > 0) "+${rounded}m" else "${rounded}m"
    }
}

internal class SpeedMovingAverage(private val windowSeconds: Float = 1.1f) {
    private data class Sample(val timestamp: Float, val speed: Float)

    private val samples = ArrayDeque<Sample>()

    fun add(timestamp: Float, speedMs: Float): Float {
        val safeSpeed = if (speedMs.isFinite() && speedMs > 0f) speedMs else 0f
        samples.addLast(Sample(timestamp, safeSpeed))
        while (samples.size > 2 && timestamp - samples.first().timestamp > windowSeconds) {
            samples.removeFirst()
        }
        var total = 0f
        samples.forEach { total += it.speed }
        return total / samples.size
    }

    fun reset() {
        samples.clear()
    }
}
