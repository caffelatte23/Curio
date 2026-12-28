package io.github.caffelatte23.curio.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import io.github.caffelatte23.curio.R
import io.github.caffelatte23.curio.item.ItemEntity
import io.github.caffelatte23.curio.ui.theme.Spacing

/** 箱の一覧。[items] が null のあいだは読み込み中。 */
@Composable
fun BoxList(
    items: List<ItemEntity>?,
    onItemClick: (ItemEntity) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    if (items == null) return
    if (items.isEmpty()) {
        EmptyMessage(stringResource(R.string.box_empty), modifier.padding(contentPadding))
        return
    }
    val listState = rememberLazyListState()
    ShowNewFirstItem(listState, items.first().id)
    // 右下のボタンが最後の行に重ならないよう、下を空ける
    val bottom = contentPadding.calculateBottomPadding() + Spacing.BelowFab
    LazyColumn(modifier.fillMaxSize(), listState, contentPadding = PaddingValues(bottom = bottom)) {
        items(items, key = { it.id }) { item ->
            ItemRow(
                item = item,
                supporting = itemMeta(item),
                onClick = { onItemClick(item) },
                trailing = if (item.wasStarted) {
                    { Text(stringResource(R.string.was_started), Modifier.padding(start = Spacing.Small)) }
                } else {
                    null
                },
            )
        }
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
