package com.jaafersabah.tarjomaniran.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jaafersabah.tarjomaniran.model.Lang
import com.jaafersabah.tarjomaniran.model.TaarofTip

@Composable
fun ConversationScreen(
    convArOrig: String,
    convFaTrans: String,
    convFaPron: String,
    convFaOrig: String,
    convArTrans: String,
    convTaarof: TaarofTip?,
    isListening: Boolean,
    listeningOwner: String,
    handsFreeMode: Boolean,
    onToggleHandsFree: () -> Unit,
    onMicToggle: (String, Lang) -> Unit,
    onSendTyped: (String, Lang) -> Unit,
    onSpeak: (String, Lang) -> Unit,
) {
    var flipTopHalf by remember { mutableStateOf(true) }
    var showArKeyboard by remember { mutableStateOf(false) }
    var showFaKeyboard by remember { mutableStateOf(false) }
    var arDraft by remember { mutableStateOf("") }
    var faDraft by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // TOP HALF: Iranian Speaker (Rotated 180° by default so the person across reads it effortlessly!)
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .border(
                    width = if (isListening && listeningOwner == "conv_fa") 2.dp else 1.dp,
                    color = if (isListening && listeningOwner == "conv_fa")
                        MaterialTheme.colorScheme.secondary
                    else
                        MaterialTheme.colorScheme.outline,
                    shape = RoundedCornerShape(24.dp),
                )
                .graphicsLayer { rotationZ = if (flipTopHalf) 180f else 0f },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "طرف مقابل · فارسی 🇮🇷",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                    IconButton(onClick = { onSpeak(convFaTrans, Lang.FA) }) {
                        Icon(Icons.Rounded.VolumeUp, contentDescription = "پخش صدا")
                    }
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
                    if (convFaOrig.isNotBlank()) {
                        Text(
                            "شما گفتید: $convFaOrig",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(4.dp))
                    }
                    Text(
                        convFaTrans,
                        fontSize = 24.sp,
                        lineHeight = 34.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }

                if (showFaKeyboard) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = faDraft,
                            onValueChange = { faDraft = it },
                            placeholder = { Text("اینجا بنویسید...") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(
                            onClick = {
                                if (faDraft.isNotBlank()) {
                                    onSendTyped(faDraft, Lang.FA)
                                    faDraft = ""
                                    showFaKeyboard = false
                                }
                            }
                        ) {
                            Icon(Icons.Rounded.Send, contentDescription = "ترجمه")
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Button(
                        onClick = { onMicToggle("conv_fa", Lang.FA) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isListening && listeningOwner == "conv_fa")
                                MaterialTheme.colorScheme.error
                            else
                                MaterialTheme.colorScheme.secondary,
                            contentColor = Color(0xFF231800),
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            if (isListening && listeningOwner == "conv_fa") Icons.Rounded.Stop else Icons.Rounded.Mic,
                            contentDescription = null,
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (isListening && listeningOwner == "conv_fa") "گوش می‌دهد..." else "صحبت کنید (فارسی)",
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    IconButton(onClick = { showFaKeyboard = !showFaKeyboard }) {
                        Icon(Icons.Rounded.Keyboard, contentDescription = "کیبورد")
                    }
                }
            }
        }

        // CENTER DIVIDER BAR + Ta'arof quick hint + Rotation Toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (convTaarof != null) {
                Text(
                    "💡 تعارف: «${convTaarof.phraseFa}» = ${convTaarof.realIraqiMeaning.take(36)}...",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f),
                )
            } else {
                FilterChip(
                    selected = handsFreeMode,
                    onClick = onToggleHandsFree,
                    label = {
                        Text(
                            if (handsFreeMode) "🎙️ محادثة مستمرة تلقائية (مفعّلة)" else "🎙️ تفعيل محادثة صوتية مستمرة",
                            fontSize = 12.sp,
                        )
                    },
                )
            }

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { flipTopHalf = !flipTopHalf },
                        modifier = Modifier.size(28.dp),
                    ) {
                        Icon(
                            Icons.Rounded.ScreenRotation,
                            contentDescription = "تدوير نصف الطرف المقابل",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Text(
                        if (flipTopHalf) "مقلوب 180°" else "عادي",
                        fontSize = 11.sp,
                    )
                }
            }
        }

        // BOTTOM HALF: Iraqi User
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .border(
                    width = if (isListening && listeningOwner == "conv_ar") 2.dp else 1.dp,
                    color = if (isListening && listeningOwner == "conv_ar")
                        MaterialTheme.colorScheme.primary
                    else
                        MaterialTheme.colorScheme.outline,
                    shape = RoundedCornerShape(24.dp),
                ),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "أنا · العربية العراقية 🇮🇶",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    IconButton(onClick = { onSpeak(convArTrans, Lang.AR) }) {
                        Icon(Icons.Rounded.VolumeUp, contentDescription = "استماع")
                    }
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
                    if (convArOrig.isNotBlank()) {
                        Text(
                            "أنت گلت: $convArOrig",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (convFaPron.isNotBlank()) {
                            Text(
                                "🗣️ نطقها بالفارسي: $convFaPron",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.secondary,
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                    }
                    Text(
                        convArTrans,
                        fontSize = 22.sp,
                        lineHeight = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }

                if (showArKeyboard) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = arDraft,
                            onValueChange = { arDraft = it },
                            placeholder = { Text("اكتب بالعراقي هنا...") },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(
                            onClick = {
                                if (arDraft.isNotBlank()) {
                                    onSendTyped(arDraft, Lang.AR)
                                    arDraft = ""
                                    showArKeyboard = false
                                }
                            }
                        ) {
                            Icon(Icons.Rounded.Send, contentDescription = "إرسال")
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Button(
                        onClick = { onMicToggle("conv_ar", Lang.AR) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isListening && listeningOwner == "conv_ar")
                                MaterialTheme.colorScheme.error
                            else
                                MaterialTheme.colorScheme.primary,
                        ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            if (isListening && listeningOwner == "conv_ar") Icons.Rounded.Stop else Icons.Rounded.Mic,
                            contentDescription = null,
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (isListening && listeningOwner == "conv_ar") "يستمع لك..." else "احچي بالعربي",
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    IconButton(onClick = { showArKeyboard = !showArKeyboard }) {
                        Icon(Icons.Rounded.Keyboard, contentDescription = "كيبورد")
                    }
                }
            }
        }
    }
}
