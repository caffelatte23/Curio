package io.github.caffelatte23.curio.item

import java.time.Clock
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.flow.Flow

/** 案の書き込みは必ずここを通し、updatedAt の付け忘れを防ぐ。 */
class ItemRepository(
    private val dao: ItemDao,
    private val clock: Clock = Clock.systemUTC(),
    /** 送る変更ができたときに呼ぶ。 */
    private val onQueue: () -> Unit = {},
) {
    fun observe(vararg states: ItemState): Flow<List<ItemEntity>> = dao.observeByState(states.toList())

    fun observe(id: String): Flow<ItemEntity?> = dao.observeById(id)

    /** 自分の案を箱に入れる。 */
    suspend fun add(source: ItemSource, draft: ItemDraft): ItemEntity {
        require(source != ItemSource.Claude) { "Claudeの案は端末では作らない" }
        require(draft.isValid) { "題名がない" }
        val now = now()
        val item = ItemEntity(
            id = newUlid(now),
            source = source,
            title = draft.title.trim(),
            line = draft.line.trim(),
            note = "",
            field = draft.field,
            size = draft.size,
            details = null,
            state = ItemState.Box,
            wasStarted = false,
            duoProjectId = null,
            createdAt = now,
            updatedAt = now,
            seq = null,
        )
        dao.add(item)
        onQueue()
        return item
    }

    /** 案を変える。戻り値を [undo] に渡すと取り消せる。中身が同じなら何もしない。 */
    suspend fun change(id: String, transform: (ItemEntity) -> ItemEntity): ItemChange {
        val change = dao.change(id) { before ->
            val after = transform(before)
            // サーバーは updatedAt が新しい変更だけを受け取る。端末の時計が戻っても、必ず前の値より進める
            if (after == before) before else after.copy(updatedAt = maxOf(now(), before.updatedAt.plusMillis(1)))
        }
        if (change.before != change.after) onQueue()
        return change
    }

    /** [change] が変えた項目だけを元に戻す。あとから変わったほかの項目は残す。 */
    suspend fun undo(change: ItemChange): ItemChange = change(change.before.id, change::revert)

    private fun now() = clock.instant().truncatedTo(ChronoUnit.MILLIS)
}
