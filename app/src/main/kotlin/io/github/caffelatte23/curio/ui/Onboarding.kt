package io.github.caffelatte23.curio.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import io.github.caffelatte23.curio.R
import io.github.caffelatte23.curio.ui.theme.Backdrop
import io.github.caffelatte23.curio.ui.theme.CurioTheme
import io.github.caffelatte23.curio.ui.theme.Sizes
import io.github.caffelatte23.curio.ui.theme.Spacing
import io.github.caffelatte23.curio.ui.theme.glassCard

/** 初めて開いたときの案内。サーバーにつなぐ道は、つなげるようになる v0.4 で足す。 */
@Composable
fun Onboarding(onStart: () -> Unit, modifier: Modifier = Modifier) {
    val colors = CurioTheme.colors
    Backdrop()
    Column(modifier.fillMaxSize().safeDrawingPadding().padding(Spacing.Screen)) {
        Column(
            // 文字を大きくした端末でも、始めるボタンが画面の外に出ないようにする
            Modifier.weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(Spacing.Large),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppMark()
                Text(
                    stringResource(R.string.app_name),
                    color = colors.sub,
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            Text(
                stringResource(R.string.onboarding_title),
                Modifier.semantics { heading() },
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                stringResource(R.string.onboarding_lead),
                color = colors.sub,
                style = MaterialTheme.typography.bodyMedium,
            )
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.Small)) {
                Way(R.drawable.ic_source_manual, R.string.onboarding_manual, R.string.onboarding_manual_description)
                Way(R.drawable.ic_source_share, R.string.onboarding_share, R.string.onboarding_share_description)
            }
        }
        MainButton(stringResource(R.string.onboarding_start), onStart, Modifier.padding(top = Spacing.Large))
    }
}

/** 案の入れ方の1つ。 */
@Composable
private fun Way(@DrawableRes icon: Int, title: Int, description: Int) {
    val colors = CurioTheme.colors
    Row(
        Modifier
            .fillMaxWidth()
            .glassCard(MaterialTheme.shapes.medium)
            .padding(horizontal = Spacing.Large, vertical = Spacing.Medium),
        horizontalArrangement = Arrangement.spacedBy(Spacing.Medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(icon), contentDescription = null, Modifier.size(Sizes.TileIcon), tint = colors.gold)
        Column {
            Text(stringResource(title), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
            Text(stringResource(description), color = colors.muted, style = MaterialTheme.typography.bodySmall)
        }
    }
}
