package com.jaafersabah.tarjomaniran.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.jaafersabah.tarjomaniran.model.AiChatMessage
import com.jaafersabah.tarjomaniran.model.AiProvider
import com.jaafersabah.tarjomaniran.model.AppSettings
import com.jaafersabah.tarjomaniran.model.HistoryEntry
import com.jaafersabah.tarjomaniran.model.TaxiCard
import com.jaafersabah.tarjomaniran.model.TranslationResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.dataStore by preferencesDataStore(name = "tarjoman_iran_prefs")

class AppPreferencesRepository(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private object Keys {
        val AUTO_SPEAK = booleanPreferencesKey("auto_speak")
        val LIVE_TYPING = booleanPreferencesKey("live_typing")
        val SHOW_PRON = booleanPreferencesKey("show_pron")
        val ENABLE_TAAROF = booleanPreferencesKey("enable_taarof")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val AI_PROVIDER = stringPreferencesKey("ai_provider")
        val GEMINI_KEY = stringPreferencesKey("gemini_api_key")
        val GROQ_KEY = stringPreferencesKey("groq_api_key")
        val OPENAI_KEY = stringPreferencesKey("openai_api_key")
        val CUSTOM_AI_MODEL = stringPreferencesKey("custom_ai_model")
        val TOMAN_PER_USD = longPreferencesKey("toman_per_usd")
        val IQD_PER_USD = longPreferencesKey("iqd_per_usd")
        val LAST_SEEN_VERSION = stringPreferencesKey("last_seen_version")

        val HISTORY_JSON = stringPreferencesKey("history_json")
        val MEMO_JSON = stringPreferencesKey("memo_json")
        val TAXI_CARDS_JSON = stringPreferencesKey("taxi_cards_json")
        val AI_CHAT_JSON = stringPreferencesKey("ai_chat_json")
    }

    private fun prefsToSettings(prefs: androidx.datastore.preferences.core.Preferences): AppSettings =
        AppSettings(
            autoSpeak = prefs[Keys.AUTO_SPEAK] ?: true,
            liveTranslateWhileTyping = prefs[Keys.LIVE_TYPING] ?: true,
            showPronunciation = prefs[Keys.SHOW_PRON] ?: true,
            enableTaarofAlerts = prefs[Keys.ENABLE_TAAROF] ?: true,
            fontScale = prefs[Keys.FONT_SCALE] ?: 1.0f,
            themeMode = prefs[Keys.THEME_MODE] ?: "dark",
            aiProviderId = prefs[Keys.AI_PROVIDER] ?: AiProvider.FREE_BUILTIN.id,
            geminiApiKey = prefs[Keys.GEMINI_KEY] ?: "",
            groqApiKey = prefs[Keys.GROQ_KEY] ?: "",
            openAiApiKey = prefs[Keys.OPENAI_KEY] ?: "",
            customAiModel = prefs[Keys.CUSTOM_AI_MODEL] ?: "",
            tomanPerUsd = prefs[Keys.TOMAN_PER_USD] ?: 82000L,
            iqdPerUsd = prefs[Keys.IQD_PER_USD] ?: 1500L,
            lastSeenVersion = prefs[Keys.LAST_SEEN_VERSION] ?: "",
        )

    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map(::prefsToSettings)

    val historyFlow: Flow<List<HistoryEntry>> = context.dataStore.data.map { prefs ->
        val raw = prefs[Keys.HISTORY_JSON] ?: return@map emptyList()
        runCatching { json.decodeFromString<List<HistoryEntry>>(raw) }.getOrDefault(emptyList())
    }

    val taxiCardsFlow: Flow<List<TaxiCard>> = context.dataStore.data.map { prefs ->
        val raw = prefs[Keys.TAXI_CARDS_JSON]
        if (raw.isNullOrBlank()) {
            IranKnowledgeBase.DEFAULT_TAXI_CARDS
        } else {
            runCatching { json.decodeFromString<List<TaxiCard>>(raw) }
                .getOrDefault(IranKnowledgeBase.DEFAULT_TAXI_CARDS)
        }
    }

    val aiChatFlow: Flow<List<AiChatMessage>> = context.dataStore.data.map { prefs ->
        val raw = prefs[Keys.AI_CHAT_JSON]
        if (raw.isNullOrBlank()) {
            listOf(
                AiChatMessage(
                    id = "welcome",
                    isUser = false,
                    text = "هلا بيك خوية برحلتك لإيران! 🇮🇷✨\nاسألني أي شي باللهجة العراقية:\n• شلون أطلب أكلة معينة أو أشرح حالتي بالصيدلية؟\n• شنو معنى عبارة سمعتها من إيراني وشلون أرد عليه؟\n• شلون أحسب التومان والريال بجهاز الدفع؟",
                )
            )
        } else {
            runCatching { json.decodeFromString<List<AiChatMessage>>(raw) }.getOrDefault(emptyList())
        }
    }

    suspend fun loadMemoCache(): Map<String, TranslationResult> {
        val raw = context.dataStore.data.first()[Keys.MEMO_JSON] ?: return emptyMap()
        return runCatching { json.decodeFromString<Map<String, TranslationResult>>(raw) }.getOrDefault(emptyMap())
    }

    suspend fun saveMemoCache(cache: Map<String, TranslationResult>) {
        val trimmed = cache.entries.toList().takeLast(350).associate { it.key to it.value }
        context.dataStore.edit { prefs ->
            prefs[Keys.MEMO_JSON] = json.encodeToString(trimmed)
        }
    }

    suspend fun updateSettings(transform: (AppSettings) -> AppSettings) {
        context.dataStore.edit { prefs ->
            val current = prefsToSettings(prefs)
            val next = transform(current)
            prefs[Keys.AUTO_SPEAK] = next.autoSpeak
            prefs[Keys.LIVE_TYPING] = next.liveTranslateWhileTyping
            prefs[Keys.SHOW_PRON] = next.showPronunciation
            prefs[Keys.ENABLE_TAAROF] = next.enableTaarofAlerts
            prefs[Keys.FONT_SCALE] = next.fontScale
            prefs[Keys.THEME_MODE] = next.themeMode
            prefs[Keys.AI_PROVIDER] = next.aiProviderId
            prefs[Keys.GEMINI_KEY] = next.geminiApiKey
            prefs[Keys.GROQ_KEY] = next.groqApiKey
            prefs[Keys.OPENAI_KEY] = next.openAiApiKey
            prefs[Keys.CUSTOM_AI_MODEL] = next.customAiModel
            prefs[Keys.TOMAN_PER_USD] = next.tomanPerUsd
            prefs[Keys.IQD_PER_USD] = next.iqdPerUsd
            prefs[Keys.LAST_SEEN_VERSION] = next.lastSeenVersion
        }
    }

    suspend fun markVersionSeen(version: String) {
        context.dataStore.edit { it[Keys.LAST_SEEN_VERSION] = version }
    }

    suspend fun saveHistory(entries: List<HistoryEntry>) {
        context.dataStore.edit { prefs ->
            prefs[Keys.HISTORY_JSON] = json.encodeToString(entries.take(250))
        }
    }

    suspend fun saveTaxiCards(cards: List<TaxiCard>) {
        context.dataStore.edit { prefs ->
            prefs[Keys.TAXI_CARDS_JSON] = json.encodeToString(cards)
        }
    }

    suspend fun saveAiChat(messages: List<AiChatMessage>) {
        context.dataStore.edit { prefs ->
            prefs[Keys.AI_CHAT_JSON] = json.encodeToString(messages.takeLast(60))
        }
    }
}
