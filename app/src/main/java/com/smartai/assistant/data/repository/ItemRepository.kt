package com.smartai.assistant.data.repository

import com.smartai.assistant.data.local.DatabaseHelper
import com.smartai.assistant.ui.demo.DemoItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Repository CRUD di atas [DatabaseHelper] (SQLite native, bukan Room).
 *
 * [DatabaseHelper] memakai API [android.database.sqlite.SQLiteDatabase] yang
 * sinkron/blocking — setiap pemanggilannya di sini dibungkus
 * `withContext(Dispatchers.IO)` supaya tidak pernah menahan main thread,
 * walau caller (mis. [com.smartai.assistant.ui.demo.ListActivity]) memanggilnya
 * dari `lifecycleScope` yang berjalan di Dispatchers.Main.
 *
 * @param databaseHelper Di-supply dari [com.smartai.assistant.di.AppContainer].
 */
class ItemRepository(private val databaseHelper: DatabaseHelper) {

    suspend fun insert(item: DemoItem): Long =
        withContext(Dispatchers.IO) { databaseHelper.insertItem(item) }

    suspend fun getAll(): List<DemoItem> =
        withContext(Dispatchers.IO) { databaseHelper.getAllItems() }

    suspend fun getById(id: Long): DemoItem? =
        withContext(Dispatchers.IO) { databaseHelper.getItemById(id) }

    suspend fun update(item: DemoItem): Int =
        withContext(Dispatchers.IO) { databaseHelper.updateItem(item) }

    suspend fun delete(id: Long): Int =
        withContext(Dispatchers.IO) { databaseHelper.deleteItem(id) }
}
