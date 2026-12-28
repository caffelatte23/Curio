package io.github.caffelatte23.curio.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import io.github.caffelatte23.curio.R
import io.github.caffelatte23.curio.ui.theme.AppTheme
import io.github.caffelatte23.curio.ui.theme.Corners
import io.github.caffelatte23.curio.ui.theme.Cover
import io.github.caffelatte23.curio.ui.theme.CurioTheme
import io.github.caffelatte23.curio.ui.theme.Sizes
import io.github.caffelatte23.curio.ui.theme.Spacing
import io.github.caffelatte23.curio.ui.theme.ThemeSetting
import io.github.caffelatte23.curio.ui.theme.coverSurface
import io.github.caffelatte23.curio.ui.theme.glassCard

/** きせかえ。選ぶとすぐアプリ全体が切り替わるので、この画面がそのまま見本になる。 */
@Composable
fun ThemePicker(setting: ThemeSetting, onChange: (ThemeSetting) -> Unit, modifier: Modifier = Modifier) {
    val colors = CurioTheme.colors
    Column(
        modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Spacing.Screen)
            .padding(bottom = Spacing.Large),
        verticalArrangement = Arrangement.spacedBy(Spacing.Large),
    ) {
        Text(stringResource(R.string.theme_lead), color = colors.sub, style = MaterialTheme.typography.bodyMedium)
        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(Spacing.Small)) {
            AppTheme.entries.chunked(2).forEach { pair ->
                Row(
                    Modifier.height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
                ) {
                    pair.forEach { theme ->
                        ThemeCard(
                            theme = theme,
                            selected = theme == setting.theme,
                            onClick = { onChange(setting.copy(theme = theme)) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
        NightSwitch(setting.nightWhenDark, onChange = { onChange(setting.copy(nightWhenDark = it)) })
        Text(stringResource(R.string.theme_note), color = colors.muted, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun ThemeCard(theme: AppTheme, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = CurioTheme.colors
    val ring = if (selected) Modifier.border(Sizes.StepLine, colors.gold, Corners.Cover) else Modifier
    Column(
        modifier
            .fillMaxHeight()
            .glassCard(Corners.Cover)
            .then(ring)
            .selectable(selected, role = Role.RadioButton, onClick = onClick)
            .padding(Spacing.Small),
        verticalArrangement = Arrangement.spacedBy(Spacing.Small),
    ) {
        ThemeSample(theme)
        Row(
            Modifier.padding(horizontal = Spacing.Tiny),
            horizontalArrangement = Arrangement.spacedBy(Spacing.Tiny),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(theme.label),
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    stringResource(theme.description),
                    color = colors.sub,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            CheckMark(selected)
        }
    }
}

@Composable
private fun CheckMark(selected: Boolean) {
    val colors = CurioTheme.colors
    val surface = if (selected) {
        Modifier.background(colors.accent, CircleShape)
    } else {
        Modifier.border(Sizes.StepLine, colors.dash, CircleShape)
    }
    Box(Modifier.size(Sizes.Check).then(surface), contentAlignment = Alignment.Center) {
        if (selected) {
            Icon(
                painterResource(R.drawable.ic_check),
                contentDescription = null,
                modifier = Modifier.size(Sizes.CheckIcon),
                tint = colors.onAccent,
            )
        }
    }
}

/** テーマの背景に、表紙を2枚重ねた見本。 */
@Composable
private fun ThemeSample(theme: AppTheme) {
    CurioTheme(theme.colors) {
        val colors = CurioTheme.colors
        Box(
            Modifier
                .fillMaxWidth()
                .height(Sizes.SampleHeight)
                .clip(MaterialTheme.shapes.medium)
                .drawBehind {
                    drawRect(colors.background)
                    colors.glow.forEach { drawRect(it) }
                },
        ) {
            SampleCover(colors.covers.oss, -Spacing.Medium, tilt = -10f)
            SampleCover(colors.covers.backend, Spacing.Small, tilt = 6f)
            Row(
                Modifier.align(Alignment.BottomEnd).padding(Spacing.Small),
                horizontalArrangement = Arrangement.spacedBy(Spacing.Tiny),
            ) {
                Box(Modifier.size(Sizes.SampleDot).background(colors.notice, CircleShape))
                Box(Modifier.size(Sizes.SampleDot).background(colors.accent, CircleShape))
            }
        }
    }
}

@Composable
private fun BoxScope.SampleCover(cover: Cover, shift: Dp, tilt: Float) {
    Box(
        Modifier
            .align(Alignment.Center)
            .offset(x = shift)
            .rotate(tilt)
            .size(Sizes.SampleCoverWidth, Sizes.SampleCoverHeight)
            .coverSurface(cover, Corners.Tile),
    )
}

@Composable
private fun NightSwitch(checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .glassCard(Corners.Cover)
            .toggleable(checked, role = Role.Switch, onValueChange = onChange)
            .padding(horizontal = Spacing.Large, vertical = Spacing.Medium),
        horizontalArrangement = Arrangement.spacedBy(Spacing.Medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                stringResource(R.string.night_when_dark),
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.bodyLarge,
            )
            Text(
                stringResource(R.string.night_when_dark_description),
                color = CurioTheme.colors.sub,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        Switch(checked, onCheckedChange = null)
    }
}
