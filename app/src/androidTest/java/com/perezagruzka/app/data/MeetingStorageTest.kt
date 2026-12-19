package com.perezagruzka.app.data

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.perezagruzka.app.domain.ContactQuality
import com.perezagruzka.app.domain.Meeting
import com.perezagruzka.app.domain.MeetingFormat
import java.util.UUID
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MeetingStorageTest {
    @Test
    fun updatesAndDeletesOnlyTheRequestedMeeting() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val database = Room.inMemoryDatabaseBuilder(context, MeetingDatabase::class.java).build()
        try {
            val repository = MeetingRepository(database.meetingDao())
            val meeting = Meeting("Первый", 1, MeetingFormat.AUDIO_CALL, ContactQuality.NEUTRAL, 20, 2, 4, 100)
            val original = meeting.copy(id = repository.addMeeting(meeting))
            val other = meeting.copy(participant = "Второй", createdAt = 200)
            val savedOther = other.copy(id = repository.addMeeting(other))
            val edited = original.copy(participant = "Изменённый", energyAfter = 0)

            assertEquals(original, repository.findMeeting(original.id))
            assertTrue(repository.updateMeeting(edited))
            assertEquals(listOf(savedOther, edited), repository.meetings.first())
            assertEquals(-2, repository.findMeeting(original.id)?.energyDelta)

            repository.deleteMeeting(original.id)
            repository.deleteMeeting(original.id)
            assertFalse(repository.updateMeeting(edited))
            assertNull(repository.findMeeting(original.id))
            assertEquals(listOf(savedOther), repository.meetings.first())
        } finally {
            database.close()
        }
    }

    @Test
    fun meetingsSurviveReopenAndAreOrderedNewestFirst() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "meeting-test-${UUID.randomUUID()}.db"
        val older = Meeting("Первая", 1, MeetingFormat.AUDIO_CALL, ContactQuality.NEUTRAL, 20, 10, 0, 100)
        val newer = Meeting("Вторая", 3, MeetingFormat.VIDEO_CALL, ContactQuality.COMFORTABLE, 45, 0, 10, 200)
        val tie = newer.copy(participant = "Третья", energyAfter = 0)
        try {
            val firstDatabase = Room.databaseBuilder(context, MeetingDatabase::class.java, name).build()
            val expected = try {
                val repository = MeetingRepository(firstDatabase.meetingDao())
                assertTrue(repository.meetings.first().isEmpty())
                val newerId = repository.addMeeting(newer)
                val olderId = repository.addMeeting(older)
                val tieId = repository.addMeeting(tie)
                listOf(tie.copy(id = tieId), newer.copy(id = newerId), older.copy(id = olderId))
            } finally {
                firstDatabase.close()
            }

            val reopened = Room.databaseBuilder(context, MeetingDatabase::class.java, name).build()
            try {
                val meetings = MeetingRepository(reopened.meetingDao()).meetings.first()
                assertEquals(expected, meetings)
                assertEquals(listOf(0, 10, -10), meetings.map { it.energyDelta })
            } finally {
                reopened.close()
            }
        } finally {
            context.deleteDatabase(name)
        }
    }
}
