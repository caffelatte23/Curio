package io.github.caffelatte23.curio.ui

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import io.github.caffelatte23.curio.R
import io.github.caffelatte23.curio.item.ItemEntity
import io.github.caffelatte23.curio.item.ItemSize
import io.github.caffelatte23.curio.item.ItemSource
import io.github.caffelatte23.curio.item.ItemState
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@get:StringRes
val ItemState.label: Int
    get() = when (this) {
        ItemState.Proposed -> R.string.state_proposed
        ItemState.Skipped -> R.string.state_skipped
        ItemState.Box -> R.string.state_box
        ItemState.Started -> R.string.state_started
        ItemState.Designing -> R.string.state_designing
        ItemState.Building -> R.string.state_building
        ItemState.Done -> R.string.state_done
    }

@get:StringRes
val ItemSource.label: Int
    get() = when (this) {
        ItemSource.Claude -> R.string.source_claude
        ItemSource.Share -> R.string.source_share
        ItemSource.Manual -> R.string.source_manual
    }

@get:StringRes
val ItemSize.label: Int
    get() = when (this) {
        ItemSize.Weekend -> R.string.size_weekend
        ItemSize.TwoWeekends -> R.string.size_two_weekends
        ItemSize.Month -> R.string.size_month
    }

@Composable
fun fieldAndSize(item: ItemEntity): List<String> =
    listOfNotNull(item.field, item.size?.let { stringResource(it.label) })

/** 出どころ・分野・大きさ・入れた日。ない項目は飛ばす。 */
@Composable
fun itemMeta(item: ItemEntity): String = listOf(
    stringResource(item.source.label),
    *fieldAndSize(item).toTypedArray(),
    shortDate(item.createdAt),
).joinToString(stringResource(R.string.separator))

private val SHORT_DATE: DateTimeFormatter = DateTimeFormatter.ofPattern("M月d日")

fun shortDate(instant: Instant): String = SHORT_DATE.format(instant.atZone(ZoneId.systemDefault()))

private const val SHORT_TITLE = 20

/** 知らせの中で一覧を隠しすぎないよう、長い題名を縮める。 */
fun String.shorten(): String = if (codePointCount(0, length) <= SHORT_TITLE) {
    this
} else {
    substring(0, offsetByCodePoints(0, SHORT_TITLE)) + "…"
}
