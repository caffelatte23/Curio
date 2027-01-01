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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import io.github.caffelatte23.curio.R
import io.github.caffelatte23.curio.sync.ConnectResult
import io.github.caffelatte23.curio.ui.theme.Backdrop
import io.github.caffelatte23.curio.ui.theme.CurioTheme
import io.github.caffelatte23.curio.ui.theme.Sizes
import io.github.caffelatte23.curio.ui.theme.Spacing
import io.github.caffelatte23.curio.ui.theme.glassCard
import kotlinx.coroutines.launch

/** 初めて開いたときの案内。サーバーにつながなくても、自分の案だけで始められる。 */
@Composable
fun Onboarding(
    connect: suspend (url: String, token: String) -> ConnectResult,
    onConnect: () -> Unit,
    onStart: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CurioTheme.colors
    val input = remember { ConnectInput(url = "") }
    val scope = rememberCoroutineScope()
    Backdrop()
    Column(modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = Spacing.Screen)) {
        Column(
            // 文字を大きくした端末でも、始めるボタンが画面の外に出ないようにする
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(vertical = Spacing.Large),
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
                Way(R.drawable.ic_source_claude, R.string.onboarding_claude, R.string.onboarding_claude_description)
                Way(R.drawable.ic_source_share, R.string.onboarding_share, R.string.onboarding_share_description)
                Way(R.drawable.ic_source_manual, R.string.onboarding_manual, R.string.onboarding_manual_description)
            }
            Column(
                Modifier.glassCard(MaterialTheme.shapes.large).padding(Spacing.Large),
                verticalArrangement = Arrangement.spacedBy(Spacing.Small),
            ) {
                Text(
                    stringResource(R.string.connect_title),
                    Modifier.semantics { heading() },
                    style = MaterialTheme.typography.titleMedium,
                )
                ConnectFields(input)
            }
        }
        MainButton(
            text = stringResource(if (input.checking) R.string.connect_checking else R.string.onboarding_connect),
            onClick = { scope.launch { if (input.submit(connect)) onConnect() } },
            enabled = input.ready,
        )
        TextButton(onStart, Modifier.fillMaxWidth(), enabled = !input.checking) {
            Text(stringResource(R.string.onboarding_start), color = colors.sub)
        }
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
