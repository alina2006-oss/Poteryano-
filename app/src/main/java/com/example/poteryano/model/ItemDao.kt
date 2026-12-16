package com.example.poteryano.model

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ItemDao {

    @Query("SELECT * FROM items ORDER BY timestamp DESC")
    fun getAll(): Flow<List<Item>>

    @Query("SELECT * FROM items WHERE id = :id")
    fun getById(id: Int): Flow<Item?>

    @Query("""
        SELECT * FROM items 
        WHERE (title LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%')
        AND (:category = '' OR category = :category)
        ORDER BY timestamp DESC
    """)
    fun search(query: String, category: String): Flow<List<Item>>

    @Insert
    suspend fun insert(item: Item): Long

    @Update
    suspend fun update(item: Item)

    @Delete
    suspend fun delete(item: Item)

    @Query("DELETE FROM items WHERE id = :id")
    suspend fun deleteById(id: Int)
}