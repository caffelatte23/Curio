package io.github.caffelatte23.curio.item

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ItemDao {
    /** 変えた日時の新しい順。 */
    @Query("SELECT * FROM item WHERE state IN (:states) ORDER BY updatedAt DESC, id DESC")
    fun observeByState(states: List<ItemState>): Flow<List<ItemEntity>>

    @Query("SELECT * FROM item WHERE id = :id")
    fun observeById(id: String): Flow<ItemEntity?>

    @Query("SELECT * FROM item WHERE id = :id")
    suspend fun findById(id: String): ItemEntity?

    @Insert
    suspend fun insert(item: ItemEntity)

    @Update
    suspend fun update(item: ItemEntity)

    /** まだ送っていない変更を、古い順に。 */
    @Query("SELECT * FROM outbox ORDER BY localId LIMIT :limit")
    suspend fun queued(limit: Int): List<OutboxEntity>

    @Insert
    suspend fun queue(change: OutboxEntity)

    /** 案を足し、送る列にも入れる。片方だけが残ることはない。 */
    @Transaction
    suspend fun add(item: ItemEntity) {
        insert(item)
        queue(item.toCreate())
    }

    /** 読んで書き、送る列に入れるまでを1つのトランザクションにし、同時の変更で片方が消えないようにする。 */
    @Transaction
    suspend fun change(id: String, transform: (ItemEntity) -> ItemEntity): ItemChange {
        val before = checkNotNull(findById(id)) { "案がない: $id" }
        val after = transform(before)
        // 書くと、見えている一覧がすべて読み直しになる
        val change = ItemChange(before, after)
        if (after != before) {
            update(after)
            queue(change.toUpdate())
        }
        return change
    }

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun put(item: ItemEntity)

    @Delete
    suspend fun unqueue(changes: List<OutboxEntity>)

    @Query("SELECT EXISTS (SELECT 1 FROM outbox WHERE itemId = :id)")
    suspend fun isQueued(id: String): Boolean

    /** 送り終えた変更を消す。[lost] はサーバーになかった案で、今の中身で作り直せるよう列に入れ直す。 */
    @Transaction
    suspend fun finishSending(changes: List<OutboxEntity>, lost: Set<String>) {
        unqueue(changes)
        // Claudeの案は、端末からは作れない
        lost.mapNotNull { findById(it) }.filter { it.source != ItemSource.Claude }.forEach { queue(it.toCreate()) }
    }

    /** サーバーから受け取った案を書く。まだ送っていない変更がある案は、端末の値を残して飛ばす。 */
    @Transaction
    suspend fun save(received: List<ItemEntity>): SavedItems {
        val (skipped, saved) = received.partition { isQueued(it.id) }
        val added = saved.filter { findById(it.id) == null }
        saved.forEach { put(it) }
        return SavedItems(added, skipped.minOfOrNull { checkNotNull(it.seq) })
    }
}

/** 受け取った案のうち、端末になかった案と、飛ばした案の最初の番号。 */
data class SavedItems(val added: List<ItemEntity>, val firstSkippedSeq: Long?)
