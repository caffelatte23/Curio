package io.github.caffelatte23.curio.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import io.github.caffelatte23.curio.R

@Composable
fun CurioApp(modifier: Modifier = Modifier) {
    val backStack = rememberNavBackStack(BoxScreen)
    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        entryProvider = entryProvider {
            entry<BoxScreen> {
                TabScaffold(
                    tab = Tab.Box,
                    onTabClick = backStack::switchTo,
                    emptyText = stringResource(R.string.box_empty),
                    floatingActionButton = {
                        FloatingActionButton(onClick = { backStack.add(QuickAddScreen) }) {
                            Icon(painterResource(R.drawable.ic_add), stringResource(R.string.quick_add))
                        }
                    },
                )
            }
            entry<ProgressScreen> {
                TabScaffold(
                    tab = Tab.Progress,
                    onTabClick = backStack::switchTo,
                    emptyText = stringResource(R.string.progress_empty),
                )
            }
            entry<QuickAddScreen> {
                QuickAdd(onBack = { backStack.removeLastOrNull() })
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TabScaffold(
    tab: Tab,
    onTabClick: (Tab) -> Unit,
    emptyText: String,
    modifier: Modifier = Modifier,
    floatingActionButton: @Composable () -> Unit = {},
) {
    Scaffold(
        modifier = modifier,
        topBar = { TopAppBar(title = { Text(stringResource(tab.label)) }) },
        floatingActionButton = floatingActionButton,
        bottomBar = {
            NavigationBar {
                Tab.entries.forEach {
                    NavigationBarItem(
                        selected = it == tab,
                        onClick = { onTabClick(it) },
                        icon = { Icon(painterResource(it.icon), contentDescription = null) },
                        label = { Text(stringResource(it.label)) },
                    )
                }
            }
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
            Text(emptyText)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuickAdd(onBack: () -> Unit, modifier: Modifier = Modifier) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.quick_add)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(painterResource(R.drawable.ic_back), stringResource(R.string.back))
                    }
                },
            )
        },
    ) { padding ->
        // 入力欄は v0.1-C1-3 で足す
        Box(Modifier.fillMaxSize().padding(padding))
    }
}
