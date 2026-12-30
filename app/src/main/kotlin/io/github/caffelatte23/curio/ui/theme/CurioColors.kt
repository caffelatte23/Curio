package io.github.caffelatte23.curio.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.unit.Dp

/**
 * 1つのテーマの色。値は docs/screens/ThemeTokens.dc.html と同じで、食い違うとテストが落ちる。
 *
 * 採用と着手は暖色の [accent]、見送りは色なしの [button]。この意味はどのテーマでも変えない。
 */
@Immutable
data class CurioColors(
    val isLight: Boolean,
    /** 画面のいちばん下の色。上に [glow] を、後ろのものから順に重ねる。 */
    val background: Color,
    val glow: List<ShaderBrush>,
    /** 光を重ねない面の色。 */
    val surface: Color,
    val ink: Color,
    val sub: Color,
    val muted: Color,
    val gold: Color,
    val glass: Color,
    val glassStrong: Color,
    val glassBorder: Color,
    val dash: Color,
    val nav: Color,
    val navBorder: Color,
    val accent: Linear,
    val onAccent: Color,
    val accentShadow: DropShadow,
    /** [accent] の上のふちの、細い光。 */
    val accentHighlight: Color,
    val button: Color,
    val onButton: Color,
    /** 止まった案の知らせ。面には薄めて敷き、文字と線は [noticeInk] にする。 */
    val notice: Color,
    val noticeInk: Color,
    val covers: Covers,
    val cover: CoverLook,
) {
    /** [accent] の真ん中の色。塗りつぶしや線など、1色で暖色を使う所に。 */
    val warm: Color
        get() = accent.stops[1].color
}

/** 案の表紙。分野ごとに変える。 */
@Immutable
data class Covers(val backend: Cover, val oss: Cover, val mobile: Cover, val design: Cover, val cli: Cover)

/** 表紙の地と、右上の光の玉。 */
@Immutable
data class Cover(val fill: Linear, val orb: Color)

/** どの表紙にも重ねる、つやと文字の下の影。 */
@Immutable
data class CoverLook(val ink: Color, val sub: Color, val sheen: ShaderBrush, val scrim: Linear)

/** 下に落ちる影。 */
@Immutable
data class DropShadow(val y: Dp, val blur: Dp, val color: Color)
