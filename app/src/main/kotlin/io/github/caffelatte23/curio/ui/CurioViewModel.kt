package io.github.caffelatte23.curio.ui

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.caffelatte23.curio.R
import io.github.caffelatte23.curio.item.ItemChange
import io.github.caffelatte23.curio.item.ItemDraft
import io.github.caffelatte23.curio.item.ItemEntity
import io.github.caffelatte23.curio.item.ItemRepository
import io.github.caffelatte23.curio.item.ItemSource
import io.github.caffelatte23.curio.item.ItemState
import io.github.caffelatte23.curio.item.moveTo
import io.github.caffelatte23.curio.ui.theme.ThemeSetting
import io.github.caffelatte23.curio.ui.theme.ThemeStore
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** 操作のあとの知らせ。[undo] があれば取り消せる。 */
data class Notice(@param:StringRes val text: Int, val title: String, val undo: ItemChange? = null)

/** 画面を離れても書き込みが止まらないよう、操作はすべてここから行う。null の一覧は読み込み中。 */
class CurioViewModel(
    private val repository: ItemRepository,
    private val themeStore: ThemeStore,
    private val onboardingStore: OnboardingStore,
) : ViewModel() {
    val box = repository.observe(ItemState.Box).asState()

    /** 着手から形になったまで。別々に読むと、移した瞬間に同じ案が両方へ出るので、まとめて読む。 */
    val progress = repository.observe(
        ItemState.Started,
        ItemState.Designing,
        ItemState.Building,
        ItemState.Done,
    ).asState()

    private val noticeChannel = Channel<Notice>(Channel.CONFLATED)
    val notices: Flow<Notice> = noticeChannel.receiveAsFlow()

    val onboarded: Flow<Boolean> = onboardingStore.finished

    fun finishOnboarding() {
        write { onboardingStore.finish() }
    }

    val theme: Flow<ThemeSetting> = themeStore.setting

    fun saveTheme(setting: ThemeSetting) {
        write { themeStore.save(setting) }
    }

    fun item(id: String): Flow<ItemEntity?> = repository.observe(id)

    fun add(draft: ItemDraft) {
        write {
            val item = repository.add(ItemSource.Manual, draft)
            noticeChannel.send(Notice(R.string.notice_added, item.title))
        }
    }

    fun move(item: ItemEntity, target: ItemState) {
        write {
            // 続けて押されて、もう移ったあとなら何もしない
            val change = repository.change(item.id) { if (it.state == item.state) it.moveTo(target) else it }
            if (change.before != change.after) noticeChannel.send(Notice(target.noticeText, item.title, change))
        }
    }

    fun edit(id: String, transform: (ItemEntity) -> ItemEntity) {
        write { repository.change(id, transform) }
    }

    fun undo(change: ItemChange) {
        write { repository.undo(change) }
    }

    /** 書き始めたら、アプリを閉じられても最後まで書く。 */
    private fun write(block: suspend () -> Unit) {
        viewModelScope.launch { withContext(NonCancellable) { block() } }
    }

    private fun Flow<List<ItemEntity>>.asState(): StateFlow<List<ItemEntity>?> =
        stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}

private val ItemState.noticeText: Int
    get() = if (this == ItemState.Box) R.string.notice_returned else R.string.notice_moved
