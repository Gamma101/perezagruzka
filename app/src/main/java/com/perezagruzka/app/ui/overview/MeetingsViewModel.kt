package com.perezagruzka.app.ui.overview

import android.database.sqlite.SQLiteException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.perezagruzka.app.data.MeetingRepository
import com.perezagruzka.app.domain.Meeting
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal sealed interface MeetingsState {
    data object Loading : MeetingsState
    data object ReadError : MeetingsState
    data class Data(val meetings: List<Meeting>) : MeetingsState
}

internal data class MeetingDeletion(
    val meeting: Meeting,
    val inProgress: Boolean = false,
    val failed: Boolean = false,
)

internal class MeetingsViewModel(private val repository: MeetingRepository) : ViewModel() {
    private val mutableState = MutableStateFlow<MeetingsState>(MeetingsState.Loading)
    val state = mutableState.asStateFlow()
    private val pendingDeletion = MutableStateFlow<MeetingDeletion?>(null)
    val deletion = pendingDeletion.asStateFlow()

    init {
        observeMeetings()
    }

    fun retry() {
        if (state.value == MeetingsState.ReadError) observeMeetings()
    }

    fun requestDeletion(meeting: Meeting) {
        if (pendingDeletion.value == null) pendingDeletion.value = MeetingDeletion(meeting)
    }

    fun cancelDeletion() {
        if (pendingDeletion.value?.inProgress != true) pendingDeletion.value = null
    }

    fun confirmDeletion() {
        val request = pendingDeletion.value ?: return
        if (request.inProgress) return
        pendingDeletion.value = request.copy(inProgress = true, failed = false)
        viewModelScope.launch {
            try {
                repository.deleteMeeting(request.meeting.id)
                pendingDeletion.value = null
            } catch (_: SQLiteException) {
                pendingDeletion.value = request.copy(failed = true)
            }
        }
    }

    private fun observeMeetings() {
        mutableState.value = MeetingsState.Loading
        viewModelScope.launch {
            try {
                repository.meetings.collect { mutableState.value = MeetingsState.Data(it) }
            } catch (_: SQLiteException) {
                mutableState.value = MeetingsState.ReadError
            }
        }
    }
}
