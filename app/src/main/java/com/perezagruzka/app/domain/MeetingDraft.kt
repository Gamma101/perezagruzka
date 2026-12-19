package com.perezagruzka.app.domain

internal val EnergyRange = 0..10

internal data class MeetingDraft(
    val participant: String = "",
    val participantCount: String = "",
    val format: MeetingFormat? = null,
    val quality: ContactQuality? = null,
    val durationMinutes: String = "",
    val energyBefore: Int = 5,
    val energyAfter: Int = 5,
) {
    constructor(meeting: Meeting) : this(
        participant = meeting.participant,
        participantCount = meeting.participantCount.toString(),
        format = meeting.format,
        quality = meeting.quality,
        durationMinutes = meeting.durationMinutes.toString(),
        energyBefore = meeting.energyBefore,
        energyAfter = meeting.energyAfter,
    )

    val contextValid: Boolean
        get() = participant.isNotBlank() &&
            participantCount.positiveIntegerOrNull() != null &&
            format != null && quality != null &&
            durationMinutes.positiveIntegerOrNull() != null

    val energyDelta: Int
        get() = energyChange(energyBefore, energyAfter)

    fun toMeeting(createdAt: Long): Meeting? {
        val name = participant.trim()
        val count = participantCount.positiveIntegerOrNull() ?: return null
        val duration = durationMinutes.positiveIntegerOrNull() ?: return null
        if (name.isEmpty() || energyBefore !in EnergyRange || energyAfter !in EnergyRange) return null
        return Meeting(
            participant = name,
            participantCount = count,
            format = format ?: return null,
            quality = quality ?: return null,
            durationMinutes = duration,
            energyBefore = energyBefore,
            energyAfter = energyAfter,
            createdAt = createdAt,
        )
    }
}

internal fun String.positiveIntegerOrNull(): Int? =
    trim().takeIf { value -> value.all { it in '0'..'9' } }?.toIntOrNull()?.takeIf { it > 0 }

internal fun energyChange(before: Int, after: Int): Int = after - before
