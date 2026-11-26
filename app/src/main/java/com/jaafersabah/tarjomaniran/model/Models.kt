package com.jaafersabah.tarjomaniran.model

import kotlinx.serialization.Serializable

enum class Lang(
    val code: String,
    val title: String,
    val shortTitle: String,
    val speechLocale: String,
    val ttsCode: String,
    val micPrompt: String,
) {
    AR(
        code = "ar",
        title = "العربية (عراقي)",
        shortTitle = "العربية",
        speechLocale = "ar-IQ",
        ttsCode = "ar",
        micPrompt = "احچي بالعربي...",
    ),
    FA(
        code = "fa",
        title = "فارسی (إيراني)",
        shortTitle = "فارسی",
        speechLocale = "fa-IR",
        ttsCode = "fa",
        micPrompt = "فارسی صحبت کنید...",
    );

    fun opposite(): Lang = if (this == AR) FA else AR
}

enum class EngineMode(val title: String, val subtitle: String) {
    FAST_GOOGLE("فوري Google", "أسرع ترجمة لحظية + أوفلاين تلقائي"),
    SMART_AI("ذكاء اصطناعي ✨", "يفهم العامية العراقية والإيرانية"),
    OFFLINE_ONLY("أوفلاين فقط", "داخل الجهاز بدون إنترنت أو VPN"),
}

enum class AiProvider(
    val id: String,
    val title: String,
    val defaultModel: String,
    val requiresKey: Boolean,
    val keyHint: String,
) {
    FREE_BUILTIN(
        id = "free",
        title = "مجاني مدمج (يعمل فوراً بدون مفتاح)",
        defaultModel = "openai",
        requiresKey = false,
        keyHint = "لا يحتاج مفتاح — يعمل مجاناً مباشرة",
    ),
    GEMINI(
        id = "gemini",
        title = "Google Gemini API",
        defaultModel = "gemini-2.5-flash",
        requiresKey = true,
        keyHint = "AIzaSy...",
    ),
    GROQ(
        id = "groq",
        title = "Groq (سريع جداً Llama 3.3)",
        defaultModel = "llama-3.3-70b-versatile",
        requiresKey = true,
        keyHint = "gsk_...",
    ),
    OPENAI(
        id = "openai",
        title = "OpenAI (GPT-4o mini)",
        defaultModel = "gpt-4o-mini",
        requiresKey = true,
        keyHint = "sk-...",
    );

    companion object {
        fun fromId(id: String): AiProvider = entries.firstOrNull { it.id == id } ?: FREE_BUILTIN
    }
}

@Serializable
data class TaarofTip(
    val phraseFa: String,
    val literalMeaning: String,
    val realIraqiMeaning: String,
    val mustPayWarning: Boolean = false,
    val suggestedReplyFa: String,
    val suggestedReplyPron: String,
    val suggestedReplyMeaning: String,
)

@Serializable
data class TranslationResult(
    val sourceText: String,
    val translatedText: String,
    val fromLang: String,
    val toLang: String,
    val arabicPronunciation: String = "",
    val latinRomanization: String = "",
    val engineBadge: String = "Google",
    val culturalNote: String = "",
    val formalAlternative: String = "",
    val alternatives: List<String> = emptyList(),
    val taarofTip: TaarofTip? = null,
)

data class PhraseItem(
    val ar: String,
    val fa: String,
    val pronAr: String,
    val note: String = "",
)

data class PhraseCategory(
    val id: String,
    val title: String,
    val emoji: String,
    val items: List<PhraseItem>,
)

@Serializable
data class TaxiCard(
    val id: String,
    val city: String,
    val titleAr: String,
    val addressFa: String,
    val pronAr: String = "",
    val phoneOrRoom: String = "",
    val isCustomHotel: Boolean = false,
)

@Serializable
data class HistoryEntry(
    val id: String,
    val sourceText: String,
    val translatedText: String,
    val fromLang: String,
    val toLang: String,
    val arabicPronunciation: String = "",
    val engineBadge: String = "Google",
    val culturalNote: String = "",
    val isFavorite: Boolean = false,
    val timestamp: Long = System.currentTimeMillis(),
)

@Serializable
data class AiChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val persianExtract: String = "",
    val pronAr: String = "",
    val timestamp: Long = System.currentTimeMillis(),
)

data class AppSettings(
    val autoSpeak: Boolean = true,
    val liveTranslateWhileTyping: Boolean = true,
    val showPronunciation: Boolean = true,
    val enableTaarofAlerts: Boolean = true,
    val fontScale: Float = 1.0f,
    val themeMode: String = "dark", // "dark", "light", "system"
    val aiProviderId: String = AiProvider.FREE_BUILTIN.id,
    val geminiApiKey: String = "",
    val groqApiKey: String = "",
    val openAiApiKey: String = "",
    val customAiModel: String = "",
    val tomanPerUsd: Long = 82000L, // 82,000 Toman per $1 (editable)
    val iqdPerUsd: Long = 1500L,    // 1,500 IQD per $1 (editable)
    val lastSeenVersion: String = "",
)

data class ChangelogVersion(
    val version: String,
    val date: String,
    val notes: List<String>,
)

data class ReleaseInfo(
    val versionName: String,
    val tagName: String,
    val publishedAt: String,
    val notes: List<String>,
    val apkDownloadUrl: String?,
    val htmlUrl: String,
    val apkSizeBytes: Long = 0L,
)

sealed interface UpdateState {
    data object Idle : UpdateState
    data object Checking : UpdateState
    data class UpToDate(val currentVersion: String) : UpdateState
    data class Available(val release: ReleaseInfo) : UpdateState
    data class Downloading(val release: ReleaseInfo, val progressPercent: Int) : UpdateState
    data class ReadyToInstall(val release: ReleaseInfo) : UpdateState
    data class Error(val message: String) : UpdateState
}

enum class OfflinePackState {
    NOT_DOWNLOADED,
    DOWNLOADING,
    READY,
    ERROR,
}
