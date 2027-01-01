package io.github.caffelatte23.curio.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import io.github.caffelatte23.curio.R
import io.github.caffelatte23.curio.sync.SyncProblem
import io.github.caffelatte23.curio.sync.SyncStatus
import io.github.caffelatte23.curio.ui.theme.AppTheme
import io.github.caffelatte23.curio.ui.theme.CurioTheme
import io.github.caffelatte23.curio.ui.theme.Sizes
import io.github.caffelatte23.curio.ui.theme.Spacing
import io.github.caffelatte23.curio.ui.theme.coverSurface
import io.github.caffelatte23.curio.ui.theme.glassCard
import java.time.Duration
import java.time.Instant

/** 設定に出す、つながりの様子。 */
data class ServerState(val connected: Boolean, val status: SyncStatus)

@Composable
fun Settings(
    server: ServerState,
    notify: Boolean,
    theme: AppTheme,
    now: Instant,
    onNotifyChange: (Boolean) -> Unit,
    onConnectClick: () -> Unit,
    onThemeClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Spacing.Screen)
            .padding(bottom = Spacing.Large),
        verticalArrangement = Arrangement.spacedBy(Spacing.Screen),
    ) {
        Section(stringResource(R.string.settings_server), note = serverNote(server, now)) {
            Line(stringResource(R.string.connection)) { ConnectionState(server) }
            HorizontalDivider(color = CurioTheme.colors.glassBorder)
            if (server.connected) {
                LinkLine(stringResource(R.string.server_url), stringResource(R.string.server_url_saved), onConnectClick)
                HorizontalDivider(color = CurioTheme.colors.glassBorder)
                LinkLine(stringResource(R.string.token), stringResource(R.string.token_replace), onConnectClick)
            } else {
                LinkLine(stringResource(R.string.connect_title), value = "", onConnectClick)
            }
        }
        Section(stringResource(R.string.settings_notification)) {
            SwitchLine(
                label = stringResource(R.string.notify),
                description = stringResource(R.string.notify_description),
                checked = notify,
                onChange = onNotifyChange,
            )
        }
        Section(stringResource(R.string.settings_look)) {
            LinkLine(stringResource(R.string.theme), stringResource(theme.label), onThemeClick) {
                Box(Modifier.size(Sizes.Swatch).coverSurface(theme.colors.covers.backend, CircleShape))
            }
        }
    }
}

@Composable
private fun Section(
    title: String,
    modifier: Modifier = Modifier,
    note: String? = null,
    content: @Composable () -> Unit,
) {
    val colors = CurioTheme.colors
    Column(modifier, verticalArrangement = Arrangement.spacedBy(Spacing.Small)) {
        Text(
            title,
            Modifier.padding(horizontal = Spacing.Tiny).semantics { heading() },
            color = colors.sub,
            style = MaterialTheme.typography.titleSmall,
        )
        Column(Modifier.glassCard(MaterialTheme.shapes.large)) { content() }
        if (note != null) {
            Text(
                note,
                Modifier.padding(horizontal = Spacing.Tiny),
                color = colors.muted,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun Line(label: String, modifier: Modifier = Modifier, value: @Composable () -> Unit) {
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = Sizes.SettingLine)
            .padding(horizontal = Spacing.Large, vertical = Spacing.Small),
        horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        value()
    }
}

/** 行のどこを押しても切り替わるスイッチ。 */
@Composable
fun SwitchLine(
    label: String,
    description: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier
            .fillMaxWidth()
            .toggleable(checked, role = Role.Switch, onValueChange = onChange)
            .padding(horizontal = Spacing.Large, vertical = Spacing.Medium),
        horizontalArrangement = Arrangement.spacedBy(Spacing.Medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyLarge)
            Text(description, color = CurioTheme.colors.sub, style = MaterialTheme.typography.bodySmall)
        }
        Switch(checked, onCheckedChange = null)
    }
}

/** 押すと次の画面へ進む行。 */
@Composable
private fun LinkLine(label: String, value: String, onClick: () -> Unit, mark: @Composable () -> Unit = {}) {
    Line(label, Modifier.clickable(role = Role.Button, onClick = onClick)) {
        mark()
        Text(value, color = CurioTheme.colors.sub, style = MaterialTheme.typography.bodyMedium)
        Icon(
            painterResource(R.drawable.ic_forward),
            contentDescription = null,
            modifier = Modifier.size(Sizes.TileIcon),
            tint = CurioTheme.colors.muted,
        )
    }
}

@Composable
private fun ConnectionState(server: ServerState, modifier: Modifier = Modifier) {
    val colors = CurioTheme.colors
    val (text, color) = when {
        !server.connected -> R.string.not_connected to colors.muted
        server.status.problem == SyncProblem.WrongToken -> R.string.connection_wrong_token to colors.noticeInk
        server.status.problem == SyncProblem.Unreachable -> R.string.connection_unreachable to colors.noticeInk
        else -> R.string.connected to colors.gold
    }
    Row(
        modifier,
        horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(Sizes.GroupDot).background(color, CircleShape))
        Text(stringResource(text), color = color, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun serverNote(server: ServerState, now: Instant): String {
    val syncedAt = server.status.syncedAt
    if (!server.connected || syncedAt == null) return stringResource(R.string.settings_server_note)
    return stringResource(R.string.synced, elapsed(Duration.between(syncedAt, now)))
}

@Composable
private fun elapsed(duration: Duration): String = when {
    duration.toMinutes() < 1 -> stringResource(R.string.elapsed_now)
    duration.toHours() < 1 -> stringResource(R.string.elapsed_minutes, duration.toMinutes())
    duration.toDays() < 1 -> stringResource(R.string.elapsed_hours, duration.toHours())
    else -> stringResource(R.string.elapsed_days, duration.toDays())
}
