package io.github.caffelatte23.curio.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import io.github.caffelatte23.curio.R
import io.github.caffelatte23.curio.item.ItemDraft
import io.github.caffelatte23.curio.item.ItemSize
import io.github.caffelatte23.curio.ui.theme.CurioTheme
import io.github.caffelatte23.curio.ui.theme.Sizes
import io.github.caffelatte23.curio.ui.theme.Spacing
import io.github.caffelatte23.curio.ui.theme.accentTint

/** ひとこと追加と共有で受け取るで使う入力欄。 */
@Composable
fun DraftForm(
    draft: ItemDraft,
    onDraftChange: (ItemDraft) -> Unit,
    modifier: Modifier = Modifier,
    titleModifier: Modifier = Modifier,
    titleHint: String? = null,
    showField: Boolean = true,
) {
    val optional = stringResource(R.string.optional)
    Column(modifier, verticalArrangement = Arrangement.spacedBy(Spacing.Large)) {
        Labeled(stringResource(R.string.item_title), titleHint) {
            InputField(
                value = draft.title,
                onValueChange = { onDraftChange(draft.copy(title = it)) },
                label = stringResource(R.string.item_title),
                placeholder = stringResource(R.string.quick_add_title_hint),
                modifier = titleModifier,
            )
        }
        Labeled(stringResource(R.string.item_line), optional) {
            InputField(
                value = draft.line,
                onValueChange = { onDraftChange(draft.copy(line = it)) },
                label = stringResource(R.string.item_line),
                placeholder = stringResource(R.string.quick_add_line_hint),
                minLines = 3,
            )
        }
        if (showField) {
            Labeled(stringResource(R.string.item_field), optional) {
                FieldChoice(draft.field, onSelect = { onDraftChange(draft.copy(field = it)) })
            }
        }
        Labeled(stringResource(R.string.item_size), optional) {
            SizeChoice(draft.size, onSelect = { onDraftChange(draft.copy(size = it)) })
        }
    }
}

@Composable
private fun Labeled(label: String, hint: String?, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.Small)) {
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.Small)) {
            Text(
                label,
                Modifier.alignByBaseline(),
                color = CurioTheme.colors.sub,
                style = MaterialTheme.typography.titleSmall,
            )
            if (hint != null) {
                Text(
                    hint,
                    Modifier.alignByBaseline(),
                    color = CurioTheme.colors.muted,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
        content()
    }
}

@Composable
internal fun InputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    modifier: Modifier = Modifier,
    minLines: Int = 1,
    singleLine: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
) {
    val colors = CurioTheme.colors
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth().semantics { contentDescription = label },
        placeholder = { Text(placeholder, style = MaterialTheme.typography.bodyLarge) },
        textStyle = MaterialTheme.typography.bodyLarge,
        minLines = minLines,
        singleLine = singleLine,
        keyboardOptions = keyboardOptions,
        shape = MaterialTheme.shapes.medium,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = colors.surface,
            unfocusedContainerColor = colors.surface,
            focusedPlaceholderColor = colors.muted,
            unfocusedPlaceholderColor = colors.muted,
            focusedBorderColor = colors.gold,
            unfocusedBorderColor = colors.dash,
        ),
    )
}

/** 選んだものをもう一度押すと外れる。[SizeChoice] も同じ。 */
@Composable
private fun FieldChoice(selected: String?, onSelect: (String?) -> Unit) {
    val colors = CurioTheme.colors
    FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.Small)) {
        stringArrayResource(R.array.fields).forEach { field ->
            val on = field == selected
            FilterChip(
                selected = on,
                onClick = { onSelect(field.takeUnless { on }) },
                label = { Text(field) },
                shape = CircleShape,
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = colors.glass,
                    labelColor = colors.sub,
                    selectedContainerColor = accentTint(),
                    selectedLabelColor = colors.gold,
                ),
                border = BorderStroke(Sizes.Hairline, if (on) colors.gold else colors.dash),
            )
        }
    }
}

@Composable
private fun SizeChoice(selected: ItemSize?, onSelect: (ItemSize?) -> Unit) {
    val colors = CurioTheme.colors
    Row(
        Modifier
            .fillMaxWidth()
            .background(colors.surface, MaterialTheme.shapes.medium)
            .border(Sizes.Hairline, colors.dash, MaterialTheme.shapes.medium)
            .padding(Spacing.Tiny)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(Spacing.Tiny),
    ) {
        ItemSize.entries.forEach { size ->
            val on = size == selected
            Box(
                Modifier
                    .weight(1f)
                    .clip(MaterialTheme.shapes.small)
                    .background(if (on) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent)
                    .selectable(on, role = Role.RadioButton, onClick = { onSelect(size.takeUnless { on }) })
                    .heightIn(min = Sizes.Segment),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    stringResource(size.label),
                    color = if (on) colors.ink else colors.sub,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}
