package io.github.caffelatte23.curio.item

import android.content.Context
import androidx.room3.AutoMigration
import androidx.room3.ColumnTypeConverters
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.driver.AndroidSQLiteDriver

@Database(
    entities = [ItemEntity::class, OutboxEntity::class],
    version = 2,
    autoMigrations = [AutoMigration(from = 1, to = 2, spec = QueueExistingItems::class)],
)
@ColumnTypeConverters(ItemConverters::class)
abstract class CurioDatabase : RoomDatabase() {
    abstract fun itemDao(): ItemDao

    companion object {
        fun open(context: Context): CurioDatabase =
            Room.databaseBuilder<CurioDatabase>(context.applicationContext, "curio.db")
                .setDriver(AndroidSQLiteDriver())
                .build()
    }
}
