package io.github.caffelatte23.curio.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import io.github.caffelatte23.curio.R
import io.github.caffelatte23.curio.item.ItemDraft
import io.github.caffelatte23.curio.item.ItemSize
import io.github.caffelatte23.curio.ui.theme.Spacing

/** ひとこと追加と共有で受け取るで使う入力欄。 */
@Composable
fun DraftForm(
    draft: ItemDraft,
    onDraftChange: (ItemDraft) -> Unit,
    modifier: Modifier = Modifier,
    titleModifier: Modifier = Modifier,
    showField: Boolean = true,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(Spacing.Large)) {
        OutlinedTextField(
            value = draft.title,
            onValueChange = { onDraftChange(draft.copy(title = it)) },
            modifier = titleModifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.item_title)) },
            placeholder = { Text(stringResource(R.string.quick_add_title_hint)) },
        )
        OutlinedTextField(
            value = draft.line,
            onValueChange = { onDraftChange(draft.copy(line = it)) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(optional(R.string.item_line)) },
            placeholder = { Text(stringResource(R.string.quick_add_line_hint)) },
            minLines = 3,
        )
        if (showField) {
            Choice(
                label = optional(R.string.item_field),
                options = stringArrayResource(R.array.fields).toList(),
                selected = draft.field,
                onSelect = { onDraftChange(draft.copy(field = it)) },
                text = { it },
            )
        }
        Choice(
            label = optional(R.string.item_size),
            options = ItemSize.entries,
            selected = draft.size,
            onSelect = { onDraftChange(draft.copy(size = it)) },
            text = { stringResource(it.label) },
        )
    }
}

/** 1つだけ選ぶ。選んだものをもう一度押すと外れる。 */
@Composable
private fun <T : Any> Choice(
    label: String,
    options: List<T>,
    selected: T?,
    onSelect: (T?) -> Unit,
    text: @Composable (T) -> String,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        Text(label)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.Small)) {
            options.forEach { option ->
                FilterChip(
                    selected = option == selected,
                    onClick = { onSelect(option.takeIf { it != selected }) },
                    label = { Text(text(option)) },
                )
            }
        }
    }
}

@Composable
private fun optional(label: Int) = stringResource(R.string.optional, stringResource(label))
