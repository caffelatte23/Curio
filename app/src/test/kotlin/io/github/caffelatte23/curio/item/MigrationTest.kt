package io.github.caffelatte23.curio.item

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import java.io.File
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class MigrationTest {
    @get:Rule
    val folder = TemporaryFolder()

    /** 書き出したスキーマから、古い版のデータベースを作る。 */
    private fun createDatabase(file: File, version: Int, vararg inserts: String) {
        val schema = Json.parseToJsonElement(
            File("schemas/${CurioDatabase::class.qualifiedName}/$version.json").readText(),
        ).jsonObject.getValue("database").jsonObject
        BundledSQLiteDriver().open(file.path).use { connection ->
            schema.getValue("entities").jsonArray.map { it.jsonObject }.forEach {
                connection.execSQL(it.text("createSql").replace("\${TABLE_NAME}", it.text("tableName")))
            }
            schema.getValue("setupQueries").jsonArray.forEach { connection.execSQL(it.jsonPrimitive.content) }
            inserts.forEach(connection::execSQL)
            connection.execSQL("PRAGMA user_version = $version")
        }
    }

    private fun JsonObject.text(key: String) = getValue(key).jsonPrimitive.content

    /** 開くときに移行が走り、できた表が今の形と違えばRoomが落とす。 */
    private fun open(file: File) = Room.databaseBuilder(file.path) { CurioDatabase_Impl() }
        .setDriver(BundledSQLiteDriver())
        .build()

    @Test
    fun `1から2へ移しても案は残り、全部が送る列に入る`() = runBlocking {
        val file = folder.newFile("curio.db")
        createDatabase(
            file,
            version = 1,
            """
            INSERT INTO item (id, source, title, line, note, field, size, state, wasStarted, createdAt, updatedAt)
            VALUES
                ('a', 'share', '"題"', '一言', 'メモ', 'CLI', 'two_weekends', 'box', 1,
                 '2026-12-28T00:00:00.000Z', '2026-12-29T00:00:00.120Z'),
                ('b', 'manual', '題2', '', '', NULL, NULL, 'done', 0,
                 '2026-12-28T00:00:00.000Z', '2026-12-28T00:00:00.000Z')
            """.trimIndent(),
        )

        val database = open(file)
        try {
            val item = database.itemDao().findById("a")!!
            assertEquals("\"題\"", item.title)
            assertEquals(ItemSize.TwoWeekends, item.size)

            val queued = BundledSQLiteDriver().open(file.path).use { connection ->
                connection.prepare("SELECT itemId, payload FROM outbox ORDER BY localId").use { row ->
                    buildList { while (row.step()) add(row.getText(0) to Json.parseToJsonElement(row.getText(1))) }
                }
            }
            assertEquals(listOf("a", "b"), queued.map { it.first })
            assertEquals(
                Json.parseToJsonElement(
                    """
                    {"op": "create", "item": {"id": "a", "source": "share", "title": "\"題\"", "line": "一言",
                     "note": "メモ", "field": "CLI", "size": "two_weekends", "state": "box", "wasStarted": true,
                     "createdAt": "2026-12-28T00:00:00.000Z", "updatedAt": "2026-12-29T00:00:00.120Z"}}
                    """,
                ),
                queued[0].second,
            )
            assertEquals(
                Json.parseToJsonElement(
                    """
                    {"op": "create", "item": {"id": "b", "source": "manual", "title": "題2", "line": "",
                     "note": "", "field": null, "size": null, "state": "done", "wasStarted": false,
                     "createdAt": "2026-12-28T00:00:00.000Z", "updatedAt": "2026-12-28T00:00:00.000Z"}}
                    """,
                ),
                queued[1].second,
            )
        } finally {
            database.close()
        }
    }
}
