package io.github.caffelatte23.curio.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp

/** 背景の光が透けるカード。後ろがなめらかなので、ぼかさない。 */
@Composable
fun Modifier.glassCard(shape: Shape): Modifier {
    val colors = CurioTheme.colors
    return clip(shape).background(colors.glass).border(Sizes.Hairline, colors.glassBorder, shape)
}

/** 採用や着手など、進める操作の面。暖色の光る面に、上のふちだけ細く光らせる。 */
@Composable
fun Modifier.accentSurface(shape: Shape): Modifier {
    val colors = CurioTheme.colors
    val shadow = colors.accentShadow
    return dropShadow(shape, Shadow(radius = shadow.blur, color = shadow.color, offset = DpOffset(0.dp, shadow.y)))
        .clip(shape)
        .background(colors.accent)
        .innerShadow(shape, Shadow(radius = 0.dp, color = colors.accentHighlight, offset = DpOffset(0.dp, 1.dp)))
}

/** 書きとめた文の面。[accentSurface] と同じ暖色を薄く敷く。 */
@Composable
fun Modifier.noteSurface(shape: Shape): Modifier {
    val tint = CurioTheme.colors.accent.stops[1].color
    return clip(shape).background(tint.copy(alpha = 0.10f)).border(Sizes.Hairline, tint.copy(alpha = 0.35f), shape)
}

/** 案の表紙。地の上に、右上の光とつやを重ねる。 */
@Composable
fun Modifier.coverSurface(cover: Cover, shape: Shape): Modifier = clip(shape)
    .background(cover.fill)
    .background(Glow(0.6f, 0.9f, 0.8f, 0.3f, Stop(cover.orb, 0f), Stop(Color.Transparent, 1f)))
    .background(CurioTheme.colors.cover.sheen)

/** 表紙の上の小さい札。どの表紙でも白い字が読めるように暗くする。 */
fun Modifier.coverBadge(shape: Shape): Modifier = clip(shape).background(Color.Black.copy(alpha = 0.3f))

/** 選んだものや書きとめた文に、薄く敷く暖色。 */
@Composable
fun accentTint(): Color = CurioTheme.colors.accent.stops[1].color.copy(alpha = 0.16f)

/** 止まった案の知らせの面。暖色の操作と混ざらない色にする。 */
@Composable
fun Modifier.noticeCard(shape: Shape): Modifier {
    val tint = CurioTheme.colors.notice
    val fill = Brush.verticalGradient(listOf(tint.copy(alpha = 0.16f), tint.copy(alpha = 0.04f)))
    return clip(shape).background(fill).border(Sizes.Hairline, tint.copy(alpha = 0.3f), shape)
}

/** 点線の面。引用した文や、たたんだ一覧に使う。 */
@Composable
fun Modifier.dashedCard(shape: Shape): Modifier {
    val colors = CurioTheme.colors
    return clip(shape).background(colors.glass).drawWithCache {
        val outline = shape.createOutline(size, layoutDirection, this)
        val dash = Sizes.DashLength.toPx()
        // ふちの外側の半分は切り取られるので、2倍の太さで描く
        val stroke = Stroke(Sizes.Hairline.toPx() * 2, pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash)))
        onDrawBehind { drawOutline(outline, colors.dash, style = stroke) }
    }
}

/** 表紙のない案の、左の小さい面。 */
@Composable
fun plainTile(): Brush {
    val colors = CurioTheme.colors
    return Brush.linearGradient(listOf(colors.glassBorder, colors.glass), Offset.Zero, Offset.Infinite)
}
