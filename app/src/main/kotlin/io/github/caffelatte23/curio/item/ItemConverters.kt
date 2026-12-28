package io.github.caffelatte23.curio.item

import androidx.room3.ColumnTypeConverter
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

/** ミリ秒を必ず3桁で書き、文字列の順と時刻の順をそろえる。 */
private val ISO_MILLIS: DateTimeFormatter =
    DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm:ss.SSS'Z'").withZone(ZoneOffset.UTC)

object ItemConverters {
    @ColumnTypeConverter
    fun fromInstant(value: Instant): String = ISO_MILLIS.format(value)

    @ColumnTypeConverter
    fun toInstant(value: String): Instant = Instant.parse(value)

    @ColumnTypeConverter
    fun fromState(value: ItemState): String = value.wire

    @ColumnTypeConverter
    fun toState(value: String): ItemState = ItemState.entries.first { it.wire == value }

    @ColumnTypeConverter
    fun fromSource(value: ItemSource): String = value.wire

    @ColumnTypeConverter
    fun toSource(value: String): ItemSource = ItemSource.entries.first { it.wire == value }

    @ColumnTypeConverter
    fun fromSize(value: ItemSize): String = value.wire

    @ColumnTypeConverter
    fun toSize(value: String): ItemSize = ItemSize.entries.first { it.wire == value }
}
