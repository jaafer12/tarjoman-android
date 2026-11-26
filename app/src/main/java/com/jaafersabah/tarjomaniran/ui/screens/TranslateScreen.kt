package com.jaafersabah.tarjomaniran.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jaafersabah.tarjomaniran.data.IranKnowledgeBase
import com.jaafersabah.tarjomaniran.model.AppSettings
import com.jaafersabah.tarjomaniran.model.EngineMode
import com.jaafersabah.tarjomaniran.model.Lang
import com.jaafersabah.tarjomaniran.model.TaarofTip
import com.jaafersabah.tarjomaniran.model.TranslationResult

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TranslateScreen(
    srcLang: Lang,
    engineMode: EngineMode,
    inputText: String,
    result: TranslationResult?,
    isTranslating: Boolean,
    isListening: Boolean,
    isSpeaking: Boolean,
    settings: AppSettings,
    onInputChange: (String) -> Unit,
    onClearInput: () -> Unit,
    onSwapLang: () -> Unit,
    onSelectEngine: (EngineMode) -> Unit,
    onTranslateNow: (Boolean) -> Unit,
    onMicClick: () -> Unit,
    onSpeak: (String, Lang) -> Unit,
    onFullscreen: (String, String, String, Lang) -> Unit,
    onSaveFavorite: () -> Unit,
    onQuickPhrase: (String) -> Unit,
    onCopyToast: (String) -> Unit,
) {
    val tgtLang = srcLang.opposite()
    val clipboard = LocalClipboardManager.current
    var swapCount by remember { mutableIntStateOf(0) }
    val swapAngle by animateFloatAsState(targetValue = swapCount * 180f, label = "swapRotation")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        // 1. Engine Mode Selector (Google Fast | Smart AI | Offline ML Kit)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            EngineMode.entries.forEach { mode ->
                val selected = engineMode == mode
                FilterChip(
                    selected = selected,
                    onClick = { onSelectEngine(mode) },
                    label = {
                        Text(
                            mode.title,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = if (mode == EngineMode.SMART_AI)
                            MaterialTheme.colorScheme.secondaryContainer
                        else
                            MaterialTheme.colorScheme.primaryContainer,
                    ),
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // 2. Language Swap Bar
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(20.dp)),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .clickable {
                            swapCount++
                            onSwapLang()
                        }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        srcLang.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                FilledIconButton(
                    onClick = {
                        swapCount++
                        onSwapLang()
                    },
                    modifier = Modifier
                        .padding(horizontal = 10.dp)
                        .size(44.dp),
                ) {
                    Icon(
                        Icons.Rounded.SwapHoriz,
                        contentDescription = "تبديل اللغات",
                        modifier = Modifier.rotate(swapAngle),
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .clickable {
                            swapCount++
                            onSwapLang()
                        }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        tgtLang.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // 3. Source Input Card + Voice Mic
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = if (isListening) 2.dp else 1.dp,
                    color = if (isListening) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline,
                    shape = RoundedCornerShape(22.dp),
                ),
        ) {
            Column(Modifier.padding(12.dp)) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = onInputChange,
                    placeholder = {
                        Text(
                            if (srcLang == Lang.AR)
                                "اكتب بالعراقي أو الفصحى (مثلاً: بيش توصلني للحرم بلا زحمة؟) أو اضغط المايك..."
                            else
                                "متن فارسی را بنویسید یا دکمه میکروفون را بزنید...",
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                        )
                    },
                    minLines = 3,
                    maxLines = 6,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                    ),
                    textStyle = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.fillMaxWidth(),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(
                            onClick = {
                                val clip = clipboard.getText()?.text
                                if (!clip.isNullOrBlank()) onInputChange(clip)
                            }
                        ) {
                            Icon(Icons.Rounded.ContentPaste, contentDescription = "لصق")
                        }
                        if (inputText.isNotEmpty()) {
                            IconButton(onClick = onClearInput) {
                                Icon(Icons.Rounded.Close, contentDescription = "مسح")
                            }
                            IconButton(onClick = { onSpeak(inputText, srcLang) }) {
                                Icon(Icons.Rounded.VolumeUp, contentDescription = "نطق النص الأصلي")
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (!settings.liveTranslateWhileTyping && inputText.isNotBlank()) {
                            OutlinedButton(
                                onClick = { onTranslateNow(false) },
                                shape = RoundedCornerShape(14.dp),
                            ) {
                                Text("ترجم")
                            }
                        }
                        Button(
                            onClick = onMicClick,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isListening)
                                    MaterialTheme.colorScheme.error
                                else
                                    MaterialTheme.colorScheme.primary,
                            ),
                            shape = RoundedCornerShape(16.dp),
                        ) {
                            Icon(
                                if (isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                                contentDescription = null,
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                if (isListening) "يستمع الآن..." else srcLang.micPrompt,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }

        if (isTranslating) {
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(CircleShape),
            )
        }

        Spacer(Modifier.height(12.dp))

        // 4. Translation Output Card
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 1.dp,
                    brush = Brush.horizontalGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f),
                        )
                    ),
                    shape = RoundedCornerShape(24.dp),
                ),
        ) {
            Column(Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        tgtLang.title,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                    if (result != null && result.translatedText.isNotBlank()) {
                        Text(
                            result.engineBadge,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surface)
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                if (result == null || result.translatedText.isBlank()) {
                    Text(
                        "الترجمة الفورية وطريقة النطق بالحروف العربية تظهر هنا بأجزاء من الثانية...",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    )
                } else {
                    SelectionContainer {
                        Text(
                            result.translatedText,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }

                    // Vocalized Arabic Pronunciation Box!
                    if (settings.showPronunciation && result.arabicPronunciation.isNotBlank()) {
                        Spacer(Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                        ) {
                            Column {
                                Text(
                                    "🗣️ انطقها هكذا بالعربي:",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary,
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    result.arabicPronunciation,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                )
                            }
                        }
                    }

                    if (result.formalAlternative.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "الصيغة الرسمية: ${result.formalAlternative}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    if (result.culturalNote.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                Icons.Rounded.Lightbulb,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(result.culturalNote, style = MaterialTheme.typography.bodyMedium)
                        }
                    }

                    if (result.alternatives.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            result.alternatives.forEach { alt ->
                                AssistChip(
                                    onClick = { onSpeak(alt, tgtLang) },
                                    label = { Text(alt) },
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // Action Buttons Row
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = { onSpeak(result.translatedText, tgtLang) },
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Icon(Icons.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (isSpeaking) "ينطق..." else "استماع")
                        }

                        OutlinedButton(
                            onClick = {
                                onFullscreen(
                                    result.translatedText,
                                    result.sourceText,
                                    result.arabicPronunciation,
                                    tgtLang,
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Icon(Icons.Rounded.Fullscreen, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("كبّر")
                        }

                        OutlinedButton(
                            onClick = { onTranslateNow(true) },
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Icon(
                                Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("عامية ذكية ✨")
                        }

                        IconButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(result.translatedText))
                                onCopyToast("تم نسخ الترجمة ✅")
                            }
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = "نسخ")
                        }

                        IconButton(onClick = onSaveFavorite) {
                            Icon(
                                Icons.Rounded.Star,
                                contentDescription = "حفظ بالمفضلة",
                                tint = MaterialTheme.colorScheme.secondary,
                            )
                        }
                    }
                }
            }
        }

        // 5. Ta'arof Smart Detector Alert Banner!
        AnimatedVisibility(visible = result?.taarofTip != null) {
            result?.taarofTip?.let { tip ->
                Spacer(Modifier.height(12.dp))
                TaarofAlertCard(
                    tip = tip,
                    onSpeakReply = { onSpeak(tip.suggestedReplyFa, Lang.FA) },
                    onShowReplyFullscreen = {
                        onFullscreen(
                            tip.suggestedReplyFa,
                            tip.suggestedReplyMeaning,
                            tip.suggestedReplyPron,
                            Lang.FA,
                        )
                    },
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // 6. Quick Iraqi Travel Chips
        Text(
            "عبارات سريعة بضغطة واحدة:",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            IranKnowledgeBase.QUICK_CHIPS.forEach { chip ->
                AssistChip(
                    onClick = { onQuickPhrase(chip) },
                    label = { Text(chip) },
                )
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
fun TaarofAlertCard(
    tip: TaarofTip,
    onSpeakReply: () -> Unit,
    onShowReplyFullscreen: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (tip.mustPayWarning)
                Color(0xFF3B2406)
            else
                MaterialTheme.colorScheme.secondaryContainer,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, Color(0xFFF4C95D), RoundedCornerShape(20.dp)),
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    if (tip.mustPayWarning) Icons.Rounded.WarningAmber else Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = Color(0xFFF4C95D),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    if (tip.mustPayWarning)
                        "⚠️ تنبيه «تعارف» إيراني مهم (لازم تدفع!)"
                    else
                        "✨ كاشف المجاملات الإيرانية (تعارف)",
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFF4C95D),
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "العبارة «${tip.phraseFa}» حرفياً تعني (${tip.literalMeaning}):\n${tip.realIraqiMeaning}",
                style = MaterialTheme.typography.bodyMedium,
                color = if (tip.mustPayWarning) Color(0xFFFFF3D1) else MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Spacer(Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.Black.copy(alpha = 0.25f))
                    .padding(10.dp),
            ) {
                Column {
                    Text(
                        "أفضل رد إيراني مهذب تقولـه الآن:",
                        fontSize = 12.sp,
                        color = Color(0xFFF4C95D),
                    )
                    Text(
                        tip.suggestedReplyFa,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                    )
                    Text(
                        "🗣️ ${tip.suggestedReplyPron}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFA7F3D0),
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onSpeakReply,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFF4C95D),
                        contentColor = Color(0xFF2B1E00),
                    ),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(Icons.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("انطق الرد للإيراني", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onShowReplyFullscreen,
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text("اعرض الرد", color = Color(0xFFF4C95D))
                }
            }
        }
    }
}
