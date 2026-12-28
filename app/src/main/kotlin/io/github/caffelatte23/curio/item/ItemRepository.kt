package io.github.caffelatte23.curio.item

import java.time.Clock
import java.time.temporal.ChronoUnit

/** 案の書き込みは必ずここを通し、updatedAt の付け忘れを防ぐ。 */
class ItemRepository(private val dao: ItemDao, private val clock: Clock = Clock.systemUTC()) {
    /** 自分の案を箱に入れる。 */
    suspend fun add(source: ItemSource, title: String, line: String = ""): ItemEntity {
        require(source != ItemSource.Claude) { "Claudeの案は端末では作らない" }
        val now = now()
        val item = ItemEntity(
            id = newUlid(now),
            source = source,
            title = title,
            line = line,
            note = "",
            field = null,
            size = null,
            details = null,
            state = ItemState.Box,
            wasStarted = false,
            duoProjectId = null,
            createdAt = now,
            updatedAt = now,
            seq = null,
        )
        dao.insert(item)
        return item
    }

    /** 案を変える。戻り値を [undo] に渡すと取り消せる。 */
    suspend fun change(id: String, transform: (ItemEntity) -> ItemEntity): ItemChange = dao.change(id) { before ->
        // サーバーは updatedAt が新しい変更だけを受け取る。端末の時計が戻っても、必ず前の値より進める
        transform(before).copy(updatedAt = maxOf(now(), before.updatedAt.plusMillis(1)))
    }

    /** [change] が変えた項目だけを元に戻す。あとから変わったほかの項目は残す。 */
    suspend fun undo(change: ItemChange): ItemChange = change(change.before.id, change::revert)

    private fun now() = clock.instant().truncatedTo(ChronoUnit.MILLIS)
}
