package io.github.caffelatte23.curio.item

/** 1回の変更の、前と後。 */
data class ItemChange(val before: ItemEntity, val after: ItemEntity) {
    /** この変更で変わった項目だけを、[current] の上で元に戻す。 */
    fun revert(current: ItemEntity): ItemEntity {
        fun <T> pick(value: (ItemEntity) -> T): T = if (value(before) != value(after)) value(before) else value(current)
        return current.copy(
            title = pick(ItemEntity::title),
            line = pick(ItemEntity::line),
            note = pick(ItemEntity::note),
            field = pick(ItemEntity::field),
            size = pick(ItemEntity::size),
            state = pick(ItemEntity::state),
            wasStarted = pick(ItemEntity::wasStarted),
        )
    }
}
