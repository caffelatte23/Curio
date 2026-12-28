package io.github.caffelatte23.curio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import io.github.caffelatte23.curio.ui.CurioApp
import io.github.caffelatte23.curio.ui.theme.CurioTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CurioTheme {
                CurioApp()
            }
        }
    }
}
