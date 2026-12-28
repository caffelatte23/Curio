package io.github.caffelatte23.curio.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle

private val LocalCurioColors = staticCompositionLocalOf { NightColors }

/** 色と大きさの直書きを置いてよいのは、このパッケージだけ。 */
object CurioTheme {
    val colors: CurioColors
        @Composable get() = LocalCurioColors.current
}

@Composable
fun CurioTheme(colors: CurioColors = NightColors, content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = colors.toMaterial(), shapes = CurioShapes, typography = CurioTypography) {
        CompositionLocalProvider(
            LocalCurioColors provides colors,
            LocalContentColor provides colors.ink,
            content = content,
        )
    }
}

/** アプリ全体を、選んだテーマにする。テーマを読み終えるまでは、別のテーマが一瞬見えないように何も出さない。 */
@Composable
fun CurioTheme(store: ThemeStore, content: @Composable () -> Unit) {
    val setting by store.setting.collectAsStateWithLifecycle(null)
    val colors = setting?.shown(isSystemInDarkTheme())?.colors ?: return
    val view = LocalView.current
    SideEffect {
        // 端末のダークモードではなく、テーマの明るさに時計や電池の色を合わせる
        val window = (view.context as? Activity)?.window ?: return@SideEffect
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = colors.isLight
            isAppearanceLightNavigationBars = colors.isLight
        }
    }
    CurioTheme(colors, content)
}

/** Material の部品が、そのまま置いてもテーマに合う色になるように割り当てる。 */
private fun CurioColors.toMaterial(): ColorScheme {
    val raised = glass.compositeOver(surface)
    val selected = glassBorder.compositeOver(raised)
    return (if (isLight) lightColorScheme() else darkColorScheme()).copy(
        primary = gold,
        onPrimary = surface,
        secondary = ink,
        onSecondary = surface,
        secondaryContainer = selected,
        onSecondaryContainer = ink,
        // 右下のボタン
        primaryContainer = accent.stops[1].color,
        onPrimaryContainer = onAccent,
        background = background,
        onBackground = ink,
        surface = surface,
        onSurface = ink,
        onSurfaceVariant = sub,
        surfaceTint = Color.Transparent,
        surfaceContainerLowest = surface,
        surfaceContainerLow = raised,
        surfaceContainer = raised,
        surfaceContainerHigh = raised,
        surfaceContainerHighest = raised,
        inverseSurface = glassStrong.compositeOver(raised),
        inverseOnSurface = ink,
        inversePrimary = gold,
        outline = muted,
        outlineVariant = dash.compositeOver(surface),
    )
}
