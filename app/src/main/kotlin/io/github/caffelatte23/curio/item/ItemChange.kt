package io.github.caffelatte23.curio.item

/** 1回の変更の、前と後。 */
data class ItemChange(val before: ItemEntity, val after: ItemEntity) {
    /** この変更で変わった項目だけを、[current] の上で元に戻す。そのあとまた変わった項目には触らない。 */
    fun revert(current: ItemEntity): ItemEntity {
        fun <T> pick(value: (ItemEntity) -> T): T = if (value(current) ==
            value(after)
        ) {
            value(before)
        } else {
            value(current)
        }
        val sameState = current.state == after.state
        return current.copy(
            title = pick(ItemEntity::title),
            line = pick(ItemEntity::line),
            note = pick(ItemEntity::note),
            field = pick(ItemEntity::field),
            size = pick(ItemEntity::size),
            // 「一度着手」の印は状態と組なので、一緒に戻すか、どちらも戻さない
            state = if (sameState) before.state else current.state,
            wasStarted = if (sameState) before.wasStarted else current.wasStarted,
        )
    }
}
