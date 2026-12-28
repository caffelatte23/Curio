package io.github.caffelatte23.curio.item

/** 箱に入れる前の案。 */
data class ItemDraft(
    val title: String = "",
    val line: String = "",
    val field: String? = null,
    val size: ItemSize? = null,
) {
    val isValid: Boolean
        get() = title.isNotBlank()
}
