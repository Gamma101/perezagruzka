package com.perezagruzka.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MeetingDraftTest {
    private val validDraft = MeetingDraft(
        participant = "  Команда  ",
        participantCount = " 2 ",
        format = MeetingFormat.VIDEO_CALL,
        quality = ContactQuality.COMFORTABLE,
        durationMinutes = " 45 ",
    )

    @Test
    fun emptyDraftCannotAdvanceAndStartsAtMiddleEnergy() {
        val draft = MeetingDraft()

        assertFalse(draft.contextValid)
        assertNull(draft.toMeeting(createdAt = 123L))
        assertEquals(5, draft.energyBefore)
        assertEquals(5, draft.energyAfter)
        assertEquals(0, draft.energyDelta)
    }

    @Test
    fun validDraftTrimsFieldsAndPreservesMeetingContext() {
        val createdAt = 123L
        val stored = validDraft.toMeeting(createdAt)

        assertTrue(validDraft.contextValid)
        assertEquals(
            Meeting("Команда", 2, MeetingFormat.VIDEO_CALL, ContactQuality.COMFORTABLE, 45, 5, 5, createdAt),
            stored,
        )
    }

    @Test
    fun whitespaceNameAndMissingSelectionsAreInvalid() {
        val drafts = listOf(
            validDraft.copy(participant = " \t "),
            validDraft.copy(format = null),
            validDraft.copy(quality = null),
        )

        for (draft in drafts) {
            assertFalse(draft.contextValid)
            assertNull(draft.toMeeting(createdAt = 123L))
        }
    }

    @Test
    fun participantCountAndDurationMustBePositiveIntegers() {
        val invalidValues = listOf("", " ", "0", "-1", "+1", "2.5", "1 000", "2147483648")

        for (value in invalidValues) {
            val invalidCount = validDraft.copy(participantCount = value)
            val invalidDuration = validDraft.copy(durationMinutes = value)
            assertFalse("Количество: '$value'", invalidCount.contextValid)
            assertFalse("Длительность: '$value'", invalidDuration.contextValid)
            assertNull(invalidCount.toMeeting(createdAt = 123L))
            assertNull(invalidDuration.toMeeting(createdAt = 123L))
        }
        assertTrue(
            validDraft.copy(participantCount = "1", durationMinutes = Int.MAX_VALUE.toString()).contextValid,
        )
    }

    @Test
    fun energyEndpointsAreInclusiveAndDetermineSignedDelta() {
        val samples = listOf(Triple(0, 10, 10), Triple(10, 0, -10), Triple(10, 10, 0))

        for ((before, after, expectedDelta) in samples) {
            val draft = validDraft.copy(energyBefore = before, energyAfter = after)
            val stored = checkNotNull(draft.toMeeting(createdAt = 123L))

            assertEquals(expectedDelta, draft.energyDelta)
            assertEquals(expectedDelta, stored.energyDelta)
            assertEquals(before, stored.energyBefore)
            assertEquals(after, stored.energyAfter)
        }
    }

    @Test
    fun energyOutsideTheScaleCannotBeSaved() {
        for (invalid in listOf(-1, 11)) {
            assertNull(validDraft.copy(energyBefore = invalid).toMeeting(createdAt = 123L))
            assertNull(validDraft.copy(energyAfter = invalid).toMeeting(createdAt = 123L))
        }
    }
}
