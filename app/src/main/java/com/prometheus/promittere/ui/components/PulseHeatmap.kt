package com.prometheus.promittere.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.prometheus.promittere.data.DailyCompletionEntity
import com.prometheus.promittere.logic.HeatmapLogic
import com.prometheus.promittere.ui.theme.PromittereTokens
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.floor

enum class HeatmapRange(
    val label: String,
    val title: String,
    val weeksToShow: Int
) {
    WEEK("W", "LAST WEEK", 1),
    MONTH("M", "LAST MONTH", 5),
    THREE_MONTHS("3M", "LAST 3 MONTHS", 13),
    SIX_MONTHS("6M", "LAST 6 MONTHS", 26)
}

private data class HeatmapLayout(
    val frameWidth: Dp,
    val canvasHeight: Dp,
    val labelWidthPx: Float,
    val monthLabelY: Float,
    val gridStartX: Float,
    val gridStartY: Float,
    val cellSizePx: Float,
    val spacingPx: Float,
    val cornerRadiusPx: Float
)

@Composable
fun PulseHeatmap(
    history: List<DailyCompletionEntity>,
    onDateOpen: (LocalDate, Int) -> Unit = { _, _ -> }
) {
    var selectedRange by rememberSaveable { mutableStateOf(HeatmapRange.THREE_MONTHS) }

    val historyMap = remember(history) { history.associate { it.date to it.count } }
    val today = LocalDate.now()
    val startDate = remember(selectedRange, today) {
        HeatmapLogic.resolveHeatmapStartDate(today, selectedRange.weeksToShow)
    }

    val rangeHistory = remember(historyMap, startDate, today) {
        historyMap.filterKeys { key ->
            runCatching {
                val date = LocalDate.parse(key)
                !date.isBefore(startDate) && !date.isAfter(today)
            }.getOrDefault(false)
        }
    }
    val summary = HeatmapLogic.summarizeHistory(rangeHistory, today)
    val textMeasurer = rememberTextMeasurer()
    val labelStyle = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontSize = PromittereTokens.HeatmapLabelSize,
        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.45f)
    )

    val infiniteTransition = rememberInfiniteTransition(label = "Pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.66f,
        targetValue = 0.96f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "Alpha"
    )

    val density = LocalDensity.current
    val layout = remember(selectedRange, density) {
        val frameWidth = 356.dp
        val labelWidthDp = 14.dp
        val monthLabelYDp = 2.dp
        val gridStartYDp = 18.dp
        val spacingDp = when {
            selectedRange.weeksToShow <= 5 -> 4.dp
            selectedRange.weeksToShow <= 13 -> 3.dp
            else -> 2.dp
        }

        val frameWidthPx = with(density) { frameWidth.toPx() }
        val labelWidthPx = with(density) { labelWidthDp.toPx() }
        val spacingPx = with(density) { spacingDp.toPx() }
        val cornerRadiusPx = with(density) { PromittereTokens.HeatmapCornerRadius.toPx() }

        val drawableGridWidthPx = (frameWidthPx - labelWidthPx).coerceAtLeast(1f)
        val rawCellSize = (drawableGridWidthPx - (spacingPx * (selectedRange.weeksToShow - 1))) / selectedRange.weeksToShow
        val cellSizePx = rawCellSize.coerceAtLeast(with(density) { 6.dp.toPx() })

        val canvasHeightPx = with(density) { gridStartYDp.toPx() } + (cellSizePx * 7f) + (spacingPx * 6f)

        HeatmapLayout(
            frameWidth = frameWidth,
            canvasHeight = with(density) { canvasHeightPx.toDp() },
            labelWidthPx = labelWidthPx,
            monthLabelY = with(density) { monthLabelYDp.toPx() },
            gridStartX = labelWidthPx,
            gridStartY = with(density) { gridStartYDp.toPx() },
            cellSizePx = cellSizePx,
            spacingPx = spacingPx,
            cornerRadiusPx = cornerRadiusPx
        )
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "[pulse ledger]",
                fontFamily = FontFamily.Monospace,
                fontSize = PromittereTokens.HeatmapLabelSize,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HeatmapRange.entries.forEach { range ->
                    val active = range == selectedRange
                    Text(
                        text = if (active) "[${range.label}]" else range.label,
                        fontFamily = FontFamily.Monospace,
                        fontSize = PromittereTokens.HeatmapLabelSize,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = if (active) 0.86f else 0.44f),
                        modifier = Modifier.clickable { selectedRange = range }
                    )
                }
            }
        }

        // Statistics row purged as per Dieter Rams principles

        val accentColor = MaterialTheme.colorScheme.primaryContainer
        val gridColor = MaterialTheme.colorScheme.outline

        Canvas(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .width(layout.frameWidth)
                .height(layout.canvasHeight)
                .pointerInput(selectedRange, historyMap) {
                    detectTapGestures { tapOffset ->
                        val step = layout.cellSizePx + layout.spacingPx
                        val weekIndex = floor((tapOffset.x - layout.gridStartX) / step).toInt()
                        val dayIndex = floor((tapOffset.y - layout.gridStartY) / step).toInt()

                        if (weekIndex !in 0 until selectedRange.weeksToShow || dayIndex !in 0..6) {
                            return@detectTapGestures
                        }

                        val localX = tapOffset.x - (layout.gridStartX + (weekIndex * step))
                        val localY = tapOffset.y - (layout.gridStartY + (dayIndex * step))
                        if (localX !in 0f..layout.cellSizePx || localY !in 0f..layout.cellSizePx) {
                            return@detectTapGestures
                        }

                        val tappedDate = HeatmapLogic.resolveDateForCell(startDate, weekIndex, dayIndex)
                        if (tappedDate.isAfter(today)) return@detectTapGestures

                        val dateKey = tappedDate.format(DateTimeFormatter.ISO_LOCAL_DATE)
                        val count = historyMap[dateKey] ?: 0
                        onDateOpen(tappedDate, count)
                    }
                }
                .padding(bottom = 4.dp)
        ) {
            val dayLabels = listOf("S", "M", "T", "W", "T", "F", "S")
            dayLabels.forEachIndexed { dayIndex, label ->
                drawText(
                    textMeasurer = textMeasurer,
                    text = label,
                    style = labelStyle,
                    topLeft = Offset(
                        0f,
                        layout.gridStartY + dayIndex * (layout.cellSizePx + layout.spacingPx) + (layout.cellSizePx / 4f)
                    )
                )
            }

            for (weekIndex in 0 until selectedRange.weeksToShow) {
                val weekStartDate = startDate.plusWeeks(weekIndex.toLong())
                if (weekStartDate.dayOfMonth <= 7 && weekIndex > 0) {
                    val monthLabel = weekStartDate.format(DateTimeFormatter.ofPattern("MMM")).lowercase()
                    drawText(
                        textMeasurer = textMeasurer,
                        text = monthLabel,
                        style = labelStyle,
                        topLeft = Offset(
                            layout.gridStartX + weekIndex * (layout.cellSizePx + layout.spacingPx),
                            layout.monthLabelY
                        )
                    )
                }

                for (dayIndex in 0..6) {
                    val currentDate = HeatmapLogic.resolveDateForCell(startDate, weekIndex, dayIndex)
                    if (currentDate.isAfter(today)) continue

                    val dateKey = currentDate.format(DateTimeFormatter.ISO_LOCAL_DATE)
                    val count = historyMap[dateKey] ?: 0
                    val normalized = if (summary.maxCount > 0) count.toFloat() / summary.maxCount.toFloat() else 0f
                    val dotIntensity = if (count == 0) 0.08f else (0.22f + (normalized * 0.78f))

                    val finalAlpha = if (currentDate == today && count > 0) {
                        pulseAlpha
                    } else if (currentDate == today) {
                        0.18f
                    } else {
                        dotIntensity
                    }

                    // --- Renaissance Dither Pattern (4x4 Matrix) ---
                    val cellSize = layout.cellSizePx
                    val startX = layout.gridStartX + weekIndex * (layout.cellSizePx + layout.spacingPx)
                    val startY = layout.gridStartY + dayIndex * (layout.cellSizePx + layout.spacingPx)
                    
                    val dotCount = (normalized * 16).toInt().coerceIn(if (count > 0) 1 else 0, 16)
                    val ditherMatrix = listOf(
                        0, 8, 2, 10,
                        12, 4, 14, 6,
                        3, 11, 1, 9,
                        15, 7, 13, 5
                    )
                    
                    val subStep = cellSize / 4f
                    val dotSize = (cellSize / 5f).coerceAtMost(2.dp.toPx())

                    for (i in 0 until 16) {
                        if (i < dotCount || (count > 0 && i == 0)) {
                            val matrixValue = ditherMatrix[i]
                            val r = matrixValue / 4
                            val c = matrixValue % 4
                            
                            drawRect(
                                color = accentColor.copy(alpha = finalAlpha),
                                topLeft = Offset(
                                    startX + c * subStep + (subStep - dotSize) / 2,
                                    startY + r * subStep + (subStep - dotSize) / 2
                                ),
                                size = Size(dotSize, dotSize)
                            )
                        } else if (count == 0) {
                            // Faint single dot for empty cells to maintain grid orientation
                            if (i == 0) {
                                drawRect(
                                    color = gridColor.copy(alpha = 0.08f),
                                    topLeft = Offset(startX + (cellSize - dotSize)/2, startY + (cellSize - dotSize)/2),
                                    size = Size(dotSize, dotSize)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
