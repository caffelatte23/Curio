package io.github.caffelatte23.curio.item

import androidx.room3.migration.AutoMigrationSpec
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.SQLiteStatement

/** 送る列ができる前に入れた案も、つないだときに全部届くよう、列に入れる。 */
class QueueExistingItems : AutoMigrationSpec {
    override suspend fun onPostMigrate(connection: SQLiteConnection) {
        val creates = connection.prepare(
            """
            SELECT id, source, title, line, note, field, size, state, wasStarted, createdAt, updatedAt
            FROM item ORDER BY id
            """.trimIndent(),
        ).use { row ->
            buildList { while (row.step()) add(row.toItem().toCreate()) }
        }
        connection.prepare("INSERT INTO outbox (itemId, payload) VALUES (?, ?)").use { insert ->
            creates.forEach {
                insert.bindText(1, it.itemId)
                insert.bindText(2, it.payload)
                insert.step()
                insert.reset()
            }
        }
    }

    private fun SQLiteStatement.toItem() = ItemEntity(
        id = getText(0),
        source = ItemConverters.toSource(getText(1)),
        title = getText(2),
        line = getText(3),
        note = getText(4),
        field = if (isNull(5)) null else getText(5),
        size = if (isNull(6)) null else ItemConverters.toSize(getText(6)),
        details = null,
        state = ItemConverters.toState(getText(7)),
        wasStarted = getBoolean(8),
        duoProjectId = null,
        createdAt = ItemConverters.toInstant(getText(9)),
        updatedAt = ItemConverters.toInstant(getText(10)),
        seq = null,
    )
}
