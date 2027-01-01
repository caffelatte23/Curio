package io.github.caffelatte23.curio.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import io.github.caffelatte23.curio.R
import io.github.caffelatte23.curio.item.ItemEntity
import io.github.caffelatte23.curio.item.ItemState
import io.github.caffelatte23.curio.ui.theme.Corners
import io.github.caffelatte23.curio.ui.theme.CurioTheme
import io.github.caffelatte23.curio.ui.theme.Sizes
import io.github.caffelatte23.curio.ui.theme.Spacing
import io.github.caffelatte23.curio.ui.theme.accentSurface
import io.github.caffelatte23.curio.ui.theme.coverBadge
import io.github.caffelatte23.curio.ui.theme.coverSurface

/** 箱の上に横に並べる、まだ選んでいないClaudeの案。 */
@Composable
fun Incoming(
    items: List<ItemEntity>,
    onItemClick: (ItemEntity) -> Unit,
    onDecide: (ItemEntity, ItemState) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CurioTheme.colors
    Column(modifier.padding(bottom = Spacing.Small), verticalArrangement = Arrangement.spacedBy(Spacing.Small)) {
        Row(
            Modifier.padding(horizontal = Spacing.Screen).semantics(mergeDescendants = true) { heading() },
            horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painterResource(R.drawable.ic_source_claude),
                contentDescription = null,
                modifier = Modifier.size(Sizes.TileIcon),
                tint = colors.gold,
            )
            Text(stringResource(R.string.state_proposed), style = MaterialTheme.typography.titleSmall)
            Text(items.size.toString(), color = colors.gold, style = MaterialTheme.typography.titleSmall)
            Text(
                stringResource(R.string.source_claude),
                color = colors.muted,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        Row(
            Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = Spacing.Screen)
                // いちばん高いカードに、ほかの高さをそろえる
                .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(Spacing.Medium),
        ) {
            items.forEach { item ->
                key(item.id) {
                    IncomingCard(item, onClick = { onItemClick(item) }, onDecide = { onDecide(item, it) })
                }
            }
        }
    }
}

@Composable
private fun IncomingCard(item: ItemEntity, onClick: () -> Unit, onDecide: (ItemState) -> Unit) {
    val ink = CurioTheme.colors.cover.ink
    Column(
        Modifier
            .width(Sizes.IncomingWidth)
            .fillMaxHeight()
            .coverSurface(coverOf(item.field), Corners.Cover)
            .clickable(onClick = onClick)
            .padding(Spacing.Large),
        verticalArrangement = Arrangement.spacedBy(Spacing.Small),
    ) {
        Text(
            (fieldAndSize(item) + shortDate(item.createdAt)).joinToString(stringResource(R.string.separator)),
            color = ink.copy(alpha = SUB_INK),
            style = MaterialTheme.typography.labelSmall,
        )
        Text(
            item.title,
            color = ink,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.titleMedium,
        )
        if (item.line.isNotEmpty()) {
            Text(
                item.line,
                color = ink.copy(alpha = SUB_INK),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        Spacer(Modifier.weight(1f))
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.Small)) {
            DecideButton(
                text = stringResource(R.string.skip),
                description = stringResource(R.string.skip_item, item.title),
                color = ink,
                onClick = { onDecide(ItemState.Skipped) },
                modifier = Modifier
                    .weight(1f)
                    .coverBadge(MaterialTheme.shapes.medium)
                    .border(Sizes.Hairline, ink.copy(alpha = 0.22f), MaterialTheme.shapes.medium),
            )
            DecideButton(
                text = stringResource(R.string.adopt),
                description = stringResource(R.string.adopt_item, item.title),
                color = CurioTheme.colors.onAccent,
                onClick = { onDecide(ItemState.Box) },
                modifier = Modifier.weight(1f).accentSurface(MaterialTheme.shapes.medium),
            )
        }
    }
}

/** 表紙の上の、題名より控えめな字の濃さ。 */
private const val SUB_INK = 0.85f

@Composable
private fun DecideButton(
    text: String,
    description: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier
            .fillMaxWidth()
            .heightIn(min = Sizes.Segment)
            .clickable(role = Role.Button, onClick = onClick)
            // 同じ名前のボタンが並ぶので、どの案のものかも読み上げる
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = color, style = MaterialTheme.typography.titleSmall)
    }
}
