package io.github.caffelatte23.curio.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import io.github.caffelatte23.curio.R
import io.github.caffelatte23.curio.item.ItemDraft
import io.github.caffelatte23.curio.ui.theme.CurioTheme

/** 右下のボタンと、そこから開くひとこと追加。 */
@Composable
fun QuickAdd(onAdd: (ItemDraft) -> Unit, modifier: Modifier = Modifier, openAtFirst: Boolean = false) {
    var open by rememberSaveable { mutableStateOf(openAtFirst) }
    // うっかり閉じても書きかけが消えないよう、開閉の外で持つ
    var draft by rememberSaveable(stateSaver = DraftSaver) { mutableStateOf(ItemDraft()) }
    QuickAddButton(onClick = { open = true }, modifier = modifier)
    if (open) {
        BottomSheet(onDismiss = { open = false }) {
            QuickAddForm(
                draft = draft,
                onDraftChange = { draft = it },
                onAdd = {
                    // 2度押しで2件入らないよう、開いているときだけ入れる
                    if (open) {
                        open = false
                        onAdd(draft)
                        draft = ItemDraft()
                    }
                },
                onClose = { open = false },
            )
        }
    }
}

@Composable
fun QuickAddForm(
    draft: ItemDraft,
    onDraftChange: (ItemDraft) -> Unit,
    onAdd: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val titleFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) { titleFocus.requestFocus() }
    SheetColumn(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.quick_add), Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
            IconButton(onClick = onClose) {
                Icon(
                    painterResource(R.drawable.ic_close),
                    stringResource(R.string.close),
                    tint = CurioTheme.colors.sub,
                )
            }
        }
        DraftForm(draft, onDraftChange, titleModifier = Modifier.focusRequester(titleFocus))
        MainButton(stringResource(R.string.add_to_box), onAdd, enabled = draft.isValid)
    }
}
