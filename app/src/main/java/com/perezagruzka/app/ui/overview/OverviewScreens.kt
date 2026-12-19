package com.perezagruzka.app.ui.overview

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.perezagruzka.app.R
import com.perezagruzka.app.domain.Meeting
import com.perezagruzka.app.domain.ReportMeetingThreshold
import com.perezagruzka.app.domain.ReportFilter
import com.perezagruzka.app.domain.toMiniReport
import com.perezagruzka.app.ui.ScreenWithBottomAction
import com.perezagruzka.app.ui.meeting.toHomeDate
import java.time.LocalDate

@Composable
internal fun HomeScreen(
    state: MeetingsState,
    onRetry: () -> Unit,
    onRecord: () -> Unit,
    onReport: () -> Unit,
) {
    var today by remember { mutableStateOf(LocalDate.now()) }
    LifecycleResumeEffect(Unit) {
        today = LocalDate.now()
        onPauseOrDispose {}
    }
    Overview(state, onRetry) { meetings ->
        MeetingList(onRecord = onRecord, spacing = Arrangement.spacedBy(14.dp), onReport = onReport) {
            item {
                SectionHeading(
                    sectionName = stringResource(R.string.app_name),
                    title = stringResource(
                        if (meetings.isEmpty()) R.string.home_empty_title else R.string.home_energy_title
                    ),
                    subtitle = today.toHomeDate(),
                )
            }
            item {
                val latest = meetings.firstOrNull()
                if (latest == null) {
                    EmptyMeetingsCard(
                        title = stringResource(R.string.home_empty_card),
                        description = stringResource(R.string.home_empty_description),
                    )
                } else {
                    MeetingCard(latest, highlight = true)
                }
            }
            item { ReportProgress(meetings.size) }
        }
    }
}

@Composable
internal fun DiaryScreen(
    state: MeetingsState,
    onRetry: () -> Unit,
    onRecord: () -> Unit,
    onEdit: (Meeting) -> Unit,
    onDelete: (Meeting) -> Unit,
) {
    Overview(state, onRetry) { meetings ->
        MeetingList(onRecord = onRecord, spacing = Arrangement.spacedBy(12.dp)) {
            item {
                SectionHeading(
                    sectionName = stringResource(R.string.diary_title),
                    title = stringResource(R.string.diary_heading),
                )
            }
            if (meetings.isEmpty()) {
                item {
                    EmptyMeetingsCard(
                        title = stringResource(R.string.diary_empty_title),
                        description = stringResource(R.string.diary_empty_description),
                    )
                }
            }
            items(meetings, key = { it.id }) { meeting ->
                MeetingCard(meeting) {
                    val colors = MaterialTheme.colorScheme
                    val padding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilledTonalButton(
                            onClick = { onEdit(meeting) },
                            contentPadding = padding,
                        ) {
                            Icon(painterResource(R.drawable.ic_edit), null, Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text(stringResource(R.string.meeting_edit))
                        }
                        FilledTonalButton(
                            onClick = { onDelete(meeting) },
                            contentPadding = padding,
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = colors.error.copy(alpha = 0.08f),
                                contentColor = colors.error,
                            ),
                        ) {
                            Icon(painterResource(R.drawable.ic_delete), null, Modifier.size(18.dp))
                            Spacer(Modifier.size(6.dp))
                            Text(stringResource(R.string.meeting_delete))
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun DeleteMeetingDialog(
    request: MeetingDeletion,
    onCancel: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(stringResource(R.string.meeting_delete_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.meeting_delete_message, request.meeting.participant))
                if (request.failed) {
                    Text(
                        text = stringResource(R.string.meeting_delete_failed),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm, enabled = !request.inProgress) {
                Text(
                    text = stringResource(
                        if (request.inProgress) R.string.meeting_deleting else R.string.meeting_delete,
                    ),
                    color = if (request.inProgress) MaterialTheme.colorScheme.onSurfaceVariant
                    else MaterialTheme.colorScheme.error,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onCancel, enabled = !request.inProgress) {
                Text(stringResource(R.string.cancel))
            }
        },
    )
}

@Composable
internal fun ReportScreen(
    state: MeetingsState,
    onRetry: () -> Unit,
    editing: Boolean,
    onEditingChange: (Boolean) -> Unit,
) {
    var filter by rememberSaveable { mutableStateOf(ReportFilter()) }
    Overview(state, onRetry) { meetings ->
        if (meetings.size < ReportMeetingThreshold) {
            LazyColumn(Modifier.fillMaxSize(), contentPadding = overviewPadding) {
                item {
                    SectionHeading(stringResource(R.string.report_title), stringResource(R.string.report_heading))
                }
                item { ReportProgress(meetings.size) }
            }
        } else if (editing) {
            ReportFilters(meetings, filter, onBack = { onEditingChange(false) }) {
                filter = it
                onEditingChange(false)
            }
        } else {
            val report = remember(meetings, filter) { meetings.toMiniReport(filter) }
            ReportResults(report, filter, onEdit = { onEditingChange(true) }, onReset = { filter = ReportFilter() })
        }
    }
}

@Composable
private fun Overview(
    state: MeetingsState,
    onRetry: () -> Unit,
    content: @Composable (List<Meeting>) -> Unit,
) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Box(
            modifier = Modifier.widthIn(max = 520.dp).fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            when (state) {
                MeetingsState.Loading -> CircularProgressIndicator()
                MeetingsState.ReadError -> Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(stringResource(R.string.meetings_read_failed))
                    TextButton(onClick = onRetry) { Text(stringResource(R.string.try_again)) }
                }
                is MeetingsState.Data -> content(state.meetings)
            }
        }
    }
}

@Composable
internal fun SectionHeading(sectionName: String, title: String, subtitle: String? = null) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(sectionName, Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
            Image(painterResource(R.drawable.bee_mascot), contentDescription = null, modifier = Modifier.size(38.dp))
        }
        Text(title, style = MaterialTheme.typography.headlineLarge)
        if (subtitle != null) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun MeetingList(
    onRecord: () -> Unit,
    spacing: Arrangement.Vertical,
    onReport: (() -> Unit)? = null,
    content: LazyListScope.() -> Unit,
) {
    ScreenWithBottomAction(action = {
        if (onReport != null) {
            TextButton(onClick = onReport) { Text(stringResource(R.string.open_mini_report)) }
        }
        Button(onClick = onRecord, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
            Text(stringResource(R.string.record_meeting))
        }
    }) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = overviewPadding,
            verticalArrangement = spacing,
            content = content,
        )
    }
}

@Composable
private fun ReportProgress(meetingCount: Int) {
    val progress = meetingCount.coerceAtMost(ReportMeetingThreshold)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.report_collection_title),
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            text = stringResource(
                if (meetingCount < ReportMeetingThreshold) R.string.report_collection_message
                else R.string.report_collection_complete
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        LinearProgressIndicator(
            progress = { progress / ReportMeetingThreshold.toFloat() },
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            text = stringResource(R.string.report_collection_count, progress, ReportMeetingThreshold),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

internal val overviewPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp)
