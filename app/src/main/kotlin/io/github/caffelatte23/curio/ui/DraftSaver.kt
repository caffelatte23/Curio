package io.github.caffelatte23.curio.ui

import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import io.github.caffelatte23.curio.item.ItemDraft
import io.github.caffelatte23.curio.item.ItemSize

/** 書きかけを、画面の回転や一時的な終了のあとも残す。 */
val DraftSaver: Saver<ItemDraft, Any> = listSaver(
    save = { listOf(it.title, it.line, it.field, it.size?.name) },
    restore = { (title, line, field, size) ->
        ItemDraft(title.orEmpty(), line.orEmpty(), field, size?.let(ItemSize::valueOf))
    },
)
