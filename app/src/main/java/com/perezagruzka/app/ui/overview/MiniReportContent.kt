package com.perezagruzka.app.ui.overview

import android.content.res.Configuration
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.TextButton
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.sp
import com.perezagruzka.app.domain.ReportFilter
import com.perezagruzka.app.domain.Meeting
import com.perezagruzka.app.ui.meeting.label
import com.perezagruzka.app.ui.meeting.toShortMeetingTime
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.perezagruzka.app.R
import com.perezagruzka.app.domain.EnergyChange
import com.perezagruzka.app.domain.MiniReport
import com.perezagruzka.app.ui.meeting.signedDelta
import com.perezagruzka.app.ui.meeting.toMeetingDateTime
import com.perezagruzka.app.ui.theme.EnergyDropBar
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

@Composable
internal fun ReportResults(
    report: MiniReport?,
    filter: ReportFilter,
    onEdit: () -> Unit,
    onReset: () -> Unit,
) {
    val context = LocalContext.current
    val resources = remember(context) {
        val configuration = Configuration(context.resources.configuration).apply {
            setLocale(Locale.forLanguageTag("ru"))
        }
        context.createConfigurationContext(configuration).resources
    }
    val period = filter.periodLabel()
    val count = report?.meetingCount ?: 0
    val countLabel = resources.getQuantityString(R.plurals.filter_count, count, count)
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = overviewPadding,
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            SectionHeading(
                stringResource(R.string.report_title),
                stringResource(R.string.report_heading),
                stringResource(R.string.filter_subtitle, period, countLabel),
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterField(stringResource(R.string.filter_period), period, Modifier.weight(1f), onEdit)
                FilterField(
                    stringResource(R.string.filter_person),
                    filter.participant ?: stringResource(R.string.filter_all),
                    Modifier.weight(1f),
                    onEdit,
                )
            }
        }
        if (report == null) {
            item {
                Text(stringResource(R.string.filter_empty), style = MaterialTheme.typography.titleMedium)
                TextButton(onClick = onReset) { Text(stringResource(R.string.filter_reset)) }
            }
        } else {
            item {
                val units = resources.getQuantityString(R.plurals.report_points, abs(report.averageDelta.toInt()))
                ReportSummary(report, units)
            }
            if (count > 1) {
                item { EnergyChart(report.energyChanges) }
            }
            item {
                Text(
                    stringResource(if (count == 1) R.string.filter_single_title else R.string.filter_list_title),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            items(report.meetings, key = { it.id }) { meeting -> ReportMeeting(meeting) }
            item {
                if (count == 1) {
                    Text(stringResource(R.string.filter_single), style = MaterialTheme.typography.titleLarge)
                }
                Text(
                    stringResource(if (count == 1) R.string.filter_single_note else R.string.report_sample_note),
                    modifier = Modifier.padding(top = 8.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ReportMeeting(meeting: Meeting) {
    val colors = MaterialTheme.colorScheme
    val caption = MaterialTheme.typography.bodySmall
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(meeting.createdAt.toShortMeetingTime(), style = caption, color = colors.onSurfaceVariant)
            Text(meeting.participant, style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(R.string.meeting_card_details, stringResource(meeting.format.label),
                    meeting.durationMinutes, stringResource(meeting.quality.label)),
                style = caption,
                color = colors.onSurfaceVariant,
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(meeting.energyDelta.signedDelta(), style = MaterialTheme.typography.headlineSmall)
            Text(stringResource(R.string.filter_values, meeting.energyBefore, meeting.energyAfter), style = caption)
        }
    }
    HorizontalDivider(Modifier.padding(top = 14.dp), color = colors.outlineVariant)
}

@Composable
private fun ReportSummary(report: MiniReport, units: String) {
    val average = remember(report.averageDelta) { report.averageDelta.formatAverageDelta() }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = MaterialTheme.shapes.large,
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.report_average).uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(average, style = MaterialTheme.typography.displayMedium, fontSize = 50.sp)
                Text(if (report.meetingCount == 1) units else stringResource(R.string.report_units),
                    modifier = Modifier.padding(bottom = 8.dp))
            }
            if (report.meetingCount == 1) {
                Text(stringResource(R.string.filter_scale), style = MaterialTheme.typography.bodyMedium)
            } else {
                CountRow(stringResource(R.string.report_total), report.meetingCount)
                CountRow(stringResource(R.string.report_charging), report.chargingCount)
                CountRow(stringResource(R.string.report_draining), report.drainingCount)
                CountRow(stringResource(R.string.report_neutral), report.neutralCount)
            }
        }
    }
}

@Composable
private fun CountRow(label: String, count: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        Text(count.toString(), style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
internal fun EnergyChart(changes: List<EnergyChange>) {
    val scale = remember(changes) { changes.maxOf { abs(it.delta) }.coerceAtLeast(3) }
    val captionStyle = MaterialTheme.typography.labelMedium
    val captionColor = MaterialTheme.colorScheme.onSurfaceVariant
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(R.string.report_chart_title), style = MaterialTheme.typography.titleMedium)
        Text(
            text = stringResource(R.string.report_chart_caption),
            style = captionStyle,
            color = captionColor,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier.height(plotHeight).clearAndSetSemantics {},
            ) {
                Text(scale.signedDelta(), modifier = Modifier.align(Alignment.TopEnd), style = captionStyle)
                Text("0", modifier = Modifier.align(Alignment.CenterEnd), style = captionStyle)
                Text((-scale).signedDelta(), modifier = Modifier.align(Alignment.BottomEnd), style = captionStyle)
            }
            BoxWithConstraints(modifier = Modifier.weight(1f)) {
                val minimumWidth = 44.dp
                val barWidth = (maxWidth / changes.size.coerceAtMost(7)).coerceAtLeast(minimumWidth)
                val canScroll = changes.size > 7 || minimumWidth * changes.size > maxWidth
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    LazyRow(modifier = Modifier.fillMaxWidth(), userScrollEnabled = canScroll) {
                        itemsIndexed(changes, key = { _, point -> point.meetingId }) { index, point ->
                            val label = stringResource(
                                R.string.report_chart_point,
                                index + 1,
                                point.createdAt.toMeetingDateTime(),
                                point.delta.signedDelta(),
                            )
                            Column(
                                modifier = Modifier.width(barWidth)
                                    .clearAndSetSemantics { contentDescription = label },
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                EnergyBar(delta = point.delta, scale = scale)
                                Text(
                                    text = (index + 1).toString(),
                                    style = captionStyle,
                                    color = captionColor,
                                )
                            }
                        }
                    }
                    if (canScroll) {
                        Text(
                            text = stringResource(R.string.report_chart_scroll),
                            style = captionStyle,
                            color = captionColor,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EnergyBar(delta: Int, scale: Int) {
    val colors = MaterialTheme.colorScheme
    val baseline = colors.outlineVariant
    val fill = if (delta < 0) EnergyDropBar else colors.primary
    Canvas(modifier = Modifier.fillMaxWidth().height(plotHeight)) {
        val zero = size.height / 2f
        drawLine(baseline, Offset(0f, zero), Offset(size.width, zero), strokeWidth = 1.dp.toPx())
        if (delta == 0) {
            drawCircle(fill, radius = 3.dp.toPx(), center = Offset(size.width / 2f, zero))
        } else {
            val height = (zero - 8.dp.toPx()) * abs(delta) / scale
            val width = 32.dp.toPx().coerceAtMost(size.width * 0.62f)
            drawRoundRect(
                color = fill,
                topLeft = Offset((size.width - width) / 2f, if (delta > 0) zero - height else zero),
                size = Size(width, height),
                cornerRadius = CornerRadius(3.dp.toPx()),
            )
        }
    }
}

private fun Double.formatAverageDelta(): String {
    val formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("ru")).apply {
        minimumFractionDigits = 0
        maximumFractionDigits = 1
    }
    val magnitude = formatter.format(abs(this))
    return when {
        magnitude == formatter.format(0) -> magnitude
        this > 0 -> "+$magnitude"
        else -> "−$magnitude"
    }
}

private val plotHeight = 136.dp
