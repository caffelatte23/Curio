package io.github.caffelatte23.curio.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.LinearGradientShader
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.RadialGradientShader
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.setFrom
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/** グラデーションの途中の1点。[at] は 0〜1。 */
@Immutable
data class Stop(val color: Color, val at: Float)

/** CSS の linear-gradient と同じ向きと長さで塗る。[angle] は度で、180 が上から下。 */
@Immutable
data class Linear(val angle: Float, val stops: List<Stop>) : ShaderBrush() {
    constructor(angle: Int, vararg stops: Stop) : this(angle.toFloat(), stops.toList())

    override fun createShader(size: Size): Shader {
        val radians = angle * PI.toFloat() / 180
        val x = sin(radians)
        val y = -cos(radians)
        // CSS は、角にちょうど最初と最後の色が来る長さにする
        val half = (abs(size.width * x) + abs(size.height * y)) / 2
        val center = Offset(size.width / 2, size.height / 2)
        val reach = Offset(x * half, y * half)
        return LinearGradientShader(center - reach, center + reach, stops.shaderColors(), stops.map { it.at })
    }
}

/** CSS の radial-gradient（だ円）と同じ形で塗る。中心と半径は、塗る面の幅と高さに対する割合。 */
@Immutable
data class Glow(
    val radiusX: Float,
    val radiusY: Float,
    val centerX: Float,
    val centerY: Float,
    val stops: List<Stop>,
) : ShaderBrush() {
    constructor(radiusX: Float, radiusY: Float, centerX: Float, centerY: Float, vararg stops: Stop) :
        this(radiusX, radiusY, centerX, centerY, stops.toList())

    override fun createShader(size: Size): Shader {
        val shader = RadialGradientShader(Offset.Zero, 1f, stops.shaderColors(), stops.map { it.at })
        val matrix = Matrix().apply {
            translate(centerX * size.width, centerY * size.height)
            scale(radiusX * size.width, radiusY * size.height)
        }
        shader.setLocalMatrix(android.graphics.Matrix().apply { setFrom(matrix) })
        return shader
    }
}

/** デザインの透明は多くが黒の透明なので、そのまま混ぜると途中が濁る。となりの色の透明に置き換える。 */
private fun List<Stop>.shaderColors(): List<Color> = mapIndexed { i, stop ->
    if (stop.color.alpha > 0f) return@mapIndexed stop.color
    val neighbor = getOrNull(i - 1)?.color?.takeIf { it.alpha > 0f } ?: getOrNull(i + 1)?.color ?: stop.color
    neighbor.copy(alpha = 0f)
}
