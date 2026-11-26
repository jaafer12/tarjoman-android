package com.jaafersabah.tarjomaniran.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.SystemUpdateAlt
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.jaafersabah.tarjomaniran.BuildConfig
import com.jaafersabah.tarjomaniran.FullscreenDisplayData
import com.jaafersabah.tarjomaniran.model.AiProvider
import com.jaafersabah.tarjomaniran.model.AppSettings
import com.jaafersabah.tarjomaniran.model.ChangelogVersion
import com.jaafersabah.tarjomaniran.model.Lang
import com.jaafersabah.tarjomaniran.model.OfflinePackState
import com.jaafersabah.tarjomaniran.model.ReleaseInfo
import com.jaafersabah.tarjomaniran.model.UpdateState
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WhatsNewSheet(
    versions: List<ChangelogVersion>,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)
                            )
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = Color(0xFF042628),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        "ما الجديد في ترجمان إيران برو",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        "الإصدار الحالي المثبّت: v${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            versions.forEachIndexed { idx, ver ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (idx == 0)
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        else
                            MaterialTheme.colorScheme.surfaceVariant,
                    ),
                    shape = RoundedCornerShape(18.dp),
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    "الإصدار v${ver.version}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                if (ver.version == BuildConfig.VERSION_NAME) {
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        "المثبّت حالياً",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSecondary,
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.secondary)
                                            .padding(horizontal = 8.dp, vertical = 2.dp),
                                    )
                                }
                            }
                            if (ver.date.isNotBlank()) {
                                Text(
                                    ver.date,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        ver.notes.forEach { note ->
                            Row(
                                modifier = Modifier.padding(vertical = 3.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Text(
                                    "✦",
                                    color = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.padding(end = 8.dp, top = 2.dp),
                                )
                                Text(
                                    note,
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
            ) {
                Text("تم، عاشت إيدك")
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
fun GitHubUpdateDialog(
    updateState: UpdateState,
    onStartDownload: (ReleaseInfo) -> Unit,
    onInstallReady: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val release = when (updateState) {
        is UpdateState.Available -> updateState.release
        is UpdateState.Downloading -> updateState.release
        is UpdateState.ReadyToInstall -> updateState.release
        else -> return
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f), RoundedCornerShape(24.dp)),
        ) {
            Column(Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Rounded.SystemUpdateAlt,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(32.dp),
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("تحديث جديد متوفر على GitHub!", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "v${BuildConfig.VERSION_NAME}  ←  v${release.versionName}",
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))
                Text(
                    "ما الجديد في هذا الإصدار:",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary,
                )
                Spacer(Modifier.height(6.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(12.dp),
                ) {
                    release.notes.take(6).forEach { note ->
                        Text(
                            "• $note",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(vertical = 2.dp),
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                when (updateState) {
                    is UpdateState.Downloading -> {
                        Text(
                            "جاري تنزيل التحديث مباشرة من GitHub... ${updateState.progressPercent}%",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { updateState.progressPercent / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape),
                        )
                    }
                    is UpdateState.ReadyToInstall -> {
                        Button(
                            onClick = onInstallReady,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("تثبيت الإصدار v${release.versionName} الآن")
                        }
                    }
                    is UpdateState.Available -> {
                        if (release.apkDownloadUrl != null) {
                            Button(
                                onClick = { onStartDownload(release) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                            ) {
                                Icon(Icons.Rounded.SystemUpdateAlt, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("تنزيل وتحديث فوري")
                            }
                        } else {
                            Button(
                                onClick = {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(release.htmlUrl)))
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                            ) {
                                Text("فتح صفحة الإصدار على GitHub")
                            }
                        }
                    }
                    else -> {}
                }

                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text("لاحقاً")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CurrencyConverterSheet(
    settings: AppSettings,
    onUpdateRates: (Long, Long) -> Unit,
    onSpeakPersianAmount: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var amountInput by remember { mutableStateOf("100000") }
    var unit by remember { mutableStateOf("toman") } // toman, rial, usd, iqd
    var tomanRateText by remember(settings.tomanPerUsd) { mutableStateOf(settings.tomanPerUsd.toString()) }
    var iqdRateText by remember(settings.iqdPerUsd) { mutableStateOf(settings.iqdPerUsd.toString()) }

    val tomanPerUsd = tomanRateText.toLongOrNull()?.coerceAtLeast(1000L) ?: settings.tomanPerUsd
    val iqdPerUsd = iqdRateText.toLongOrNull()?.coerceAtLeast(100L) ?: settings.iqdPerUsd
    val rawVal = amountInput.replace(",", "").toDoubleOrNull() ?: 0.0

    val tomanVal = when (unit) {
        "toman" -> rawVal
        "rial" -> rawVal / 10.0
        "usd" -> rawVal * tomanPerUsd
        "iqd" -> (rawVal / iqdPerUsd) * tomanPerUsd
        else -> rawVal
    }
    val rialVal = tomanVal * 10.0
    val usdVal = tomanVal / tomanPerUsd
    val iqdVal = usdVal * iqdPerUsd
    val fmt = remember { NumberFormat.getNumberInstance(Locale.US) }

    ModalBottomSheet(
        onDismissRequest = {
            onUpdateRates(tomanPerUsd, iqdPerUsd)
            onDismiss()
        },
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Rounded.CurrencyExchange,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                )
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("حاسبة التومان والريال الذكية", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "انتبه: البائع ينطق بالتومان، وجهاز البطاقة POS يكتب بالريال (بزيادة صفر واحد!)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    "toman" to "تومان إيراني",
                    "rial" to "ريال (جهاز الدفع)",
                    "iqd" to "دينار عراقي",
                    "usd" to "دولار $",
                ).forEach { (id, label) ->
                    FilterChip(
                        selected = unit == id,
                        onClick = { unit = id },
                        label = { Text(label) },
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = amountInput,
                onValueChange = { amountInput = it.filter { ch -> ch.isDigit() || ch == '.' } },
                label = { Text("أدخل المبلغ") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
            )

            Spacer(Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("50000" to "50 ألف", "100000" to "100 ألف", "500000" to "500 ألف", "1000000" to "مليون").forEach { (v, l) ->
                    FilterChip(
                        selected = amountInput == v && unit == "toman",
                        onClick = {
                            unit = "toman"
                            amountInput = v
                        },
                        label = { Text("$l تومان") },
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CurrencyResultRow("بالتومان (اللي يحچوه بالشارع):", "${fmt.format(tomanVal.toLong())} تومان", highlight = true)
                    CurrencyResultRow("بالريال (تكتبه بجهاز الكارت POS):", "${fmt.format(rialVal.toLong())} ريال")
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                    CurrencyResultRow("بالدينار العراقي تقريباً:", "${fmt.format(iqdVal.toLong())} د.ع", highlight = true)
                    CurrencyResultRow("بالدولار الأمريكي:", "$${String.format(Locale.US, "%.2f", usdVal)}")
                }
            }

            Spacer(Modifier.height(10.dp))
            val spokenFa = persianAmountWords(tomanVal.toLong())
            Button(
                onClick = { onSpeakPersianAmount(spokenFa) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
            ) {
                Icon(Icons.Rounded.VolumeUp, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("انطق المبلغ بالفارسي: $spokenFa")
            }

            Spacer(Modifier.height(14.dp))
            Text("تعديل سعر الصرف اليومي (لكل 1 دولار):", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = tomanRateText,
                    onValueChange = { tomanRateText = it.filter(Char::isDigit) },
                    label = { Text("تومان لكل $1") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = iqdRateText,
                    onValueChange = { iqdRateText = it.filter(Char::isDigit) },
                    label = { Text("دينار عراقي لكل $1") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(22.dp))
        }
    }
}

@Composable
private fun CurrencyResultRow(label: String, value: String, highlight: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text(
            value,
            style = MaterialTheme.typography.titleMedium,
            color = if (highlight) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
        )
    }
}

private fun persianAmountWords(toman: Long): String = when {
    toman <= 0L -> "صفر تومن"
    toman < 1000L -> "$toman تومن"
    toman < 1_000_000L -> "${toman / 1000L} هزار تومن"
    toman % 1_000_000L == 0L -> "${toman / 1_000_000L} میلیون تومن"
    else -> "${toman / 1_000_000L} میلیون و ${(toman % 1_000_000L) / 1000L} هزار تومن"
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsSheet(
    settings: AppSettings,
    offlineState: OfflinePackState,
    updateState: UpdateState,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
    onDownloadOffline: () -> Unit,
    onCheckUpdate: () -> Unit,
    onOpenWhatsNew: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val selectedProvider = AiProvider.fromId(settings.aiProviderId)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
        ) {
            Text("إعدادات ترجمان إيران برو", style = MaterialTheme.typography.titleLarge)
            Text(
                "نسختك الشخصية الكاملة — v${BuildConfig.VERSION_NAME}",
                color = MaterialTheme.colorScheme.secondary,
                style = MaterialTheme.typography.bodyMedium,
            )

            Spacer(Modifier.height(16.dp))

            // Offline Pack Card
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        if (offlineState == OfflinePackState.READY) Icons.Rounded.CloudDone else Icons.Rounded.CloudDownload,
                        contentDescription = null,
                        tint = if (offlineState == OfflinePackState.READY) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("حزمة Google أوفلاين (عربي ⇄ فارسي)", style = MaterialTheme.typography.titleMedium)
                        Text(
                            when (offlineState) {
                                OfflinePackState.READY -> "محمّلة وجاهزة 100% للعمل في إيران بدون إنترنت أو VPN ✅"
                                OfflinePackState.DOWNLOADING -> "جاري تحميل القاموس داخل الهاتف..."
                                OfflinePackState.ERROR -> "فشل التحميل — اضغط لإعادة المحاولة"
                                OfflinePackState.NOT_DOWNLOADED -> "حمّلها قبل السفر (~30MB) لتترجم فوراً حتى بدون إنترنت!"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (offlineState != OfflinePackState.READY) {
                        Button(
                            onClick = onDownloadOffline,
                            enabled = offlineState != OfflinePackState.DOWNLOADING,
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text(if (offlineState == OfflinePackState.DOWNLOADING) "..." else "تحميل")
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Text("محرك الذكاء الاصطناعي (للعامية والمجاملات)", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                AiProvider.entries.forEach { provider ->
                    val isSelected = selectedProvider == provider
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onUpdateSettings { it.copy(aiProviderId = provider.id) }
                            }
                            .border(
                                width = if (isSelected) 1.5.dp else 0.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                shape = RoundedCornerShape(14.dp),
                            ),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected)
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            else
                                MaterialTheme.colorScheme.surfaceVariant,
                        ),
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Text(provider.title, fontWeight = FontWeight.Bold)
                            Text(
                                provider.keyHint,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            if (selectedProvider == AiProvider.GEMINI) {
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = settings.geminiApiKey,
                    onValueChange = { k -> onUpdateSettings { it.copy(geminiApiKey = k) } },
                    label = { Text("مفتاح Google Gemini API Key") },
                    placeholder = { Text("AIzaSy...") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            } else if (selectedProvider == AiProvider.GROQ) {
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = settings.groqApiKey,
                    onValueChange = { k -> onUpdateSettings { it.copy(groqApiKey = k) } },
                    label = { Text("مفتاح Groq API Key") },
                    placeholder = { Text("gsk_...") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            } else if (selectedProvider == AiProvider.OPENAI) {
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = settings.openAiApiKey,
                    onValueChange = { k -> onUpdateSettings { it.copy(openAiApiKey = k) } },
                    label = { Text("مفتاح OpenAI API Key") },
                    placeholder = { Text("sk-...") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Spacer(Modifier.height(16.dp))
            HorizontalDivider()
            Spacer(Modifier.height(12.dp))

            SettingSwitchRow(
                title = "ترجمة فورية أثناء الكتابة",
                subtitle = "يترجم تلقائياً بأجزاء من الثانية بدون ضغط زر",
                checked = settings.liveTranslateWhileTyping,
                onCheckedChange = { v -> onUpdateSettings { it.copy(liveTranslateWhileTyping = v) } },
            )
            SettingSwitchRow(
                title = "نطق صوتي تلقائي بعد الكلام",
                subtitle = "ينطق الترجمة الفارسية تلقائياً بعد انتهاء المايك",
                checked = settings.autoSpeak,
                onCheckedChange = { v -> onUpdateSettings { it.copy(autoSpeak = v) } },
            )
            SettingSwitchRow(
                title = "إظهار النطق الفارسي بالحروف العربية",
                subtitle = "مثال: لُطفاً تا حَرَم چِقَدر ميگيريد؟",
                checked = settings.showPronunciation,
                onCheckedChange = { v -> onUpdateSettings { it.copy(showPronunciation = v) } },
            )
            SettingSwitchRow(
                title = "كاشف المجاملات الإيرانية الذكي (تعارف)",
                subtitle = "ينبهك فوراً عند سماع عبارات مثل «قابلی نداره» ويعطيك الرد",
                checked = settings.enableTaarofAlerts,
                onCheckedChange = { v -> onUpdateSettings { it.copy(enableTaarofAlerts = v) } },
            )

            Spacer(Modifier.height(10.dp))
            Text("المظهر وحجم الخط", style = MaterialTheme.typography.titleMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("dark" to "داكن فخم", "light" to "نهاري فاتح", "system" to "تلقائي").forEach { (id, label) ->
                    FilterChip(
                        selected = settings.themeMode == id,
                        onClick = { onUpdateSettings { it.copy(themeMode = id) } },
                        label = { Text(label) },
                    )
                }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(0.92f to "خط صغير", 1.0f to "خط عادي", 1.15f to "خط كبير").forEach { (sc, label) ->
                    FilterChip(
                        selected = kotlin.math.abs(settings.fontScale - sc) < 0.04f,
                        onClick = { onUpdateSettings { it.copy(fontScale = sc) } },
                        label = { Text(label) },
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            HorizontalDivider()
            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = onCheckUpdate,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        if (updateState is UpdateState.Checking) "يفحص GitHub..."
                        else "تحقق من التحديث"
                    )
                }
                OutlinedButton(
                    onClick = onOpenWhatsNew,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text("ما الجديد (v${BuildConfig.VERSION_NAME})")
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.width(10.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
fun FullscreenCardDialog(
    data: FullscreenDisplayData,
    onSpeak: (String, Lang) -> Unit,
    onDismiss: () -> Unit,
) {
    var flipped by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF041719), Color(0xFF0B383D), Color(0xFF051C1F))
                    )
                )
                .padding(24.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationZ = if (flipped) 180f else 0f },
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        if (data.isTaxiMode) "🚕 وضع السائق · آدرس مقصد" else data.lang.title,
                        color = Color(0xFFF4C95D),
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "إغلاق", tint = Color.White)
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(vertical = 16.dp),
                ) {
                    if (data.isTaxiMode) {
                        Text(
                            "سلام خسته نباشید، بی‌زحمت من را به این آدرس ببرید:",
                            color = Color(0xFFA7F3D0),
                            fontSize = 20.sp,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(18.dp))
                    }
                    Text(
                        data.mainText,
                        color = Color.White,
                        fontSize = if (data.mainText.length > 45) 30.sp else 38.sp,
                        lineHeight = 48.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                    )
                    if (data.pronText.isNotBlank()) {
                        Spacer(Modifier.height(16.dp))
                        Text(
                            "🗣️ ${data.pronText}",
                            color = Color(0xFFF4C95D),
                            fontSize = 20.sp,
                            textAlign = TextAlign.Center,
                        )
                    }
                    if (data.subText.isNotBlank()) {
                        Spacer(Modifier.height(14.dp))
                        Text(
                            data.subText,
                            color = Color(0xFFB5D6D8),
                            fontSize = 18.sp,
                            textAlign = TextAlign.Center,
                        )
                    }
                    if (data.isTaxiMode) {
                        Spacer(Modifier.height(20.dp))
                        Text(
                            "دربست تا اینجا چقدر می‌شه؟",
                            color = Color(0xFFF4C95D),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Button(
                        onClick = { onSpeak(data.mainText, data.lang) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF14B8A6),
                            contentColor = Color(0xFF042628),
                        ),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Icon(Icons.Rounded.VolumeUp, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("اسمع بصوت عالي", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { flipped = !flipped },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Icon(Icons.Rounded.ScreenRotation, contentDescription = null, tint = Color.White)
                        Spacer(Modifier.width(6.dp))
                        Text("اقلب 180°", color = Color.White)
                    }
                }
            }
        }
    }
}
