package com.example.poteryano

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backpack
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SentimentDissatisfied
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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

@Composable
fun HomeScreen(
    viewModel: ItemViewModel,
    onSearchClick: () -> Unit,
    onReportLost: () -> Unit,
    onReportFound: () -> Unit,
    onItemClick: (Int) -> Unit,
    onProfileClick: () -> Unit
) {
    val items by viewModel.allItems.collectAsState()

    Scaffold(
        containerColor = PurpleLightBg,
        bottomBar = {
            BottomNavBar(
                selected = "home",
                onHomeClick = {},
                onSearchClick = onSearchClick,
                onProfileClick = onProfileClick
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Шапка
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = PurplePrimary,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "ПОТЕРЯНО",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextDark
                            )
                            Text(
                                text = "Найди. Верни. Помоги.",
                                fontSize = 13.sp,
                                color = TextGray
                            )
                        }
                    }
                    IconButton(onClick = onProfileClick) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Настройки",
                            tint = TextGray
                        )
                    }
                }
            }

            // 2. Иллюстрация коробки
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = PurpleChipBg.copy(alpha = 0.6f),
                        modifier = Modifier.size(100.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Inventory2,
                                contentDescription = null,
                                tint = PurplePrimary,
                                modifier = Modifier.size(56.dp)
                            )
                        }
                    }
                }
            }

            // 3. Поиск
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = WhiteSurface,
                    shadowElevation = 1.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSearchClick() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = TextGray
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Поиск по вещам...",
                            color = TextGray,
                            fontSize = 15.sp
                        )
                    }
                }
            }

            // 4. Две карточки действий
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ActionCard(
                        title = "Сообщить о потере",
                        icon = Icons.Rounded.SentimentDissatisfied,
                        modifier = Modifier.weight(1f),
                        onClick = onReportLost
                    )
                    ActionCard(
                        title = "Найденная вещь",
                        icon = Icons.Rounded.CardGiftcard,
                        modifier = Modifier.weight(1f),
                        onClick = onReportFound
                    )
                }
            }

            // 5. Заголовок списка
            item {
                Text(
                    text = "Последние объявления",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextDark
                )
            }

            // 6. Список объявлений из БД
            items(items.take(10), key = { it.id }) { item ->
                RecentItemCard(item = item, onClick = { onItemClick(item.id) })
            }

            if (items.isEmpty()) {
                item {
                    Text(
                        text = "Пока нет объявлений. Добавьте первое!",
                        color = TextGray,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ActionCard(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = modifier.height(110.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = PurpleChipBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = PurplePrimary,
                modifier = Modifier.size(32.dp)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = TextDark,
                maxLines = 2
            )
        }
    }
}

@Composable
private fun RecentItemCard(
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
            // Фото или иконка-заглушка
            Box(
                modifier = Modifier
                    .size(56.dp)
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
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = TextDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${if (item.isLost) "Потеряно" else "Найдено"} • ${formatRelativeDate(item.timestamp)}",
                    fontSize = 12.sp,
                    color = TextGray
                )
                if (item.location.isNotBlank()) {
                    Text(
                        text = item.location,
                        fontSize = 11.sp,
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

@Composable
fun BottomNavBar(
    selected: String,
    onHomeClick: () -> Unit,
    onSearchClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    NavigationBar(containerColor = WhiteSurface) {
        NavigationBarItem(
            selected = selected == "home",
            onClick = onHomeClick,
            icon = { Icon(Icons.Rounded.Home, contentDescription = "Главная") },
            label = { Text("Главная", fontSize = 11.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = PurplePrimary,
                selectedTextColor = PurplePrimary,
                indicatorColor = PurpleChipBg
            )
        )
        NavigationBarItem(
            selected = selected == "search",
            onClick = onSearchClick,
            icon = { Icon(Icons.Rounded.Search, contentDescription = "Поиск") },
            label = { Text("Поиск", fontSize = 11.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = PurplePrimary,
                selectedTextColor = PurplePrimary,
                indicatorColor = PurpleChipBg
            )
        )
        NavigationBarItem(
            selected = selected == "profile",
            onClick = onProfileClick,
            icon = { Icon(Icons.Rounded.Person, contentDescription = "Профиль") },
            label = { Text("Профиль", fontSize = 11.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = PurplePrimary,
                selectedTextColor = PurplePrimary,
                indicatorColor = PurpleChipBg
            )
        )
    }
}

private fun formatRelativeDate(timestamp: Long): String {
    val diff = System.currentTimeMillis() - timestamp
    val hours = diff / (1000 * 60 * 60)
    val days = hours / 24
    return when {
        hours < 1 -> "только что"
        hours < 24 -> "сегодня"
        days < 2 -> "вчера"
        else -> "$days дн. назад"
    }
}