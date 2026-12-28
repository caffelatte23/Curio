package io.github.caffelatte23.curio.ui.theme

import androidx.annotation.StringRes
import io.github.caffelatte23.curio.R

/** きせかえで選べるテーマ。[key] は端末に残す名前なので、変えない。 */
enum class AppTheme(
    val key: String,
    @param:StringRes val label: Int,
    @param:StringRes val description: Int,
    val colors: CurioColors,
) {
    Night("night", R.string.theme_night, R.string.theme_night_description, NightColors),
    Dawn("dawn", R.string.theme_dawn, R.string.theme_dawn_description, DawnColors),
    Dusk("dusk", R.string.theme_dusk, R.string.theme_dusk_description, DuskColors),
    Celadon("celadon", R.string.theme_celadon, R.string.theme_celadon_description, CeladonColors),
    Sumi("sumi", R.string.theme_sumi, R.string.theme_sumi_description, SumiColors),
}

/** 選んだテーマ。[nightWhenDark] なら、端末がダークモードの間だけ夜の美術館にする。 */
data class ThemeSetting(val theme: AppTheme = AppTheme.Night, val nightWhenDark: Boolean = false) {
    fun shown(systemIsDark: Boolean): AppTheme = if (nightWhenDark && systemIsDark) AppTheme.Night else theme
}
