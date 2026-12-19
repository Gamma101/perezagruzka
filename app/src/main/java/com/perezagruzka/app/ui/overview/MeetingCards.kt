package com.perezagruzka.app.ui.overview

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.perezagruzka.app.R
import com.perezagruzka.app.domain.EnergyRange
import com.perezagruzka.app.domain.Meeting
import com.perezagruzka.app.ui.meeting.label
import com.perezagruzka.app.ui.meeting.signedDelta
import com.perezagruzka.app.ui.meeting.toMeetingDateTime

@Composable
internal fun MeetingCard(
    meeting: Meeting,
    highlight: Boolean = false,
    actions: (@Composable () -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = if (highlight) colors.primaryContainer else colors.surface,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (highlight) {
                        Text(
                            text = stringResource(R.string.latest_meeting),
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.onSurfaceVariant,
                        )
                    }
                    Text(
                        text = meeting.participant,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = meeting.createdAt.toMeetingDateTime(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = if (highlight) colors.surface else colors.primaryContainer,
                ) {
                    Text(
                        text = stringResource(R.string.energy_delta_points, meeting.energyDelta.signedDelta()),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
            Text(
                text = stringResource(
                    R.string.meeting_card_details,
                    stringResource(meeting.format.label),
                    meeting.durationMinutes,
                    stringResource(meeting.quality.label),
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
            )
            Text(
                text = stringResource(R.string.meeting_card_attendees, meeting.participantCount),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                EnergyValue(
                    label = stringResource(R.string.energy_before),
                    value = meeting.energyBefore,
                    showScale = highlight,
                    modifier = Modifier.weight(1f),
                )
                EnergyValue(
                    label = stringResource(R.string.energy_after),
                    value = meeting.energyAfter,
                    showScale = highlight,
                    modifier = Modifier.weight(1f),
                )
            }
            actions?.invoke()
        }
    }
}

@Composable
private fun EnergyValue(label: String, value: Int, showScale: Boolean, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
        Text(
            text = value.toString(),
            style = if (showScale) MaterialTheme.typography.headlineMedium
            else MaterialTheme.typography.titleMedium,
        )
        if (showScale) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                repeat(EnergyRange.last) { index ->
                    Box(
                        Modifier.weight(1f).height(5.dp).background(
                            color = if (index < value) colors.primary else colors.surface,
                            shape = CircleShape,
                        )
                    )
                }
            }
        }
    }
}

@Composable
internal fun EmptyMeetingsCard(title: String, description: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = MaterialTheme.shapes.large,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Image(
                painter = painterResource(R.drawable.bee_mascot),
                contentDescription = null,
                modifier = Modifier.size(72.dp),
            )
            Text(title, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}
