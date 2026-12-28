package io.github.caffelatte23.curio

import android.app.Application
import io.github.caffelatte23.curio.item.CurioDatabase
import io.github.caffelatte23.curio.item.ItemRepository

class CurioApplication : Application() {
    val repository: ItemRepository by lazy { ItemRepository(CurioDatabase.open(this).itemDao()) }
}
