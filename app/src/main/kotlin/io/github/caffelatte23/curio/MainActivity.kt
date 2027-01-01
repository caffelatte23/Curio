package io.github.caffelatte23.curio

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.caffelatte23.curio.sync.ArrivalNotifier
import io.github.caffelatte23.curio.ui.CurioApp
import io.github.caffelatte23.curio.ui.CurioViewModel
import io.github.caffelatte23.curio.ui.theme.CurioTheme

class MainActivity : ComponentActivity() {
    private val viewModel: CurioViewModel by viewModels {
        val app = application as CurioApplication
        viewModelFactory {
            initializer {
                CurioViewModel(
                    app.repository,
                    app.themeStore,
                    app.onboardingStore,
                    app.syncStore,
                    app.syncScheduler,
                    app.arrivalNotifier,
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        (application as CurioApplication).arrivalNotifier.onAppOpen()
        viewModel.startSync()
    }

    override fun onStop() {
        (application as CurioApplication).arrivalNotifier.onAppClose()
        super.onStop()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        openBoxIfAsked(intent)
    }

    private fun openBoxIfAsked(intent: Intent) {
        if (intent.action == ArrivalNotifier.ACTION_OPEN_BOX) viewModel.openBox()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) openBoxIfAsked(intent)
        setContent {
            CurioTheme((application as CurioApplication).themeStore) {
                CurioApp(viewModel)
            }
        }
    }
}
