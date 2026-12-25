package com.carpanetlab.virtualriver

import androidx.compose.ui.graphics.Color

enum class RiverVisualTheme(val label: String) {
    MORNING_MIST("Morning Mist"),
    ALPINE_LAKE("Alpine Lake"),
    NIGHT_ROW("Night Row")
}

internal data class RiverColors(
    val waterTop: Color,
    val waterBottom: Color,
    val bank: Color,
    val bankShadow: Color,
    val shoreline: Color,
    val ripple: Color,
    val tree: Color,
    val treeHighlight: Color,
    val buoy: Color,
    val buoyAlternate: Color,
    val marker: Color,
    val markerText: Color,
    val boat: Color,
    val boatOutline: Color,
    val oar: Color,
    val wake: Color,
    val ghost: Color,
    val hudBackground: Color,
    val hudText: Color,
    val accent: Color,
    val mist: Color
)

internal fun RiverVisualTheme.colors(): RiverColors = when (this) {
    RiverVisualTheme.MORNING_MIST -> RiverColors(
        waterTop = Color(0xFF8FC7C5),
        waterBottom = Color(0xFF4E8F96),
        bank = Color(0xFFA8B5A2),
        bankShadow = Color(0xFF7E9182),
        shoreline = Color(0xFFD7DFC9),
        ripple = Color(0xFFE4F2EC),
        tree = Color(0xFF587A64),
        treeHighlight = Color(0xFF89A373),
        buoy = Color(0xFFE56B54),
        buoyAlternate = Color(0xFFF2C14E),
        marker = Color(0xFF355C5A),
        markerText = Color(0xFF264443),
        boat = Color(0xFFF4F1E8),
        boatOutline = Color(0xFF183B3A),
        oar = Color(0xFF5B4636),
        wake = Color(0xFFE8FAF5),
        ghost = Color(0xFF9C4EDD),
        hudBackground = Color(0xCC102E32),
        hudText = Color(0xFFF4F7F2),
        accent = Color(0xFF7FD1C8),
        mist = Color(0xFFE7EFEA)
    )

    RiverVisualTheme.ALPINE_LAKE -> RiverColors(
        waterTop = Color(0xFF3E7FA0),
        waterBottom = Color(0xFF123B5D),
        bank = Color(0xFF53705C),
        bankShadow = Color(0xFF2E4C3E),
        shoreline = Color(0xFFB7D4C5),
        ripple = Color(0xFFA5D8E8),
        tree = Color(0xFF1F4D3A),
        treeHighlight = Color(0xFF5E8B57),
        buoy = Color(0xFFFF7849),
        buoyAlternate = Color(0xFFFFD166),
        marker = Color(0xFFD8EDF2),
        markerText = Color(0xFFF2FBFC),
        boat = Color(0xFFE8F1F5),
        boatOutline = Color(0xFF0B2538),
        oar = Color(0xFF9A6A45),
        wake = Color(0xFFD7F4FA),
        ghost = Color(0xFFFFB703),
        hudBackground = Color(0xD1071D2B),
        hudText = Color(0xFFF2F7F8),
        accent = Color(0xFF90E0EF),
        mist = Color(0xFFC7E5EC)
    )

    RiverVisualTheme.NIGHT_ROW -> RiverColors(
        waterTop = Color(0xFF101C3A),
        waterBottom = Color(0xFF030816),
        bank = Color(0xFF111827),
        bankShadow = Color(0xFF050A12),
        shoreline = Color(0xFF53D8E8),
        ripple = Color(0xFF3B82F6),
        tree = Color(0xFF172554),
        treeHighlight = Color(0xFF284B63),
        buoy = Color(0xFFFF5D73),
        buoyAlternate = Color(0xFF00E5FF),
        marker = Color(0xFF67E8F9),
        markerText = Color(0xFFA5F3FC),
        boat = Color(0xFFE5E7EB),
        boatOutline = Color(0xFF00E5FF),
        oar = Color(0xFF94A3B8),
        wake = Color(0xFF67E8F9),
        ghost = Color(0xFFF0ABFC),
        hudBackground = Color(0xE6030816),
        hudText = Color(0xFFF8FAFC),
        accent = Color(0xFF00E5FF),
        mist = Color(0xFF172554)
    )
}
