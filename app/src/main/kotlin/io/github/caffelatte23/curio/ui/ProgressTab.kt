package io.github.caffelatte23.curio.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import io.github.caffelatte23.curio.R
import io.github.caffelatte23.curio.item.ItemEntity
import io.github.caffelatte23.curio.item.ItemState
import io.github.caffelatte23.curio.item.idleDays
import io.github.caffelatte23.curio.item.isStale
import io.github.caffelatte23.curio.ui.theme.CurioTheme
import io.github.caffelatte23.curio.ui.theme.Sizes
import io.github.caffelatte23.curio.ui.theme.Spacing
import io.github.caffelatte23.curio.ui.theme.dashedCard
import io.github.caffelatte23.curio.ui.theme.glassCard
import io.github.caffelatte23.curio.ui.theme.noticeCard
import java.time.Instant

/** 進行中で通る状態。見出しの順と、カードの棒の数になる。 */
private val STEPS = ItemState.entries.filter { it.isInProgress }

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
    val stale = remember(items, now) { items.filter { it.isStale(now) } }
    val byState = remember(items) { items.groupBy { it.state } }
    var doneOpen by rememberSaveable { mutableStateOf(false) }
    LazyColumn(
        modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = Spacing.Screen,
            top = contentPadding.calculateTopPadding(),
            end = Spacing.Screen,
            bottom = contentPadding.calculateBottomPadding() + Spacing.Screen,
        ),
        verticalArrangement = Arrangement.spacedBy(Spacing.Small),
    ) {
        items(stale, key = { "stale-${it.id}" }) { item ->
            StaleCard(item, now, onReturnToBox = { onReturnToBox(item) })
        }
        STEPS.forEachIndexed { step, state ->
            val group = byState[state] ?: return@forEachIndexed
            item(key = state.name) { GroupTitle(state, step, group.size) }
            items(group, key = { it.id }) { item ->
                ProgressCard(item, step + 1, movedText(item.idleDays(now)), onClick = { onItemClick(item) })
            }
        }
        byState[ItemState.Done]?.let { done ->
            item(key = ItemState.Done.name) { DoneToggle(done.size, doneOpen, onClick = { doneOpen = !doneOpen }) }
            if (doneOpen) {
                items(done, key = { it.id }) { item -> DoneRow(item, onClick = { onItemClick(item) }) }
            }
        }
    }
}

/** 見出し。点の色は、進むほど濃い暖色になる。 */
@Composable
private fun GroupTitle(state: ItemState, step: Int, count: Int) {
    val colors = CurioTheme.colors
    Row(
        Modifier.padding(start = Spacing.Tiny, top = Spacing.Medium),
        horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(Sizes.GroupDot).background(colors.accent.stops[step].color, CircleShape))
        Text(stringResource(state.label), color = colors.sub, style = MaterialTheme.typography.titleSmall)
        Text("$count", color = colors.muted, style = MaterialTheme.typography.titleSmall)
    }
}

/** 見出しに状態が書いてあるので、棒は読み上げない。 */
@Composable
private fun ProgressCard(item: ItemEntity, filled: Int, moved: String, onClick: () -> Unit) {
    val colors = CurioTheme.colors
    Column(
        Modifier
            .fillMaxWidth()
            .glassCard(MaterialTheme.shapes.large)
            .clickable(onClick = onClick)
            .padding(Spacing.Large),
        verticalArrangement = Arrangement.spacedBy(Spacing.Medium),
    ) {
        TitleAndDate(item.title, moved, FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.Tiny)) {
            // 最後の1本は「形になった」の分
            repeat(STEPS.size + 1) { index ->
                val bar = Modifier.weight(1f).height(Sizes.Bar)
                if (index < filled) {
                    Box(bar.background(colors.accent, CircleShape))
                } else {
                    Box(bar.background(colors.dash, CircleShape))
                }
            }
        }
    }
}

@Composable
private fun TitleAndDate(title: String, date: String, weight: FontWeight) {
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.Medium)) {
        Text(
            title,
            Modifier.weight(1f).alignByBaseline(),
            fontWeight = weight,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.bodyLarge,
        )
        Text(
            date,
            Modifier.alignByBaseline(),
            color = CurioTheme.colors.muted,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
private fun StaleCard(item: ItemEntity, now: Instant, onReturnToBox: () -> Unit) {
    val colors = CurioTheme.colors
    Row(
        Modifier
            .fillMaxWidth()
            .noticeCard(MaterialTheme.shapes.large)
            .padding(horizontal = Spacing.Large, vertical = Spacing.Medium),
        horizontalArrangement = Arrangement.spacedBy(Spacing.Medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(R.drawable.ic_clock), contentDescription = null, tint = colors.noticeInk)
        Text(
            stringResource(R.string.stale, item.title.shorten(), item.idleDays(now)),
            Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
        )
        OutlinedButton(
            onClick = onReturnToBox,
            contentPadding = PaddingValues(horizontal = Spacing.Medium),
            border = BorderStroke(Sizes.Hairline, colors.noticeInk.copy(alpha = 0.45f)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.noticeInk),
        ) {
            Text(stringResource(R.string.return_to_box), style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun DoneToggle(count: Int, open: Boolean, onClick: () -> Unit) {
    val colors = CurioTheme.colors
    Row(
        Modifier
            .padding(top = Spacing.Medium)
            .fillMaxWidth()
            .dashedCard(MaterialTheme.shapes.large)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(Spacing.Large),
        horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(R.drawable.ic_check), null, Modifier.size(Sizes.TileIcon), tint = colors.gold)
        Text(stringResource(R.string.state_done), color = colors.sub, style = MaterialTheme.typography.bodyLarge)
        Text("$count", Modifier.weight(1f), color = colors.muted, style = MaterialTheme.typography.bodyLarge)
        Icon(
            painterResource(R.drawable.ic_expand),
            stringResource(if (open) R.string.collapse else R.string.expand),
            Modifier.rotate(if (open) 180f else 0f),
            tint = colors.muted,
        )
    }
}

@Composable
private fun DoneRow(item: ItemEntity, onClick: () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .glassCard(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .padding(horizontal = Spacing.Large, vertical = Spacing.Medium),
    ) {
        TitleAndDate(item.title, shortDate(item.updatedAt), FontWeight.Normal)
    }
}

@Composable
private fun movedText(days: Int): String =
    if (days == 0) stringResource(R.string.moved_today) else stringResource(R.string.moved_days_ago, days)
