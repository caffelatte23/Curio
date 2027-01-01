package io.github.caffelatte23.curio.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import io.github.caffelatte23.curio.R
import io.github.caffelatte23.curio.sync.ConnectResult
import io.github.caffelatte23.curio.ui.theme.CurioTheme
import io.github.caffelatte23.curio.ui.theme.Spacing
import kotlinx.coroutines.launch

/** つなぐ先の入力。トークンは、画面を離れたら残さない。 */
@Stable
class ConnectInput(url: String) {
    var url by mutableStateOf(url)
    var token by mutableStateOf("")
    var checking by mutableStateOf(false)
        private set
    var problem by mutableStateOf<ConnectResult?>(null)
        private set

    val ready: Boolean
        get() = url.isNotBlank() && token.isNotBlank() && !checking

    /** つながれば true。 */
    suspend fun submit(connect: suspend (url: String, token: String) -> ConnectResult): Boolean {
        checking = true
        problem = null
        val result = try {
            connect(url, token)
        } finally {
            checking = false
        }
        problem = result.takeIf { it != ConnectResult.Connected }
        return problem == null
    }
}

/** サーバーにつなぐ。つながったときだけ保存して [onConnect] を呼ぶ。 */
@Composable
fun ConnectServer(
    savedUrl: String,
    connect: suspend (url: String, token: String) -> ConnectResult,
    onConnect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val input = remember { ConnectInput(savedUrl) }
    val scope = rememberCoroutineScope()
    Column(
        modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Spacing.Screen)
            .padding(bottom = Spacing.Large),
        verticalArrangement = Arrangement.spacedBy(Spacing.Large),
    ) {
        ConnectFields(input)
        MainButton(
            text = stringResource(if (input.checking) R.string.connect_checking else R.string.connect),
            onClick = { scope.launch { if (input.submit(connect)) onConnect() } },
            enabled = input.ready,
        )
    }
}

@Composable
fun ConnectFields(input: ConnectInput, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(Spacing.Medium)) {
        Text(
            stringResource(R.string.connect_lead),
            color = CurioTheme.colors.sub,
            style = MaterialTheme.typography.bodySmall,
        )
        InputField(
            value = input.url,
            onValueChange = { input.url = it },
            label = stringResource(R.string.server_url),
            placeholder = stringResource(R.string.server_url),
            singleLine = true,
            keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, keyboardType = KeyboardType.Uri),
        )
        InputField(
            value = input.token,
            onValueChange = { input.token = it },
            label = stringResource(R.string.token),
            placeholder = stringResource(R.string.token_hint),
            singleLine = true,
            // キーボードに覚えさせない
            keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, keyboardType = KeyboardType.Password),
        )
        input.problem?.let {
            Text(
                stringResource(it.message),
                Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                color = CurioTheme.colors.noticeInk,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@get:StringRes
private val ConnectResult.message: Int
    get() = when (this) {
        ConnectResult.BadUrl -> R.string.connect_bad_url
        ConnectResult.WrongToken -> R.string.connect_wrong_token
        ConnectResult.Connected, ConnectResult.Unreachable -> R.string.connect_unreachable
    }
