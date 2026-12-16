package com.example.poteryano

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.poteryano.ui.theme.PurpleChipBg
import com.example.poteryano.ui.theme.PurpleLightBg
import com.example.poteryano.ui.theme.PurplePrimary
import com.example.poteryano.ui.theme.TextDark
import com.example.poteryano.ui.theme.TextGray
import com.example.poteryano.ui.theme.WhiteSurface

private val presetPlaces = listOf(
    Pair(0.50f to 0.45f, "ул. Ленина, 12"),
    Pair(0.30f to 0.30f, "ТЦ «Галерея»"),
    Pair(0.72f to 0.62f, "Центральный парк"),
    Pair(0.65f to 0.28f, "пр. Мира, 45"),
    Pair(0.35f to 0.72f, "ул. Гагарина, 8")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    viewModel: ItemViewModel,
    onBack: () -> Unit
) {
    var selectedAddress by remember {
        mutableStateOf(
            viewModel.selectedLocation.ifBlank { "ул. Ленина, 12" }
        )
    }
    var searchQuery by remember { mutableStateOf("") }
    var markerPos by remember { mutableStateOf(0.50f to 0.45f) }

    Scaffold(
        containerColor = PurpleLightBg,
        topBar = {
            TopAppBar(
                title = { Text("Выбор места", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Назад")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PurpleLightBg)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            // Поиск места
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Поиск места...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = TextGray) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(12.dp))

            // Карта
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFFE8F0E8),
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            // При клике по карте выбираем ближайшую/следующую точку
                            val next = presetPlaces[(presetPlaces.indexOfFirst { it.second == selectedAddress } + 1) % presetPlaces.size]
                            markerPos = next.first
                            selectedAddress = next.second
                        }
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        // Отрисовка стилизованной карты
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height

                            // Парки
                            drawRoundRect(
                                color = Color(0xFFCDE8C4),
                                topLeft = Offset(w * 0.05f, h * 0.08f),
                                size = Size(w * 0.30f, h * 0.26f),
                                cornerRadius = CornerRadius(24f)
                            )
                            drawRoundRect(
                                color = Color(0xFFCDE8C4),
                                topLeft = Offset(w * 0.58f, h * 0.48f),
                                size = Size(w * 0.36f, h * 0.40f),
                                cornerRadius = CornerRadius(24f)
                            )

                            // Река
                            val river = Path().apply {
                                moveTo(0f, h * 0.62f)
                                cubicTo(w * 0.30f, h * 0.50f, w * 0.55f, h * 0.80f, w, h * 0.58f)
                            }
                            drawPath(
                                path = river,
                                color = Color(0xFFB6DCF7),
                                style = Stroke(width = 44f, cap = StrokeCap.Round)
                            )

                            // Улицы (белые линии)
                            val roads = listOf(
                                Offset(0f, h * 0.42f) to Offset(w, h * 0.46f),
                                Offset(w * 0.25f, 0f) to Offset(w * 0.32f, h),
                                Offset(w * 0.68f, 0f) to Offset(w * 0.60f, h),
                                Offset(0f, h * 0.80f) to Offset(w, h * 0.74f),
                                Offset(w * 0.05f, h * 0.25f) to Offset(w * 0.95f, h * 0.18f)
                            )
                            roads.forEach { (start, end) ->
                                drawLine(
                                    color = Color.White,
                                    start = start,
                                    end = end,
                                    strokeWidth = 22f,
                                    cap = StrokeCap.Round
                                )
                                drawLine(
                                    color = Color(0xFFE4E1EC),
                                    start = start,
                                    end = end,
                                    strokeWidth = 4f,
                                    cap = StrokeCap.Round
                                )
                            }
                        }

                        // Предустановленные точки
                        presetPlaces.forEach { (fraction, address) ->
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .fillMaxSize()
                                    .padding(top = 0.dp)
                            ) {
                                // Дополнительные маркеры отрисуем через Canvas ниже
                            }
                        }

                        Canvas(modifier = Modifier.fillMaxSize()) {
                            presetPlaces.forEach { (pos, _) ->
                                drawCircle(
                                    color = Color.White,
                                    radius = 14f,
                                    center = Offset(size.width * pos.first, size.height * pos.second)
                                )
                                drawCircle(
                                    color = PurplePrimary,
                                    radius = 8f,
                                    center = Offset(size.width * pos.first, size.height * pos.second)
                                )
                            }
                        }

                        // Главный маркер выбранного места
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = "Маркер",
                            tint = PurplePrimary,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(
                                    start = (markerPos.first * 300).dp - 20.dp,
                                    top = (markerPos.second * 220).dp - 30.dp
                                )
                                .size(44.dp)
                        )

                        // Кнопка «моё местоположение»
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = WhiteSurface,
                            shadowElevation = 3.dp,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(14.dp)
                        ) {
                            IconButton(onClick = {
                                markerPos = 0.50f to 0.45f
                                selectedAddress = "ул. Ленина, 12"
                            }) {
                                Icon(
                                    imageVector = Icons.Rounded.MyLocation,
                                    contentDescription = "Моё местоположение",
                                    tint = PurplePrimary
                                )
                            }
                        }

                        // Подсказка
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = WhiteSurface.copy(alpha = 0.9f),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "Нажмите на карту, чтобы выбрать точку",
                                fontSize = 11.sp,
                                color = TextGray,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // Нижняя панель выбранного места
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = WhiteSurface,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = PurplePrimary
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Выбранное место:", fontSize = 12.sp, color = TextGray)
                        Text(
                            text = selectedAddress,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextDark
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Кнопка подтвердить
            Button(
                onClick = {
                    viewModel.selectedLocation = selectedAddress
                    onBack()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
            ) {
                Text("Подтвердить", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}