package com.example.poteryano

import com.example.poteryano.model.Item
import com.example.poteryano.model.ItemDao
import kotlinx.coroutines.flow.Flow

class ItemRepository(private val dao: ItemDao) {

    fun getAll(): Flow<List<Item>> = dao.getAll()

    fun getById(id: Int): Flow<Item?> = dao.getById(id)

    fun search(query: String, category: String): Flow<List<Item>> =
        dao.search(query, category)

    suspend fun insert(item: Item) = dao.insert(item)

    suspend fun update(item: Item) = dao.update(item)

    suspend fun deleteById(id: Int) = dao.deleteById(id)
}