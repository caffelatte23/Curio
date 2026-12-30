package io.github.caffelatte23.curio.item

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** 書き始めたら、画面やアプリを閉じられても最後まで書く。 */
fun ViewModel.launchWrite(block: suspend () -> Unit) {
    viewModelScope.launch { withContext(NonCancellable) { block() } }
}
