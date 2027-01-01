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

/** 部品の大きさ。 */
object Sizes {
    val Hairline = 1.dp

    /** 下のタブの高さ。 */
    val TabBar = 68.dp

    /** 画面の下に置く、主なボタンの高さ。 */
    val MainButton = 54.dp
    val Fab = 58.dp

    /** 並べて1つを選ぶボタンの高さ。 */
    val Segment = 44.dp

    /** 設定の1行と、きせかえの色の印。 */
    val SettingLine = 56.dp
    val Swatch = 18.dp
    val DashLength = 4.dp
    val AppMark = 30.dp
    val AppMarkIcon = 17.dp

    /** 届いた案のカードの幅。次の案が端に少し見える。 */
    val IncomingWidth = 276.dp

    /** 一覧の左に置く小さい表紙。 */
    val TileWidth = 44.dp
    val TileHeight = 56.dp
    val TileIcon = 18.dp

    /** きせかえの見本と、選んだ印。 */
    val SampleHeight = 64.dp
    val SampleCoverWidth = 38.dp
    val SampleCoverHeight = 50.dp
    val SampleDot = 14.dp
    val Check = 22.dp
    val CheckIcon = 14.dp

    /** 案の詳細の表紙。 */
    val CoverHeight = 128.dp
    val CoverIcon = 70.dp

    /** 進行中の見出しの点と、カードの棒。 */
    val GroupDot = 8.dp
    val Bar = 4.dp

    /** 状態の道のりの点と線。 */
    val StepDot = 16.dp
    val StepRing = 5.dp
    val StepLine = 2.dp
}

/** Material の角丸で足りない形。 */
object Corners {
    val AppMark = RoundedCornerShape(9.dp)
    val Tile = RoundedCornerShape(10.dp)
    val MainButton = RoundedCornerShape(18.dp)
    val Cover = RoundedCornerShape(20.dp)
}

/** 角丸。small は選ぶボタン、medium は入力欄、large はカード、extraLarge は下から出る面。 */
internal val CurioShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(11.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(28.dp),
)
