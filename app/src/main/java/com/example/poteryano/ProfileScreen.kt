package com.example.poteryano

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.poteryano.ui.theme.PurpleChipBg
import com.example.poteryano.ui.theme.PurpleLightBg
import com.example.poteryano.ui.theme.PurplePrimary
import com.example.poteryano.ui.theme.StatusGreen
import com.example.poteryano.ui.theme.TextDark
import com.example.poteryano.ui.theme.TextGray
import com.example.poteryano.ui.theme.WhiteSurface

@Composable
fun ProfileScreen(
    viewModel: ItemViewModel,
    isDarkTheme: Boolean,
    onToggleDarkTheme: (Boolean) -> Unit,
    onHomeClick: () -> Unit,
    onSearchClick: () -> Unit
) {
    val items by viewModel.allItems.collectAsState()
    var notificationsEnabled by remember { mutableStateOf(true) }
    var showAboutDialog by remember { mutableStateOf(false) }

    val totalCount = items.size
    val lostCount = items.count { it.isLost && it.status != "Возвращено" }
    val foundCount = items.count { !it.isLost && it.status != "Возвращено" }
    val returnedCount = items.count { it.status == "Возвращено" }

    Scaffold(
        containerColor = PurpleLightBg,
        bottomBar = {
            BottomNavBar(
                selected = "profile",
                onHomeClick = onHomeClick,
                onSearchClick = onSearchClick,
                onProfileClick = {}
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Шапка профиля
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(PurpleChipBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = null,
                        tint = PurplePrimary,
                        modifier = Modifier.size(36.dp)
                    )
                }
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(
                        text = "Пользователь «ПОТЕРЯНО»",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )
                    Text(
                        text = "Активный участник • г. Москва",
                        fontSize = 13.sp,
                        color = TextGray
                    )
                }
            }

            // Статистика
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatCard(
                    title = "Всего",
                    value = totalCount.toString(),
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Потеряно",
                    value = lostCount.toString(),
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Найдено",
                    value = foundCount.toString(),
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Возвращено",
                    value = returnedCount.toString(),
                    modifier = Modifier.weight(1f),
                    valueColor = StatusGreen
                )
            }

            // Настройки
            Text(
                text = "Настройки",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextDark
            )

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = WhiteSurface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(4.dp)) {
                    SettingRow(
                        icon = Icons.Rounded.DarkMode,
                        title = "Тёмная тема",
                        subtitle = "Использовать тёмное оформление",
                        trailing = {
                            Switch(
                                checked = isDarkTheme,
                                onCheckedChange = onToggleDarkTheme
                            )
                        }
                    )
                    SettingRow(
                        icon = Icons.Rounded.Notifications,
                        title = "Уведомления",
                        subtitle = "Напоминания о статусах объявлений",
                        trailing = {
                            Switch(
                                checked = notificationsEnabled,
                                onCheckedChange = { notificationsEnabled = it }
                            )
                        }
                    )
                    SettingRow(
                        icon = Icons.Rounded.VerifiedUser,
                        title = "Статус аккаунта",
                        subtitle = "Подтверждённый пользователь",
                        trailing = {
                            Text(
                                text = "Активен",
                                color = StatusGreen,
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.sp
                            )
                        }
                    )
                    SettingRow(
                        icon = Icons.Rounded.Info,
                        title = "О приложении",
                        subtitle = "Версия 1.0 • Учебный проект",
                        trailing = {},
                        onClick = { showAboutDialog = true }
                    )
                }
            }
        }
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text("О приложении «ПОТЕРЯНО»") },
            text = {
                Text(
                    "Мобильное приложение для регистрации и поиска потерянных и найденных вещей.\n\n" +
                            "Технологии: Kotlin, Jetpack Compose, Material 3, Room, MVVM, Navigation Compose, Coil.\n\n" +
                            "Версия 1.0"
                )
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) { Text("Закрыть") }
            }
        )
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = PurplePrimary
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = WhiteSurface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = valueColor
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = title,
                fontSize = 10.sp,
                color = TextGray,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SettingRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    trailing: @Composable () -> Unit,
    onClick: (() -> Unit)? = null
) {
    val rowModifier = Modifier
        .fillMaxWidth()
        .let { base ->
            if (onClick != null) base.clickable { onClick() } else base
        }
        .padding(horizontal = 12.dp, vertical = 8.dp)

    Row(
        modifier = rowModifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = PurplePrimary,
            modifier = Modifier.size(24.dp)
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = TextDark)
            Text(subtitle, fontSize = 12.sp, color = TextGray)
        }
        trailing()
    }
}