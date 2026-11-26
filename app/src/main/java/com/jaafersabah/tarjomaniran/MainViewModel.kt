package com.jaafersabah.tarjomaniran

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.jaafersabah.tarjomaniran.data.AppPreferencesRepository
import com.jaafersabah.tarjomaniran.data.IranKnowledgeBase
import com.jaafersabah.tarjomaniran.engine.OfflineMlKitEngine
import com.jaafersabah.tarjomaniran.engine.TranslationEngine
import com.jaafersabah.tarjomaniran.model.AiChatMessage
import com.jaafersabah.tarjomaniran.model.AppSettings
import com.jaafersabah.tarjomaniran.model.ChangelogVersion
import com.jaafersabah.tarjomaniran.model.EngineMode
import com.jaafersabah.tarjomaniran.model.HistoryEntry
import com.jaafersabah.tarjomaniran.model.Lang
import com.jaafersabah.tarjomaniran.model.OfflinePackState
import com.jaafersabah.tarjomaniran.model.ReleaseInfo
import com.jaafersabah.tarjomaniran.model.TaarofTip
import com.jaafersabah.tarjomaniran.model.TaxiCard
import com.jaafersabah.tarjomaniran.model.TranslationResult
import com.jaafersabah.tarjomaniran.model.UpdateState
import com.jaafersabah.tarjomaniran.speech.SpeechManager
import com.jaafersabah.tarjomaniran.update.GitHubUpdater
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID

data class FullscreenDisplayData(
    val mainText: String,
    val subText: String,
    val pronText: String = "",
    val lang: Lang = Lang.FA,
    val isTaxiMode: Boolean = false,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = AppPreferencesRepository(application)
    private val offlineMlKit = OfflineMlKitEngine()
    private val translationEngine = TranslationEngine(offlineMlKit)
    private val speechManager = SpeechManager(application, viewModelScope)
    private val updater = GitHubUpdater(application)

    val settings: StateFlow<AppSettings> = repo.settingsFlow.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        AppSettings(),
    )

    val history: StateFlow<List<HistoryEntry>> = repo.historyFlow.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        emptyList(),
    )

    val taxiCards: StateFlow<List<TaxiCard>> = repo.taxiCardsFlow.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        IranKnowledgeBase.DEFAULT_TAXI_CARDS,
    )

    val aiMessages: StateFlow<List<AiChatMessage>> = repo.aiChatFlow.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        emptyList(),
    )

    private val _srcLang = MutableStateFlow(Lang.AR)
    val srcLang: StateFlow<Lang> = _srcLang.asStateFlow()

    private val _engineMode = MutableStateFlow(EngineMode.FAST_GOOGLE)
    val engineMode: StateFlow<EngineMode> = _engineMode.asStateFlow()

    private val _inputText = MutableStateFlow("")
    val inputText: StateFlow<String> = _inputText.asStateFlow()

    private val _currentResult = MutableStateFlow<TranslationResult?>(null)
    val currentResult: StateFlow<TranslationResult?> = _currentResult.asStateFlow()

    private val _isTranslating = MutableStateFlow(false)
    val isTranslating: StateFlow<Boolean> = _isTranslating.asStateFlow()

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _listeningOwner = MutableStateFlow("")
    val listeningOwner: StateFlow<String> = _listeningOwner.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _offlineState = MutableStateFlow(OfflinePackState.NOT_DOWNLOADED)
    val offlineState: StateFlow<OfflinePackState> = _offlineState.asStateFlow()

    private val _updateState = MutableStateFlow<UpdateState>(UpdateState.Idle)
    val updateState: StateFlow<UpdateState> = _updateState.asStateFlow()

    private val _changelog = MutableStateFlow<List<ChangelogVersion>>(emptyList())
    val changelog: StateFlow<List<ChangelogVersion>> = _changelog.asStateFlow()

    private val _showWhatsNewDialog = MutableStateFlow(false)
    val showWhatsNewDialog: StateFlow<Boolean> = _showWhatsNewDialog.asStateFlow()

    private val _showUpdateDialog = MutableStateFlow(false)
    val showUpdateDialog: StateFlow<Boolean> = _showUpdateDialog.asStateFlow()

    private val _showSettingsDialog = MutableStateFlow(false)
    val showSettingsDialog: StateFlow<Boolean> = _showSettingsDialog.asStateFlow()

    private val _showCurrencySheet = MutableStateFlow(false)
    val showCurrencySheet: StateFlow<Boolean> = _showCurrencySheet.asStateFlow()

    private val _fullscreenData = MutableStateFlow<FullscreenDisplayData?>(null)
    val fullscreenData: StateFlow<FullscreenDisplayData?> = _fullscreenData.asStateFlow()

    // Face-to-Face Conversation state
    private val _convArOrig = MutableStateFlow("")
    val convArOrig: StateFlow<String> = _convArOrig.asStateFlow()
    private val _convFaTrans = MutableStateFlow("سلام! برای صحبت دکمه میکروفون را بزنید")
    val convFaTrans: StateFlow<String> = _convFaTrans.asStateFlow()
    private val _convFaPron = MutableStateFlow("سَلام! بَرايِ صُحبَت دُكمِه ميكروفون را بِزَنيد")
    val convFaPron: StateFlow<String> = _convFaPron.asStateFlow()

    private val _convFaOrig = MutableStateFlow("")
    val convFaOrig: StateFlow<String> = _convFaOrig.asStateFlow()
    private val _convArTrans = MutableStateFlow("اضغط المايك واحچي — الترجمة تنعرض للطرف الإيراني مقلوبة وتنقرى بصوت واضح")
    val convArTrans: StateFlow<String> = _convArTrans.asStateFlow()
    private val _convTaarof = MutableStateFlow<TaarofTip?>(null)
    val convTaarof: StateFlow<TaarofTip?> = _convTaarof.asStateFlow()

    private val _handsFreeMode = MutableStateFlow(false)
    val handsFreeMode: StateFlow<Boolean> = _handsFreeMode.asStateFlow()

    fun toggleHandsFreeMode() {
        val next = !_handsFreeMode.value
        _handsFreeMode.value = next
        if (!next) {
            speechManager.stopListening()
            _isListening.value = false
            _listeningOwner.value = ""
        } else {
            showToast("تم تفعيل وضع المترجم الصوتي التلقائي المستمر (يتبادل المايك بينك وبين الإيراني تلقائياً!) 🎙️")
        }
    }

    private val _isAiThinking = MutableStateFlow(false)
    val isAiThinking: StateFlow<Boolean> = _isAiThinking.asStateFlow()

    private var liveDebounceJob: Job? = null
    private var translateJob: Job? = null
    private var downloadedApkFile: File? = null

    init {
        _changelog.value = updater.loadBundledChangelog()
        viewModelScope.launch {
            val savedMemo = repo.loadMemoCache()
            translationEngine.seedCache(savedMemo)

            // Check offline ML Kit pack status
            val ready = offlineMlKit.areBothModelsDownloaded()
            _offlineState.value = if (ready) OfflinePackState.READY else OfflinePackState.NOT_DOWNLOADED

            // Show "ما الجديد" automatically on first open of a new version!
            val currentSettings = repo.settingsFlow.first()
            if (currentSettings.lastSeenVersion.isNotBlank() &&
                currentSettings.lastSeenVersion != BuildConfig.VERSION_NAME
            ) {
                _showWhatsNewDialog.value = true
                repo.markVersionSeen(BuildConfig.VERSION_NAME)
            } else if (currentSettings.lastSeenVersion.isBlank()) {
                repo.markVersionSeen(BuildConfig.VERSION_NAME)
            }

            // Auto-check GitHub Releases silently in background on launch
            checkForUpdates(manual = false)
        }
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    fun consumeToast() {
        _toastMessage.value = null
    }

    fun swapLanguages() {
        val prevResult = _currentResult.value
        _srcLang.value = _srcLang.value.opposite()
        if (prevResult != null && prevResult.translatedText.isNotBlank()) {
            _inputText.value = prevResult.translatedText
            translateNow(forceAi = false, saveToHistory = false)
        } else if (_inputText.value.isNotBlank()) {
            translateNow(forceAi = false, saveToHistory = false)
        }
    }

    fun setEngineMode(mode: EngineMode) {
        _engineMode.value = mode
        if (mode == EngineMode.OFFLINE_ONLY && _offlineState.value != OfflinePackState.READY) {
            showToast("جاري تحميل حزمة الأوفلاين (عربي ⇄ فارسي) لأول مرة...")
            downloadOfflinePack()
        }
        if (_inputText.value.isNotBlank()) {
            translateNow(forceAi = mode == EngineMode.SMART_AI, saveToHistory = false)
        }
    }

    fun onInputChanged(newText: String) {
        _inputText.value = newText
        if (newText.isBlank()) {
            liveDebounceJob?.cancel()
            _currentResult.value = null
            _isTranslating.value = false
            return
        }

        // Smart script auto-detection
        val detected = IranKnowledgeBase.detectLang(newText, _srcLang.value)
        if (detected != _srcLang.value) {
            _srcLang.value = detected
        }

        if (settings.value.liveTranslateWhileTyping) {
            liveDebounceJob?.cancel()
            val delayMs = if (_engineMode.value == EngineMode.SMART_AI) 550L else 200L
            liveDebounceJob = viewModelScope.launch {
                delay(delayMs)
                translateNow(forceAi = false, saveToHistory = false)
            }
        }
    }

    fun clearInput() {
        liveDebounceJob?.cancel()
        translateJob?.cancel()
        _inputText.value = ""
        _currentResult.value = null
        _isTranslating.value = false
    }

    fun selectQuickPhrase(phrase: String) {
        _srcLang.value = IranKnowledgeBase.detectLang(phrase, Lang.AR)
        _inputText.value = phrase
        translateNow(forceAi = false, saveToHistory = true, autoSpeakOverride = false)
    }

    fun translateNow(
        forceAi: Boolean = false,
        saveToHistory: Boolean = true,
        autoSpeakOverride: Boolean = false,
    ) {
        val text = _inputText.value.trim()
        if (text.isEmpty()) return

        liveDebounceJob?.cancel()
        translateJob?.cancel()
        translateJob = viewModelScope.launch {
            _isTranslating.value = true
            val from = IranKnowledgeBase.detectLang(text, _srcLang.value)
            if (from != _srcLang.value) _srcLang.value = from
            val to = from.opposite()

            runCatching {
                translationEngine.translate(
                    rawText = text,
                    from = from,
                    to = to,
                    mode = _engineMode.value,
                    settings = settings.value,
                    forceAi = forceAi,
                )
            }.onSuccess { res ->
                _currentResult.value = res
                _isTranslating.value = false
                repo.saveMemoCache(translationEngine.snapshotCache())
                if (saveToHistory && res.translatedText.isNotBlank()) {
                    recordHistory(res)
                }
                if (autoSpeakOverride && settings.value.autoSpeak && res.translatedText.isNotBlank()) {
                    speakText(res.translatedText, to)
                }
            }.onFailure { err ->
                _isTranslating.value = false
                showToast("تعذرت الترجمة حالياً — حمّل حزمة الأوفلاين للعمل بدون إنترنت (${err.message?.take(35) ?: ""})")
            }
        }
    }

    private suspend fun recordHistory(res: TranslationResult) {
        val currentList = history.value.toMutableList()
        val existingIdx = currentList.indexOfFirst {
            it.sourceText == res.sourceText && it.fromLang == res.fromLang
        }
        val fav = if (existingIdx >= 0) currentList[existingIdx].isFavorite else false
        if (existingIdx >= 0) currentList.removeAt(existingIdx)

        val entry = HistoryEntry(
            id = UUID.randomUUID().toString(),
            sourceText = res.sourceText,
            translatedText = res.translatedText,
            fromLang = res.fromLang,
            toLang = res.toLang,
            arabicPronunciation = res.arabicPronunciation,
            engineBadge = res.engineBadge,
            culturalNote = res.culturalNote,
            isFavorite = fav,
        )
        currentList.add(0, entry)
        repo.saveHistory(currentList)
    }

    fun toggleFavoriteCurrent() {
        val res = _currentResult.value ?: return
        viewModelScope.launch {
            val list = history.value.toMutableList()
            val idx = list.indexOfFirst { it.sourceText == res.sourceText && it.fromLang == res.fromLang }
            if (idx >= 0) {
                val updated = list[idx].copy(isFavorite = !list[idx].isFavorite)
                list[idx] = updated
                repo.saveHistory(list)
                showToast(if (updated.isFavorite) "تم الحفظ في المفضلة ⭐" else "أزيل من المفضلة")
            } else {
                val entry = HistoryEntry(
                    id = UUID.randomUUID().toString(),
                    sourceText = res.sourceText,
                    translatedText = res.translatedText,
                    fromLang = res.fromLang,
                    toLang = res.toLang,
                    arabicPronunciation = res.arabicPronunciation,
                    engineBadge = res.engineBadge,
                    culturalNote = res.culturalNote,
                    isFavorite = true,
                )
                list.add(0, entry)
                repo.saveHistory(list)
                showToast("تم الحفظ في المفضلة ⭐")
            }
        }
    }

    fun toggleFavoriteHistory(id: String) {
        viewModelScope.launch {
            val updated = history.value.map {
                if (it.id == id) it.copy(isFavorite = !it.isFavorite) else it
            }
            repo.saveHistory(updated)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            val favsOnly = history.value.filter { it.isFavorite }
            repo.saveHistory(favsOnly)
            showToast("تم مسح السجل مع الإبقاء على المحفوظات المفضلة")
        }
    }

    fun loadHistoryEntry(entry: HistoryEntry) {
        _srcLang.value = if (entry.fromLang == "fa") Lang.FA else Lang.AR
        _inputText.value = entry.sourceText
        _currentResult.value = TranslationResult(
            sourceText = entry.sourceText,
            translatedText = entry.translatedText,
            fromLang = entry.fromLang,
            toLang = entry.toLang,
            arabicPronunciation = entry.arabicPronunciation,
            engineBadge = entry.engineBadge,
            culturalNote = entry.culturalNote,
            taarofTip = IranKnowledgeBase.detectTaarof(entry.sourceText, entry.translatedText),
        )
    }

    fun toggleMic(owner: String, lang: Lang) {
        if (_isListening.value) {
            val sameOwner = _listeningOwner.value == owner
            speechManager.stopListening()
            _isListening.value = false
            _listeningOwner.value = ""
            if (sameOwner) return
        }

        _listeningOwner.value = owner
        speechManager.startListening(
            lang = lang,
            onPartial = { partial ->
                when (owner) {
                    "main" -> {
                        _srcLang.value = lang
                        _inputText.value = partial
                        if (settings.value.liveTranslateWhileTyping) {
                            onInputChanged(partial)
                        }
                    }
                    "conv_ar" -> _convArOrig.value = partial
                    "conv_fa" -> _convFaOrig.value = partial
                }
            },
            onFinal = { finalSpeech ->
                _isListening.value = false
                _listeningOwner.value = ""
                when (owner) {
                    "main" -> {
                        _srcLang.value = lang
                        _inputText.value = finalSpeech
                        translateNow(forceAi = false, saveToHistory = true, autoSpeakOverride = true)
                    }
                    "conv_ar" -> sendConversationText(finalSpeech, Lang.AR)
                    "conv_fa" -> sendConversationText(finalSpeech, Lang.FA)
                }
            },
            onListeningChanged = { active ->
                _isListening.value = active
                if (!active) _listeningOwner.value = ""
            },
            onErrorMsg = { msg -> showToast(msg) },
        )
    }

    fun sendConversationText(text: String, speakerLang: Lang) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            val target = speakerLang.opposite()
            if (speakerLang == Lang.AR) {
                _convArOrig.value = clean
                _convFaTrans.value = "در حال ترجمه..."
            } else {
                _convFaOrig.value = clean
                _convArTrans.value = "جاري الترجمة..."
            }
            runCatching {
                translationEngine.translate(
                    rawText = clean,
                    from = speakerLang,
                    to = target,
                    mode = _engineMode.value,
                    settings = settings.value,
                )
            }.onSuccess { res ->
                if (speakerLang == Lang.AR) {
                    _convFaTrans.value = res.translatedText
                    _convFaPron.value = res.arabicPronunciation
                    _convTaarof.value = res.taarofTip
                    if (settings.value.autoSpeak) {
                        speechManager.speak(
                            text = res.translatedText,
                            lang = Lang.FA,
                            onSpeakingChanged = { _isSpeaking.value = it },
                            onFinished = {
                                if (_handsFreeMode.value) {
                                    viewModelScope.launch {
                                        delay(350)
                                        if (_handsFreeMode.value) toggleMic("conv_fa", Lang.FA)
                                    }
                                }
                            },
                        )
                    }
                } else {
                    _convArTrans.value = res.translatedText
                    _convTaarof.value = res.taarofTip ?: IranKnowledgeBase.detectTaarof(clean, res.translatedText)
                    if (settings.value.autoSpeak) {
                        speechManager.speak(
                            text = res.translatedText,
                            lang = Lang.AR,
                            onSpeakingChanged = { _isSpeaking.value = it },
                            onFinished = {
                                if (_handsFreeMode.value) {
                                    viewModelScope.launch {
                                        delay(350)
                                        if (_handsFreeMode.value) toggleMic("conv_ar", Lang.AR)
                                    }
                                }
                            },
                        )
                    }
                }
                recordHistory(res)
            }.onFailure {
                showToast("تعذرت ترجمة المحادثة — تأكد من الإنترنت أو حزمة الأوفلاين")
            }
        }
    }

    fun speakText(text: String, lang: Lang) {
        speechManager.speak(
            text = text,
            lang = lang,
            onSpeakingChanged = { active -> _isSpeaking.value = active },
        )
    }

    fun stopAudio() {
        speechManager.stopSpeaking()
        _isSpeaking.value = false
    }

    fun downloadOfflinePack() {
        if (_offlineState.value == OfflinePackState.DOWNLOADING) return
        viewModelScope.launch {
            _offlineState.value = OfflinePackState.DOWNLOADING
            runCatching {
                offlineMlKit.downloadBothModels()
            }.onSuccess {
                _offlineState.value = OfflinePackState.READY
                showToast("تم تحميل قاموس Google أوفلاين (عربي ⇄ فارسي) بنجاح! يعمل الآن بدون نت ✅")
            }.onFailure { err ->
                _offlineState.value = OfflinePackState.ERROR
                showToast("تعذر تحميل حزمة الأوفلاين: تأكد من الاتصال بالإنترنت (${err.message?.take(30) ?: ""})")
            }
        }
    }

    fun checkForUpdates(manual: Boolean) {
        viewModelScope.launch {
            if (manual) _updateState.value = UpdateState.Checking
            runCatching {
                updater.checkGitHubReleases()
            }.onSuccess { res ->
                if (res.mergedChangelog.isNotEmpty()) {
                    _changelog.value = res.mergedChangelog
                }
                if (res.isNewerAvailable && res.latestRelease != null) {
                    _updateState.value = UpdateState.Available(res.latestRelease)
                    if (manual) {
                        _showUpdateDialog.value = true
                    }
                } else {
                    _updateState.value = UpdateState.UpToDate(BuildConfig.VERSION_NAME)
                    if (manual) {
                        showToast("أنت على أحدث إصدار (v${BuildConfig.VERSION_NAME}) ✅")
                    }
                }
            }.onFailure { err ->
                _updateState.value = UpdateState.Error(err.message ?: "خطأ بالشبكة")
                if (manual) {
                    showToast("تعذر التحقق من GitHub: ${err.message?.take(45) ?: "تحقق من الإنترنت"}")
                }
            }
        }
    }

    fun openUpdateDialog() {
        val st = _updateState.value
        if (st is UpdateState.Available || st is UpdateState.Downloading || st is UpdateState.ReadyToInstall) {
            _showUpdateDialog.value = true
        } else {
            checkForUpdates(manual = true)
        }
    }

    fun dismissUpdateDialog() {
        _showUpdateDialog.value = false
    }

    fun startUpdateDownloadAndInstall(release: ReleaseInfo) {
        viewModelScope.launch {
            _showUpdateDialog.value = true
            _updateState.value = UpdateState.Downloading(release, 0)
            runCatching {
                updater.downloadReleaseApk(release) { pct ->
                    _updateState.value = UpdateState.Downloading(release, pct)
                }
            }.onSuccess { apkFile ->
                downloadedApkFile = apkFile
                _updateState.value = UpdateState.ReadyToInstall(release)
                val launched = updater.installApk(apkFile)
                if (!launched) {
                    showToast("فعّل السماح بتثبيت التحديث ثم اضغط «تثبيت الآن»")
                }
            }.onFailure { err ->
                _updateState.value = UpdateState.Error(err.message ?: "فشل التحميل")
                showToast("فشل تحميل التحديث: ${err.message}")
            }
        }
    }

    fun installDownloadedUpdate() {
        val file = downloadedApkFile ?: return
        val launched = updater.installApk(file)
        if (!launched) {
            showToast("يرجى منح صلاحية تثبيت الحزم لهذا التطبيق أولاً")
        }
    }

    fun openWhatsNew() {
        _showWhatsNewDialog.value = true
    }

    fun dismissWhatsNew() {
        _showWhatsNewDialog.value = false
    }

    fun openSettings() {
        _showSettingsDialog.value = true
    }

    fun closeSettings() {
        _showSettingsDialog.value = false
    }

    fun updateSettings(transform: (AppSettings) -> AppSettings) {
        viewModelScope.launch {
            repo.updateSettings(transform)
        }
    }

    fun openCurrency() {
        _showCurrencySheet.value = true
    }

    fun closeCurrency() {
        _showCurrencySheet.value = false
    }

    fun openFullscreen(
        mainText: String,
        subText: String,
        pronText: String = "",
        lang: Lang = Lang.FA,
        isTaxiMode: Boolean = false,
    ) {
        _fullscreenData.value = FullscreenDisplayData(mainText, subText, pronText, lang, isTaxiMode)
    }

    fun closeFullscreen() {
        _fullscreenData.value = null
    }

    fun saveTaxiCard(card: TaxiCard) {
        viewModelScope.launch {
            val current = taxiCards.value.toMutableList()
            val idx = current.indexOfFirst { it.id == card.id }
            if (idx >= 0) {
                current[idx] = card
            } else {
                current.add(1.coerceAtMost(current.size), card)
            }
            repo.saveTaxiCards(current)
            showToast("تم حفظ البطاقة بنجاح ✅")
        }
    }

    fun deleteTaxiCard(id: String) {
        viewModelScope.launch {
            val updated = taxiCards.value.filterNot { it.id == id && !it.isCustomHotel }
            repo.saveTaxiCards(updated)
        }
    }

    fun translateHotelAddressToFa(arabicInput: String, onResult: (String, String) -> Unit) {
        if (arabicInput.isBlank()) return
        viewModelScope.launch {
            runCatching {
                translationEngine.translate(
                    rawText = arabicInput,
                    from = Lang.AR,
                    to = Lang.FA,
                    mode = EngineMode.FAST_GOOGLE,
                    settings = settings.value,
                )
            }.onSuccess { res ->
                onResult(res.translatedText, res.arabicPronunciation)
            }.onFailure {
                showToast("تعذرت الترجمة التلقائية للعنوان")
            }
        }
    }

    fun askAiAssistant(question: String) {
        val q = question.trim()
        if (q.isEmpty() || _isAiThinking.value) return
        viewModelScope.launch {
            val userMsg = AiChatMessage(
                id = UUID.randomUUID().toString(),
                isUser = true,
                text = q,
            )
            val updatedWithUser = aiMessages.value + userMsg
            repo.saveAiChat(updatedWithUser)
            _isAiThinking.value = true

            runCatching {
                translationEngine.askTravelAssistant(q, settings.value)
            }.onSuccess { (answer, faPhrase, pronAr) ->
                val botMsg = AiChatMessage(
                    id = UUID.randomUUID().toString(),
                    isUser = false,
                    text = answer,
                    persianExtract = faPhrase,
                    pronAr = pronAr,
                )
                repo.saveAiChat(updatedWithUser + botMsg)
                _isAiThinking.value = false
            }.onFailure { err ->
                val botMsg = AiChatMessage(
                    id = UUID.randomUUID().toString(),
                    isUser = false,
                    text = "تعذر الاتصال بالذكاء الاصطناعي حالياً (${err.message?.take(40) ?: "تحقق من الشبكة أو المفتاح بالإعدادات"}).",
                )
                repo.saveAiChat(updatedWithUser + botMsg)
                _isAiThinking.value = false
            }
        }
    }

    fun clearAiChat() {
        viewModelScope.launch {
            repo.saveAiChat(emptyList())
        }
    }

    override fun onCleared() {
        super.onCleared()
        speechManager.release()
        offlineMlKit.close()
    }
}
