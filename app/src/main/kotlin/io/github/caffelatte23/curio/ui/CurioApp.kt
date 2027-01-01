package io.github.caffelatte23.curio.ui

import android.content.res.Resources
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import io.github.caffelatte23.curio.R
import io.github.caffelatte23.curio.item.ItemState
import io.github.caffelatte23.curio.ui.theme.CurioTheme
import java.time.Instant
import kotlinx.coroutines.flow.collectLatest

@Composable
fun CurioApp(viewModel: CurioViewModel, modifier: Modifier = Modifier) {
    val onboarded by viewModel.onboarded.collectAsStateWithLifecycle(null)
    val askNotification = rememberNotificationRequest()
    var justStarted by rememberSaveable { mutableStateOf(false) }
    if (onboarded != true) {
        // null は読み込み中。案内が一瞬見えないように、読み終えるまでは何も出さない
        if (onboarded == false) {
            Onboarding(
                connect = viewModel::connect,
                onConnect = {
                    viewModel.finishOnboarding()
                    askNotification()
                },
                onStart = {
                    justStarted = true
                    viewModel.finishOnboarding()
                },
                modifier = modifier,
            )
        }
        return
    }
    val backStack = rememberNavBackStack(BoxScreen)
    val snackbarHostState = remember { SnackbarHostState() }
    val resources = LocalResources.current
    LaunchedEffect(viewModel, resources) {
        // 次の操作をしたら前の知らせはすぐ消し、「取り消す」がいつも直前の操作に効くようにする
        viewModel.notices.collectLatest { snackbarHostState.show(it, resources, viewModel) }
    }
    LaunchedEffect(viewModel) {
        viewModel.openBoxes.collect { backStack.backToBox() }
    }
    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        entryProvider = entryProvider {
            entry<BoxScreen> {
                val items by viewModel.box.collectAsStateWithLifecycle()
                TabScaffold(
                    tab = Tab.Box,
                    onTabClick = backStack::switchTo,
                    snackbarHostState = snackbarHostState,
                    actions = {
                        IconButton(onClick = { backStack.open(SettingsScreen) }) {
                            Icon(
                                painterResource(R.drawable.ic_settings),
                                stringResource(R.string.settings),
                                tint = CurioTheme.colors.sub,
                            )
                        }
                    },
                    floatingActionButton = {
                        QuickAdd(onAdd = viewModel::add, openAtFirst = justStarted)
                    },
                ) { padding ->
                    BoxList(items, { backStack.open(ItemDetailScreen(it.id)) }, viewModel::move, padding)
                }
            }
            entry<ProgressScreen> {
                val items by viewModel.progress.collectAsStateWithLifecycle()
                TabScaffold(Tab.Progress, backStack::switchTo, snackbarHostState) { padding ->
                    ProgressList(
                        items = items,
                        now = rememberNow(),
                        onItemClick = { backStack.open(ItemDetailScreen(it.id)) },
                        onReturnToBox = { viewModel.move(it, ItemState.Box) },
                        contentPadding = padding,
                    )
                }
            }
            entry<SettingsScreen> { screen ->
                val server by viewModel.server.collectAsStateWithLifecycle(null)
                val theme by viewModel.theme.collectAsStateWithLifecycle(null)
                BackScaffold(stringResource(R.string.settings), {
                    backStack.remove(screen)
                }, snackbarHostState) { padding ->
                    val (shownServer, shownTheme) = server to theme
                    val context = LocalContext.current
                    val notify by viewModel.notify.collectAsStateWithLifecycle(null)
                    val permitted = rememberPermitted(viewModel::isNotifyPermitted)
                    val askOrOpenSettings = rememberNotificationRequest { context.openNotificationSettings() }
                    val notifyOn = notify?.let { it && permitted }
                    if (shownServer != null && shownTheme != null && notifyOn != null) {
                        Settings(
                            server = shownServer,
                            notify = notifyOn,
                            theme = shownTheme.theme,
                            now = rememberNow(),
                            onNotifyChange = {
                                viewModel.saveNotify(it)
                                if (it && !permitted) askOrOpenSettings()
                            },
                            onConnectClick = { backStack.open(ConnectScreen) },
                            onThemeClick = { backStack.open(ThemeScreen) },
                            modifier = Modifier.padding(padding),
                        )
                    }
                }
            }
            entry<ConnectScreen> { screen ->
                val savedUrl by viewModel.serverUrl.collectAsStateWithLifecycle(null)
                BackScaffold(stringResource(R.string.connect_title), {
                    backStack.remove(screen)
                }, snackbarHostState) { padding ->
                    savedUrl?.let {
                        ConnectServer(
                            savedUrl = it,
                            connect = viewModel::connect,
                            onConnect = {
                                backStack.remove(screen)
                                askNotification()
                            },
                            modifier = Modifier.padding(padding).consumeWindowInsets(padding).imePadding(),
                        )
                    }
                }
            }
            entry<ThemeScreen> { screen ->
                val setting by viewModel.theme.collectAsStateWithLifecycle(null)
                BackScaffold(stringResource(R.string.theme), {
                    backStack.remove(screen)
                }, snackbarHostState) { padding ->
                    setting?.let { ThemePicker(it, viewModel::saveTheme, Modifier.padding(padding)) }
                }
            }
            entry<ItemDetailScreen> { screen ->
                val item by remember(screen.id) { viewModel.item(screen.id) }.collectAsStateWithLifecycle(null)
                BackScaffold(
                    // 題名はすぐ下に大きく出るので、上のバーには出さない
                    title = "",
                    onBack = { backStack.remove(screen) },
                    snackbarHostState = snackbarHostState,
                    bottomBar = {
                        item?.let { current ->
                            ItemDetailActions(
                                item = current,
                                onMove = { viewModel.move(current, it) },
                                onBack = { backStack.remove(screen) },
                            )
                        }
                    },
                ) { padding ->
                    item?.let { current ->
                        ItemDetail(
                            item = current,
                            onEdit = { viewModel.edit(screen.id, it) },
                            modifier = Modifier.padding(padding).consumeWindowInsets(padding),
                        )
                    }
                }
            }
        },
    )
}

private suspend fun SnackbarHostState.show(notice: Notice, resources: Resources, viewModel: CurioViewModel) {
    val result = showSnackbar(
        message = resources.getString(notice.text, notice.title.shorten()),
        actionLabel = notice.undo?.let { resources.getString(R.string.undo) },
        duration = SnackbarDuration.Short,
    )
    if (result == SnackbarResult.ActionPerformed) notice.undo?.let(viewModel::undo)
}

/** 画面に戻るたびに今の時刻を取り直す。開いたまま日をまたいでも、戻れば止まった案の知らせが出る。 */
@Composable
private fun rememberNow(): Instant {
    var now by remember { mutableStateOf(Instant.now()) }
    LifecycleStartEffect(Unit) {
        now = Instant.now()
        onStopOrDispose {}
    }
    return now
}
