package io.github.caffelatte23.curio.item

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import java.time.Duration
import java.time.Instant

@Entity(tableName = "item")
data class ItemEntity(
    @PrimaryKey val id: String,
    val source: ItemSource,
    val title: String,
    val line: String,
    val note: String,
    val field: String?,
    val size: ItemSize?,
    val details: String?,
    val state: ItemState,
    val wasStarted: Boolean,
    val duoProjectId: String?,
    val createdAt: Instant,
    val updatedAt: Instant,
    /** サーバーが振る番号。まだサーバーに届いていない案は null。 */
    val seq: Long?,
)

private val STALE_AFTER: Duration = Duration.ofDays(10)

/** 状態を移す。着手した案を箱へ戻すと「一度着手」の印が付く。 */
fun ItemEntity.moveTo(target: ItemState): ItemEntity {
    require(target in state.next) { "$state から $target へは移れない" }
    return copy(
        state = target,
        wasStarted = wasStarted || (state.isInProgress && target == ItemState.Box),
    )
}

/** 最後に変えてからの日数。 */
fun ItemEntity.idleDays(now: Instant): Int = Duration.between(updatedAt, now).toDays().coerceAtLeast(0).toInt()

/** 進行中のまま10日変わっていなければ「うごいていません」と知らせる。 */
fun ItemEntity.isStale(now: Instant): Boolean = state.isInProgress && Duration.between(updatedAt, now) >= STALE_AFTER
