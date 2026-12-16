package com.example.poteryano

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.poteryano.model.AppDatabase
import com.example.poteryano.model.Item
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ItemViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getInstance(application).itemDao()
    private val repository = ItemRepository(dao)

    // Временное выбранное место (передаётся с экрана карты в форму)
    var selectedLocation by mutableStateOf("")

    // Все объявления для главного экрана
    val allItems: StateFlow<List<Item>> = repository.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private var seeded = false

    init {
        // Добавляем 2 демо-объявления при первом запуске (как на макете)
        viewModelScope.launch {
            repository.getAll().collect { list ->
                if (list.isEmpty() && !seeded) {
                    seeded = true
                    repository.insert(
                        Item(
                            title = "Наушники",
                            category = "Аксессуары",
                            description = "Белые наушники в кейсе.",
                            location = "ул. Ленина, 12",
                            status = "Найдено",
                            isLost = false
                        )
                    )
                    repository.insert(
                        Item(
                            title = "Рюкзак",
                            category = "Другое",
                            description = "Чёрный рюкзак, найден в парке.",
                            location = "Центральный парк",
                            status = "Ищу",
                            isLost = true
                        )
                    )
                }
            }
        }
    }

    fun searchItems(query: String, category: String): Flow<List<Item>> =
        repository.search(query, category)

    fun getItemById(id: Int): Flow<Item?> = repository.getById(id)

    fun addItem(item: Item) {
        viewModelScope.launch { repository.insert(item) }
    }

    fun updateItem(item: Item) {
        viewModelScope.launch { repository.update(item) }
    }

    fun deleteItem(id: Int) {
        viewModelScope.launch { repository.deleteById(id) }
    }
}