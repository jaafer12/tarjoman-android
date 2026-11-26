package com.jaafersabah.tarjomaniran.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jaafersabah.tarjomaniran.data.IranKnowledgeBase
import com.jaafersabah.tarjomaniran.model.AiChatMessage
import com.jaafersabah.tarjomaniran.model.HistoryEntry
import com.jaafersabah.tarjomaniran.model.Lang
import com.jaafersabah.tarjomaniran.model.PhraseItem

@Composable
fun PhrasesScreen(
    onSpeakFa: (String) -> Unit,
    onShowFullscreen: (PhraseItem) -> Unit,
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCatId by remember { mutableStateOf("all") }

    val categories = IranKnowledgeBase.PHRASE_CATEGORIES
    val filteredItems = remember(searchQuery, selectedCatId) {
        val q = searchQuery.trim()
        categories
            .filter { selectedCatId == "all" || it.id == selectedCatId }
            .flatMap { cat -> cat.items.map { cat.emoji to it } }
            .filter { (_, item) ->
                q.isEmpty() ||
                    item.ar.contains(q, ignoreCase = true) ||
                    item.fa.contains(q, ignoreCase = true) ||
                    item.pronAr.contains(q, ignoreCase = true)
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            placeholder = { Text("ابحث عن أي عبارة أو مجاملة (تشتغل بدون إنترنت)...") },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = selectedCatId == "all",
                onClick = { selectedCatId = "all" },
                label = { Text("الكل (${categories.sumOf { it.items.size }})") },
            )
            categories.forEach { cat ->
                FilterChip(
                    selected = selectedCatId == cat.id,
                    onClick = { selectedCatId = cat.id },
                    label = { Text("${cat.emoji} ${cat.title}") },
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            items(filteredItems) { (emoji, item) ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSpeakFa(item.fa) },
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "$emoji ${item.ar}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    item.fa,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    "🗣️ ${item.pronAr}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.secondary,
                                )
                            }
                            Row {
                                IconButton(onClick = { onSpeakFa(item.fa) }) {
                                    Icon(Icons.Rounded.VolumeUp, contentDescription = "استماع")
                                }
                                IconButton(onClick = { onShowFullscreen(item) }) {
                                    Icon(Icons.Rounded.Fullscreen, contentDescription = "تكبير")
                                }
                            }
                        }
                        if (item.note.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "💡 ${item.note}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AiAndHistoryScreen(
    aiMessages: List<AiChatMessage>,
    isAiThinking: Boolean,
    history: List<HistoryEntry>,
    onAskAi: (String) -> Unit,
    onClearAi: () -> Unit,
    onSpeak: (String, Lang) -> Unit,
    onSelectHistory: (HistoryEntry) -> Unit,
    onToggleFavHistory: (String) -> Unit,
    onClearHistory: () -> Unit,
) {
    var subTab by remember { mutableStateOf("ai") } // "ai" or "history"
    var favOnly by remember { mutableStateOf(false) }
    var aiInput by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = subTab == "ai",
                onClick = { subTab = "ai" },
                leadingIcon = { Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp)) },
                label = { Text("مساعد إيران الذكي ✨") },
                modifier = Modifier.weight(1f),
            )
            FilterChip(
                selected = subTab == "history",
                onClick = { subTab = "history" },
                leadingIcon = { Icon(Icons.Rounded.History, contentDescription = null, modifier = Modifier.size(18.dp)) },
                label = { Text("السجل والمحفوظات (${history.size})") },
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(Modifier.height(10.dp))

        if (subTab == "ai") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    "شنو أشهر أكلات مشهد وشلون أطلبها؟",
                    "گالي السائق قابلی نداره شنو أرد عليه؟",
                    "عندي نشلة وبلاعيمي توجعني شنو أگول للصيدلي؟",
                    "شلون أفرق بين التومان والريال بجهاز الدفع؟",
                ).forEach { prompt ->
                    AssistChip(
                        onClick = { onAskAi(prompt) },
                        label = { Text(prompt) },
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(aiMessages, key = { it.id }) { msg ->
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (msg.isUser)
                                MaterialTheme.colorScheme.primaryContainer
                            else
                                MaterialTheme.colorScheme.surfaceVariant,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                start = if (msg.isUser) 0.dp else 20.dp,
                                end = if (msg.isUser) 20.dp else 0.dp,
                            ),
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            Text(
                                if (msg.isUser) "أنت" else "🤖 مساعد إيران الذكي",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(msg.text, style = MaterialTheme.typography.bodyLarge)

                            if (msg.persianExtract.isNotBlank()) {
                                Spacer(Modifier.height(8.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.surface)
                                        .padding(10.dp),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Column(Modifier.weight(1f)) {
                                            Text(
                                                msg.persianExtract,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 18.sp,
                                                color = MaterialTheme.colorScheme.primary,
                                            )
                                            if (msg.pronAr.isNotBlank()) {
                                                Text(
                                                    "🗣️ ${msg.pronAr}",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.secondary,
                                                )
                                            }
                                        }
                                        IconButton(onClick = { onSpeak(msg.persianExtract, Lang.FA) }) {
                                            Icon(Icons.Rounded.VolumeUp, contentDescription = "نطق بالفارسي")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (isAiThinking) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                OutlinedTextField(
                    value = aiInput,
                    onValueChange = { aiInput = it },
                    placeholder = { Text("اسأل الذكاء الاصطناعي أي شي عن إيران...") },
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.weight(1f),
                    maxLines = 3,
                )
                IconButton(
                    onClick = {
                        if (aiInput.isNotBlank()) {
                            onAskAi(aiInput)
                            aiInput = ""
                        }
                    }
                ) {
                    Icon(
                        Icons.Rounded.Send,
                        contentDescription = "إرسال",
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
                IconButton(onClick = onClearAi) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "مسح المحادثة")
                }
            }
        } else {
            // History & Favorites
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !favOnly,
                        onClick = { favOnly = false },
                        label = { Text("الكل") },
                    )
                    FilterChip(
                        selected = favOnly,
                        onClick = { favOnly = true },
                        label = { Text("⭐ المحفوظات") },
                    )
                }
                if (history.isNotEmpty()) {
                    OutlinedButton(onClick = onClearHistory, shape = RoundedCornerShape(12.dp)) {
                        Text("مسح غير المفضلة")
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            val shown = if (favOnly) history.filter { it.isFavorite } else history
            if (shown.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        "لا توجد ترجمات محفوظة هنا بعد.\nكل ما تترجمه يُحفظ تلقائياً ليعمل معك بدون إنترنت.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(shown, key = { it.id }) { item ->
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
                                .clickable { onSelectHistory(item) },
                        ) {
                            Column(Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            item.sourceText,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            item.translatedText,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                        if (item.arabicPronunciation.isNotBlank()) {
                                            Text(
                                                "🗣️ ${item.arabicPronunciation}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.secondary,
                                            )
                                        }
                                    }
                                    Row {
                                        IconButton(
                                            onClick = {
                                                val l = if (item.toLang == "fa") Lang.FA else Lang.AR
                                                onSpeak(item.translatedText, l)
                                            }
                                        ) {
                                            Icon(Icons.Rounded.VolumeUp, contentDescription = "نطق")
                                        }
                                        IconButton(onClick = { onToggleFavHistory(item.id) }) {
                                            Icon(
                                                if (item.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                                contentDescription = "مفضلة",
                                                tint = MaterialTheme.colorScheme.secondary,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
