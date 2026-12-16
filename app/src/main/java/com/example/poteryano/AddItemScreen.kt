package com.example.poteryano

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.poteryano.ui.theme.TextDark
import com.example.poteryano.ui.theme.TextGray
import com.example.poteryano.ui.theme.WhiteSurface
import kotlinx.coroutines.flow.first

private val categories = listOf(
    "Аксессуары",
    "Электроника",
    "Одежда",
    "Документы",
    "Другое"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddItemScreen(
    viewModel: ItemViewModel,
    isLost: Boolean,
    itemId: Int,
    onBack: () -> Unit,
    onMapClick: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Аксессуары") }
    var description by remember { mutableStateOf("") }
    var photoUri by remember { mutableStateOf<String?>(null) }
    var location by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var categoryExpanded by remember { mutableStateOf(false) }

    val isEditing = itemId != 0

    // Загружаем существующий элемент при редактировании
    LaunchedEffect(itemId) {
        if (isEditing) {
            val existing = viewModel.getItemById(itemId).first()
            if (existing != null) {
                title = existing.title
                category = existing.category
                description = existing.description
                photoUri = existing.photoUri
                location = existing.location
            }
        }
    }

    // Подставляем выбранное на карте место
    LaunchedEffect(viewModel.selectedLocation) {
        if (viewModel.selectedLocation.isNotBlank()) {
            location = viewModel.selectedLocation
        }
    }

    // Выбор фото из галереи
    val pickPhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            photoUri = uri.toString()
        }
    }

    Scaffold(
        containerColor = PurpleLightBg,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isEditing) "Редактировать" else if (isLost) "Сообщить о потере" else "Сообщить о находке",
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Назад")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PurpleLightBg
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Блок фото
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = WhiteSurface,
                border = BorderStroke(1.dp, PurpleChipBg),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clickable {
                        pickPhotoLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (photoUri.isNullOrEmpty()) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Rounded.AddAPhoto,
                                contentDescription = null,
                                tint = PurplePrimary,
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text("Добавить фото", color = TextGray)
                        }
                    } else {
                        AsyncImage(
                            model = photoUri,
                            contentDescription = "Фото предмета",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            // Название
            Text("Название предмета", fontWeight = FontWeight.Medium, color = TextDark)
            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    errorMessage = null
                },
                placeholder = { Text("Например: кошелёк") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            // Категория
            Text("Категория", fontWeight = FontWeight.Medium, color = TextDark)
            Box {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = WhiteSurface,
                    border = BorderStroke(1.dp, PurpleChipBg),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { categoryExpanded = true }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(category, color = TextDark)
                        Icon(Icons.Rounded.ExpandMore, contentDescription = null, tint = TextGray)
                    }
                }
                DropdownMenu(
                    expanded = categoryExpanded,
                    onDismissRequest = { categoryExpanded = false }
                ) {
                    categories.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat) },
                            onClick = {
                                category = cat
                                categoryExpanded = false
                            }
                        )
                    }
                }
            }

            // Описание
            Text("Описание (необязательно)", fontWeight = FontWeight.Medium, color = TextDark)
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                placeholder = { Text("Дополнительная информация...") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            // Место
            Text("Выберите место на карте", fontWeight = FontWeight.Medium, color = TextDark)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = PurpleChipBg,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onMapClick() }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = PurplePrimary
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = location.ifBlank { "Не выбрано" },
                        color = if (location.isBlank()) TextGray else TextDark
                    )
                }
            }

            // Ошибка валидации
            if (errorMessage != null) {
                Text(
                    text = errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 13.sp
                )
            }

            // Кнопка сохранить
            Button(
                onClick = {
                    if (title.isBlank()) {
                        errorMessage = "Введите название предмета"
                        return@Button
                    }
                    val item = Item(
                        id = if (isEditing) itemId else 0,
                        title = title.trim(),
                        category = category,
                        description = description.trim(),
                        photoUri = photoUri,
                        location = location.trim(),
                        status = if (isLost) "Ищу" else "Найдено",
                        isLost = isLost
                    )
                    if (isEditing) {
                        viewModel.updateItem(item)
                    } else {
                        viewModel.addItem(item)
                    }
                    viewModel.selectedLocation = ""
                    onBack()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
            ) {
                Text("Сохранить", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}