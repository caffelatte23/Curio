package io.github.caffelatte23.curio.share

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import io.github.caffelatte23.curio.R
import io.github.caffelatte23.curio.item.ItemDraft
import io.github.caffelatte23.curio.ui.DraftForm
import io.github.caffelatte23.curio.ui.DraftSaver
import io.github.caffelatte23.curio.ui.clearTopBar
import io.github.caffelatte23.curio.ui.theme.Backdrop
import io.github.caffelatte23.curio.ui.theme.Spacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareReceive(initial: ItemDraft, onAdd: (ItemDraft) -> Unit, onCancel: () -> Unit, modifier: Modifier = Modifier) {
    var draft by rememberSaveable(stateSaver = DraftSaver) { mutableStateOf(initial) }
    Scaffold(
        modifier = modifier,
        topBar = { TopAppBar({ Text(stringResource(R.string.add_to_box)) }, colors = clearTopBar()) },
    ) { padding ->
        Backdrop()
        Column(
            Modifier.padding(
                padding,
            ).consumeWindowInsets(padding).imePadding().verticalScroll(rememberScrollState()).padding(Spacing.Large),
            verticalArrangement = Arrangement.spacedBy(Spacing.Large),
        ) {
            DraftForm(draft, onDraftChange = { draft = it }, showField = false)
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.Small)) {
                OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.cancel))
                }
                Button(onClick = { onAdd(draft) }, modifier = Modifier.weight(1f), enabled = draft.isValid) {
                    Text(stringResource(R.string.add_to_box))
                }
            }
        }
    }
}
