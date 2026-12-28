package io.github.caffelatte23.curio.share

import io.github.caffelatte23.curio.item.ItemDraft

/**
 * 共有された文を下書きにする。
 * 件名があれば（ブラウザのページ名など）題名にし、なければ1行目を題名、残りをひとことにする。
 */
fun sharedDraft(subject: String?, text: String?): ItemDraft {
    val body = text.orEmpty().trim()
    val firstLine = body.lineSequence().first().trim()
    val title = subject?.trim().orEmpty().ifEmpty { firstLine }
    val line = if (firstLine == title) body.lineSequence().drop(1).joinToString("\n") else body
    return ItemDraft(title = title, line = line.trim())
}
