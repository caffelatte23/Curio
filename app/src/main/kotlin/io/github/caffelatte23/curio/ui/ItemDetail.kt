package io.github.caffelatte23.curio.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.lifecycle.compose.LifecycleStartEffect
import io.github.caffelatte23.curio.R
import io.github.caffelatte23.curio.item.ItemEntity
import io.github.caffelatte23.curio.item.ItemState
import io.github.caffelatte23.curio.item.parseDetails
import io.github.caffelatte23.curio.ui.theme.Corners
import io.github.caffelatte23.curio.ui.theme.CurioTheme
import io.github.caffelatte23.curio.ui.theme.Sizes
import io.github.caffelatte23.curio.ui.theme.Spacing
import io.github.caffelatte23.curio.ui.theme.coverBadge
import io.github.caffelatte23.curio.ui.theme.coverSurface
import io.github.caffelatte23.curio.ui.theme.noteSurface

/** 案の詳細。届いた案は読むだけにし、箱に入れたら直せる。書いた文は、画面を離れるときに [onEdit] で保存する。 */
@Composable
fun ItemDetail(item: ItemEntity, onEdit: ((ItemEntity) -> ItemEntity) -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Spacing.Screen)
            .padding(bottom = Spacing.Large),
        verticalArrangement = Arrangement.spacedBy(Spacing.Large),
    ) {
        CoverImage(item)
        if (item.state == ItemState.Proposed || item.state == ItemState.Skipped) {
            ReadOnlyBody(item)
        } else {
            EditableBody(item, onEdit)
        }
    }
}

@Composable
private fun ColumnScope.ReadOnlyBody(item: ItemEntity) {
    TitleBlock(item) { Text(item.title, style = it) }
    if (item.line.isNotEmpty()) {
        Section(stringResource(R.string.item_summary)) {
            Text(item.line, color = CurioTheme.colors.sub, style = MaterialTheme.typography.bodyMedium)
        }
    }
    Details(item)
}

@Composable
private fun ColumnScope.EditableBody(item: ItemEntity, onEdit: ((ItemEntity) -> ItemEntity) -> Unit) {
    val title = rememberTextFieldState(item.title)
    val line = rememberTextFieldState(item.line)
    val note = rememberTextFieldState(item.note)

    val currentOnEdit by rememberUpdatedState(onEdit)
    LifecycleStartEffect(item.id) {
        onStopOrDispose {
            // 題名は空にできない。空にしたときは元の題名のままにする
            currentOnEdit {
                it.copy(
                    title = title.text.trim().ifEmpty { it.title }.toString(),
                    line = line.text.trim().toString(),
                    note = note.text.trim().toString(),
                )
            }
        }
    }

    TitleBlock(item) { PlainField(title, stringResource(R.string.item_title), it) }
    StateSteps(item.state)
    Section(stringResource(R.string.item_line)) {
        PlainField(line, stringResource(R.string.item_line), MaterialTheme.typography.bodyMedium)
    }
    Details(item)
    Section(stringResource(R.string.item_note)) {
        PlainField(
            note,
            stringResource(R.string.item_note),
            MaterialTheme.typography.bodyMedium,
            Modifier
                .noteSurface(MaterialTheme.shapes.medium)
                .padding(horizontal = Spacing.Large, vertical = Spacing.Medium),
            minLines = 3,
        )
    }
}

/** 題名と、その下の分野と大きさ。出どころと日付は表紙に出ている。 */
@Composable
private fun TitleBlock(item: ItemEntity, title: @Composable (TextStyle) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.Tiny)) {
        title(MaterialTheme.typography.headlineSmall)
        val meta = fieldAndSize(item)
        if (meta.isNotEmpty()) {
            Text(
                meta.joinToString(stringResource(R.string.separator)),
                color = CurioTheme.colors.muted,
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

/** Claudeが付けた、学べることと最初の一歩。着手するときにも読むので、箱に入れたあとも出す。 */
@Composable
private fun ColumnScope.Details(item: ItemEntity) {
    val details = remember(item.details) { item.parseDetails() }
    val style = MaterialTheme.typography.bodyMedium
    if (details.learn.isNotEmpty()) {
        Section(stringResource(R.string.item_learn)) {
            Text(details.learn.joinToString("\n"), color = CurioTheme.colors.sub, style = style)
        }
    }
    if (details.steps.isNotEmpty()) {
        Section(stringResource(R.string.item_steps)) {
            Text(
                details.steps.joinToString("\n"),
                Modifier
                    .fillMaxWidth()
                    .noteSurface(MaterialTheme.shapes.medium)
                    .padding(horizontal = Spacing.Large, vertical = Spacing.Medium),
                style = style,
            )
        }
    }
}

@Composable
private fun CoverImage(item: ItemEntity) {
    val ink = CurioTheme.colors.cover.ink
    Box(Modifier.fillMaxWidth().height(Sizes.CoverHeight).coverSurface(coverOf(item.field), Corners.Cover)) {
        Icon(
            painterResource(item.source.coverIcon),
            contentDescription = null,
            modifier = Modifier.align(Alignment.CenterEnd).padding(end = Spacing.Screen).size(Sizes.CoverIcon),
            tint = ink,
        )
        Row(
            Modifier.align(Alignment.BottomStart).padding(Spacing.Large),
            horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
        ) {
            listOf(stringResource(item.source.label), shortDate(item.createdAt)).forEach {
                Text(
                    it,
                    Modifier
                        .coverBadge(CircleShape)
                        .padding(horizontal = Spacing.Small, vertical = Spacing.Tiny),
                    color = ink,
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.Small)) {
        Text(title, color = CurioTheme.colors.muted, style = MaterialTheme.typography.titleSmall)
        content()
    }
}

/** 枠のない入力欄。読むときは本文に見え、押すとその場で直せる。 */
@Composable
private fun PlainField(
    state: TextFieldState,
    label: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    minLines: Int = 1,
) {
    val colors = CurioTheme.colors
    BasicTextField(
        state = state,
        modifier = modifier.fillMaxWidth().semantics { contentDescription = label },
        textStyle = style.copy(color = colors.ink),
        cursorBrush = SolidColor(colors.gold),
        lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = minLines),
        decorator = { field ->
            Box {
                if (state.text.isEmpty()) {
                    Text(stringResource(R.string.write_here), color = colors.muted, style = style)
                }
                field()
            }
        },
    )
}

/** 画面の下に置く、状態を進める操作。 */
@Composable
fun ItemDetailActions(
    item: ItemEntity,
    onMove: (ItemState) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CurioTheme.colors
    Column(modifier.fillMaxWidth().background(colors.nav)) {
        HorizontalDivider(color = colors.navBorder)
        Column(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = Spacing.Screen, vertical = Spacing.Medium),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            when (item.state) {
                ItemState.Proposed -> Row(horizontalArrangement = Arrangement.spacedBy(Spacing.Small)) {
                    SubButton(stringResource(R.string.skip), { onMove(ItemState.Skipped) }, Modifier.weight(1f))
                    MainButton(stringResource(R.string.adopt_to_box), { onMove(ItemState.Box) }, Modifier.weight(2f))
                }

                ItemState.Skipped -> {
                    Text(
                        stringResource(R.string.skipped_message),
                        color = colors.sub,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    TextButton(onBack) { Text(stringResource(R.string.back_to_box), color = colors.noticeInk) }
                }

                else -> item.state.next.forEach { target ->
                    if (target == ItemState.Box) {
                        TextButton(onClick = { onMove(target) }) {
                            Text(stringResource(R.string.stopped_return_to_box), color = colors.sub)
                        }
                    } else {
                        MainButton(moveText(target), onClick = { onMove(target) })
                    }
                }
            }
            if (item.state == ItemState.Done) {
                Row(
                    Modifier.height(Sizes.MainButton),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(painterResource(R.drawable.ic_check), contentDescription = null, tint = colors.gold)
                    Text(
                        stringResource(R.string.done_message),
                        color = colors.gold,
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }
        }
    }
}

@Composable
private fun moveText(target: ItemState): String = if (target == ItemState.Started) {
    stringResource(R.string.start)
} else {
    stringResource(R.string.advance_to, stringResource(target.label))
}
