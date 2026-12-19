package com.perezagruzka.app.ui.meeting

import androidx.annotation.StringRes
import com.perezagruzka.app.R
import com.perezagruzka.app.domain.ContactQuality
import com.perezagruzka.app.domain.MeetingFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val russian = Locale.forLanguageTag("ru")
private val homeDate = DateTimeFormatter.ofPattern("d MMMM, EEEE", russian)
private val diaryDateTime = DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm", russian)

internal fun LocalDate.toHomeDate(): String = format(homeDate)

private val shortTime = DateTimeFormatter.ofPattern("d MMMM · HH:mm", russian)

internal fun Long.toShortMeetingTime(): String =
    Instant.ofEpochMilli(this).atZone(ZoneId.systemDefault()).format(shortTime)

internal fun Long.toMeetingDateTime(): String =
    Instant.ofEpochMilli(this).atZone(ZoneId.systemDefault()).format(diaryDateTime)

internal fun Int.signedDelta(): String = when {
    this > 0 -> "+$this"
    this < 0 -> "−${-this}"
    else -> "0"
}

@get:StringRes
internal val MeetingFormat.label: Int
    get() = when (this) {
        MeetingFormat.IN_PERSON -> R.string.format_in_person
        MeetingFormat.AUDIO_CALL -> R.string.format_audio_call
        MeetingFormat.VIDEO_CALL -> R.string.format_video_call
    }

@get:StringRes
internal val ContactQuality.label: Int
    get() = when (this) {
        ContactQuality.COMFORTABLE -> R.string.quality_comfortable
        ContactQuality.NEUTRAL -> R.string.quality_neutral
        ContactQuality.TENSE -> R.string.quality_tense
    }
