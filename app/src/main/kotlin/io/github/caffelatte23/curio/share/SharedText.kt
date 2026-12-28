package io.github.caffelatte23.curio.share

import io.github.caffelatte23.curio.item.ItemDraft

/**
 * 共有された文と、そこから作った下書き。
 * 件名があれば（ブラウザのページ名など）題名にし、なければ1行目を題名、残りをひとことにする。
 */
class SharedText(subject: String?, text: String?) {
    val text: String = text.orEmpty().trim()
    val titleFromFirstLine: Boolean
    val draft: ItemDraft

    init {
        val firstLine = this.text.lineSequence().first().trim()
        val subjectTitle = subject?.trim().orEmpty()
        titleFromFirstLine = subjectTitle.isEmpty() && firstLine.isNotEmpty()
        val title = subjectTitle.ifEmpty { firstLine }
        val line = if (firstLine == title) this.text.lineSequence().drop(1).joinToString("\n") else this.text
        draft = ItemDraft(title = title, line = line.trim())
    }
}
