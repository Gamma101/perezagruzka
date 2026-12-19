package com.perezagruzka.app.data

import com.perezagruzka.app.domain.Meeting
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MeetingRepository(private val dao: MeetingDao) {
    val meetings: Flow<List<Meeting>> = dao.observeAll().map { rows ->
        rows.map(MeetingEntity::toMeeting)
    }

    suspend fun findMeeting(id: Long): Meeting? = dao.findById(id)?.toMeeting()

    suspend fun addMeeting(meeting: Meeting): Long = dao.insert(meeting.toEntity(id = 0))

    suspend fun updateMeeting(meeting: Meeting): Boolean = dao.update(meeting.toEntity()) == 1

    suspend fun deleteMeeting(id: Long) {
        dao.deleteById(id)
    }
}

private fun MeetingEntity.toMeeting() = Meeting(
    id = id,
    participant = participant,
    participantCount = participantCount,
    format = format,
    quality = quality,
    durationMinutes = durationMinutes,
    energyBefore = energyBefore,
    energyAfter = energyAfter,
    createdAt = createdAt,
)

private fun Meeting.toEntity(id: Long = this.id) = MeetingEntity(
    id = id,
    participant = participant,
    participantCount = participantCount,
    format = format,
    quality = quality,
    durationMinutes = durationMinutes,
    energyBefore = energyBefore,
    energyAfter = energyAfter,
    createdAt = createdAt,
)
