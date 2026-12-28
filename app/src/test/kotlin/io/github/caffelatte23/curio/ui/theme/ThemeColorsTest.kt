package io.github.caffelatte23.curio.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.unit.dp
import java.io.File
import kotlin.math.roundToInt
import org.junit.Assert.assertEquals
import org.junit.Test

/** テーマの色を、画面デザインの一覧（ThemeTokens.dc.html）と照らし合わせる。 */
class ThemeColorsTest {
    private val source = File("../docs/screens/ThemeTokens.dc.html").readText()

    @Test
    fun `夜の美術館は一覧と同じ`() = check("night", NightColors)

    @Test
    fun `朝の窓辺は一覧と同じ`() = check("dawn", DawnColors)

    @Test
    fun `夕暮れは一覧と同じ`() = check("dusk", DuskColors)

    @Test
    fun `青磁は一覧と同じ`() = check("celadon", CeladonColors)

    @Test
    fun `墨と金は一覧と同じ`() = check("sumi", SumiColors)

    private fun check(key: String, actual: CurioColors) {
        val tokens = block("THEMES", key)
        fun token(name: String) = Regex("""\b$name: (?:'([^']*)'|"([^"]*)")""").find(tokens)!!.groupValues[1]
        val covers = block("COVERS", key)
        fun cover(name: String): Cover {
            val (fill, orb) = Regex("""$name: \{ bg: '([^']*)', orb: '([^']*)' \}""").find(covers)!!.destructured
            return Cover(gradient(fill) as Linear, color(orb))
        }
        val (shadow, highlight) = splitTop(token("accentShadow"))
        val (y, blur, shadowColor) = Regex("""0 (\d+)px (\d+)px (.*)""").matchEntire(shadow)!!.destructured

        val expected = CurioColors(
            // 明るいテーマだけ、粒を掛け算で重ねる
            isLight = token("blend") == "multiply",
            background = color(token("bg")),
            // CSS は先に書いたものが手前
            glow = splitTop(token("glow")).map(::gradient).reversed(),
            surface = color(token("bgSolid")),
            ink = color(token("ink")),
            sub = color(token("sub")),
            muted = color(token("muted")),
            gold = color(token("gold")),
            glass = color(token("glass")),
            glassStrong = color(token("glassStrong")),
            glassBorder = color(token("glassBorder").removePrefix("1px solid ")),
            dash = color(token("dash")),
            nav = color(token("nav")),
            navBorder = color(token("navBorder").removePrefix("1px solid ")),
            accent = gradient(token("accent")) as Linear,
            onAccent = color(token("onAccent")),
            accentShadow = DropShadow(y.toInt().dp, blur.toInt().dp, color(shadowColor)),
            accentHighlight = color(highlight.removePrefix("inset 0 1px 0 ")),
            button = color(token("btn")),
            onButton = color(token("skipFg")),
            notice = color(Regex("""later: '([^']*)'""").find(tokens.substringAfter("dot: {"))!!.groupValues[1]),
            noticeInk = color(token("laterFg")),
            covers = Covers(cover("backend"), cover("oss"), cover("mobile"), cover("design"), cover("cli")),
            cover = CoverLook(
                ink = color(token("cardInk")),
                sub = color(token("cardSub")),
                sheen = gradient(token("sheen")),
                scrim = gradient(token("scrim")) as Linear,
            ),
        )
        assertEquals(expected, actual)
    }

    /** `THEMES.dawn = {` か、`var THEMES = {` の中の `night: {` から、次のかたまりの手前まで。 */
    private fun block(table: String, key: String): String {
        val start = if (key == "night") "var $table = {" else "$table.$key = {"
        check(start in source) { "$start が見つからない" }
        return source.substringAfter(start).substringBefore("\n$table.").substringBefore("\nvar ")
    }

    private fun gradient(css: String): ShaderBrush {
        val parts = splitTop(css.substringAfter('(').removeSuffix(")"))
        val stops = parts.drop(1).map {
            Stop(color(it.substringBeforeLast(' ')), percent(it.substringAfterLast(' ')))
        }
        if (css.startsWith("linear")) return Linear(parts[0].removeSuffix("deg").toFloat(), stops)
        val (x, y, centerX, centerY) = Regex("""-?\d+%""").findAll(parts[0]).map { percent(it.value) }.toList()
        return Glow(x, y, centerX, centerY, stops)
    }

    private fun percent(css: String) = css.removeSuffix("%").toInt() / 100f

    private fun color(css: String): Color {
        if (css.startsWith("#")) return Color(0xFF000000 or css.drop(1).toLong(16))
        val (red, green, blue, alpha) = css.removePrefix("rgba(").removeSuffix(")").split(",")
        return Color(red.toInt(), green.toInt(), blue.toInt(), (alpha.toDouble() * 255).roundToInt())
    }

    /** かっこの外のカンマで分ける。 */
    private fun splitTop(css: String): List<String> {
        var depth = 0
        val parts = mutableListOf(StringBuilder())
        for (c in css) {
            if (c == '(') depth++
            if (c == ')') depth--
            if (c == ',' && depth == 0) parts += StringBuilder() else parts.last().append(c)
        }
        return parts.map { it.trim().toString() }
    }
}
