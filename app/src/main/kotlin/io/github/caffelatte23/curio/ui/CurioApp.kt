package io.github.caffelatte23.curio.ui

import android.content.res.Resources
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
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
import java.time.Instant
import kotlinx.coroutines.flow.collectLatest

@Composable
fun CurioApp(viewModel: CurioViewModel, modifier: Modifier = Modifier) {
    val backStack = rememberNavBackStack(BoxScreen)
    val snackbarHostState = remember { SnackbarHostState() }
    val resources = LocalResources.current
    LaunchedEffect(viewModel, resources) {
        // 次の操作をしたら前の知らせはすぐ消し、「取り消す」がいつも直前の操作に効くようにする
        viewModel.notices.collectLatest { snackbarHostState.show(it, resources, viewModel) }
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
                    floatingActionButton = {
                        FloatingActionButton(onClick = { backStack.open(QuickAddScreen) }) {
                            Icon(painterResource(R.drawable.ic_add), stringResource(R.string.quick_add))
                        }
                    },
                ) { padding ->
                    BoxList(items, { backStack.open(ItemDetailScreen(it.id)) }, Modifier.padding(padding))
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
                        modifier = Modifier.padding(padding),
                    )
                }
            }
            entry<QuickAddScreen> { screen ->
                BackScaffold(stringResource(R.string.quick_add), { backStack.remove(screen) }, snackbarHostState) {
                    QuickAdd(
                        onAdd = { draft ->
                            // 2度押しで2件入らないよう、画面を閉じられたときだけ入れる
                            if (backStack.remove(screen)) viewModel.add(draft)
                        },
                        modifier = Modifier.padding(it).consumeWindowInsets(it),
                    )
                }
            }
            entry<ItemDetailScreen> { screen ->
                val item by remember(screen.id) { viewModel.item(screen.id) }.collectAsStateWithLifecycle(null)
                BackScaffold(item?.title.orEmpty(), { backStack.remove(screen) }, snackbarHostState) { padding ->
                    item?.let { current ->
                        ItemDetail(
                            item = current,
                            onEdit = { viewModel.edit(screen.id, it) },
                            onMove = { viewModel.move(current, it) },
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
