package io.github.caffelatte23.curio.item

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import kotlinx.serialization.json.JsonObjectBuilder
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject

/** まだサーバーに送っていない変更。[localId] の順に送る。 */
@Entity(tableName = "outbox")
data class OutboxEntity(
    @PrimaryKey(autoGenerate = true) val localId: Long = 0,
    val itemId: String,
    /** 送るJSONそのもの。形は docs/spec.md の POST /api/changes。 */
    val payload: String,
)

/** この案を、サーバーに新しく作る変更。 */
fun ItemEntity.toCreate() = OutboxEntity(
    itemId = id,
    payload = buildJsonObject {
        put("op", "create")
        putJsonObject("item") {
            put("id", id)
            put("source", source.wire)
            put("title", title)
            put("line", line)
            put("note", note)
            put("field", field)
            put("size", size?.wire)
            put("state", state.wire)
            put("wasStarted", wasStarted)
            put("createdAt", ItemConverters.fromInstant(createdAt))
            put("updatedAt", ItemConverters.fromInstant(updatedAt))
        }
    }.toString(),
)

/** 変わった項目だけを、サーバーで書き換える変更。 */
fun ItemChange.toUpdate() = OutboxEntity(
    itemId = after.id,
    payload = buildJsonObject {
        put("op", "update")
        put("id", after.id)
        putJsonObject("set") {
            fun <T> ifChanged(value: (ItemEntity) -> T, put: JsonObjectBuilder.(T) -> Unit) {
                if (value(before) != value(after)) put(value(after))
            }
            ifChanged(ItemEntity::title) { put("title", it) }
            ifChanged(ItemEntity::line) { put("line", it) }
            ifChanged(ItemEntity::note) { put("note", it) }
            ifChanged(ItemEntity::field) { put("field", it) }
            ifChanged(ItemEntity::size) { put("size", it?.wire) }
            ifChanged(ItemEntity::state) { put("state", it.wire) }
            ifChanged(ItemEntity::wasStarted) { put("wasStarted", it) }
        }
        put("updatedAt", ItemConverters.fromInstant(after.updatedAt))
    }.toString(),
)
