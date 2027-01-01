package io.github.caffelatte23.curio.item

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

/** Claudeの案にだけ付く、学べることと最初の一歩。 */
@Serializable
data class ItemDetails(val learn: List<String> = emptyList(), val steps: List<String> = emptyList())

private val json = Json { ignoreUnknownKeys = true }

/** 読めない中身のせいで、案そのものが開けなくならないようにする。 */
fun ItemEntity.parseDetails(): ItemDetails = try {
    details?.let { json.decodeFromString(it) } ?: ItemDetails()
} catch (_: SerializationException) {
    ItemDetails()
}
