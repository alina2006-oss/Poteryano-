package com.example.poteryano

import com.example.poteryano.model.Item
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ItemTest {

    @Test
    fun itemDefaultValues_areCorrect() {
        val item = Item(title = "Кошелёк", category = "Аксессуары")
        assertEquals("Ищу", item.status)
        assertTrue(item.isLost)
        assertEquals(0, item.id)
    }

    @Test
    fun itemStatusCanBeChanged() {
        val item = Item(title = "Наушники", category = "Электроника", status = "Найдено", isLost = false)
        val updated = item.copy(status = "Возвращено")
        assertEquals("Возвращено", updated.status)
        assertEquals("Наушники", updated.title)
    }
}