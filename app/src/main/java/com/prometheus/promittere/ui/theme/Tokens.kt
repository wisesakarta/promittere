package com.prometheus.promittere.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object PromittereTokens {
    // --- Technical Ledger Palette (Dynamic Mapping) ---
    val Black = PromittereDarkBg
    val DarkBg = PromittereDarkSurface
    val DarkInk = PromittereDarkInk
    val DarkEdge = PromittereDarkEdge
    val DarkMuted = PromittereDarkMuted
    val Accent = PromittereAccent
    
    // --- Layout Discipline ---
    val SpacingSmall = 8.dp
    val SpacingMedium = 16.dp
    val SpacingLarge = 28.dp
    val SpacingExtraLarge = 32.dp
    val SpacingHuge = 48.dp
    
    // --- Heatmap Mechanical Specs ---
    val HeatmapCellSize = 14.dp
    val HeatmapSpacing = 4.dp
    val HeatmapCornerRadius = 0.dp // Strict industrial sharp
    val HeatmapLabelSize = 9.sp
}
