package com.prometheus.promittere.logic

import com.prometheus.promittere.model.Task
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters

data class HeatmapSummary(
    val todayCount: Int,
    val activeDays: Int,
    val maxCount: Int,
    val streak: Int
)

object HeatmapLogic {
    fun flattenTasks(source: List<Task>): List<Task> {
        return source.flatMap { task ->
            listOf(task) + flattenTasks(task.subTasks)
        }
    }

    fun isDayFullyCompleted(tasks: List<Task>): Boolean {
        val flattened = flattenTasks(tasks)
        return flattened.isNotEmpty() && flattened.all { it.isCompleted }
    }

    fun summarizeHistory(historyMap: Map<String, Int>, today: LocalDate): HeatmapSummary {
        val todayStr = today.format(DateTimeFormatter.ISO_LOCAL_DATE)
        val todayCount = historyMap[todayStr] ?: 0
        val activeDays = historyMap.values.count { it > 0 }
        val maxCount = (historyMap.values.maxOrNull() ?: 0).coerceAtLeast(1)
        val streak = calculateStreak(historyMap, today)

        return HeatmapSummary(
            todayCount = todayCount,
            activeDays = activeDays,
            maxCount = maxCount,
            streak = streak
        )
    }

    fun calculateStreak(historyMap: Map<String, Int>, today: LocalDate): Int {
        var cursor = today
        var streak = 0
        while (true) {
            val dateKey = cursor.format(DateTimeFormatter.ISO_LOCAL_DATE)
            val count = historyMap[dateKey] ?: 0
            if (count <= 0) break
            streak += 1
            cursor = cursor.minusDays(1)
        }
        return streak
    }

    fun resolveHeatmapStartDate(today: LocalDate, weeksToShow: Int): LocalDate {
        return today
            .minusWeeks((weeksToShow - 1).toLong())
            .with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY))
    }

    fun resolveDateForCell(startDate: LocalDate, weekIndex: Int, dayIndex: Int): LocalDate {
        return startDate.plusWeeks(weekIndex.toLong()).plusDays(dayIndex.toLong())
    }
}
