package com.perezagruzka.app.ui.meeting

import android.database.sqlite.SQLiteException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.perezagruzka.app.data.MeetingRepository
import com.perezagruzka.app.domain.Meeting
import com.perezagruzka.app.domain.MeetingDraft
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal enum class SaveStatus {
    LOADING,
    LOAD_FAILED,
    MISSING,
    EDITING,
    SAVING,
    SAVED,
    FAILED,
}

internal data class MeetingFormState(
    val originalDate: Long? = null,
    val draft: MeetingDraft = MeetingDraft(),
    val status: SaveStatus = SaveStatus.EDITING,
)

internal class MeetingViewModel(
    private val repository: MeetingRepository,
    private val meetingId: Long? = null,
) : ViewModel() {
    val isEditingMeeting = meetingId != null
    private val mutableState = MutableStateFlow(MeetingFormState())
    val state = mutableState.asStateFlow()
    private var originalMeeting: Meeting? = null

    init {
        if (meetingId != null) loadMeeting(meetingId)
    }

    fun retryLoad() {
        if (meetingId != null && state.value.status == SaveStatus.LOAD_FAILED) loadMeeting(meetingId)
    }

    private fun loadMeeting(id: Long) {
        mutableState.value = MeetingFormState(status = SaveStatus.LOADING)
        viewModelScope.launch {
            try {
                val meeting = repository.findMeeting(id)
                originalMeeting = meeting
                mutableState.value = if (meeting == null) MeetingFormState(status = SaveStatus.MISSING)
                else MeetingFormState(draft = MeetingDraft(meeting), originalDate = meeting.createdAt)
            } catch (_: SQLiteException) {
                mutableState.value = MeetingFormState(status = SaveStatus.LOAD_FAILED)
            }
        }
    }

    fun updateDraft(change: (MeetingDraft) -> MeetingDraft) {
        mutableState.update { current ->
            if (current.status == SaveStatus.EDITING || current.status == SaveStatus.FAILED) {
                current.copy(draft = change(current.draft), status = SaveStatus.EDITING)
            } else current
        }
    }

    fun save() {
        val current = state.value
        if (current.status != SaveStatus.EDITING && current.status != SaveStatus.FAILED) return
        val original = originalMeeting
        val meeting = current.draft.toMeeting(createdAt = original?.createdAt ?: System.currentTimeMillis())
            ?: return
        mutableState.value = current.copy(status = SaveStatus.SAVING)
        viewModelScope.launch {
            try {
                val saved = if (original == null) {
                    repository.addMeeting(meeting)
                    true
                } else {
                    repository.updateMeeting(meeting.copy(id = original.id))
                }
                mutableState.value = current.copy(status = if (saved) SaveStatus.SAVED else SaveStatus.MISSING)
            } catch (_: SQLiteException) {
                mutableState.value = current.copy(status = SaveStatus.FAILED)
            }
        }
    }
}
