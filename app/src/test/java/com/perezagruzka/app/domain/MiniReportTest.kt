package com.perezagruzka.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class MiniReportTest {
    @Test
    fun reportIsHiddenBeforeFifthMeeting() {
        for (count in 0..4) {
            assertNull(List(count) { index -> meeting(id = (index + 1).toLong(), delta = 2) }.toMiniReport())
        }
    }

    @Test
    fun fiveMeetingsProduceMeanAndAllThreeCounts() {
        val report = reportForDeltas(4, -3, 0, -1, 2)

        assertEquals(5, report.meetingCount)
        assertEquals(0.4, report.averageDelta, 1e-9)
        assertEquals(2, report.chargingCount)
        assertEquals(2, report.drainingCount)
        assertEquals(1, report.neutralCount)
    }

    @Test
    fun reportIncludesMeetingsBeyondThreshold() {
        val report = reportForDeltas(4, -3, 0, -1, 2, -10, 0, 1)

        assertEquals(8, report.meetingCount)
        assertEquals(-0.875, report.averageDelta, 1e-9)
        assertEquals(3, report.chargingCount)
        assertEquals(3, report.drainingCount)
        assertEquals(2, report.neutralCount)
    }

    @Test
    fun identicalEnergyLevelsYieldNeutralReport() {
        val report = reportForDeltas(0, 0, 0, 0, 0)

        assertEquals(0.0, report.averageDelta, 1e-9)
        assertEquals(0, report.chargingCount)
        assertEquals(0, report.drainingCount)
        assertEquals(5, report.neutralCount)
    }

    @Test
    fun chartSortsByTimestampAndUsesIdForTies() {
        val meetings = listOf(
            meeting(id = 3, delta = 2, createdAt = 200),
            meeting(id = 5, delta = 0, createdAt = 100),
            meeting(id = 2, delta = -2, createdAt = 200),
            meeting(id = 4, delta = 10, createdAt = 300),
            meeting(id = 1, delta = -10, createdAt = 400),
        )
        val points = checkNotNull(meetings.toMiniReport()).energyChanges

        assertEquals(listOf(5L, 2L, 3L, 4L, 1L), points.map { it.meetingId })
        assertEquals(listOf(0, -2, 2, 10, -10), points.map { it.delta })
    }

    @Test
    fun periodsUseLatestMeetingsForChartAndTotals() {
        val meetings = (1L..31L).map { id ->
            meeting(id, delta = if (id <= 24) -1 else 2)
        }.reversed()

        assertEquals(31, checkNotNull(meetings.toMiniReport()).meetingCount)
        val lastThirty = checkNotNull(meetings.toMiniReport(ReportFilter(period = ReportPeriod.LAST_30)))
        assertEquals((2L..31L).toList(), lastThirty.energyChanges.map { it.meetingId })
        assertEquals(23, lastThirty.drainingCount)
        assertEquals(-0.3, lastThirty.averageDelta, 1e-9)

        val lastSeven = checkNotNull(meetings.toMiniReport(ReportFilter(period = ReportPeriod.LAST_7)))
        assertEquals((25L..31L).toList(), lastSeven.energyChanges.map { it.meetingId })
        assertEquals(7, lastSeven.chargingCount)
        assertEquals(2.0, lastSeven.averageDelta, 1e-9)
    }

    @Test
    fun periodsUseAvailableRecordsAfterFifthMeeting() {
        val meetings = (1L..5L).map { meeting(it, delta = 1) }
        for (period in ReportPeriod.entries) {
            assertNull(meetings.take(4).toMiniReport(ReportFilter(period = period)))
            assertEquals(meetings.toMiniReport(), meetings.toMiniReport(ReportFilter(period = period)))
        }
    }

    @Test
    fun filtersIncludeBothLocalDatesAndIgnoreNameCase() {
        val zone = ZoneId.of("Asia/Yekaterinburg")
        val date = LocalDate.of(2026, 11, 3)
        val start = date.atStartOfDay(zone).toInstant().toEpochMilli()
        val end = date.plusDays(3).atStartOfDay(zone).toInstant().toEpochMilli()
        val meetings = listOf(start - 1, start, start + 1, end - 1, end).mapIndexed { i, time ->
            meeting(i.toLong(), i, time).copy(participant = if (i == 2) "Миша" else "Аня")
        }
        val filter = ReportFilter(date, date.plusDays(2), "аня")
        val result = checkNotNull(meetings.toMiniReport(filter, zone))
        assertEquals(listOf(3L, 1L), result.meetings.map { it.id })
        assertEquals(2.0, result.averageDelta, 1e-9)
        assertEquals(1, meetings.toMiniReport(filter.copy(participant = "Миша"), zone)?.meetingCount)
        assertNull(meetings.toMiniReport(filter.copy(participant = "Оля"), zone))
        assertNull(meetings.take(4).toMiniReport(filter, zone))
    }

    private fun reportForDeltas(vararg deltas: Int): MiniReport = checkNotNull(
        deltas.mapIndexed { index, delta -> meeting(id = (index + 1).toLong(), delta = delta) }
            .toMiniReport()
    )

    private fun meeting(id: Long, delta: Int, createdAt: Long = id): Meeting = Meeting(
        id = id,
        participant = "Встреча $id",
        participantCount = 2,
        format = MeetingFormat.IN_PERSON,
        quality = ContactQuality.NEUTRAL,
        durationMinutes = 30,
        energyBefore = maxOf(0, -delta),
        energyAfter = maxOf(0, delta),
        createdAt = createdAt,
    )
}
