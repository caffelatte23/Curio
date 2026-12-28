package io.github.caffelatte23.curio.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import io.github.caffelatte23.curio.R
import io.github.caffelatte23.curio.item.ItemEntity
import io.github.caffelatte23.curio.ui.theme.Backdrop
import io.github.caffelatte23.curio.ui.theme.CurioTheme
import io.github.caffelatte23.curio.ui.theme.GlassSurface
import io.github.caffelatte23.curio.ui.theme.Sizes
import io.github.caffelatte23.curio.ui.theme.Spacing
import io.github.caffelatte23.curio.ui.theme.behindGlass
import io.github.caffelatte23.curio.ui.theme.rememberGlassBackdrop

/** 下にタブのある画面の枠。中身は下のタブの後ろまで広がるので、[content] に渡す余白を一覧の終わりに空ける。 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TabScaffold(
    tab: Tab,
    onTabClick: (Tab) -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    floatingActionButton: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    val backdrop = rememberGlassBackdrop()
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (tab == Tab.Box) AppMark()
                        Text(stringResource(tab.label))
                    }
                },
                colors = clearTopBar(),
            )
        },
        floatingActionButton = floatingActionButton,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            GlassSurface(backdrop) {
                TabBar(tab, onTabClick)
                HorizontalDivider(color = CurioTheme.colors.navBorder)
            }
        },
    ) { padding ->
        Box(Modifier.behindGlass(backdrop)) {
            Backdrop()
            Box(Modifier.padding(top = padding.calculateTopPadding())) {
                content(PaddingValues(bottom = padding.calculateBottomPadding()))
            }
        }
    }
}

@Composable
private fun TabBar(tab: Tab, onTabClick: (Tab) -> Unit) {
    Row(Modifier.selectableGroup().navigationBarsPadding().height(Sizes.TabBar)) {
        Tab.entries.forEach {
            val selected = it == tab
            Column(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .selectable(selected, role = Role.Tab, onClick = { onTabClick(it) }),
                verticalArrangement = Arrangement.spacedBy(Spacing.Tiny, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                val color = if (selected) CurioTheme.colors.ink else CurioTheme.colors.sub
                Icon(painterResource(it.icon), contentDescription = null, tint = color)
                Text(
                    stringResource(it.label),
                    color = color,
                    fontWeight = if (selected) FontWeight.Bold else null,
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
    }
}

/** タブの上に開く画面の枠。 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackScaffold(
    title: String,
    onBack: () -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    bottomBar: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        modifier = modifier,
        bottomBar = bottomBar,
        topBar = {
            TopAppBar(
                title = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(painterResource(R.drawable.ic_back), stringResource(R.string.back))
                    }
                },
                colors = clearTopBar(),
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        Backdrop()
        content(padding)
    }
}

/** 後ろの [Backdrop] をそのまま見せる、上のバーの色。 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun clearTopBar(): TopAppBarColors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)

@Composable
fun ItemRow(
    item: ItemEntity,
    supporting: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailing: @Composable (() -> Unit)? = null,
) {
    ListItem(
        onClick = onClick,
        modifier = modifier,
        trailingContent = trailing,
        supportingContent = { Text(supporting) },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
    ) {
        Text(item.title)
    }
}

@Composable
fun EmptyMessage(text: String, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize().padding(Spacing.Huge), contentAlignment = Alignment.Center) {
        Text(text, textAlign = TextAlign.Center)
    }
}
