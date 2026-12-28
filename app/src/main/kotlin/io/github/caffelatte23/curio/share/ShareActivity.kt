package io.github.caffelatte23.curio.share

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.caffelatte23.curio.CurioApplication
import io.github.caffelatte23.curio.R
import io.github.caffelatte23.curio.ui.theme.CurioTheme

/** 他のアプリから共有された文を、題名を確かめて箱に入れる。 */
class ShareActivity : ComponentActivity() {
    private val viewModel: ShareViewModel by viewModels {
        viewModelFactory { initializer { ShareViewModel((application as CurioApplication).repository) } }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val shared = SharedText(
            subject = intent.getStringExtra(Intent.EXTRA_SUBJECT),
            // 装飾つきの文も届くので、String ではなく CharSequence で受ける
            text = intent.getCharSequenceExtra(Intent.EXTRA_TEXT)?.toString(),
        )
        setContent {
            val saved by viewModel.saved.collectAsStateWithLifecycle()
            LaunchedEffect(saved) {
                if (saved) {
                    Toast.makeText(this@ShareActivity, R.string.share_done, Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
            CurioTheme((application as CurioApplication).themeStore) {
                ShareReceive(shared, onAdd = viewModel::save, onCancel = ::finish)
            }
        }
    }
}
