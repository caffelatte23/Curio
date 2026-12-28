package io.github.caffelatte23.curio.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/** 余白。画面ごとに数字を書かず、ここから選ぶ。 */
object Spacing {
    val Tiny = 4.dp
    val Small = 8.dp
    val Medium = 12.dp
    val Large = 16.dp

    /** 画面の左右の端。 */
    val Screen = 20.dp
    val Huge = 32.dp

    /** 右下のボタンが最後の行に重ならないよう、一覧の下に空ける高さ。 */
    val BelowFab = 88.dp
}

/** 角丸。small は選ぶボタン、medium は入力欄、large はカード、extraLarge は下から出る面。 */
internal val CurioShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(11.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(28.dp),
)
