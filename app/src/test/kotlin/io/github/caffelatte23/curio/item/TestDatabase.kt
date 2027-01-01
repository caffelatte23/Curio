package io.github.caffelatte23.curio.item

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import org.junit.rules.ExternalResource

/** 本物のRoomを、端末なしでメモリの上に作る。 */
class TestDatabase : ExternalResource() {
    private lateinit var database: CurioDatabase
    val dao: ItemDao by lazy { database.itemDao() }

    override fun before() {
        database = Room.inMemoryDatabaseBuilder { CurioDatabase_Impl() }.setDriver(BundledSQLiteDriver()).build()
    }

    override fun after() = database.close()
}
