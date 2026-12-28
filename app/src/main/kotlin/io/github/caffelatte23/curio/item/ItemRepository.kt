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

    /** 案を変え、[undo] に渡せるように変える前の値を返す。 */
    suspend fun change(id: String, transform: (ItemEntity) -> ItemEntity): ItemEntity {
        val before = checkNotNull(dao.findById(id)) { "案がない: $id" }
        dao.update(transform(before).copy(updatedAt = now()))
        return before
    }

    /** 直前の変更を取り消す。元の値に戻すのも1つの変更なので、updatedAt は進める。 */
    suspend fun undo(before: ItemEntity) {
        change(before.id) { before }
    }

    private fun now() = clock.instant().truncatedTo(ChronoUnit.MILLIS)
}
