package com.jaafersabah.tarjomaniran.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalTaxi
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jaafersabah.tarjomaniran.model.Lang
import com.jaafersabah.tarjomaniran.model.TaxiCard
import java.util.UUID

@Composable
fun TaxiScreen(
    cards: List<TaxiCard>,
    onShowDriverFullscreen: (TaxiCard) -> Unit,
    onSpeakFa: (String) -> Unit,
    onSaveCard: (TaxiCard) -> Unit,
    onDeleteCard: (String) -> Unit,
    onAutoTranslateToFa: (String, (String, String) -> Unit) -> Unit,
) {
    var selectedCity by remember { mutableStateOf("الكل") }
    var editingCard by remember { mutableStateOf<TaxiCard?>(null) }

    val cities = remember(cards) {
        listOf("الكل") + cards.map { it.city }.distinct()
    }
    val filtered = remember(cards, selectedCity) {
        if (selectedCity == "الكل") cards else cards.filter { it.city == selectedCity }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text("بطاقات التكسي وعنوان فندقي 🚕", style = MaterialTheme.typography.titleLarge)
                Text(
                    "احفظ اسم فندقك واعرضه للسائق بشاشة كاملة مع نطق فارسي",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Button(
                onClick = {
                    editingCard = TaxiCard(
                        id = UUID.randomUUID().toString(),
                        city = "مخصص",
                        titleAr = "",
                        addressFa = "",
                        pronAr = "",
                    )
                },
                shape = RoundedCornerShape(14.dp),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("إضافة")
            }
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            cities.forEach { city ->
                FilterChip(
                    selected = selectedCity == city,
                    onClick = { selectedCity = city },
                    label = { Text(city) },
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            items(filtered, key = { it.id }) { card ->
                val isHotel = card.isCustomHotel
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isHotel)
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        else
                            MaterialTheme.colorScheme.surfaceVariant,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = if (isHotel) 1.5.dp else 1.dp,
                            color = if (isHotel) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline,
                            shape = RoundedCornerShape(22.dp),
                        ),
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                "${if (isHotel) "🏨 " else "📍 "}${card.city} · ${card.titleAr}",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isHotel) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f),
                            )
                            Row {
                                IconButton(onClick = { editingCard = card }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "تعديل")
                                }
                                if (!isHotel && card.city == "مخصص") {
                                    IconButton(onClick = { onDeleteCard(card.id) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف")
                                    }
                                }
                            }
                        }

                        Text(
                            card.addressFa,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        if (card.pronAr.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "🗣️ ${card.pronAr}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.secondary,
                            )
                        }
                        if (card.phoneOrRoom.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "📞 رقم الهاتف / الغرفة: ${card.phoneOrRoom}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onShowDriverFullscreen(card) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.secondary,
                                    contentColor = MaterialTheme.colorScheme.onSecondary,
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(Icons.Rounded.LocalTaxi, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("اعرض للسائق 🚕", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = {
                                    onSpeakFa("بی‌زحمت من را به این آدرس ببرید: ${card.addressFa}")
                                },
                                shape = RoundedCornerShape(14.dp),
                            ) {
                                Icon(Icons.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("انطق")
                            }
                        }
                    }
                }
            }
        }
    }

    editingCard?.let { initial ->
        var titleAr by remember(initial) { mutableStateOf(initial.titleAr) }
        var city by remember(initial) { mutableStateOf(initial.city) }
        var addressFa by remember(initial) { mutableStateOf(if (initial.addressFa.contains("اضغط تعديل")) "" else initial.addressFa) }
        var pronAr by remember(initial) { mutableStateOf(initial.pronAr) }
        var phoneOrRoom by remember(initial) { mutableStateOf(initial.phoneOrRoom) }

        AlertDialog(
            onDismissRequest = { editingCard = null },
            title = {
                Text(if (initial.isCustomHotel) "حفظ عنوان فندقي / سكني 🏨" else "حفظ عنوان للتكسي 🚕")
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = titleAr,
                        onValueChange = { titleAr = it },
                        label = { Text("اسم الفندق أو المكان بالعربي") },
                        placeholder = { Text("مثلاً: فندق قصر طلائي شارع الإمام الرضا") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedButton(
                        onClick = {
                            onAutoTranslateToFa(titleAr) { fa, pron ->
                                addressFa = fa
                                pronAr = pron
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("ترجم الاسم إلى الفارسية تلقائياً ✨")
                    }
                    OutlinedTextField(
                        value = addressFa,
                        onValueChange = { addressFa = it },
                        label = { Text("العنوان بالفارسي (الذي يقرأه السائق)") },
                        placeholder = { Text("مشهد، خیابان امام رضا، هتل قصر طلایی") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = phoneOrRoom,
                        onValueChange = { phoneOrRoom = it },
                        label = { Text("رقم تلفون الفندق أو رقم الغرفة (اختياري)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (titleAr.isNotBlank() || addressFa.isNotBlank()) {
                            onSaveCard(
                                initial.copy(
                                    city = city.ifBlank { "فندقي" },
                                    titleAr = titleAr.ifBlank { "فندقي" },
                                    addressFa = addressFa.ifBlank { titleAr },
                                    pronAr = pronAr,
                                    phoneOrRoom = phoneOrRoom,
                                )
                            )
                            editingCard = null
                        }
                    }
                ) {
                    Text("حفظ البطاقة")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingCard = null }) {
                    Text("إلغاء")
                }
            },
        )
    }
}
