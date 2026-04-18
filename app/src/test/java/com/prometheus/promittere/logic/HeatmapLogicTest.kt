package com.prometheus.promittere.logic

import com.prometheus.promittere.model.Task
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters
import java.time.format.DateTimeFormatter

class HeatmapLogicTest {

    @Test
    fun `day is not complete when task list is empty`() {
        assertFalse(HeatmapLogic.isDayFullyCompleted(emptyList()))
    }

    @Test
    fun `day is not complete when only partial tasks are completed`() {
        val tasks = listOf(
            Task(id = "a", title = "A", isCompleted = true),
            Task(id = "b", title = "B", isCompleted = false)
        )
        assertFalse(HeatmapLogic.isDayFullyCompleted(tasks))
    }

    @Test
    fun `day is complete only when all root and subtasks are completed`() {
        val tasks = listOf(
            Task(
                id = "parent",
                title = "Parent",
                isCompleted = true,
                subTasks = listOf(
                    Task(id = "c1", title = "Child 1", isCompleted = true),
                    Task(id = "c2", title = "Child 2", isCompleted = true)
                )
            ),
            Task(id = "single", title = "Single", isCompleted = true)
        )
        assertTrue(HeatmapLogic.isDayFullyCompleted(tasks))
    }

    @Test
    fun `day is not complete when parent complete but one child incomplete`() {
        val tasks = listOf(
            Task(
                id = "parent",
                title = "Parent",
                isCompleted = true,
                subTasks = listOf(
                    Task(id = "c1", title = "Child 1", isCompleted = true),
                    Task(id = "c2", title = "Child 2", isCompleted = false)
                )
            )
        )
        assertFalse(HeatmapLogic.isDayFullyCompleted(tasks))
    }

    @Test
    fun `streak counts consecutive active days backward from today`() {
        val today = LocalDate.of(2026, 4, 18)
        val map = mapOf(
            today.minusDays(0).format(DateTimeFormatter.ISO_LOCAL_DATE) to 1,
            today.minusDays(1).format(DateTimeFormatter.ISO_LOCAL_DATE) to 1,
            today.minusDays(2).format(DateTimeFormatter.ISO_LOCAL_DATE) to 0,
            today.minusDays(3).format(DateTimeFormatter.ISO_LOCAL_DATE) to 1
        )

        assertEquals(2, HeatmapLogic.calculateStreak(map, today))
    }

    @Test
    fun `history summary returns expected metrics`() {
        val today = LocalDate.of(2026, 4, 18)
        val map = mapOf(
            today.format(DateTimeFormatter.ISO_LOCAL_DATE) to 1,
            today.minusDays(1).format(DateTimeFormatter.ISO_LOCAL_DATE) to 3,
            today.minusDays(2).format(DateTimeFormatter.ISO_LOCAL_DATE) to 0,
            today.minusDays(3).format(DateTimeFormatter.ISO_LOCAL_DATE) to 2
        )

        val summary = HeatmapLogic.summarizeHistory(map, today)
        assertEquals(1, summary.todayCount)
        assertEquals(3, summary.activeDays)
        assertEquals(3, summary.maxCount)
        assertEquals(2, summary.streak)
    }

    @Test
    fun `resolveHeatmapStartDate aligns to sunday based on visible weeks`() {
        val today = LocalDate.of(2026, 4, 18)
        val weeks = 13

        val start = HeatmapLogic.resolveHeatmapStartDate(today, weeks)
        val expected = today.minusWeeks((weeks - 1).toLong())
            .with(TemporalAdjusters.previousOrSame(java.time.DayOfWeek.SUNDAY))

        assertEquals(expected, start)
    }

    @Test
    fun `resolveDateForCell maps week and day indices into correct date`() {
        val start = LocalDate.of(2026, 1, 4) // Sunday
        val date = HeatmapLogic.resolveDateForCell(
            startDate = start,
            weekIndex = 3,
            dayIndex = 2
        )

        assertEquals(LocalDate.of(2026, 1, 27), date) // Tuesday in week 4
    }
}
