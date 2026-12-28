package io.github.caffelatte23.curio.item

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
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
}
