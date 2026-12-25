package com.carpanetlab.virtualriver

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

@Composable
internal fun RiverHud(
    metrics: RowingMetrics,
    targetDistance: TargetDistance,
    theme: RiverVisualTheme,
    isRunning: Boolean,
    onToggleRunning: () -> Unit,
    onCycleTheme: () -> Unit,
    onCycleTargetDistance: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = theme.colors()
    Box(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(12.dp)
    ) {
        Column(
            modifier = Modifier.align(Alignment.TopStart),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            MetricPill(
                label = "SPLIT /500M",
                value = RowingFormat.pace(metrics.paceSecondsPer500m),
                colors = colors
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                MetricPill(
                    label = "SPM",
                    value = metrics.strokeRateSpm.roundToInt().toString(),
                    colors = colors
                )
                MetricPill(
                    label = "WATTS",
                    value = metrics.watts.toString(),
                    colors = colors
                )
            }
        }

        Column(
            modifier = Modifier.align(Alignment.TopEnd),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            MetricPill(
                label = "TIME",
                value = RowingFormat.elapsed(metrics.elapsedSeconds),
                colors = colors
            )
            MetricPill(
                label = "DISTANCE",
                value = RowingFormat.distance(metrics.distanceMeters),
                colors = colors
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                HudAction(
                    text = if (isRunning) "Pause" else "Resume",
                    colors = colors,
                    onClick = onToggleRunning
                )
                HudAction(
                    text = theme.label,
                    colors = colors,
                    onClick = onCycleTheme
                )
                HudAction(
                    text = targetDistance.label,
                    colors = colors,
                    onClick = onCycleTargetDistance
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = targetDistance.distanceMeters?.let { "TARGET $it M" } ?: "FREE ROW",
                color = colors.hudText.copy(alpha = 0.82f),
                fontSize = 9.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.72f)
                    .height(3.dp)
                    .clip(RoundedCornerShape(50))
                    .background(colors.hudText.copy(alpha = 0.2f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(targetProgress(metrics.distanceMeters, targetDistance))
                        .fillMaxHeight()
                        .background(colors.accent)
                )
            }
        }
    }
}

@Composable
private fun MetricPill(label: String, value: String, colors: RiverColors) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(colors.hudBackground)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            color = colors.hudText.copy(alpha = 0.7f),
            fontSize = 8.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 1.sp
        )
        Text(
            text = value,
            color = colors.hudText,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun HudAction(text: String, colors: RiverColors, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 40.dp)
            .clip(RoundedCornerShape(50))
            .background(colors.hudBackground)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = colors.hudText,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
