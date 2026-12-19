package com.perezagruzka.app.ui.overview

import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.ui.platform.LocalConfiguration
import java.time.Instant
import java.time.ZoneOffset
import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.perezagruzka.app.R
import com.perezagruzka.app.domain.Meeting
import com.perezagruzka.app.domain.ReportFilter
import com.perezagruzka.app.domain.ReportPeriod
import com.perezagruzka.app.ui.ScreenWithBottomAction
import com.perezagruzka.app.ui.Choices
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val russian = Locale.forLanguageTag("ru")

private fun LocalDate.label(): String {
    val pattern = if (year == LocalDate.now().year) "d MMMM" else "d MMMM yyyy"
    return format(DateTimeFormatter.ofPattern(pattern, russian))
}

@Composable
private fun ReportPeriod.label(): String =
    if (limit == null) stringResource(R.string.report_all_time)
    else stringResource(R.string.report_last_meetings, limit)

@Composable
internal fun ReportFilter.periodLabel(): String = when {
    from == null && to == null -> period.label()
    from == null -> stringResource(R.string.filter_until, to!!.label())
    to == null -> stringResource(R.string.filter_since, from.label())
    from == to -> from.label()
    from.year == to.year && from.month == to.month -> "${from.dayOfMonth}–${to.label()}"
    else -> "${from.label()} – ${to.label()}"
}

@Composable
internal fun FilterField(label: String, value: String, modifier: Modifier, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier,
        onClick = onClick,
        color = colors.primaryContainer,
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.35f)),
    ) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.labelMedium, color = colors.primary)
                Text(value, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            Text("›", style = MaterialTheme.typography.headlineMedium, color = colors.primary)
        }
    }
}

@Composable
internal fun ReportFilters(
    meetings: List<Meeting>,
    initial: ReportFilter,
    onBack: () -> Unit,
    onApply: (ReportFilter) -> Unit,
) {
    var draft by rememberSaveable { mutableStateOf(initial) }
    var pickingStart by rememberSaveable { mutableStateOf<Boolean?>(null) }
    val names = remember(meetings) { meetings.map { it.participant }.distinctBy { it.lowercase() } }
    val from = draft.from
    val to = draft.to
    val invalid = from != null && to != null && from > to
    BackHandler(onBack = onBack)

    pickingStart?.let { start ->
        val date = (if (start) from ?: to else to ?: from) ?: LocalDate.now()
        ReportCalendar(date, onDismiss = { pickingStart = null }) { selected ->
            draft = if (start) draft.copy(from = selected, period = ReportPeriod.ALL)
            else draft.copy(to = selected, period = ReportPeriod.ALL)
            pickingStart = null
        }
    }

    ScreenWithBottomAction(action = {
        TextButton(onClick = { draft = ReportFilter() }) { Text(stringResource(R.string.filter_reset)) }
        Button(
            onClick = { onApply(draft) },
            enabled = !invalid,
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
        ) {
            Text(stringResource(R.string.filter_apply), style = MaterialTheme.typography.titleMedium)
        }
    }) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = overviewPadding,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                SectionHeading(
                    stringResource(R.string.report_title),
                    stringResource(R.string.filter_title),
                    stringResource(R.string.filter_prompt),
                )
            }
            item {
                Text(stringResource(R.string.filter_period), Modifier.padding(top = 12.dp), style = MaterialTheme.typography.titleMedium)
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilterField(stringResource(R.string.filter_from), from?.label() ?: stringResource(R.string.filter_date), Modifier.weight(1f)) {
                        pickingStart = true
                    }
                    FilterField(stringResource(R.string.filter_to), to?.label() ?: stringResource(R.string.filter_date), Modifier.weight(1f)) {
                        pickingStart = false
                    }
                }
            }
            if (invalid) {
                item { Text(stringResource(R.string.filter_invalid), color = MaterialTheme.colorScheme.error) }
            }
            item {
                Choices(
                    items = ReportPeriod.entries,
                    selection = draft.period.takeIf { from == null && to == null },
                    label = { it.label() },
                    onSelect = { draft = draft.copy(from = null, to = null, period = it) },
                )
            }
            item { Text(stringResource(R.string.filter_person), style = MaterialTheme.typography.titleMedium) }
            item {
                PersonOption(stringResource(R.string.filter_all), draft.participant == null) {
                    draft = draft.copy(participant = null)
                }
            }
            items(names) { name ->
                PersonOption(name, name.equals(draft.participant, ignoreCase = true)) {
                    draft = draft.copy(participant = name)
                }
            }
        }
    }
}

@Composable
private fun PersonOption(name: String, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        selected = selected,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        shape = MaterialTheme.shapes.small,
        color = if (selected) colors.primaryContainer else colors.surface,
        border = BorderStroke(1.dp, if (selected) colors.primary.copy(alpha = 0.35f) else colors.outlineVariant),
    ) {
        Row(
            Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(name, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
            if (selected) Text(stringResource(R.string.filter_selected), style = MaterialTheme.typography.labelMedium)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReportCalendar(date: LocalDate, onDismiss: () -> Unit, onSelect: (LocalDate) -> Unit) {
    val context = LocalContext.current
    val configuration = remember(context) {
        Configuration(context.resources.configuration).apply { setLocale(russian) }
    }
    CompositionLocalProvider(LocalConfiguration provides configuration) {
        // Material DatePicker represents each calendar day as midnight UTC.
        val state = rememberDatePickerState(
            initialSelectedDateMillis = date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
        )
        DatePickerDialog(
            onDismissRequest = onDismiss,
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { onSelect(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()) }
                }) { Text(stringResource(android.R.string.ok)) }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
            },
        ) {
            DatePicker(state = state, title = null, headline = null, showModeToggle = false)
        }
    }
}
