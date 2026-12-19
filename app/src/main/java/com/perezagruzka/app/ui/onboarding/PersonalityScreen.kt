package com.perezagruzka.app.ui.onboarding

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.perezagruzka.app.R
import com.perezagruzka.app.domain.PersonalityType
import com.perezagruzka.app.ui.ScreenWithBottomAction

private enum class PersonalityOption(
    val type: PersonalityType,
    @get:StringRes val title: Int,
    @get:StringRes val description: Int,
) {
    INTROVERT(PersonalityType.INTROVERT, R.string.introvert, R.string.introvert_description),
    AMBIVERT(PersonalityType.AMBIVERT, R.string.ambivert, R.string.ambivert_description),
    EXTROVERT(PersonalityType.EXTROVERT, R.string.extrovert, R.string.extrovert_description),
}

@Composable
internal fun PersonalityScreen(
    saving: Boolean,
    saveFailed: Boolean,
    onBack: () -> Unit,
    onContinue: (PersonalityType) -> Unit,
) {
    var selectedType by rememberSaveable { mutableStateOf<PersonalityType?>(null) }
    BackHandler(enabled = saving) {}
    ScreenWithBottomAction(action = {
        Button(
            onClick = { selectedType?.let(onContinue) },
            enabled = selectedType != null && !saving,
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
        ) {
            Text(stringResource(if (saving) R.string.saving_personality else R.string.onboarding_continue))
        }
    }) {
        Column(
            modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth()
                .verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val backLabel = stringResource(R.string.go_back)
                IconButton(onClick = onBack, enabled = !saving) {
                    Text(
                        text = "←",
                        style = MaterialTheme.typography.headlineMedium,
                        modifier = Modifier.clearAndSetSemantics { contentDescription = backLabel },
                    )
                }
                Text(
                    text = stringResource(R.string.personality_title),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.personality_question),
                    style = MaterialTheme.typography.headlineLarge,
                )
                Text(
                    text = stringResource(R.string.personality_prompt),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Column(
                modifier = Modifier.selectableGroup(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                PersonalityOption.entries.forEach { option ->
                    PersonalityCard(
                        option = option,
                        selected = selectedType == option.type,
                        enabled = !saving,
                        onSelect = { selectedType = option.type },
                    )
                }
            }
            if (saveFailed) {
                Text(
                    text = stringResource(R.string.personality_save_failed),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

@Composable
private fun PersonalityCard(
    option: PersonalityOption,
    selected: Boolean,
    enabled: Boolean,
    onSelect: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.medium
    Surface(
        modifier = Modifier.fillMaxWidth().clip(shape).selectable(
            selected = selected,
            enabled = enabled,
            role = Role.RadioButton,
            onClick = onSelect,
        ),
        shape = shape,
        color = if (selected) colors.primaryContainer else colors.surface,
        border = BorderStroke(1.dp, if (selected) colors.primary else colors.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(option.title),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = stringResource(option.description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
            }
            RadioButton(selected = selected, onClick = null, enabled = enabled)
        }
    }
}
