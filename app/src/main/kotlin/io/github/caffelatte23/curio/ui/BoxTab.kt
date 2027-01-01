package io.github.caffelatte23.curio.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import io.github.caffelatte23.curio.R
import io.github.caffelatte23.curio.item.ItemEntity
import io.github.caffelatte23.curio.item.ItemSource
import io.github.caffelatte23.curio.item.ItemState
import io.github.caffelatte23.curio.ui.theme.Corners
import io.github.caffelatte23.curio.ui.theme.CurioTheme
import io.github.caffelatte23.curio.ui.theme.Sizes
import io.github.caffelatte23.curio.ui.theme.Spacing
import io.github.caffelatte23.curio.ui.theme.coverSurface
import io.github.caffelatte23.curio.ui.theme.glassCard
import io.github.caffelatte23.curio.ui.theme.plainTile

/** 届いた案と箱の一覧。[items] が null のあいだは読み込み中。 */
@Composable
fun BoxList(
    items: List<ItemEntity>?,
    onItemClick: (ItemEntity) -> Unit,
    onDecide: (ItemEntity, ItemState) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    if (items == null) return
    if (items.isEmpty()) {
        EmptyMessage(stringResource(R.string.box_empty), modifier.padding(contentPadding))
        return
    }
    val listState = rememberLazyListState()
    val (incoming, boxed) = remember(items) { items.partition { it.state == ItemState.Proposed } }
    ShowNewFirstItem(listState, if (incoming.isEmpty()) items.first().id else INCOMING)
    // 右下のボタンが最後の行に重ならないよう、下を空ける
    val bottom = contentPadding.calculateBottomPadding() + Spacing.BelowFab
    LazyColumn(
        modifier.fillMaxSize(),
        listState,
        contentPadding = PaddingValues(bottom = bottom),
        verticalArrangement = Arrangement.spacedBy(Spacing.Small),
    ) {
        if (incoming.isNotEmpty()) {
            item(INCOMING) { Incoming(incoming, onItemClick, onDecide) }
            if (boxed.isEmpty()) {
                item { EmptyMessage(stringResource(R.string.box_empty)) }
            }
        }
        items(boxed, key = { it.id }) { item ->
            BoxCard(item, onClick = { onItemClick(item) }, Modifier.padding(horizontal = Spacing.Screen))
        }
    }
}

private const val INCOMING = "incoming"

@Composable
private fun BoxCard(item: ItemEntity, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = CurioTheme.colors
    Row(
        modifier
            .fillMaxWidth()
            .glassCard(MaterialTheme.shapes.large)
            .clickable(onClick = onClick)
            .padding(Spacing.Medium),
        horizontalArrangement = Arrangement.spacedBy(Spacing.Medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SourceTile(item)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.Tiny)) {
            // 全文は詳細で読める。長い題名で一覧が間延びしないようにする
            Text(
                item.title,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodyLarge,
            )
            Text(
                itemMeta(item),
                color = colors.muted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        if (item.wasStarted) {
            Text(
                stringResource(R.string.was_started),
                Modifier
                    .border(Sizes.Hairline, colors.gold.copy(alpha = 0.45f), CircleShape)
                    .padding(horizontal = Spacing.Small, vertical = Spacing.Tiny),
                color = colors.gold,
                style = MaterialTheme.typography.labelSmall,
            )
        }
    }
}

/** 出どころの印。Claudeの案だけ、分野の表紙の色を付ける。 */
@Composable
private fun SourceTile(item: ItemEntity) {
    val fromClaude = item.source == ItemSource.Claude
    val surface = if (fromClaude) {
        Modifier.coverSurface(coverOf(item.field), Corners.Tile)
    } else {
        Modifier.background(plainTile(), Corners.Tile)
    }
    Box(Modifier.size(Sizes.TileWidth, Sizes.TileHeight).then(surface), contentAlignment = Alignment.Center) {
        Icon(
            painterResource(item.source.icon),
            contentDescription = null,
            modifier = Modifier.size(Sizes.TileIcon),
            tint = if (fromClaude) CurioTheme.colors.cover.ink else CurioTheme.colors.gold,
        )
    }
}

/** 一覧は今見えている案に位置を合わせ続ける。先頭を見ているときに案が上へ入ったら、それが見える所まで動かす。 */
@Composable
private fun ShowNewFirstItem(listState: LazyListState, firstId: String) {
    val shownId = remember { mutableStateOf(firstId) }
    SideEffect {
        if (shownId.value != firstId) {
            shownId.value = firstId
            if (listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset == 0) {
                listState.requestScrollToItem(0)
            }
        }
    }
}
