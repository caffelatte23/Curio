package io.github.caffelatte23.curio.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.LifecycleResumeEffect

/** 通知の許可を求める関数を作る。もう尋ねられないとき（Android 12までと、断られたあと）は [onBlock] を呼ぶ。 */
@Composable
fun rememberNotificationRequest(onBlock: () -> Unit = {}): () -> Unit {
    val currentOnBlock by rememberUpdatedState(onBlock)
    val activity = LocalActivity.current
    val launcher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            // true なら、今断ったばかりで、次にまた尋ねられる
            val canAskAgain = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                activity?.shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS) == true
            if (!granted && !canAskAgain) currentOnBlock()
        }
    return remember(launcher) {
        {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                currentOnBlock()
            }
        }
    }
}

/** 端末の設定から戻ったときも、今の値にする。 */
@Composable
fun rememberPermitted(read: () -> Boolean): Boolean {
    val currentRead by rememberUpdatedState(read)
    var permitted by remember { mutableStateOf(read()) }
    LifecycleResumeEffect(Unit) {
        permitted = currentRead()
        onPauseOrDispose {}
    }
    return permitted
}

/** 一度断られると、許可はここからしか変えられない。 */
fun Context.openNotificationSettings() = startActivity(
    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, packageName),
)
