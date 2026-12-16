package com.example.poteryano

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Backpack
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.poteryano.model.Item
import com.example.poteryano.ui.theme.PurpleChipBg
import com.example.poteryano.ui.theme.PurpleLightBg
import com.example.poteryano.ui.theme.PurplePrimary
import com.example.poteryano.ui.theme.TextDark
import com.example.poteryano.ui.theme.TextGray
import com.example.poteryano.ui.theme.WhiteSurface

private val filterCategories = listOf(
    "Все",
    "Аксессуары",
    "Электроника",
    "Одежда",
    "Документы",
    "Другое"
)

private val typeFilters = listOf("Все", "Потеряно", "Найдено")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListScreen(
    viewModel: ItemViewModel,
    onBack: () -> Unit,
    onItemClick: (Int) -> Unit,
    onHomeClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Все") }
    var selectedType by remember { mutableStateOf("Все") }
    var sortDescending by remember { mutableStateOf(true) }

    val categoryParam = if (selectedCategory == "Все") "" else selectedCategory

    // Поток из Room, перезапускается при смене query/category
    val flow = remember(query, categoryParam) {
        viewModel.searchItems(query, categoryParam)
    }
    val rawItems by flow.collectAsState(initial = emptyList())

    // Доп. фильтрация по типу и сортировка
    val items = rawItems
        .filter { item ->
            when (selectedType) {
                "Потеряно" -> item.isLost
                "Найдено" -> !item.isLost
                else -> true
            }
        }
        .let { list ->
            if (sortDescending) list.sortedByDescending { it.timestamp }
            else list.sortedBy { it.timestamp }
        }

    Scaffold(
        containerColor = PurpleLightBg,
        topBar = {
            TopAppBar(
                title = { Text("Поиск объявлений", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Назад")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PurpleLightBg)
            )
        },
        bottomBar = {
            BottomNavBar(
                selected = "search",
                onHomeClick = onHomeClick,
                onSearchClick = {},
                onProfileClick = onProfileClick
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            // Строка поиска
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Например: Наушники") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = TextGray) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Очистить", tint = TextGray)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(10.dp))

            // Фильтр по категориям
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filterCategories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat, fontSize = 13.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PurplePrimary,
                            selectedLabelColor = Color.White,
                            containerColor = WhiteSurface
                        )
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            // Фильтр по типу + сортировка
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    typeFilters.forEach { type ->
                        FilterChip(
                            selected = selectedType == type,
                            onClick = { selectedType = type },
                            label = { Text(type, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PurpleChipBg,
                                selectedLabelColor = PurplePrimary,
                                containerColor = WhiteSurface
                            )
                        )
                    }
                }

                IconButton(onClick = { sortDescending = !sortDescending }) {
                    Icon(
                        imageVector = Icons.Rounded.SwapVert,
                        contentDescription = "Сортировка",
                        tint = PurplePrimary
                    )
                }
            }

            // Счётчик результатов
            Text(
                text = "Найдено: ${items.size} (${if (sortDescending) "сначала новые" else "сначала старые"})",
                fontSize = 12.sp,
                color = TextGray,
                modifier = Modifier.padding(bottom = 6.dp)
            )

            // Список
            if (items.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Ничего не найдено\nПопробуйте изменить запрос или фильтры",
                        color = TextGray,
                        fontSize = 14.sp
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(items, key = { it.id }) { item ->
                        SearchResultCard(item = item, onClick = { onItemClick(item.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchResultCard(
    item: Item,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = WhiteSurface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(PurpleChipBg),
                contentAlignment = Alignment.Center
            ) {
                if (!item.photoUri.isNullOrEmpty()) {
                    AsyncImage(
                        model = item.photoUri,
                        contentDescription = item.title,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = when {
                            item.title.contains("Наушник", ignoreCase = true) -> Icons.Rounded.Headphones
                            item.title.contains("Рюкзак", ignoreCase = true) -> Icons.Rounded.Backpack
                            else -> Icons.Rounded.Inventory2
                        },
                        contentDescription = null,
                        tint = PurplePrimary,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    color = TextDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${item.category} • ${if (item.isLost) "Потеряно" else "Найдено"}",
                    fontSize = 12.sp,
                    color = PurplePrimary
                )
                if (item.location.isNotBlank()) {
                    Text(
                        text = item.location,
                        fontSize = 12.sp,
                        color = TextGray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = TextGray
            )
        }
    }
}