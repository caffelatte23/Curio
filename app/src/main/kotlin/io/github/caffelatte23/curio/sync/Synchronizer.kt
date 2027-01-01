package io.github.caffelatte23.curio.sync

import io.github.caffelatte23.curio.item.ItemDao
import io.github.caffelatte23.curio.item.ItemEntity
import io.github.caffelatte23.curio.item.ItemState
import java.io.IOException
import java.time.Clock
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** サーバーが1回に受け取る件数の上限。 */
private const val MAX_CHANGES = 100

/** 端末の変更を送ってから、サーバーの変更を受け取る。途中で失敗しても、次に続きから行える。 */
class Synchronizer(
    private val dao: ItemDao,
    private val store: SyncStore,
    private val clock: Clock = Clock.systemUTC(),
) {
    private val mutex = Mutex()

    /** 保存してあるつなぐ先と同期し、うまくいったかを残す。false なら、あとでやり直すと直るかもしれない。 */
    suspend fun sync(): Boolean {
        val connection = store.connection.first() ?: return true
        try {
            sync(CurioServer(connection))
        } catch (_: WrongTokenException) {
            store.saveProblem(SyncProblem.WrongToken)
            return true
        } catch (_: IOException) {
            store.saveProblem(SyncProblem.Unreachable)
            return false
        }
        store.saveSuccess(clock.instant())
        return true
    }

    /** 戻り値は、新しく届いた案。 */
    internal suspend fun sync(server: CurioServer): List<ItemEntity> = mutex.withLock {
        send(server)
        receive(server)
    }

    private suspend fun send(server: CurioServer) {
        while (true) {
            val changes = dao.queued(MAX_CHANGES)
            if (changes.isEmpty()) return
            val results = server.send(changes.map { it.payload })
            check(results.size == changes.size) { "結果の数が合わない" }
            val lost = changes.zip(results) { change, result ->
                change.itemId.takeIf { result == SendResult.NotFound }
            }
            dao.finishSending(changes, lost.filterNotNull().toSet())
        }
    }

    private suspend fun receive(server: CurioServer): List<ItemEntity> {
        val arrived = mutableListOf<ItemEntity>()
        var after = store.lastSeq()
        var skipped: Long? = null
        do {
            val page = server.receive(after)
            val saved = dao.save(page.items.map { it.toEntity() })
            arrived += saved.added.filter { it.state == ItemState.Proposed }
            skipped = skipped ?: saved.firstSkippedSeq
            after = page.lastSeq
            // 飛ばした案は次の同期でもう一度受け取る。先へ進めると、その案のサーバーでの変更に気づけない
            store.saveLastSeq(skipped?.minus(1) ?: after)
        } while (page.hasMore)
        return arrived
    }
}
