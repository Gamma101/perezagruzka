package com.perezagruzka.app.domain

import java.time.LocalDate
import java.time.ZoneId

internal data class EnergyChange(
    val meetingId: Long,
    val createdAt: Long,
    val delta: Int,
)

internal data class MiniReport(
    val meetings: List<Meeting>,
    val energyChanges: List<EnergyChange>,
    val averageDelta: Double,
    val chargingCount: Int,
    val drainingCount: Int,
) {
    val meetingCount: Int
        get() = energyChanges.size

    val neutralCount: Int
        get() = meetingCount - chargingCount - drainingCount
}

internal enum class ReportPeriod(val limit: Int?) {
    ALL(null),
    LAST_30(30),
    LAST_7(7),
}

internal data class ReportFilter(
    val from: LocalDate? = null,
    val to: LocalDate? = null,
    val participant: String? = null,
    val period: ReportPeriod = ReportPeriod.ALL,
) : java.io.Serializable

internal fun List<Meeting>.toMiniReport(
    filter: ReportFilter = ReportFilter(),
    zone: ZoneId = ZoneId.systemDefault(),
): MiniReport? {
    if (size < ReportMeetingThreshold) return null

    val start = filter.from?.atStartOfDay(zone)?.toInstant()?.toEpochMilli()
    val endExclusive = filter.to?.plusDays(1)?.atStartOfDay(zone)?.toInstant()?.toEpochMilli()
    val ordered = this.filter { meeting ->
        (start == null || meeting.createdAt >= start) &&
            (endExclusive == null || meeting.createdAt < endExclusive) &&
            (filter.participant == null || meeting.participant.equals(filter.participant, ignoreCase = true))
    }.sortedWith(compareBy<Meeting> { it.createdAt }.thenBy { it.id })
    if (ordered.isEmpty()) return null
    val selected = filter.period.limit?.let { ordered.takeLast(it) } ?: ordered
    val changes = selected.map { meeting ->
        EnergyChange(meeting.id, meeting.createdAt, meeting.energyDelta)
    }

    return MiniReport(
        meetings = selected.asReversed(),
        energyChanges = changes,
        averageDelta = changes.sumOf { it.delta.toLong() }.toDouble() / changes.size,
        chargingCount = changes.count { it.delta > 0 },
        drainingCount = changes.count { it.delta < 0 },
    )
}
