package io.github.caffelatte23.curio.share

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.caffelatte23.curio.item.ItemDraft
import io.github.caffelatte23.curio.item.ItemRepository
import io.github.caffelatte23.curio.item.ItemSource
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** 保存中に画面が回転しても、2度入れず、終わりを見失わないように状態を持つ。 */
class ShareViewModel(private val repository: ItemRepository) : ViewModel() {
    private var started = false
    private val savedState = MutableStateFlow(false)
    val saved: StateFlow<Boolean> = savedState

    fun save(draft: ItemDraft) {
        if (started) return
        started = true
        viewModelScope.launch {
            withContext(NonCancellable) { repository.add(ItemSource.Share, draft) }
            savedState.value = true
        }
    }
}
