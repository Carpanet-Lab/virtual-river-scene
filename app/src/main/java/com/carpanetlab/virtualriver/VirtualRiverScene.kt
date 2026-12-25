package com.carpanetlab.virtualriver

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun rememberRiverSessionState(): RiverSessionState = remember { RiverSessionState() }

@Composable
fun VirtualRiverScene(
    modifier: Modifier = Modifier,
    state: RiverSessionState = rememberRiverSessionState()
) {
    val colors = remember(state.theme) { state.theme.colors() }
    LaunchedEffect(state) {
        var previousFrameNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (previousFrameNanos != 0L) {
                    state.advance((frameNanos - previousFrameNanos) / 1_000_000_000f)
                }
                previousFrameNanos = frameNanos
            }
        }
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = colors.accent,
            background = colors.waterBottom,
            surface = colors.hudBackground,
            onSurface = colors.hudText
        )
    ) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(colors.waterBottom)
        ) {
            VirtualRiverCanvas(
                metrics = state.metrics,
                visualDistanceMeters = state.visualDistanceMeters,
                smoothedSpeedMs = state.smoothedSpeedMs,
                strokePhase = state.strokePhase,
                theme = state.theme,
                modifier = Modifier.fillMaxSize()
            )
            RiverHud(
                metrics = state.metrics,
                targetDistance = state.targetDistance,
                theme = state.theme,
                isRunning = state.isRunning,
                onToggleRunning = state::toggleRunning,
                onCycleTheme = state::cycleTheme,
                onCycleTargetDistance = state::cycleTargetDistance,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 411, heightDp = 891)
@Composable
private fun VirtualRiverScenePreview() {
    VirtualRiverScene(state = rememberRiverSessionState())
}
