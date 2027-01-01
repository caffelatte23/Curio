package io.github.caffelatte23.curio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.caffelatte23.curio.ui.CurioApp
import io.github.caffelatte23.curio.ui.CurioViewModel
import io.github.caffelatte23.curio.ui.theme.CurioTheme

class MainActivity : ComponentActivity() {
    private val viewModel: CurioViewModel by viewModels {
        val app = application as CurioApplication
        viewModelFactory {
            initializer {
                CurioViewModel(app.repository, app.themeStore, app.onboardingStore, app.syncStore, app.syncScheduler)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        viewModel.startSync()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CurioTheme((application as CurioApplication).themeStore) {
                CurioApp(viewModel)
            }
        }
    }
}
