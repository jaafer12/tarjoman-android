package com.jaafersabah.tarjomaniran

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.LocalTaxi
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SystemUpdateAlt
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.jaafersabah.tarjomaniran.model.Lang
import com.jaafersabah.tarjomaniran.model.OfflinePackState
import com.jaafersabah.tarjomaniran.model.UpdateState
import com.jaafersabah.tarjomaniran.ui.components.CurrencyConverterSheet
import com.jaafersabah.tarjomaniran.ui.components.FullscreenCardDialog
import com.jaafersabah.tarjomaniran.ui.components.GitHubUpdateDialog
import com.jaafersabah.tarjomaniran.ui.components.SettingsSheet
import com.jaafersabah.tarjomaniran.ui.components.WhatsNewSheet
import com.jaafersabah.tarjomaniran.ui.screens.AiAndHistoryScreen
import com.jaafersabah.tarjomaniran.ui.screens.ConversationScreen
import com.jaafersabah.tarjomaniran.ui.screens.PhrasesScreen
import com.jaafersabah.tarjomaniran.ui.screens.TaxiScreen
import com.jaafersabah.tarjomaniran.ui.screens.TranslateScreen
import com.jaafersabah.tarjomaniran.ui.theme.TarjomanTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settings by viewModel.settings.collectAsState()
            TarjomanTheme(
                themeMode = settings.themeMode,
                fontScale = settings.fontScale,
            ) {
                TarjomanMainApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun TarjomanMainApp(viewModel: MainViewModel) {
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsState()
    val srcLang by viewModel.srcLang.collectAsState()
    val engineMode by viewModel.engineMode.collectAsState()
    val inputText by viewModel.inputText.collectAsState()
    val currentResult by viewModel.currentResult.collectAsState()
    val isTranslating by viewModel.isTranslating.collectAsState()
    val isListening by viewModel.isListening.collectAsState()
    val listeningOwner by viewModel.listeningOwner.collectAsState()
    val isSpeaking by viewModel.isSpeaking.collectAsState()
    val toastMsg by viewModel.toastMessage.collectAsState()
    val offlineState by viewModel.offlineState.collectAsState()
    val updateState by viewModel.updateState.collectAsState()
    val changelog by viewModel.changelog.collectAsState()
    val showWhatsNew by viewModel.showWhatsNewDialog.collectAsState()
    val showUpdateDlg by viewModel.showUpdateDialog.collectAsState()
    val showSettings by viewModel.showSettingsDialog.collectAsState()
    val showCurrency by viewModel.showCurrencySheet.collectAsState()
    val fullscreenData by viewModel.fullscreenData.collectAsState()

    val convArOrig by viewModel.convArOrig.collectAsState()
    val convFaTrans by viewModel.convFaTrans.collectAsState()
    val convFaPron by viewModel.convFaPron.collectAsState()
    val convFaOrig by viewModel.convFaOrig.collectAsState()
    val convArTrans by viewModel.convArTrans.collectAsState()
    val convTaarof by viewModel.convTaarof.collectAsState()
    val handsFreeMode by viewModel.handsFreeMode.collectAsState()

    val taxiCards by viewModel.taxiCards.collectAsState()
    val history by viewModel.history.collectAsState()
    val aiMessages by viewModel.aiMessages.collectAsState()
    val isAiThinking by viewModel.isAiThinking.collectAsState()

    var currentTab by rememberSaveable { mutableIntStateOf(0) }
    val snackbarHostState = remember { SnackbarHostState() }

    // Pending mic invocation after permission grant
    var pendingMicRequest by remember { mutableStateOf<Pair<String, Lang>?>(null) }
    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            pendingMicRequest?.let { (owner, lang) -> viewModel.toggleMic(owner, lang) }
        } else {
            viewModel.showToast("يرجى السماح بصلاحية المايكروفون للترجمة الصوتية الفورية")
        }
        pendingMicRequest = null
    }

    fun requestOrStartMic(owner: String, lang: Lang) {
        val hasPerm = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO,
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPerm) {
            viewModel.toggleMic(owner, lang)
        } else {
            pendingMicRequest = owner to lang
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    LaunchedEffect(toastMsg) {
        val msg = toastMsg ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.consumeToast()
    }

    val hasAvailableUpdate = updateState is UpdateState.Available || updateState is UpdateState.ReadyToInstall

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            LuxuryTopBar(
                versionName = BuildConfig.VERSION_NAME,
                offlineState = offlineState,
                hasUpdate = hasAvailableUpdate,
                onVersionClick = { viewModel.openWhatsNew() },
                onOfflineClick = {
                    if (offlineState == OfflinePackState.READY) {
                        viewModel.showToast("قاموس Google أوفلاين جاهز ويعمل بدون إنترنت ✅")
                    } else {
                        viewModel.downloadOfflinePack()
                    }
                },
                onCurrencyClick = { viewModel.openCurrency() },
                onUpdateClick = { viewModel.openUpdateDialog() },
                onSettingsClick = { viewModel.openSettings() },
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
            ) {
                NavigationBarItem(
                    selected = currentTab == 0,
                    onClick = { currentTab = 0 },
                    icon = { Icon(Icons.Rounded.Translate, contentDescription = null) },
                    label = { Text("ترجمة") },
                )
                NavigationBarItem(
                    selected = currentTab == 1,
                    onClick = { currentTab = 1 },
                    icon = { Icon(Icons.Rounded.Forum, contentDescription = null) },
                    label = { Text("محادثة") },
                )
                NavigationBarItem(
                    selected = currentTab == 2,
                    onClick = { currentTab = 2 },
                    icon = { Icon(Icons.Rounded.LocalTaxi, contentDescription = null) },
                    label = { Text("تكسي وفندقي") },
                )
                NavigationBarItem(
                    selected = currentTab == 3,
                    onClick = { currentTab = 3 },
                    icon = { Icon(Icons.Rounded.MenuBook, contentDescription = null) },
                    label = { Text("عبارات") },
                )
                NavigationBarItem(
                    selected = currentTab == 4,
                    onClick = { currentTab = 4 },
                    icon = { Icon(Icons.Rounded.AutoAwesome, contentDescription = null) },
                    label = { Text("ذكاء وسجل") },
                )
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when (currentTab) {
                0 -> TranslateScreen(
                    srcLang = srcLang,
                    engineMode = engineMode,
                    inputText = inputText,
                    result = currentResult,
                    isTranslating = isTranslating,
                    isListening = isListening && listeningOwner == "main",
                    isSpeaking = isSpeaking,
                    settings = settings,
                    onInputChange = viewModel::onInputChanged,
                    onClearInput = viewModel::clearInput,
                    onSwapLang = viewModel::swapLanguages,
                    onSelectEngine = viewModel::setEngineMode,
                    onTranslateNow = { forceAi -> viewModel.translateNow(forceAi = forceAi) },
                    onMicClick = { requestOrStartMic("main", srcLang) },
                    onSpeak = viewModel::speakText,
                    onFullscreen = { main, sub, pron, lang ->
                        viewModel.openFullscreen(main, sub, pron, lang, isTaxiMode = false)
                    },
                    onSaveFavorite = viewModel::toggleFavoriteCurrent,
                    onQuickPhrase = viewModel::selectQuickPhrase,
                    onCopyToast = viewModel::showToast,
                )

                1 -> ConversationScreen(
                    convArOrig = convArOrig,
                    convFaTrans = convFaTrans,
                    convFaPron = convFaPron,
                    convFaOrig = convFaOrig,
                    convArTrans = convArTrans,
                    convTaarof = convTaarof,
                    isListening = isListening,
                    listeningOwner = listeningOwner,
                    handsFreeMode = handsFreeMode,
                    onToggleHandsFree = viewModel::toggleHandsFreeMode,
                    onMicToggle = { owner, lang -> requestOrStartMic(owner, lang) },
                    onSendTyped = viewModel::sendConversationText,
                    onSpeak = viewModel::speakText,
                )

                2 -> TaxiScreen(
                    cards = taxiCards,
                    onShowDriverFullscreen = { card ->
                        viewModel.openFullscreen(
                            mainText = card.addressFa,
                            subText = buildString {
                                append(card.titleAr)
                                if (card.phoneOrRoom.isNotBlank()) append(" • 📞 ${card.phoneOrRoom}")
                            },
                            pronText = card.pronAr,
                            lang = Lang.FA,
                            isTaxiMode = true,
                        )
                    },
                    onSpeakFa = { text -> viewModel.speakText(text, Lang.FA) },
                    onSaveCard = viewModel::saveTaxiCard,
                    onDeleteCard = viewModel::deleteTaxiCard,
                    onAutoTranslateToFa = viewModel::translateHotelAddressToFa,
                )

                3 -> PhrasesScreen(
                    onSpeakFa = { text -> viewModel.speakText(text, Lang.FA) },
                    onShowFullscreen = { item ->
                        viewModel.openFullscreen(
                            mainText = item.fa,
                            subText = item.ar,
                            pronText = item.pronAr,
                            lang = Lang.FA,
                        )
                    },
                )

                4 -> AiAndHistoryScreen(
                    aiMessages = aiMessages,
                    isAiThinking = isAiThinking,
                    history = history,
                    onAskAi = viewModel::askAiAssistant,
                    onClearAi = viewModel::clearAiChat,
                    onSpeak = viewModel::speakText,
                    onSelectHistory = { entry ->
                        viewModel.loadHistoryEntry(entry)
                        currentTab = 0
                    },
                    onToggleFavHistory = viewModel::toggleFavoriteHistory,
                    onClearHistory = viewModel::clearHistory,
                )
            }
        }
    }

    if (showWhatsNew) {
        WhatsNewSheet(
            versions = changelog,
            onDismiss = viewModel::dismissWhatsNew,
        )
    }

    if (showUpdateDlg) {
        GitHubUpdateDialog(
            updateState = updateState,
            onStartDownload = viewModel::startUpdateDownloadAndInstall,
            onInstallReady = viewModel::installDownloadedUpdate,
            onDismiss = viewModel::dismissUpdateDialog,
        )
    }

    if (showSettings) {
        SettingsSheet(
            settings = settings,
            offlineState = offlineState,
            updateState = updateState,
            onUpdateSettings = viewModel::updateSettings,
            onDownloadOffline = viewModel::downloadOfflinePack,
            onCheckUpdate = { viewModel.checkForUpdates(manual = true) },
            onOpenWhatsNew = {
                viewModel.closeSettings()
                viewModel.openWhatsNew()
            },
            onDismiss = viewModel::closeSettings,
        )
    }

    if (showCurrency) {
        CurrencyConverterSheet(
            settings = settings,
            onUpdateRates = { toman, iqd ->
                viewModel.updateSettings { it.copy(tomanPerUsd = toman, iqdPerUsd = iqd) }
            },
            onSpeakPersianAmount = { text -> viewModel.speakText(text, Lang.FA) },
            onDismiss = viewModel::closeCurrency,
        )
    }

    fullscreenData?.let { data ->
        FullscreenCardDialog(
            data = data,
            onSpeak = viewModel::speakText,
            onDismiss = viewModel::closeFullscreen,
        )
    }
}

@Composable
private fun LuxuryTopBar(
    versionName: String,
    offlineState: OfflinePackState,
    hasUpdate: Boolean,
    onVersionClick: () -> Unit,
    onOfflineClick: () -> Unit,
    onCurrencyClick: () -> Unit,
    onUpdateClick: () -> Unit,
    onSettingsClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF0E9499), Color(0xFF073B3E))
                        )
                    )
                    .border(1.dp, Color(0xFFF4C95D).copy(alpha = 0.7f), RoundedCornerShape(13.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Text("ت", color = Color(0xFFF4C95D), fontWeight = FontWeight.ExtraBold, fontSize = 21.sp)
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    "ترجمان إيران برو",
                    style = MaterialTheme.typography.titleMedium,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondaryContainer)
                            .clickable(onClick = onVersionClick)
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                    ) {
                        Text(
                            "v$versionName · ما الجديد",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable(onClick = onOfflineClick)
                            .padding(horizontal = 7.dp, vertical = 2.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                if (offlineState == OfflinePackState.READY) Icons.Rounded.CloudDone else Icons.Rounded.CloudDownload,
                                contentDescription = null,
                                tint = if (offlineState == OfflinePackState.READY) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(13.dp),
                            )
                            Spacer(Modifier.width(3.dp))
                            Text(
                                when (offlineState) {
                                    OfflinePackState.READY -> "أوفلاين"
                                    OfflinePackState.DOWNLOADING -> "يحمّل..."
                                    else -> "تحميل أوفلاين"
                                },
                                fontSize = 10.sp,
                            )
                        }
                    }
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onCurrencyClick) {
                Icon(
                    Icons.Rounded.CurrencyExchange,
                    contentDescription = "حاسبة التومان",
                    tint = MaterialTheme.colorScheme.secondary,
                )
            }

            Box {
                IconButton(onClick = onUpdateClick) {
                    Icon(
                        Icons.Rounded.SystemUpdateAlt,
                        contentDescription = "تحديث من GitHub",
                        tint = if (hasUpdate) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface,
                    )
                }
                if (hasUpdate) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = (-6).dp, y = 6.dp)
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFF5252)),
                    )
                }
            }

            IconButton(onClick = onSettingsClick) {
                Icon(Icons.Rounded.Settings, contentDescription = "الإعدادات")
            }
        }
    }
}
