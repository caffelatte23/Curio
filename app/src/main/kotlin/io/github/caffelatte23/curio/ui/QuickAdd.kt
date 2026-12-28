package io.github.caffelatte23.curio.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import io.github.caffelatte23.curio.R
import io.github.caffelatte23.curio.item.ItemDraft
import io.github.caffelatte23.curio.ui.theme.Spacing

@Composable
fun QuickAdd(onAdd: (ItemDraft) -> Unit, modifier: Modifier = Modifier) {
    var draft by rememberSaveable(stateSaver = DraftSaver) { mutableStateOf(ItemDraft()) }
    val titleFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) { titleFocus.requestFocus() }
    Column(
        modifier.imePadding().verticalScroll(rememberScrollState()).padding(Spacing.Large),
        verticalArrangement = Arrangement.spacedBy(Spacing.Large),
    ) {
        DraftForm(draft, onDraftChange = { draft = it }, titleModifier = Modifier.focusRequester(titleFocus))
        Button(onClick = { onAdd(draft) }, modifier = Modifier.fillMaxWidth(), enabled = draft.isValid) {
            Text(stringResource(R.string.add_to_box))
        }
    }
}
