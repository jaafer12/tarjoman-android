package com.jaafersabah.tarjomaniran.speech

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import com.jaafersabah.tarjomaniran.model.Lang
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest
import java.util.Locale

class SpeechManager(
    private val context: Context,
    private val scope: CoroutineScope,
) {
    private var speechRecognizer: SpeechRecognizer? = null
    private var mediaPlayer: MediaPlayer? = null
    private var speakJob: Job? = null
    private var systemTts: TextToSpeech? = null
    private var systemTtsReady = false

    private val ttsCacheDir = File(context.cacheDir, "tts_audio").apply { mkdirs() }

    init {
        runCatching {
            systemTts = TextToSpeech(context.applicationContext) { status ->
                systemTtsReady = (status == TextToSpeech.SUCCESS)
            }
        }
    }

    fun startListening(
        lang: Lang,
        onPartial: (String) -> Unit,
        onFinal: (String) -> Unit,
        onListeningChanged: (Boolean) -> Unit,
        onErrorMsg: (String) -> Unit,
    ) {
        stopSpeaking()
        stopListening()

        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            onErrorMsg("خدمة التعرف الصوتي من Google غير مفعلة على هذا الهاتف")
            return
        }

        val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
        speechRecognizer = recognizer

        var latestPartial = ""
        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                onListeningChanged(true)
            }

            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}

            override fun onEndOfSpeech() {
                onListeningChanged(false)
            }

            override fun onError(error: Int) {
                onListeningChanged(false)
                if (latestPartial.isNotBlank()) {
                    onFinal(latestPartial)
                    return
                }
                val msg = when (error) {
                    SpeechRecognizer.ERROR_NO_MATCH, SpeechRecognizer.ERROR_SPEECH_TIMEOUT ->
                        "ما سمعت صوت واضح، اضغط المايك واحچي قريب"
                    SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                        "التعرف الصوتي يحتاج اتصال إنترنت أو حزمة صوت أوفلاين من إعدادات Google"
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
                        "يرجى السماح بصلاحية المايكروفون"
                    else -> null
                }
                if (msg != null) onErrorMsg(msg)
            }

            override fun onResults(results: Bundle?) {
                onListeningChanged(false)
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val best = matches?.firstOrNull()?.trim().orEmpty().ifBlank { latestPartial }
                if (best.isNotBlank()) {
                    onFinal(best)
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    ?.trim()
                    .orEmpty()
                if (partial.isNotBlank()) {
                    latestPartial = partial
                    onPartial(partial)
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, lang.speechLocale)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, lang.speechLocale)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 2)
        }
        recognizer.startListening(intent)
    }

    fun stopListening() {
        runCatching {
            speechRecognizer?.stopListening()
            speechRecognizer?.cancel()
            speechRecognizer?.destroy()
        }
        speechRecognizer = null
    }

    /**
     * Speaks Persian or Arabic with crystal-clear native pronunciation:
     * 1. Checks local MP3 cache first (instant offline replay of previously heard phrases!).
     * 2. Downloads native Google Translate TTS MP3 (works natively on Android without browser CORS issues!).
     * 3. Falls back seamlessly to Android System TextToSpeech when completely offline.
     */
    fun speak(
        text: String,
        lang: Lang,
        onSpeakingChanged: (Boolean) -> Unit = {},
    ) {
        stopSpeaking()
        val clean = text.trim()
        if (clean.isEmpty()) return

        speakJob = scope.launch {
            onSpeakingChanged(true)
            try {
                val chunks = splitIntoTtsChunks(clean)
                var playedAllOnline = true
                for (chunk in chunks) {
                    val file = withContext(Dispatchers.IO) { fetchOrGetCachedTtsMp3(chunk, lang) }
                    if (file == null) {
                        playedAllOnline = false
                        break
                    }
                    playMp3FileSuspend(file)
                }
                if (!playedAllOnline) {
                    speakWithSystemTts(clean, lang)
                }
            } finally {
                onSpeakingChanged(false)
            }
        }
    }

    fun stopSpeaking() {
        speakJob?.cancel()
        speakJob = null
        runCatching {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        }
        mediaPlayer = null
        runCatching { systemTts?.stop() }
    }

    private fun fetchOrGetCachedTtsMp3(chunk: String, lang: Lang): File? {
        val hash = MessageDigest.getInstance("MD5")
            .digest("${lang.ttsCode}:$chunk".toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
        val target = File(ttsCacheDir, "$hash.mp3")
        if (target.isFile && target.length() > 256) return target

        val encoded = URLEncoder.encode(chunk, "UTF-8")
        val urls = listOf(
            "https://translate.googleapis.com/translate_tts?ie=UTF-8&client=gtx&tl=${lang.ttsCode}&q=$encoded",
            "https://translate.google.com/translate_tts?ie=UTF-8&client=tw-ob&tl=${lang.ttsCode}&q=$encoded",
        )
        for (u in urls) {
            val ok = runCatching {
                val conn = (URL(u).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 4000
                    readTimeout = 5000
                    setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 15)")
                }
                try {
                    if (conn.responseCode in 200..299) {
                        val bytes = conn.inputStream.use { it.readBytes() }
                        if (bytes.size > 256) {
                            target.writeBytes(bytes)
                            true
                        } else false
                    } else false
                } finally {
                    conn.disconnect()
                }
            }.getOrDefault(false)
            if (ok) return target
        }
        return null
    }

    private suspend fun playMp3FileSuspend(file: File) = kotlinx.coroutines.suspendCancellableCoroutine { cont ->
        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(file.absolutePath)
                setOnCompletionListener {
                    it.release()
                    if (mediaPlayer === it) mediaPlayer = null
                    if (cont.isActive) cont.resume(Unit) {}
                }
                setOnErrorListener { player, _, _ ->
                    player.release()
                    if (mediaPlayer === player) mediaPlayer = null
                    if (cont.isActive) cont.resume(Unit) {}
                    true
                }
                prepare()
                start()
            }
            mediaPlayer = mp
            cont.invokeOnCancellation {
                runCatching {
                    mp.stop()
                    mp.release()
                }
            }
        } catch (_: Exception) {
            if (cont.isActive) cont.resume(Unit) {}
        }
    }

    private fun speakWithSystemTts(text: String, lang: Lang) {
        val tts = systemTts ?: return
        if (!systemTtsReady) return
        val locale = if (lang == Lang.FA) Locale("fa", "IR") else Locale("ar")
        tts.language = locale
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "utt_${System.currentTimeMillis()}")
    }

    private fun splitIntoTtsChunks(text: String): List<String> {
        if (text.length <= 170) return listOf(text)
        val out = mutableListOf<String>()
        var current = ""
        for (word in text.split(Regex("\\s+"))) {
            if ((current.length + word.length + 1) > 170) {
                if (current.isNotBlank()) out += current
                current = word
            } else {
                current = if (current.isEmpty()) word else "$current $word"
            }
        }
        if (current.isNotBlank()) out += current
        return out
    }

    fun release() {
        stopListening()
        stopSpeaking()
        runCatching { systemTts?.shutdown() }
    }
}
