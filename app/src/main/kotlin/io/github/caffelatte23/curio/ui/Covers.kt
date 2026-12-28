package io.github.caffelatte23.curio.ui

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringArrayResource
import io.github.caffelatte23.curio.R
import io.github.caffelatte23.curio.item.ItemSource
import io.github.caffelatte23.curio.ui.theme.Cover
import io.github.caffelatte23.curio.ui.theme.CurioTheme

/** 分野ごとの表紙。選べる分野と同じ並びで決め、分野のない案は CLI と同じ落ち着いた色にする。 */
@Composable
fun coverOf(field: String?): Cover {
    val covers = CurioTheme.colors.covers
    return when (stringArrayResource(R.array.fields).indexOf(field)) {
        1 -> covers.backend
        2 -> covers.mobile
        3 -> covers.oss
        4 -> covers.design
        else -> covers.cli
    }
}

/** 表紙に大きく描く、線の細い印。 */
@get:DrawableRes
val ItemSource.coverIcon: Int
    get() = when (this) {
        ItemSource.Claude -> R.drawable.ic_cover_claude
        ItemSource.Share -> R.drawable.ic_cover_share
        ItemSource.Manual -> R.drawable.ic_cover_manual
    }

@get:DrawableRes
val ItemSource.icon: Int
    get() = when (this) {
        ItemSource.Claude -> R.drawable.ic_source_claude
        ItemSource.Share -> R.drawable.ic_source_share
        ItemSource.Manual -> R.drawable.ic_source_manual
    }
