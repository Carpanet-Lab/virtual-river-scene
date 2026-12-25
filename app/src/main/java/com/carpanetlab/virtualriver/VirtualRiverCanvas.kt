package com.carpanetlab.virtualriver

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

@Composable
fun VirtualRiverCanvas(
    metrics: RowingMetrics,
    visualDistanceMeters: Float,
    smoothedSpeedMs: Float,
    strokePhase: Float,
    theme: RiverVisualTheme,
    modifier: Modifier = Modifier
) {
    val colors = theme.colors()
    val textMeasurer = rememberTextMeasurer()
    Canvas(modifier) {
        val centerX = size.width / 2f
        val boatY = size.height * 0.64f
        val riverHalfWidth = size.width * 0.3f
        val riverLeft = centerX - riverHalfWidth
        val riverRight = centerX + riverHalfWidth
        val pixelsPerMeter = 5.dp.toPx()

        drawRiverBase(colors, riverLeft, riverRight)
        drawWaterRipples(
            colors = colors,
            riverLeft = riverLeft,
            riverWidth = riverRight - riverLeft,
            visualDistanceMeters = visualDistanceMeters,
            pixelsPerMeter = pixelsPerMeter,
            smoothedSpeedMs = smoothedSpeedMs
        )
        drawTrees(
            colors = colors,
            riverLeft = riverLeft,
            riverRight = riverRight,
            visualDistanceMeters = visualDistanceMeters,
            pixelsPerMeter = pixelsPerMeter,
            boatY = boatY
        )
        drawShorelines(
            colors = colors,
            riverLeft = riverLeft,
            riverRight = riverRight,
            visualDistanceMeters = visualDistanceMeters,
            pixelsPerMeter = pixelsPerMeter
        )
        drawBuoys(
            colors = colors,
            riverLeft = riverLeft,
            riverRight = riverRight,
            visualDistanceMeters = visualDistanceMeters,
            pixelsPerMeter = pixelsPerMeter,
            boatY = boatY
        )
        drawDistanceMarkers(
            colors = colors,
            textMeasurer = textMeasurer,
            riverLeft = riverLeft,
            riverRight = riverRight,
            visualDistanceMeters = visualDistanceMeters,
            pixelsPerMeter = pixelsPerMeter,
            boatY = boatY
        )
        drawAtmosphere(theme, colors)

        val ghostPlacement = calculateGhostPlacement(
            deltaMeters = metrics.ghostDeltaMeters,
            pixelsPerMeter = pixelsPerMeter,
            boatY = boatY,
            canvasHeight = size.height,
            verticalMargin = 72.dp.toPx()
        )
        drawBoat(
            center = Offset(centerX, ghostPlacement.y),
            length = 82.dp.toPx(),
            width = 13.dp.toPx(),
            phase = strokePhase,
            hullColor = colors.ghost.copy(alpha = 0.08f),
            outlineColor = colors.ghost.copy(alpha = 0.8f),
            oarColor = colors.ghost.copy(alpha = 0.35f),
            wakeColor = Color.Transparent,
            isGhost = true
        )
        drawBoat(
            center = Offset(centerX, boatY),
            length = 96.dp.toPx(),
            width = 16.dp.toPx(),
            phase = strokePhase,
            hullColor = colors.boat,
            outlineColor = colors.boatOutline,
            oarColor = colors.oar,
            wakeColor = colors.wake,
            isGhost = false
        )
        if (ghostPlacement.isClamped) {
            drawGhostBadge(
                colors = colors,
                textMeasurer = textMeasurer,
                deltaMeters = metrics.ghostDeltaMeters,
                centerX = centerX,
                ghostY = ghostPlacement.y
            )
        }
    }
}

private fun DrawScope.drawRiverBase(colors: RiverColors, riverLeft: Float, riverRight: Float) {
    drawRect(colors.bank)
    val leftShadowWidth = riverLeft * 0.24f
    val rightBankWidth = size.width - riverRight
    drawRect(
        color = colors.bankShadow.copy(alpha = 0.35f),
        topLeft = Offset.Zero,
        size = Size(leftShadowWidth, size.height)
    )
    drawRect(
        color = colors.bankShadow.copy(alpha = 0.35f),
        topLeft = Offset(riverRight + rightBankWidth * 0.76f, 0f),
        size = Size(rightBankWidth * 0.24f, size.height)
    )
    drawRect(
        brush = Brush.verticalGradient(listOf(colors.waterTop, colors.waterBottom)),
        topLeft = Offset(riverLeft, 0f),
        size = Size(riverRight - riverLeft, size.height)
    )
}

private fun DrawScope.drawWaterRipples(
    colors: RiverColors,
    riverLeft: Float,
    riverWidth: Float,
    visualDistanceMeters: Float,
    pixelsPerMeter: Float,
    smoothedSpeedMs: Float
) {
    val spacing = 46.dp.toPx()
    val cycleHeight = size.height + spacing
    val scrollPixels = visualDistanceMeters * pixelsPerMeter * 1.15f
    val speedRatio = (smoothedSpeedMs / 5f).coerceIn(0f, 1.5f)
    val count = (size.height / spacing).toInt() + 3
    for (index in 0 until count) {
        val y = (index * spacing + scrollPixels) % cycleHeight - spacing
        val seed = noise(index)
        val x = riverLeft + riverWidth * (0.1f + 0.76f * seed)
        val length = (14f + 20f * speedRatio + 8f * noise(index, 2f)).dp.toPx()
        drawLine(
            color = colors.ripple.copy(alpha = 0.16f + 0.16f * noise(index, 4f)),
            start = Offset(x, y),
            end = Offset(x + length, y + 3.dp.toPx()),
            strokeWidth = 1.4.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawTrees(
    colors: RiverColors,
    riverLeft: Float,
    riverRight: Float,
    visualDistanceMeters: Float,
    pixelsPerMeter: Float,
    boatY: Float
) {
    val spacingMeters = 18f
    val scrollMeters = visualDistanceMeters * 0.45f
    val indices = visibleWorldIndices(scrollMeters, spacingMeters, boatY, pixelsPerMeter, size.height)
    for (index in indices) {
        val y = boatY - (index * spacingMeters - scrollMeters) * pixelsPerMeter
        for (sideIndex in 0..1) {
            val side = if (sideIndex == 0) -1f else 1f
            val seed = noise(index, side)
            val bankOffset = (16f + 42f * seed).dp.toPx()
            val x = if (side < 0f) riverLeft - bankOffset else riverRight + bankOffset
            val radius = (8f + 5f * noise(index, side + 3f)).dp.toPx()
            val center = Offset(x, y)
            drawCircle(
                color = colors.bankShadow.copy(alpha = 0.35f),
                radius = radius * 1.05f,
                center = center + Offset(2.dp.toPx(), 3.dp.toPx())
            )
            drawCircle(color = colors.tree.copy(alpha = 0.82f), radius = radius, center = center)
            drawCircle(
                color = colors.treeHighlight.copy(alpha = 0.72f),
                radius = radius * 0.46f,
                center = center - Offset(radius * 0.2f, radius * 0.2f)
            )
        }
    }
}

private fun DrawScope.drawShorelines(
    colors: RiverColors,
    riverLeft: Float,
    riverRight: Float,
    visualDistanceMeters: Float,
    pixelsPerMeter: Float
) {
    val scrollPixels = visualDistanceMeters * pixelsPerMeter * 0.75f
    val segments = 28
    val waveLength = 54.dp.toPx()
    val amplitude = 3.dp.toPx()
    for (sideIndex in 0..1) {
        val baseX = if (sideIndex == 0) riverLeft else riverRight
        val path = Path()
        for (step in 0..segments) {
            val y = size.height * step / segments
            val x = baseX + sin((y + scrollPixels) / waveLength) * amplitude
            if (step == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(
            path = path,
            color = colors.shoreline.copy(alpha = 0.85f),
            style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.drawBuoys(
    colors: RiverColors,
    riverLeft: Float,
    riverRight: Float,
    visualDistanceMeters: Float,
    pixelsPerMeter: Float,
    boatY: Float
) {
    val spacingMeters = 40f
    val indices = visibleWorldIndices(visualDistanceMeters, spacingMeters, boatY, pixelsPerMeter, size.height)
    for (index in indices) {
        val y = boatY - (index * spacingMeters - visualDistanceMeters) * pixelsPerMeter
        if (y < -12.dp.toPx() || y > size.height + 12.dp.toPx()) continue
        val x = if (index % 2 == 0) riverLeft + 12.dp.toPx() else riverRight - 12.dp.toPx()
        val color = if (index % 2 == 0) colors.buoy else colors.buoyAlternate
        val center = Offset(x, y)
        drawCircle(color = color.copy(alpha = 0.25f), radius = 7.dp.toPx(), center = center + Offset(0f, 2.dp.toPx()))
        drawCircle(color = color, radius = 4.5.dp.toPx(), center = center)
        drawCircle(
            color = Color.White.copy(alpha = 0.7f),
            radius = 1.3.dp.toPx(),
            center = center - Offset(1.dp.toPx(), 1.dp.toPx())
        )
    }
}

private fun DrawScope.drawDistanceMarkers(
    colors: RiverColors,
    textMeasurer: TextMeasurer,
    riverLeft: Float,
    riverRight: Float,
    visualDistanceMeters: Float,
    pixelsPerMeter: Float,
    boatY: Float
) {
    val spacingMeters = 100f
    val indices = visibleWorldIndices(visualDistanceMeters, spacingMeters, boatY, pixelsPerMeter, size.height)
    for (index in indices) {
        if (index < 0) continue
        val markerDistance = index * spacingMeters
        val y = boatY - (markerDistance - visualDistanceMeters) * pixelsPerMeter
        if (y < -24.dp.toPx() || y > size.height + 24.dp.toPx()) continue
        drawLine(
            color = colors.marker.copy(alpha = 0.14f),
            start = Offset(riverLeft, y),
            end = Offset(riverRight, y),
            strokeWidth = 1.dp.toPx()
        )
        drawLine(
            color = colors.marker,
            start = Offset(riverLeft - 14.dp.toPx(), y),
            end = Offset(riverLeft + 9.dp.toPx(), y),
            strokeWidth = 2.dp.toPx()
        )
        drawLine(
            color = colors.marker.copy(alpha = 0.75f),
            start = Offset(riverRight - 9.dp.toPx(), y),
            end = Offset(riverRight + 14.dp.toPx(), y),
            strokeWidth = 2.dp.toPx()
        )
        val label = textMeasurer.measure(
            text = AnnotatedString("${markerDistance.toInt()}m"),
            style = TextStyle(
                color = colors.markerText,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold
            )
        )
        drawText(label, topLeft = Offset(6.dp.toPx(), y - 15.dp.toPx()))
    }
}

private fun DrawScope.drawAtmosphere(theme: RiverVisualTheme, colors: RiverColors) {
    val alpha = when (theme) {
        RiverVisualTheme.MORNING_MIST -> 0.3f
        RiverVisualTheme.ALPINE_LAKE -> 0.12f
        RiverVisualTheme.NIGHT_ROW -> 0f
    }
    if (alpha == 0f) return
    drawRect(
        brush = Brush.verticalGradient(listOf(colors.mist.copy(alpha = alpha), Color.Transparent)),
        size = size
    )
}

private fun DrawScope.drawBoat(
    center: Offset,
    length: Float,
    width: Float,
    phase: Float,
    hullColor: Color,
    outlineColor: Color,
    oarColor: Color,
    wakeColor: Color,
    isGhost: Boolean
) {
    if (!isGhost) drawWake(center, length, width, phase, wakeColor)

    val sweep = sin(phase) * length * 0.18f
    val lift = cos(phase) * width * 0.25f
    val leftStart = Offset(center.x - width * 0.3f, center.y - length * 0.05f)
    val rightStart = Offset(center.x + width * 0.3f, center.y - length * 0.05f)
    val leftEnd = Offset(center.x - width * 2.5f, center.y + sweep + lift)
    val rightEnd = Offset(center.x + width * 2.5f, center.y + sweep - lift)
    drawLine(oarColor, leftStart, leftEnd, strokeWidth = 1.8.dp.toPx(), cap = StrokeCap.Round)
    drawLine(oarColor, rightStart, rightEnd, strokeWidth = 1.8.dp.toPx(), cap = StrokeCap.Round)
    drawLine(
        color = oarColor,
        start = leftEnd,
        end = Offset(leftEnd.x - width * 0.25f, leftEnd.y + length * 0.09f),
        strokeWidth = 3.dp.toPx(),
        cap = StrokeCap.Round
    )
    drawLine(
        color = oarColor,
        start = rightEnd,
        end = Offset(rightEnd.x + width * 0.25f, rightEnd.y + length * 0.09f),
        strokeWidth = 3.dp.toPx(),
        cap = StrokeCap.Round
    )

    val hull = Path().apply {
        moveTo(center.x, center.y - length * 0.52f)
        cubicTo(
            center.x + width * 0.52f, center.y - length * 0.28f,
            center.x + width * 0.46f, center.y + length * 0.28f,
            center.x, center.y + length * 0.5f
        )
        cubicTo(
            center.x - width * 0.46f, center.y + length * 0.28f,
            center.x - width * 0.52f, center.y - length * 0.28f,
            center.x, center.y - length * 0.52f
        )
        close()
    }
    drawPath(hull, hullColor)
    drawPath(
        path = hull,
        color = outlineColor,
        style = Stroke(width = if (isGhost) 2.dp.toPx() else 1.5.dp.toPx())
    )
    val cockpitTopLeft = Offset(center.x - width * 0.2f, center.y - length * 0.06f)
    val cockpitSize = Size(width * 0.4f, length * 0.16f)
    if (isGhost) {
        drawOval(
            color = outlineColor,
            topLeft = cockpitTopLeft,
            size = cockpitSize,
            style = Stroke(width = 1.dp.toPx())
        )
    } else {
        drawOval(
            color = outlineColor.copy(alpha = 0.78f),
            topLeft = cockpitTopLeft,
            size = cockpitSize
        )
    }
}

private fun DrawScope.drawWake(center: Offset, length: Float, width: Float, phase: Float, color: Color) {
    val drive = (sin(phase) + 1f) * 0.5f
    for (index in 1..3) {
        val progress = index / 3f
        val alpha = (0.08f + 0.22f * drive) * (1f - progress * 0.6f)
        val y = center.y + length * (0.48f + progress * 0.38f)
        val spread = width * (1f + progress * 2.2f)
        val left = Path().apply {
            moveTo(center.x - width * 0.18f, center.y + length * 0.42f)
            cubicTo(
                center.x - spread * 0.2f, y - length * 0.1f,
                center.x - spread * 0.8f, y - length * 0.05f,
                center.x - spread, y
            )
        }
        val right = Path().apply {
            moveTo(center.x + width * 0.18f, center.y + length * 0.42f)
            cubicTo(
                center.x + spread * 0.2f, y - length * 0.1f,
                center.x + spread * 0.8f, y - length * 0.05f,
                center.x + spread, y
            )
        }
        drawPath(left, color.copy(alpha = alpha), style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round))
        drawPath(right, color.copy(alpha = alpha), style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round))
    }
    val rippleWidth = width * (3f + drive * 1.5f)
    drawOval(
        color = color.copy(alpha = 0.1f + 0.18f * drive),
        topLeft = Offset(center.x - rippleWidth / 2f, center.y + length * 0.38f),
        size = Size(rippleWidth, length * (0.18f + 0.08f * drive)),
        style = Stroke(width = 1.dp.toPx())
    )
}

private fun DrawScope.drawGhostBadge(
    colors: RiverColors,
    textMeasurer: TextMeasurer,
    deltaMeters: Float,
    centerX: Float,
    ghostY: Float
) {
    val label = textMeasurer.measure(
        text = AnnotatedString(RowingFormat.signedDistance(deltaMeters)),
        style = TextStyle(
            color = colors.hudText,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    )
    val horizontalPadding = 8.dp.toPx()
    val verticalPadding = 4.dp.toPx()
    val badgeSize = Size(
        label.size.width + horizontalPadding * 2f,
        label.size.height + verticalPadding * 2f
    )
    val margin = 8.dp.toPx()
    val maximumLeft = (size.width - badgeSize.width - margin).coerceAtLeast(margin)
    val maximumTop = (size.height - badgeSize.height - margin).coerceAtLeast(margin)
    val left = (centerX + 26.dp.toPx()).coerceIn(margin, maximumLeft)
    val top = (ghostY - badgeSize.height / 2f).coerceIn(margin, maximumTop)
    val topLeft = Offset(left, top)
    drawRoundRect(
        color = colors.hudBackground,
        topLeft = topLeft,
        size = badgeSize,
        cornerRadius = CornerRadius(8.dp.toPx())
    )
    drawRoundRect(
        color = colors.ghost.copy(alpha = 0.65f),
        topLeft = topLeft,
        size = badgeSize,
        cornerRadius = CornerRadius(8.dp.toPx()),
        style = Stroke(width = 1.dp.toPx())
    )
    drawText(label, topLeft = Offset(left + horizontalPadding, top + verticalPadding))
}

private fun visibleWorldIndices(
    scrollMeters: Float,
    spacingMeters: Float,
    boatY: Float,
    pixelsPerMeter: Float,
    canvasHeight: Float
): IntRange {
    val behindMeters = (canvasHeight - boatY) / pixelsPerMeter
    val aheadMeters = boatY / pixelsPerMeter
    val first = floor((scrollMeters - behindMeters) / spacingMeters).toInt() - 1
    val last = ceil((scrollMeters + aheadMeters) / spacingMeters).toInt() + 1
    return first..last
}

private fun noise(index: Int, salt: Float = 0f): Float {
    val value = sin(index * 12.9898 + salt * 78.233) * 43758.5453
    return (value - floor(value)).toFloat()
}
