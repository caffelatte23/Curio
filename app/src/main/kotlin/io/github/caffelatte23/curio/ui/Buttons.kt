package io.github.caffelatte23.curio.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import io.github.caffelatte23.curio.R
import io.github.caffelatte23.curio.ui.theme.Corners
import io.github.caffelatte23.curio.ui.theme.CurioTheme
import io.github.caffelatte23.curio.ui.theme.Sizes
import io.github.caffelatte23.curio.ui.theme.accentSurface
import io.github.caffelatte23.curio.ui.theme.glassCard

/** 画面で1つだけの、進める操作のボタン。 */
@Composable
fun MainButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val colors = CurioTheme.colors
    BigButton(
        text = text,
        color = if (enabled) colors.onAccent else colors.muted,
        onClick = onClick,
        modifier = modifier.then(
            if (enabled) Modifier.accentSurface(Corners.MainButton) else Modifier.glassCard(Corners.MainButton),
        ),
        enabled = enabled,
    )
}

/** [MainButton] の隣に置く、色を付けないボタン。 */
@Composable
fun SubButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    BigButton(text, CurioTheme.colors.sub, onClick, modifier.glassCard(Corners.MainButton))
}

@Composable
private fun BigButton(
    text: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Box(
        modifier
            .fillMaxWidth()
            .height(Sizes.MainButton)
            .clickable(enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = color, style = MaterialTheme.typography.titleMedium)
    }
}

/** 右下の、ひとこと追加のボタン。 */
@Composable
fun QuickAddButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(Sizes.Fab)
            .accentSurface(Corners.Cover)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(R.drawable.ic_add), stringResource(R.string.quick_add), tint = CurioTheme.colors.onAccent)
    }
}

/** 見出しの左に置く印。 */
@Composable
fun AppMark(modifier: Modifier = Modifier, @DrawableRes icon: Int = R.drawable.ic_box) {
    Box(modifier.size(Sizes.AppMark).accentSurface(Corners.AppMark), contentAlignment = Alignment.Center) {
        Icon(
            painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(Sizes.AppMarkIcon),
            tint = CurioTheme.colors.onAccent,
        )
    }
}
