package io.github.caffelatte23.curio.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.LifecycleStartEffect
import io.github.caffelatte23.curio.R
import io.github.caffelatte23.curio.item.ItemEntity
import io.github.caffelatte23.curio.item.ItemState
import io.github.caffelatte23.curio.ui.theme.Spacing

/** 案の詳細。書いた文は、画面を離れるときに [onEdit] で保存する。 */
@Composable
fun ItemDetail(
    item: ItemEntity,
    onEdit: ((ItemEntity) -> ItemEntity) -> Unit,
    onMove: (ItemState) -> Unit,
    modifier: Modifier = Modifier,
) {
    var title by rememberSaveable { mutableStateOf(item.title) }
    var line by rememberSaveable { mutableStateOf(item.line) }
    var note by rememberSaveable { mutableStateOf(item.note) }

    val currentOnEdit by rememberUpdatedState(onEdit)
    LifecycleStartEffect(item.id) {
        onStopOrDispose {
            // 題名は空にできない。空にしたときは元の題名のままにする
            currentOnEdit { it.copy(title = title.trim().ifEmpty { it.title }, line = line.trim(), note = note.trim()) }
        }
    }

    Column(
        modifier.imePadding().verticalScroll(rememberScrollState()).padding(Spacing.Large),
        verticalArrangement = Arrangement.spacedBy(Spacing.Large),
    ) {
        Text(listOf(stringResource(item.state.label), itemMeta(item)).joinToString(stringResource(R.string.separator)))
        Field(title, { title = it }, stringResource(R.string.item_title))
        Field(line, { line = it }, stringResource(R.string.item_line), minLines = 2)
        Field(note, { note = it }, stringResource(R.string.item_note), minLines = 4)
        item.state.next.forEach { target ->
            if (target == ItemState.Box) {
                OutlinedButton(onClick = { onMove(target) }, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.return_to_box))
                }
            } else {
                Button(onClick = { onMove(target) }, modifier = Modifier.fillMaxWidth()) {
                    Text(moveText(target))
                }
            }
        }
    }
}

@Composable
private fun Field(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    minLines: Int = 1,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        label = { Text(label) },
        minLines = minLines,
    )
}

@Composable
private fun moveText(target: ItemState): String = if (target == ItemState.Started) {
    stringResource(R.string.start)
} else {
    stringResource(R.string.advance_to, stringResource(target.label))
}
