package com.carpanetlab.virtualriver

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

private const val FULL_CIRCLE_RADIANS = 6.2831855f

@Stable
class RiverSessionState {
    var metrics by mutableStateOf(RowingMetrics(ghostDeltaMeters = 12f))
        private set
    var visualDistanceMeters by mutableFloatStateOf(0f)
        private set
    var smoothedSpeedMs by mutableFloatStateOf(0f)
        private set
    var strokePhase by mutableFloatStateOf(0f)
        private set
    var isRunning by mutableStateOf(true)
        private set
    var theme by mutableStateOf(RiverVisualTheme.MORNING_MIST)
        private set
    var targetDistance by mutableStateOf(TargetDistance.TWO_THOUSAND)
        private set

    private val speedAverage = SpeedMovingAverage()
    private var sampleClock = 0f
    private var demoDistanceMeters = 0f
    private var demoElapsedSeconds = 0f
    private var liveMetrics: RowingMetrics? = null

    init {
        speedAverage.add(0f, 0f)
    }

    fun toggleRunning() {
        isRunning = !isRunning
    }

    fun selectTheme(selected: RiverVisualTheme) {
        theme = selected
    }

    fun cycleTheme() {
        val themes = RiverVisualTheme.entries
        theme = themes[(theme.ordinal + 1) % themes.size]
    }

    fun selectTargetDistance(selected: TargetDistance) {
        targetDistance = selected
    }

    fun cycleTargetDistance() {
        val targets = TargetDistance.entries
        targetDistance = targets[(targetDistance.ordinal + 1) % targets.size]
    }

    fun submitRowingMetrics(value: RowingMetrics) {
        liveMetrics = value
        metrics = value
    }

    fun useDemoRower() {
        demoDistanceMeters = metrics.distanceMeters
        demoElapsedSeconds = metrics.elapsedSeconds.toFloat()
        liveMetrics = null
    }

    internal fun advance(deltaSeconds: Float) {
        if (!isRunning || !deltaSeconds.isFinite() || deltaSeconds <= 0f) return
        val delta = deltaSeconds.coerceAtMost(0.05f)
        sampleClock += delta

        val live = liveMetrics
        if (live != null) {
            strokePhase = nextStrokePhase(strokePhase, live.strokeRateSpm, delta)
            smoothedSpeedMs = speedAverage.add(sampleClock, live.speedMs)
            visualDistanceMeters += smoothedSpeedMs * delta
            metrics = live
            return
        }

        val strokeRate = 22f + 1.5f * sin(sampleClock * 0.45f)
        strokePhase = nextStrokePhase(strokePhase, strokeRate, delta)
        val drive = max(0f, sin(strokePhase))
        val instantaneousSpeed = (500f / 108f) * (0.88f + 0.25f * drive)
        smoothedSpeedMs = speedAverage.add(sampleClock, instantaneousSpeed)
        visualDistanceMeters += smoothedSpeedMs * delta
        demoDistanceMeters += instantaneousSpeed * delta
        demoElapsedSeconds += delta
        metrics = RowingMetrics(
            paceSecondsPer500m = 500f / instantaneousSpeed,
            strokeRateSpm = strokeRate,
            watts = (130f + 85f * drive).roundToInt(),
            distanceMeters = demoDistanceMeters,
            elapsedSeconds = demoElapsedSeconds.toLong(),
            ghostDeltaMeters = 12f * sin(sampleClock * 0.09f)
        )
    }

    private fun nextStrokePhase(current: Float, strokeRateSpm: Float, delta: Float): Float {
        val safeRate = if (strokeRateSpm.isFinite()) strokeRateSpm.coerceIn(0f, 60f) else 0f
        return (current + safeRate / 60f * FULL_CIRCLE_RADIANS * delta) % FULL_CIRCLE_RADIANS
    }
}
