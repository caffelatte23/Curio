package io.github.caffelatte23.curio.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import io.github.caffelatte23.curio.R
import io.github.caffelatte23.curio.item.ItemEntity
import io.github.caffelatte23.curio.item.ItemState
import io.github.caffelatte23.curio.item.idleDays
import io.github.caffelatte23.curio.item.isStale
import io.github.caffelatte23.curio.ui.theme.Spacing
import java.time.Instant

/** 進行中を状態ごとに並べる。[items] が null のあいだは読み込み中。 */
@Composable
fun ProgressList(
    items: List<ItemEntity>?,
    now: Instant,
    onItemClick: (ItemEntity) -> Unit,
    onReturnToBox: (ItemEntity) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    if (items == null) return
    if (items.isEmpty()) {
        EmptyMessage(stringResource(R.string.progress_empty), modifier.padding(contentPadding))
        return
    }
    val (inProgress, done) = items.partition { it.state.isInProgress }
    var doneOpen by rememberSaveable { mutableStateOf(false) }
    LazyColumn(modifier.fillMaxSize(), contentPadding = contentPadding) {
        items(inProgress.filter { it.isStale(now) }, key = { "stale-${it.id}" }) { item ->
            StaleCard(item, now, onReturnToBox = { onReturnToBox(item) })
        }
        inProgress.groupBy { it.state }.toSortedMap().forEach { (state, group) ->
            item(key = state.name) { GroupTitle(state, group.size) }
            items(group, key = { it.id }) { item ->
                ItemRow(item, movedText(item.idleDays(now)), onClick = { onItemClick(item) })
            }
        }
        if (done.isNotEmpty()) {
            item(key = ItemState.Done.name) {
                ListItem(
                    onClick = { doneOpen = !doneOpen },
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                    trailingContent = {
                        Icon(
                            painterResource(R.drawable.ic_expand),
                            stringResource(if (doneOpen) R.string.collapse else R.string.expand),
                            Modifier.rotate(if (doneOpen) 180f else 0f),
                        )
                    },
                ) {
                    Text(stringResource(R.string.group_count, stringResource(R.string.state_done), done.size))
                }
            }
            if (doneOpen) {
                items(done, key = { it.id }) { item ->
                    ItemRow(item, shortDate(item.updatedAt), onClick = { onItemClick(item) })
                }
            }
        }
    }
}

@Composable
private fun GroupTitle(state: ItemState, count: Int, modifier: Modifier = Modifier) {
    Text(
        stringResource(R.string.group_count, stringResource(state.label), count),
        modifier.padding(start = Spacing.Large, top = Spacing.Large, end = Spacing.Large),
        style = MaterialTheme.typography.titleSmall,
    )
}

@Composable
private fun StaleCard(item: ItemEntity, now: Instant, onReturnToBox: () -> Unit, modifier: Modifier = Modifier) {
    Card(modifier.fillMaxWidth().padding(horizontal = Spacing.Large, vertical = Spacing.Tiny)) {
        Text(
            stringResource(R.string.stale, item.title, item.idleDays(now)),
            Modifier.padding(start = Spacing.Large, top = Spacing.Medium, end = Spacing.Large),
        )
        TextButton(onClick = onReturnToBox, modifier = Modifier.padding(horizontal = Spacing.Tiny)) {
            Text(stringResource(R.string.return_to_box))
        }
    }
}

@Composable
private fun movedText(days: Int): String =
    if (days == 0) stringResource(R.string.moved_today) else stringResource(R.string.moved_days_ago, days)
