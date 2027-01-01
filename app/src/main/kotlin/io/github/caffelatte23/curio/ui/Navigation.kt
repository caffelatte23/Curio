package io.github.caffelatte23.curio.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.navigation3.runtime.NavKey
import io.github.caffelatte23.curio.R
import kotlinx.serialization.Serializable

@Serializable
data object BoxScreen : NavKey

@Serializable
data object ProgressScreen : NavKey

@Serializable
data object SettingsScreen : NavKey

@Serializable
data object ConnectScreen : NavKey

@Serializable
data object ThemeScreen : NavKey

@Serializable
data class ItemDetailScreen(val id: String) : NavKey

enum class Tab(val screen: NavKey, @param:StringRes val label: Int, @param:DrawableRes val icon: Int) {
    Box(BoxScreen, R.string.tab_box, R.drawable.ic_box),
    Progress(ProgressScreen, R.string.tab_progress, R.drawable.ic_progress),
}

/** 表示中の画面がタブなら、そのタブ。タブの上に開いた画面なら null。 */
fun List<NavKey>.currentTab(): Tab? = Tab.entries.find { it.screen == lastOrNull() }

/** タブを切り替える。どのタブからも、戻ると箱に着く。 */
fun MutableList<NavKey>.switchTo(tab: Tab) {
    if (currentTab() == tab) return
    backToBox()
    if (tab != Tab.Box) add(tab.screen)
}

/** 上に開いた画面をすべて閉じて、箱に戻る。 */
fun MutableList<NavKey>.backToBox() {
    while (size > 1) removeAt(lastIndex)
}

/** 画面を上に開く。2度押しで同じ画面が重ならないようにする。 */
fun MutableList<NavKey>.open(screen: NavKey) {
    if (lastOrNull() != screen) add(screen)
}
