package io.github.caffelatte23.curio.share

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import io.github.caffelatte23.curio.R
import io.github.caffelatte23.curio.item.ItemDraft
import io.github.caffelatte23.curio.ui.AppMark
import io.github.caffelatte23.curio.ui.BottomSheet
import io.github.caffelatte23.curio.ui.DraftForm
import io.github.caffelatte23.curio.ui.DraftSaver
import io.github.caffelatte23.curio.ui.MainButton
import io.github.caffelatte23.curio.ui.SheetColumn
import io.github.caffelatte23.curio.ui.SubButton
import io.github.caffelatte23.curio.ui.theme.CurioTheme
import io.github.caffelatte23.curio.ui.theme.Spacing
import io.github.caffelatte23.curio.ui.theme.dashedCard

/** 共有元の画面の上に、下から出す。 */
@Composable
fun ShareReceive(shared: SharedText, onAdd: (ItemDraft) -> Unit, onCancel: () -> Unit, modifier: Modifier = Modifier) {
    BottomSheet(onDismiss = onCancel, modifier = modifier) { ShareForm(shared, onAdd, onCancel) }
}

@Composable
fun ShareForm(shared: SharedText, onAdd: (ItemDraft) -> Unit, onCancel: () -> Unit, modifier: Modifier = Modifier) {
    var draft by rememberSaveable(stateSaver = DraftSaver) { mutableStateOf(shared.draft) }
    val colors = CurioTheme.colors
    SheetColumn(modifier) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(Spacing.Medium),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppMark(icon = R.drawable.ic_source_share)
            Column {
                Text(stringResource(R.string.add_to_box), style = MaterialTheme.typography.titleLarge)
                Text(
                    stringResource(R.string.shared_text),
                    color = colors.muted,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
        if (shared.text.isNotEmpty()) {
            Text(
                shared.text,
                Modifier
                    .fillMaxWidth()
                    .dashedCard(MaterialTheme.shapes.medium)
                    .padding(horizontal = Spacing.Large, vertical = Spacing.Medium),
                color = colors.sub,
                // 長い記事の全文が届いても、下の入力欄が遠くならないようにする
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        DraftForm(
            draft,
            onDraftChange = { draft = it },
            titleHint = if (shared.titleFromFirstLine) stringResource(R.string.title_from_first_line) else null,
            showField = false,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.Medium)) {
            SubButton(stringResource(R.string.cancel), onCancel, Modifier.weight(1f))
            MainButton(
                stringResource(R.string.add_to_box),
                onClick = { onAdd(draft) },
                modifier = Modifier.weight(2f),
                enabled = draft.isValid,
            )
        }
    }
}
