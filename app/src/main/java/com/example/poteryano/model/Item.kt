package com.example.poteryano.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "items")
data class Item(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val category: String,
    val description: String = "",
    val photoUri: String? = null,
    val location: String = "",
    val status: String = "Ищу",
    val isLost: Boolean = true,
    val timestamp: Long = System.currentTimeMillis()
)