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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Backpack
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.poteryano.model.Item
import com.example.poteryano.ui.theme.PurpleChipBg
import com.example.poteryano.ui.theme.PurpleLightBg
import com.example.poteryano.ui.theme.PurplePrimary
import com.example.poteryano.ui.theme.StatusGreen
import com.example.poteryano.ui.theme.TextDark
import com.example.poteryano.ui.theme.TextGray
import com.example.poteryano.ui.theme.WhiteSurface
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    viewModel: ItemViewModel,
    itemId: Int,
    onBack: () -> Unit,
    onEdit: (Item) -> Unit
) {
    val item by viewModel.getItemById(itemId).collectAsState(initial = null)

    var showDeleteDialog by remember { mutableStateOf(false) }
    var showContactDialog by remember { mutableStateOf(false) }
    var showStatusDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = PurpleLightBg,
        topBar = {
            TopAppBar(
                title = { Text("Объявление", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    item?.let { current ->
                        IconButton(onClick = { onEdit(current) }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Редактировать", tint = PurplePrimary)
                        }
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Удалить", tint = Color(0xFFD32F2F))
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PurpleLightBg)
            )
        }
    ) { padding ->
        val current = item
        if (current == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("Объявление не найдено или удалено", color = TextGray)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Фото
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(PurpleChipBg),
                    contentAlignment = Alignment.Center
                ) {
                    if (!current.photoUri.isNullOrEmpty()) {
                        AsyncImage(
                            model = current.photoUri,
                            contentDescription = current.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = when {
                                current.title.contains("Наушник", ignoreCase = true) -> Icons.Rounded.Headphones
                                current.title.contains("Рюкзак", ignoreCase = true) -> Icons.Rounded.Backpack
                                else -> Icons.Rounded.Inventory2
                            },
                            contentDescription = null,
                            tint = PurplePrimary,
                            modifier = Modifier.size(84.dp)
                        )
                    }
                }

                // Название
                Text(
                    text = current.title,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )

                // Статус (кликабельный для смены)
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = statusBgColor(current.status),
                    modifier = Modifier.clickable { showStatusDialog = true }
                ) {
                    Text(
                        text = "Статус: ${current.status} (нажмите, чтобы изменить)",
                        color = statusTextColor(current.status),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }

                // Место
                if (current.location.isNotBlank()) {
                    InfoRow(
                        icon = Icons.Rounded.LocationOn,
                        text = current.location
                    )
                }

                // Дата
                InfoRow(
                    icon = Icons.Rounded.CalendarMonth,
                    text = formatDateTime(current.timestamp)
                )

                // Описание
                if (current.description.isNotBlank()) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Описание", fontWeight = FontWeight.SemiBold, color = TextDark, fontSize = 16.sp)
                        Text(current.description, color = TextDark, fontSize = 15.sp)
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Кнопка связи
                Button(
                    onClick = { showContactDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
                ) {
                    Icon(Icons.Rounded.Chat, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Связаться", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }

                // Дополнительная кнопка «Изменить статус» для удобства на защите
                OutlinedButton(
                    onClick = { showStatusDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Изменить статус", color = PurplePrimary)
                }
            }
        }
    }

    // Диалог смены статуса
    if (showStatusDialog && item != null) {
        val current = item!!
        val statuses = listOf("Ищу", "Найдено", "Возвращено")
        AlertDialog(
            onDismissRequest = { showStatusDialog = false },
            title = { Text("Выберите статус") },
            text = {
                Column {
                    statuses.forEach { st ->
                        TextButton(
                            onClick = {
                                viewModel.updateItem(current.copy(status = st))
                                showStatusDialog = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (st == current.status) "$st ✓" else st,
                                color = if (st == current.status) PurplePrimary else TextDark
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showStatusDialog = false }) { Text("Отмена") }
            }
        )
    }

    // Диалог удаления
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Удалить объявление?") },
            text = { Text("Это действие нельзя отменить.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteItem(itemId)
                        showDeleteDialog = false
                        onBack()
                    }
                ) {
                    Text("Удалить", color = Color(0xFFD32F2F))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Отмена") }
            }
        )
    }

    // Диалог связи
    if (showContactDialog) {
        AlertDialog(
            onDismissRequest = { showContactDialog = false },
            title = { Text("Связаться с автором") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Телефон: +7 (900) 123-45-67")
                    Text("Email: author@poteryano.ru")
                    Text("Telegram: @poteryano_user")
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Договоритесь о встрече и проверьте предмет перед возвратом.",
                        color = TextGray,
                        fontSize = 13.sp
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showContactDialog = false }) { Text("Понятно") }
            }
        )
    }
}

@Composable
private fun InfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(imageVector = icon, contentDescription = null, tint = PurplePrimary, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(text = text, color = TextDark, fontSize = 14.sp)
    }
}

private fun statusBgColor(status: String): Color = when (status) {
    "Возвращено" -> StatusGreen.copy(alpha = 0.15f)
    "Найдено" -> PurpleChipBg
    else -> Color(0xFFFFF3E0)
}

private fun statusTextColor(status: String): Color = when (status) {
    "Возвращено" -> StatusGreen
    "Найдено" -> PurplePrimary
    else -> Color(0xFFE65100)
}

private fun formatDateTime(timestamp: Long): String {
    val formatter = SimpleDateFormat("dd.MM.yyyy, HH:mm", Locale.getDefault())
    return formatter.format(Date(timestamp))
}