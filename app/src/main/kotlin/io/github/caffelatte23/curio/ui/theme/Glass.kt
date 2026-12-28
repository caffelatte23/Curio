package io.github.caffelatte23.curio.ui.theme

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.dp

/** デザインの blur(20px) と同じぼけ方になる半径。Android は半径に約0.58を掛けて使う。 */
private val BlurRadius = 34.dp

/** すりガラスの向こう側に見えるもの。[behindGlass] を付けた部分が写る。 */
@Stable
class GlassBackdrop internal constructor(internal val layer: GraphicsLayer) {
    internal var position by mutableStateOf(Offset.Zero)
}

@Composable
fun rememberGlassBackdrop(): GlassBackdrop {
    val layer = rememberGraphicsLayer()
    return remember(layer) { GlassBackdrop(layer) }
}

/** この部分を [backdrop] に写す。すりガラスは、この部分の子ではなく、あとに描く兄弟に置く。 */
fun Modifier.behindGlass(backdrop: GlassBackdrop): Modifier = this
    .onGloballyPositioned { backdrop.position = it.positionInRoot() }
    .drawWithContent {
        backdrop.layer.record { this@drawWithContent.drawContent() }
        drawLayer(backdrop.layer)
    }

/** 後ろがぼけて透ける板。中身が下を流れる所にだけ使う。なめらかな背景の上だけなら、ぼかしても見た目は変わらない。 */
@Composable
fun GlassSurface(
    backdrop: GlassBackdrop,
    modifier: Modifier = Modifier,
    color: Color = CurioTheme.colors.nav,
    content: @Composable BoxScope.() -> Unit,
) {
    var position by remember { mutableStateOf(Offset.Zero) }
    Box(modifier.onGloballyPositioned { position = it.positionInRoot() }) {
        Box(
            Modifier.matchParentSize().drawWithCache {
                val radius = BlurRadius.toPx()
                val blurred = obtainGraphicsLayer().apply {
                    renderEffect = BlurEffect(radius, radius, TileMode.Clamp)
                    clip = true
                }
                onDrawBehind {
                    val shift = backdrop.position - position
                    blurred.record { translate(shift.x, shift.y) { drawLayer(backdrop.layer) } }
                    drawLayer(blurred)
                    drawRect(color)
                }
            },
        )
        content()
    }
}

/** 画面いちばん後ろの、テーマの背景と光。 */
@Composable
fun Backdrop(modifier: Modifier = Modifier) {
    val colors = CurioTheme.colors
    Box(
        modifier.fillMaxSize().drawBehind {
            drawRect(colors.background)
            colors.glow.forEach { drawRect(it) }
        },
    )
}
