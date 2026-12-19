package com.perezagruzka.app.ui.meeting

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.perezagruzka.app.R
import com.perezagruzka.app.domain.EnergyRange
import kotlin.math.roundToInt

@Composable
internal fun MeetingEnergyScreen(
    state: MeetingFormState,
    isEditingMeeting: Boolean,
    onBeforeChange: (Int) -> Unit,
    onAfterChange: (Int) -> Unit,
    onBack: () -> Unit,
    onSave: () -> Unit,
) {
    val draft = state.draft
    val editing = state.status != SaveStatus.SAVING && state.status != SaveStatus.SAVED
    BackHandler(enabled = !editing) {}
    MeetingStep(
        step = 2,
        title = stringResource(R.string.meeting_energy_title),
        onBack = onBack,
        isEditingMeeting = isEditingMeeting,
        action = {
            Button(
                onClick = onSave,
                enabled = editing && draft.contextValid,
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
            ) {
                Text(
                    stringResource(
                        when {
                            state.status == SaveStatus.SAVING -> R.string.meeting_saving
                            isEditingMeeting -> R.string.meeting_save_changes
                            else -> R.string.meeting_save
                        }
                    )
                )
            }
        },
        backEnabled = editing,
    ) {
        Text(
            text = stringResource(
                R.string.meeting_energy_context,
                draft.participant.trim(),
                draft.durationMinutes.trim(),
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(stringResource(R.string.energy_scale_low), style = MaterialTheme.typography.labelSmall)
            Text(stringResource(R.string.energy_scale_high), style = MaterialTheme.typography.labelSmall)
        }
        EnergySlider(
            title = stringResource(R.string.energy_before),
            value = draft.energyBefore,
            enabled = editing,
            onChange = onBeforeChange,
        )
        EnergySlider(
            title = stringResource(R.string.energy_after),
            value = draft.energyAfter,
            enabled = editing,
            onChange = onAfterChange,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.meeting_energy_delta),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
            )
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                Text(
                    text = stringResource(R.string.energy_delta_points, draft.energyDelta.signedDelta()),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
        if (state.status == SaveStatus.FAILED) {
            Text(
                text = stringResource(R.string.meeting_save_failed),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun EnergySlider(
    title: String,
    value: Int,
    enabled: Boolean,
    onChange: (Int) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(title, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                Text(value.toString(), style = MaterialTheme.typography.headlineMedium)
            }
            Slider(
                value = value.toFloat(),
                onValueChange = { onChange(it.roundToInt()) },
                enabled = enabled,
                valueRange = EnergyRange.first.toFloat()..EnergyRange.last.toFloat(),
                steps = EnergyRange.last - EnergyRange.first - 1,
                modifier = Modifier.fillMaxWidth().semantics { contentDescription = title },
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp).clearAndSetSemantics {},
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                EnergyRange.forEach { point ->
                    Text(
                        text = point.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
