package io.github.caffelatte23.curio.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import io.github.caffelatte23.curio.R
import io.github.caffelatte23.curio.item.ItemState
import io.github.caffelatte23.curio.ui.theme.CurioTheme
import io.github.caffelatte23.curio.ui.theme.Sizes
import io.github.caffelatte23.curio.ui.theme.Spacing
import io.github.caffelatte23.curio.ui.theme.glassCard

/** 箱から形になるまでの道のり。届いた案と見送りは通らない。 */
private val STEPS = ItemState.entries - setOf(ItemState.Proposed, ItemState.Skipped)

/** 今どこまで進んだか。読み上げでは、今の状態だけを伝える。 */
@Composable
fun StateSteps(state: ItemState, modifier: Modifier = Modifier) {
    val spoken = stringResource(R.string.state_now, stringResource(state.label))
    Column(
        modifier
            .fillMaxWidth()
            .clearAndSetSemantics { contentDescription = spoken }
            .glassCard(MaterialTheme.shapes.large)
            .padding(horizontal = Spacing.Small, vertical = Spacing.Medium),
        verticalArrangement = Arrangement.spacedBy(Spacing.Small),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row {
            STEPS.forEach { Step(it, state, Modifier.weight(1f)) }
        }
        if (state == ItemState.Box) {
            Text(
                stringResource(R.string.not_started),
                color = CurioTheme.colors.muted,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun Step(step: ItemState, current: ItemState, modifier: Modifier = Modifier) {
    val colors = CurioTheme.colors
    val warm = colors.accent.stops[1].color
    val lineColor = if (step < current) warm else colors.dash
    Column(
        modifier.drawBehind {
            if (step == STEPS.last()) return@drawBehind
            val y = (Sizes.StepRing + Sizes.StepDot / 2).toPx()
            val center = size.width / 2
            // 次の点の真ん中まで引く。点はあとから上に描かれる
            drawLine(lineColor, Offset(center, y), Offset(center + size.width, y), Sizes.StepLine.toPx())
        },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.Tiny),
    ) {
        val halo = if (step == current) Modifier.background(warm.copy(alpha = 0.18f), CircleShape) else Modifier
        Box(halo.padding(Sizes.StepRing)) {
            val dot = when {
                step == current -> Modifier.background(colors.accent, CircleShape)

                step < current -> Modifier.background(warm, CircleShape)

                else -> Modifier.background(
                    colors.surface,
                    CircleShape,
                ).border(Sizes.StepLine, colors.dash, CircleShape)
            }
            Box(dot.size(Sizes.StepDot))
        }
        Text(
            stringResource(step.label),
            color = when {
                step == current -> colors.ink
                step < current -> colors.sub
                else -> colors.muted
            },
            fontWeight = if (step == current) FontWeight.Bold else FontWeight.Medium,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.labelSmall,
        )
    }
}
