package com.perezagruzka.app.domain

data class Meeting(
    val participant: String,
    val participantCount: Int,
    val format: MeetingFormat,
    val quality: ContactQuality,
    val durationMinutes: Int,
    val energyBefore: Int,
    val energyAfter: Int,
    val createdAt: Long,
    val id: Long = 0,
) {
    val energyDelta: Int
        get() = energyChange(energyBefore, energyAfter)
}

enum class MeetingFormat {
    IN_PERSON,
    AUDIO_CALL,
    VIDEO_CALL,
}

enum class ContactQuality {
    COMFORTABLE,
    NEUTRAL,
    TENSE,
}
