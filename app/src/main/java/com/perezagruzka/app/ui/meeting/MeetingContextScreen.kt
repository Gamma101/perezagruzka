package com.perezagruzka.app.ui.meeting

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import kotlinx.coroutines.delay
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.perezagruzka.app.R
import com.perezagruzka.app.domain.ContactQuality
import com.perezagruzka.app.domain.MeetingDraft
import com.perezagruzka.app.domain.MeetingFormat
import com.perezagruzka.app.domain.positiveIntegerOrNull
import com.perezagruzka.app.ui.Choices

@Composable
internal fun MeetingContextScreen(
    draft: MeetingDraft,
    originalDate: Long?,
    isEditingMeeting: Boolean,
    onEdit: ((MeetingDraft) -> MeetingDraft) -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val fieldColors = OutlinedTextFieldDefaults.colors(
        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
        focusedContainerColor = MaterialTheme.colorScheme.surface,
        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
    )
    MeetingStep(
        step = 1,
        title = stringResource(R.string.meeting_context_title),
        onBack = onBack,
        isEditingMeeting = isEditingMeeting,
        action = {
            val timestamp by produceState(originalDate ?: System.currentTimeMillis(), originalDate) {
                while (originalDate == null) {
                    value = System.currentTimeMillis()
                    delay(60_000L - value % 60_000L)
                }
            }
            Text(
                timestamp.toShortMeetingTime(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(
                onClick = {
                    focusManager.clearFocus()
                    onNext()
                },
                enabled = draft.contextValid,
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
            ) {
                Text(stringResource(R.string.meeting_next), style = MaterialTheme.typography.labelLarge)
            }
        },
    ) {
        Text(
            text = stringResource(R.string.meeting_context_prompt),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
        val participantLabel = stringResource(R.string.meeting_participant)
        Text(participantLabel, style = MaterialTheme.typography.labelLarge)
        OutlinedTextField(
            value = draft.participant,
            onValueChange = { name -> onEdit { it.copy(participant = name) } },
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = participantLabel },
            trailingIcon = { Icon(painterResource(R.drawable.ic_person), contentDescription = null) },
            singleLine = true,
            shape = MaterialTheme.shapes.small,
            colors = fieldColors,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Next,
            ),
        )
        PositiveIntegerField(
            value = draft.participantCount,
            label = stringResource(R.string.meeting_participant_count),
            onChange = { count -> onEdit { it.copy(participantCount = count) } },
            imeAction = ImeAction.Next,
        )
        Text(stringResource(R.string.meeting_format), style = MaterialTheme.typography.labelLarge)
        Choices(
            items = MeetingFormat.entries,
            selection = draft.format,
            label = { stringResource(it.label) },
            onSelect = { format -> onEdit { it.copy(format = format) } },
        )
        Text(stringResource(R.string.meeting_quality), style = MaterialTheme.typography.labelLarge)
        Choices(
            items = ContactQuality.entries,
            selection = draft.quality,
            label = { stringResource(it.label) },
            onSelect = { quality -> onEdit { it.copy(quality = quality) } },
        )
        PositiveIntegerField(
            value = draft.durationMinutes,
            label = stringResource(R.string.meeting_duration),
            onChange = { minutes -> onEdit { it.copy(durationMinutes = minutes) } },
            imeAction = ImeAction.Done,
            showClock = true,
        )
    }
}

@Composable
private fun PositiveIntegerField(
    value: String,
    label: String,
    onChange: (String) -> Unit,
    imeAction: ImeAction,
    showClock: Boolean = false,
) {
    val invalid = value.isNotEmpty() && value.positiveIntegerOrNull() == null
    Text(label, style = MaterialTheme.typography.labelLarge)
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        modifier = Modifier.fillMaxWidth().semantics { contentDescription = label },
        trailingIcon = if (showClock) {
            { Icon(painterResource(R.drawable.ic_clock), contentDescription = null) }
        } else null,
        supportingText = if (invalid) {
            { Text(stringResource(R.string.meeting_number_error)) }
        } else null,
        isError = invalid,
        singleLine = true,
        shape = MaterialTheme.shapes.small,
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
        ),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = imeAction),
    )
}
