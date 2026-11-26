package com.jaafersabah.tarjomaniran.engine

import com.jaafersabah.tarjomaniran.data.IranKnowledgeBase
import com.jaafersabah.tarjomaniran.model.AiProvider
import com.jaafersabah.tarjomaniran.model.AppSettings
import com.jaafersabah.tarjomaniran.model.EngineMode
import com.jaafersabah.tarjomaniran.model.Lang
import com.jaafersabah.tarjomaniran.model.TranslationResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.concurrent.ConcurrentHashMap

class TranslationEngine(
    val offlineEngine: OfflineMlKitEngine,
) {
    private val json = Json { ignoreUnknownKeys = true }
    private val memoryCache = ConcurrentHashMap<String, TranslationResult>()

    fun seedCache(saved: Map<String, TranslationResult>) {
        memoryCache.putAll(saved)
    }

    fun snapshotCache(): Map<String, TranslationResult> = HashMap(memoryCache)

    suspend fun translate(
        rawText: String,
        from: Lang,
        to: Lang,
        mode: EngineMode,
        settings: AppSettings,
        forceAi: Boolean = false,
    ): TranslationResult = withContext(Dispatchers.IO) {
        val text = rawText.trim()
        if (text.isEmpty()) {
            return@withContext TranslationResult(
                sourceText = "",
                translatedText = "",
                fromLang = from.code,
                toLang = to.code,
            )
        }

        // 1. Instant curated phrasebook hit (< 1ms) unless user explicitly clicked AI enhance
        if (!forceAi && mode != EngineMode.SMART_AI) {
            IranKnowledgeBase.lookupExactPhrase(text, from)?.let { hit ->
                val out = if (from == Lang.AR) hit.fa else hit.ar
                val taarof = if (settings.enableTaarofAlerts) IranKnowledgeBase.detectTaarof(text, out) else null
                return@withContext TranslationResult(
                    sourceText = text,
                    translatedText = out,
                    fromLang = from.code,
                    toLang = to.code,
                    arabicPronunciation = if (to == Lang.FA) hit.pronAr else "",
                    engineBadge = "قاموس فوري ⚡",
                    culturalNote = hit.note,
                    taarofTip = taarof,
                )
            }
        }

        val cacheKey = "${mode.name}:${if (forceAi) "AI" else "STD"}:${from.code}->${to.code}:$text"
        memoryCache[cacheKey]?.let { cached ->
            return@withContext cached
        }

        val result = when {
            forceAi || mode == EngineMode.SMART_AI -> {
                runCatching { translateWithAi(text, from, to, settings) }
                    .recoverCatching { translateWithGoogleOrOffline(text, from, to, settings) }
                    .getOrThrow()
            }
            mode == EngineMode.OFFLINE_ONLY -> {
                translatePureOffline(text, from, to, settings)
            }
            else -> {
                translateWithGoogleOrOffline(text, from, to, settings)
            }
        }

        memoryCache[cacheKey] = result
        result
    }

    private suspend fun translatePureOffline(
        text: String,
        from: Lang,
        to: Lang,
        settings: AppSettings,
    ): TranslationResult {
        IranKnowledgeBase.lookupExactPhrase(text, from)?.let { hit ->
            val out = if (from == Lang.AR) hit.fa else hit.ar
            return TranslationResult(
                sourceText = text,
                translatedText = out,
                fromLang = from.code,
                toLang = to.code,
                arabicPronunciation = if (to == Lang.FA) hit.pronAr else "",
                engineBadge = "عبارة أوفلاين 📴",
                culturalNote = hit.note,
                taarofTip = if (settings.enableTaarofAlerts) IranKnowledgeBase.detectTaarof(text, out) else null,
            )
        }
        val query = if (from == Lang.AR) IranKnowledgeBase.normalizeIraqiForMachineTranslation(text) else text
        val translated = offlineEngine.translateOffline(query, from, to)
        val pron = if (to == Lang.FA) IranKnowledgeBase.toArabicPronunciation(translated) else ""
        val taarof = if (settings.enableTaarofAlerts) IranKnowledgeBase.detectTaarof(text, translated) else null
        return TranslationResult(
            sourceText = text,
            translatedText = translated,
            fromLang = from.code,
            toLang = to.code,
            arabicPronunciation = pron,
            engineBadge = "Google أوفلاين 📴",
            taarofTip = taarof,
        )
    }

    private suspend fun translateWithGoogleOrOffline(
        text: String,
        from: Lang,
        to: Lang,
        settings: AppSettings,
    ): TranslationResult {
        val prepared = if (from == Lang.AR) IranKnowledgeBase.normalizeIraqiForMachineTranslation(text) else text
        return try {
            val gtx = callGoogleGtx(prepared, from, to)
            val pron = if (to == Lang.FA) {
                IranKnowledgeBase.toArabicPronunciation(gtx.translated, gtx.targetRomanization)
            } else ""
            val taarof = if (settings.enableTaarofAlerts) {
                IranKnowledgeBase.detectTaarof(text, gtx.translated)
            } else null
            TranslationResult(
                sourceText = text,
                translatedText = gtx.translated,
                fromLang = from.code,
                toLang = to.code,
                arabicPronunciation = pron,
                latinRomanization = gtx.targetRomanization,
                engineBadge = "Google فوري ⚡",
                alternatives = gtx.alternatives,
                taarofTip = taarof,
            )
        } catch (googleErr: Exception) {
            // Instant fallback to On-Device ML Kit Offline if downloaded!
            if (offlineEngine.areBothModelsDownloaded()) {
                translatePureOffline(text, from, to, settings)
            } else {
                // Fallback to MyMemory free endpoint
                val mm = callMyMemory(prepared, from, to)
                val pron = if (to == Lang.FA) IranKnowledgeBase.toArabicPronunciation(mm) else ""
                val taarof = if (settings.enableTaarofAlerts) IranKnowledgeBase.detectTaarof(text, mm) else null
                TranslationResult(
                    sourceText = text,
                    translatedText = mm,
                    fromLang = from.code,
                    toLang = to.code,
                    arabicPronunciation = pron,
                    engineBadge = "سحابي احتياطي",
                    taarofTip = taarof,
                )
            }
        }
    }

    private data class GtxParsed(
        val translated: String,
        val targetRomanization: String,
        val alternatives: List<String>,
    )

    private fun callGoogleGtx(text: String, from: Lang, to: Lang): GtxParsed {
        val encoded = URLEncoder.encode(text, "UTF-8")
        val url = "https://translate.googleapis.com/translate_a/single?client=gtx&dt=t&dt=rm&dt=bd&sl=${from.code}&tl=${to.code}&q=$encoded"
        val raw = httpGet(url, timeoutMs = 4500)
        val root = json.parseToJsonElement(raw).jsonArray

        val sentences = root.getOrNull(0)?.jsonArray ?: error("Empty GTX response")
        val sbTranslated = StringBuilder()
        var targetRom = ""

        for (elem in sentences) {
            val arr = elem as? JsonArray ?: continue
            val tPart = (arr.getOrNull(0) as? JsonPrimitive)?.contentOrNull
            if (!tPart.isNullOrEmpty()) {
                sbTranslated.append(tPart)
            }
            val romCandidate = (arr.getOrNull(2) as? JsonPrimitive)?.contentOrNull
            if (!romCandidate.isNullOrBlank()) {
                targetRom = romCandidate
            }
        }

        val alts = mutableListOf<String>()
        val dictArray = root.getOrNull(1) as? JsonArray
        dictArray?.forEach { posEntry ->
            val words = (posEntry as? JsonArray)?.getOrNull(1) as? JsonArray
            words?.forEach { w ->
                (w as? JsonPrimitive)?.contentOrNull?.let { if (it !in alts && alts.size < 5) alts += it }
            }
        }

        val finalTranslated = sbTranslated.toString().trim()
        if (finalTranslated.isEmpty()) error("Blank translation")
        return GtxParsed(
            translated = finalTranslated,
            targetRomanization = targetRom,
            alternatives = alts,
        )
    }

    private fun callMyMemory(text: String, from: Lang, to: Lang): String {
        val encoded = URLEncoder.encode(text, "UTF-8")
        val url = "https://api.mymemory.translated.net/get?q=$encoded&langpair=${from.code}|${to.code}"
        val raw = httpGet(url, timeoutMs = 5500)
        val obj = json.parseToJsonElement(raw).jsonObject
        val out = obj["responseData"]?.jsonObject?.get("translatedText")?.jsonPrimitive?.contentOrNull
        if (out.isNullOrBlank()) error("MyMemory empty")
        return out.trim()
    }

    /**
     * AI-powered colloquial Iraqi <-> Iranian street Persian translation + Ta'arof & cultural notes.
     * Supports Free Built-in (no key), Google Gemini, Groq, and OpenAI!
     */
    suspend fun translateWithAi(
        text: String,
        from: Lang,
        to: Lang,
        settings: AppSettings,
    ): TranslationResult = withContext(Dispatchers.IO) {
        val normalizedHint = if (from == Lang.AR) IranKnowledgeBase.normalizeIraqiForMachineTranslation(text) else ""
        val systemPrompt = """
أنت مترجم خبير فوري متخصص باللهجة العراقية والفارسية الإيرانية العامية اليومية (تهراني/مشهدي) لمسافر عراقي في إيران.
مهمتك:
1. إذا النص عراقي/عربي وترجمته للفارسي: ترجمه إلى الفارسية الإيرانية العامية الطبيعية المهذبة التي يتحدثها الإيرانيون فعلاً بالشارع والسوق والتكسي (مثلاً: بی‌زحمت، چقدر می‌شه، می‌خوام...). انتبه لمفردات العراقي: بيش=بكم السعر، بلا زحمة=من فضلك، شگد=كم، وين صاير=أين يقع، ريوگ=فطور، تمن=أرز، سيدا=مستقيم، الگراج=ترمينال.
2. إذا النص فارسي وترجمته للعربي: ترجمه إلى لهجة عراقية واضحة طبيعية ومفهومة فوراً، وإذا كان مجاملة إيرانية (تعارف مثل قابلی نداره، خسته نباشید، دست شما درد نکنه، مهمان ما باشید) نبّه المسافر لمعناها الحقيقي والرد المناسب.
أجب بصيغة JSON فقط بدون أي شرح خارج JSON بالشكل التالي تماماً:
{"translated":"الترجمة الطبيعية","pron_ar":"طريقة نطق الجملة الفارسية بحروف عربية مشكّلة واضحة للعراقي مثل: لُطفاً تا حَرَم چِقَدر ميشِه؟","formal":"الصيغة الرسمية البديلة إن لزم أو فارغ","note":"ملاحظة ثقافية أو تنبيه تعارف مختصر بالعراقي إن وجد أو فارغ"}
        """.trimIndent()

        val userPrompt = buildString {
            append("ترجم من ${if (from == Lang.AR) "العربية العراقية" else "الفارسية الإيرانية"} إلى ${if (to == Lang.FA) "الفارسية الإيرانية العامية" else "العربية العراقية"}:\n")
            append("النص: ").append(text)
            if (from == Lang.AR && normalizedHint != text) {
                append("\n(توضيح المعنى بالعربية الفصحى: $normalizedHint)")
            }
        }

        val (rawReply, providerBadge) = callConfiguredAi(systemPrompt, userPrompt, settings)
        val parsed = parseAiJsonObject(rawReply)
        val translated = parsed?.get("translated")?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() }
            ?: rawReply.trim().removeSurrounding("\"")
        val aiPron = parsed?.get("pron_ar")?.jsonPrimitive?.contentOrNull.orEmpty()
        val formalAlt = parsed?.get("formal")?.jsonPrimitive?.contentOrNull.orEmpty()
        val note = parsed?.get("note")?.jsonPrimitive?.contentOrNull.orEmpty()

        val finalPron = when {
            to != Lang.FA -> ""
            aiPron.isNotBlank() -> aiPron
            else -> IranKnowledgeBase.toArabicPronunciation(translated)
        }
        val taarof = if (settings.enableTaarofAlerts) {
            IranKnowledgeBase.detectTaarof(text, translated)
        } else null

        TranslationResult(
            sourceText = text,
            translatedText = translated,
            fromLang = from.code,
            toLang = to.code,
            arabicPronunciation = finalPron,
            engineBadge = providerBadge,
            culturalNote = note,
            formalAlternative = formalAlt,
            taarofTip = taarof,
        )
    }

    /**
     * Interactive AI Travel & Cultural Assistant for Iran!
     */
    suspend fun askTravelAssistant(
        question: String,
        settings: AppSettings,
    ): Triple<String, String, String> = withContext(Dispatchers.IO) {
        val systemPrompt = """
أنت مساعد سفر شخصي ذكي لمسافر عراقي في إيران (مشهد، قم، طهران، شيراز، أصفهان، الأسواق، التكسي، المطاعم، الصيدليات، الصرافة).
أجب بلهجة عراقية ودودة ومختصرة وعملية جداً!
إذا سألك عن جملة يقولها للإيراني أو رد على مجاملة أو طلب مطعم/دواء، أعطه الجملة الفارسية وطريقة نطقها بالعربي بالتشكيل.
أجب بصيغة JSON فقط بدون نص إضافي:
{"answer":"جوابك الواضح والمختصر بالعراقي","persian_phrase":"الجملة الفارسية الجاهزة إن لزم أو فارغ","pron_ar":"نطق الجملة الفارسية بالحروف العربية المشكلة أو فارغ"}
        """.trimIndent()

        val (raw, _) = callConfiguredAi(systemPrompt, question, settings)
        val parsed = parseAiJsonObject(raw)
        if (parsed != null) {
            val ans = parsed["answer"]?.jsonPrimitive?.contentOrNull ?: raw
            val fa = parsed["persian_phrase"]?.jsonPrimitive?.contentOrNull.orEmpty()
            val pron = parsed["pron_ar"]?.jsonPrimitive?.contentOrNull.orEmpty()
                .ifBlank { if (fa.isNotBlank()) IranKnowledgeBase.toArabicPronunciation(fa) else "" }
            Triple(ans, fa, pron)
        } else {
            Triple(raw.trim(), "", "")
        }
    }

    private fun callConfiguredAi(
        systemPrompt: String,
        userPrompt: String,
        settings: AppSettings,
    ): Pair<String, String> {
        val chosen = AiProvider.fromId(settings.aiProviderId)

        // Try preferred provider if key is provided, otherwise automatically fall back to built-in Free AI
        if (chosen == AiProvider.GEMINI && settings.geminiApiKey.isNotBlank()) {
            val model = settings.customAiModel.ifBlank { AiProvider.GEMINI.defaultModel }
            return callGeminiApi(systemPrompt, userPrompt, settings.geminiApiKey.trim(), model) to "Gemini AI ✨"
        }
        if (chosen == AiProvider.GROQ && settings.groqApiKey.isNotBlank()) {
            val model = settings.customAiModel.ifBlank { AiProvider.GROQ.defaultModel }
            return callOpenAiCompatible(
                endpoint = "https://api.groq.com/openai/v1/chat/completions",
                apiKey = settings.groqApiKey.trim(),
                model = model,
                systemPrompt = systemPrompt,
                userPrompt = userPrompt,
            ) to "Groq AI ⚡"
        }
        if (chosen == AiProvider.OPENAI && settings.openAiApiKey.isNotBlank()) {
            val model = settings.customAiModel.ifBlank { AiProvider.OPENAI.defaultModel }
            return callOpenAiCompatible(
                endpoint = "https://api.openai.com/v1/chat/completions",
                apiKey = settings.openAiApiKey.trim(),
                model = model,
                systemPrompt = systemPrompt,
                userPrompt = userPrompt,
            ) to "OpenAI ✨"
        }

        // If any key happens to be filled even when FREE_BUILTIN is selected, use Free Built-in as requested
        return callOpenAiCompatible(
            endpoint = "https://text.pollinations.ai/openai",
            apiKey = null,
            model = "openai",
            systemPrompt = systemPrompt,
            userPrompt = userPrompt,
        ) to "ذكاء اصطناعي ✨"
    }

    private fun callGeminiApi(
        systemPrompt: String,
        userPrompt: String,
        apiKey: String,
        model: String,
    ): String {
        val url = "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=$apiKey"
        val payload = buildJsonObject {
            put("systemInstruction", buildJsonObject {
                put("parts", buildJsonArray {
                    add(buildJsonObject { put("text", systemPrompt) })
                })
            })
            put("contents", buildJsonArray {
                add(buildJsonObject {
                    put("role", "user")
                    put("parts", buildJsonArray {
                        add(buildJsonObject { put("text", userPrompt) })
                    })
                })
            })
            put("generationConfig", buildJsonObject {
                put("temperature", 0.25)
                put("responseMimeType", "application/json")
            })
        }
        val raw = httpPostJson(url, payload.toString(), null, timeoutMs = 12000)
        val obj = json.parseToJsonElement(raw).jsonObject
        return obj["candidates"]?.jsonArray?.firstOrNull()
            ?.jsonObject?.get("content")?.jsonObject
            ?.get("parts")?.jsonArray?.firstOrNull()
            ?.jsonObject?.get("text")?.jsonPrimitive?.contentOrNull
            ?: error("لم يرجع Gemini نصاً")
    }

    private fun callOpenAiCompatible(
        endpoint: String,
        apiKey: String?,
        model: String,
        systemPrompt: String,
        userPrompt: String,
    ): String {
        val payload = buildJsonObject {
            put("model", model)
            put("temperature", 0.25)
            put("messages", buildJsonArray {
                add(buildJsonObject {
                    put("role", "system")
                    put("content", systemPrompt)
                })
                add(buildJsonObject {
                    put("role", "user")
                    put("content", userPrompt)
                })
            })
        }
        val raw = httpPostJson(endpoint, payload.toString(), apiKey, timeoutMs = 14000)
        val trimmed = raw.trim()
        if (trimmed.startsWith("{")) {
            val obj = runCatching { json.parseToJsonElement(trimmed).jsonObject }.getOrNull()
            val content = obj?.get("choices")?.jsonArray?.firstOrNull()
                ?.jsonObject?.get("message")?.jsonObject
                ?.get("content")?.jsonPrimitive?.contentOrNull
            if (!content.isNullOrBlank()) return content
        }
        return trimmed
    }

    private fun parseAiJsonObject(raw: String): JsonObject? {
        val cleaned = raw.trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
        val start = cleaned.indexOf('{')
        val end = cleaned.lastIndexOf('}')
        if (start < 0 || end <= start) return null
        val slice = cleaned.substring(start, end + 1)
        return runCatching { json.parseToJsonElement(slice) as? JsonObject }.getOrNull()
    }

    private fun httpGet(urlStr: String, timeoutMs: Int): String {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = timeoutMs
            readTimeout = timeoutMs
            setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 15) TarjomanIranPro/1.0")
            setRequestProperty("Accept", "application/json")
        }
        try {
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val body = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            if (code !in 200..299) error("HTTP $code: $body")
            return body
        } finally {
            conn.disconnect()
        }
    }

    private fun httpPostJson(urlStr: String, jsonBody: String, bearerToken: String?, timeoutMs: Int): String {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            doOutput = true
            connectTimeout = timeoutMs
            readTimeout = timeoutMs
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "TarjomanIranPro/1.0")
            if (!bearerToken.isNullOrBlank()) {
                setRequestProperty("Authorization", "Bearer $bearerToken")
            }
        }
        try {
            conn.outputStream.use { os ->
                os.write(jsonBody.toByteArray(Charsets.UTF_8))
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val body = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            if (code !in 200..299) error("HTTP $code: $body")
            return body
        } finally {
            conn.disconnect()
        }
    }
}
