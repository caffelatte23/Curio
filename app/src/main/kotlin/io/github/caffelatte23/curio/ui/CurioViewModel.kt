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
import io.github.caffelatte23.curio.item.launchWrite
import io.github.caffelatte23.curio.item.moveTo
import io.github.caffelatte23.curio.sync.ArrivalNotifier
import io.github.caffelatte23.curio.sync.ConnectResult
import io.github.caffelatte23.curio.sync.SyncScheduler
import io.github.caffelatte23.curio.sync.SyncStore
import io.github.caffelatte23.curio.sync.tryConnect
import io.github.caffelatte23.curio.ui.theme.ThemeSetting
import io.github.caffelatte23.curio.ui.theme.ThemeStore
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** 操作のあとの知らせ。[undo] があれば取り消せる。 */
data class Notice(@param:StringRes val text: Int, val title: String, val undo: ItemChange? = null)

/** 画面を離れても書き込みが止まらないよう、操作はすべてここから行う。null の一覧は読み込み中。 */
class CurioViewModel(
    private val repository: ItemRepository,
    private val themeStore: ThemeStore,
    private val onboardingStore: OnboardingStore,
    private val syncStore: SyncStore,
    private val syncScheduler: SyncScheduler,
    private val notifier: ArrivalNotifier,
) : ViewModel() {
    /** 届いた案と箱の案。[progress] と同じわけで、まとめて読む。 */
    val box = repository.observe(ItemState.Proposed, ItemState.Box).asState()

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
        launchWrite { onboardingStore.finish() }
    }

    val theme: Flow<ThemeSetting> = themeStore.setting

    fun saveTheme(setting: ThemeSetting) {
        launchWrite { themeStore.save(setting) }
    }

    val server: Flow<ServerState> = combine(syncStore.connection, syncStore.status) { connection, status ->
        ServerState(connected = connection != null, status)
    }

    /** つなぐ先のURL。まだつないでいなければ空。 */
    val serverUrl: Flow<String> = syncStore.connection.map { it?.url.orEmpty() }

    /** 確かめている間に画面が作り直されても、途中で止めない。 */
    suspend fun connect(url: String, token: String): ConnectResult = viewModelScope.async {
        syncStore.tryConnect(url, token).also { if (it == ConnectResult.Connected) syncScheduler.start() }
    }.await()

    private val openBoxChannel = Channel<Unit>(Channel.CONFLATED)

    /** 通知から開かれて、箱へ移るとき。 */
    val openBoxes: Flow<Unit> = openBoxChannel.receiveAsFlow()

    fun openBox() {
        openBoxChannel.trySend(Unit)
    }

    val notify: Flow<Boolean> = notifier.enabled

    fun saveNotify(value: Boolean) {
        launchWrite { notifier.saveEnabled(value) }
    }

    fun isNotifyPermitted(): Boolean = notifier.permitted

    /** アプリを開いたとき。つないでいなければ何もしない。 */
    fun startSync() {
        viewModelScope.launch { if (syncStore.connection.first() != null) syncScheduler.start() }
    }

    fun item(id: String): Flow<ItemEntity?> = repository.observe(id)

    fun add(draft: ItemDraft) {
        launchWrite {
            val item = repository.add(ItemSource.Manual, draft)
            noticeChannel.send(Notice(R.string.notice_added, item.title))
        }
    }

    fun move(item: ItemEntity, target: ItemState) {
        launchWrite {
            // 続けて押されて、もう移ったあとなら何もしない
            val change = repository.change(item.id) { if (it.state == item.state) it.moveTo(target) else it }
            if (change.before != change.after) noticeChannel.send(Notice(change.noticeText, item.title, change))
        }
    }

    fun edit(id: String, transform: (ItemEntity) -> ItemEntity) {
        launchWrite { repository.change(id, transform) }
    }

    fun undo(change: ItemChange) {
        launchWrite { repository.undo(change) }
    }

    private fun Flow<List<ItemEntity>>.asState(): StateFlow<List<ItemEntity>?> =
        stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}

private val ItemChange.noticeText: Int
    get() = when (after.state) {
        ItemState.Box if before.state == ItemState.Proposed -> R.string.notice_added
        ItemState.Box -> R.string.notice_returned
        ItemState.Skipped -> R.string.notice_skipped
        else -> R.string.notice_moved
    }
