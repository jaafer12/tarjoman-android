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
import android.util.Base64
import com.jaafersabah.tarjomaniran.data.IranKnowledgeBase
import com.jaafersabah.tarjomaniran.model.Lang
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.InetSocketAddress
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Locale
import java.util.UUID
import javax.net.ssl.SSLSocket
import javax.net.ssl.SSLSocketFactory
import kotlin.coroutines.resume

class SpeechManager(
    private val context: Context,
    private val scope: CoroutineScope,
) {
    private var speechRecognizer: SpeechRecognizer? = null
    private var mediaPlayer: MediaPlayer? = null
    private var speakJob: Job? = null
    private var systemTts: TextToSpeech? = null
    private var systemTtsReady = false

    // Persistent folder inside filesDir so spoken Persian phrases remain available 100% offline in Iran!
    private val ttsStoreDir = File(context.filesDir, "tts_voices").apply { mkdirs() }
    private val secureRandom = SecureRandom()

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
                        "التعرف الصوتي يحتاج اتصال إنترنت أو تفعيل حزمة صوت Google أوفلاين"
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
     * Speaks Iranian Persian (`fa-IR-FaridNeural`) & Iraqi Arabic (`ar-IQ-BasselNeural`) with crystal-clear Neural voices!
     * - Caches every spoken phrase permanently on device so replaying works 100% offline.
     * - Falls back to Google TTS (for Arabic) or phonetic Arabic System TTS when completely offline.
     */
    fun speak(
        text: String,
        lang: Lang,
        onSpeakingChanged: (Boolean) -> Unit = {},
        onFinished: () -> Unit = {},
    ) {
        stopSpeaking()
        val clean = text.trim()
        if (clean.isEmpty()) {
            onFinished()
            return
        }

        speakJob = scope.launch {
            onSpeakingChanged(true)
            try {
                val chunks = splitIntoTtsChunks(clean)
                var playedAllOnline = true
                for (chunk in chunks) {
                    val file = withContext(Dispatchers.IO) { fetchOrGetCachedVoiceMp3(chunk, lang) }
                    if (file == null) {
                        playedAllOnline = false
                        break
                    }
                    playMp3FileSuspend(file)
                }
                if (!playedAllOnline) {
                    speakOfflineFallback(clean, lang)
                }
            } finally {
                onSpeakingChanged(false)
                onFinished()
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

    private fun fetchOrGetCachedVoiceMp3(chunk: String, lang: Lang): File? {
        val hash = sha256HexUpper("neural_v2:${lang.code}:$chunk").take(32).lowercase()
        val target = File(ttsStoreDir, "$hash.mp3")
        if (target.isFile && target.length() > 512) return target

        // 1. Primary: Microsoft Neural Voice (fa-IR-FaridNeural / fa-IR-DilaraNeural for Persian, ar-IQ-BasselNeural for Iraqi Arabic!)
        val voicesToTry = if (lang == Lang.FA) {
            listOf("fa-IR" to "fa-IR-FaridNeural", "fa-IR" to "fa-IR-DilaraNeural")
        } else {
            listOf("ar-IQ" to "ar-IQ-BasselNeural", "ar-SA" to "ar-SA-HamedNeural")
        }
        for ((xmlLang, voiceName) in voicesToTry) {
            val mp3Bytes = runCatching {
                synthesizeEdgeNeuralMp3(chunk, xmlLang, voiceName)
            }.getOrNull()
            if (mp3Bytes != null && mp3Bytes.size > 512) {
                target.writeBytes(mp3Bytes)
                return target
            }
        }

        // 2. Secondary fallback for Arabic: Google Translate TTS (Google supports 'ar' HTTP MP3)
        if (lang == Lang.AR) {
            val encoded = URLEncoder.encode(chunk, "UTF-8")
            val url = "https://translate.googleapis.com/translate_tts?ie=UTF-8&client=gtx&tl=ar&q=$encoded"
            val ok = runCatching {
                val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 4500
                    readTimeout = 5500
                    setRequestProperty("User-Agent", "Mozilla/5.0")
                }
                try {
                    if (conn.responseCode in 200..299) {
                        val bytes = conn.inputStream.use { it.readBytes() }
                        if (bytes.size > 512) {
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

    /**
     * Pure-Kotlin TLS WebSocket client for Microsoft Edge ReadAloud Neural TTS (`api.msedgeservices.com`).
     * Synthesizes studio-grade Iranian Persian (`fa-IR-FaridNeural`) without requiring any API key!
     */
    private fun synthesizeEdgeNeuralMp3(text: String, xmlLang: String, voiceName: String): ByteArray {
        val token = "6A5AA1D4EAFF4E9FB37E23D68491D6F4"
        val chromiumFull = "130.0.2849.68"
        val secVer = "1-$chromiumFull"
        val winEpoch = 11644473600L
        val nowSec = System.currentTimeMillis() / 1000L
        val ticks = ((nowSec + winEpoch) / 300L) * 300L * 10_000_000L
        val gec = sha256HexUpper("$ticks$token")
        val connId = UUID.randomUUID().toString().replace("-", "")

        val host = "api.msedgeservices.com"
        val path = "/tts/cognitiveservices/websocket/v1?Ocp-Apim-Subscription-Key=$token&Sec-MS-GEC=$gec&Sec-MS-GEC-Version=$secVer&ConnectionId=$connId"

        val rawSocket = SSLSocketFactory.getDefault().createSocket() as SSLSocket
        try {
            rawSocket.connect(InetSocketAddress(host, 443), 6500)
            rawSocket.soTimeout = 8000
            rawSocket.startHandshake()

            val keyBytes = ByteArray(16).also { secureRandom.nextBytes(it) }
            val wsKey = Base64.encodeToString(keyBytes, Base64.NO_WRAP)

            val upgradeReq = buildString {
                append("GET $path HTTP/1.1\r\n")
                append("Host: $host\r\n")
                append("Origin: chrome-extension://jdiccldimpdaibmpdkjnbmckianbfold\r\n")
                append("User-Agent: Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.0.0 Safari/537.36 Edg/130.0.0.0\r\n")
                append("Upgrade: websocket\r\n")
                append("Connection: Upgrade\r\n")
                append("Sec-WebSocket-Key: $wsKey\r\n")
                append("Sec-WebSocket-Version: 13\r\n\r\n")
            }

            val out = rawSocket.outputStream
            val input = rawSocket.inputStream
            out.write(upgradeReq.toByteArray(Charsets.UTF_8))
            out.flush()

            val statusHeader = readHttpHeaderUntilBlankLine(input)
            if (!statusHeader.contains("101")) {
                error("WebSocket handshake rejected: ${statusHeader.lineSequence().firstOrNull()}")
            }

            val speechConfig = "Content-Type:application/json; charset=utf-8\r\nPath:speech.config\r\n\r\n" +
                "{\"context\":{\"synthesis\":{\"audio\":{\"metadataoptions\":{\"sentenceBoundaryEnabled\":\"false\",\"wordBoundaryEnabled\":\"false\"},\"outputFormat\":\"audio-24khz-48kbitrate-mono-mp3\"}}}}"
            sendMaskedTextFrame(out, speechConfig)

            val escapedText = text
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;")

            val reqId = UUID.randomUUID().toString().replace("-", "")
            val ssml = "X-RequestId:$reqId\r\nContent-Type:application/ssml+xml\r\nPath:ssml\r\n\r\n" +
                "<speak version=\"1.0\" xmlns=\"http://www.w3.org/2001/10/synthesis\" xml:lang=\"$xmlLang\">" +
                "<voice name=\"$voiceName\"><prosody pitch=\"+0Hz\" rate=\"+0%\" volume=\"+0%\">" +
                escapedText +
                "</prosody></voice></speak>"
            sendMaskedTextFrame(out, ssml)

            val audioBuffer = ByteArrayOutputStream()
            while (true) {
                val b1 = input.read()
                val b2 = input.read()
                if (b1 < 0 || b2 < 0) break
                val opcode = b1 and 0x0F
                val isMasked = (b2 and 0x80) != 0
                var payloadLen = (b2 and 0x7F).toLong()
                if (payloadLen == 126L) {
                    val hi = input.read()
                    val lo = input.read()
                    payloadLen = ((hi and 0xFF) shl 8 or (lo and 0xFF)).toLong()
                } else if (payloadLen == 127L) {
                    var len64 = 0L
                    repeat(8) {
                        len64 = (len64 shl 8) or (input.read().toLong() and 0xFFL)
                    }
                    payloadLen = len64
                }
                val maskKey = if (isMasked) readExactBytes(input, 4) else null
                val data = readExactBytes(input, payloadLen.toInt())
                if (maskKey != null) {
                    for (i in data.indices) {
                        data[i] = (data[i].toInt() xor maskKey[i % 4].toInt()).toByte()
                    }
                }

                when (opcode) {
                    0x02 -> { // Binary audio frame
                        if (data.size > 2) {
                            val headerLen = ((data[0].toInt() and 0xFF) shl 8) or (data[1].toInt() and 0xFF)
                            val audioStart = 2 + headerLen
                            if (audioStart < data.size) {
                                audioBuffer.write(data, audioStart, data.size - audioStart)
                            }
                        }
                    }
                    0x01 -> { // Text control frame
                        val ctrl = String(data, Charsets.UTF_8)
                        if (ctrl.contains("Path:turn.end")) break
                    }
                    0x08 -> break // Close frame
                }
            }
            return audioBuffer.toByteArray()
        } finally {
            runCatching { rawSocket.close() }
        }
    }

    private fun readHttpHeaderUntilBlankLine(input: InputStream): String {
        val buf = ByteArrayOutputStream()
        var state = 0 // matching \r\n\r\n
        while (true) {
            val b = input.read()
            if (b < 0) break
            buf.write(b)
            state = when {
                state == 0 && b == '\r'.code -> 1
                state == 1 && b == '\n'.code -> 2
                state == 2 && b == '\r'.code -> 3
                state == 3 && b == '\n'.code -> 4
                b == '\r'.code -> 1
                else -> 0
            }
            if (state == 4 || buf.size() > 8192) break
        }
        return String(buf.toByteArray(), Charsets.UTF_8)
    }

    private fun sendMaskedTextFrame(out: java.io.OutputStream, text: String) {
        val payload = text.toByteArray(Charsets.UTF_8)
        val mask = ByteArray(4).also { secureRandom.nextBytes(it) }
        val frame = ByteArrayOutputStream()
        frame.write(0x81) // FIN + text opcode
        when {
            payload.size < 126 -> frame.write(0x80 or payload.size)
            payload.size < 65536 -> {
                frame.write(0x80 or 126)
                frame.write((payload.size shr 8) and 0xFF)
                frame.write(payload.size and 0xFF)
            }
            else -> {
                frame.write(0x80 or 127)
                val len = payload.size.toLong()
                for (shift in 56 downTo 0 step 8) {
                    frame.write(((len shr shift) and 0xFFL).toInt())
                }
            }
        }
        frame.write(mask)
        val masked = ByteArray(payload.size) { i ->
            (payload[i].toInt() xor mask[i % 4].toInt()).toByte()
        }
        frame.write(masked)
        out.write(frame.toByteArray())
        out.flush()
    }

    private fun readExactBytes(input: InputStream, length: Int): ByteArray {
        val out = ByteArray(length)
        var offset = 0
        while (offset < length) {
            val read = input.read(out, offset, length - offset)
            if (read < 0) throw java.io.EOFException("Unexpected EOF")
            offset += read
        }
        return out
    }

    private suspend fun playMp3FileSuspend(file: File) = suspendCancellableCoroutine { cont ->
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
                    if (cont.isActive) cont.resume(Unit)
                }
                setOnErrorListener { player, _, _ ->
                    player.release()
                    if (mediaPlayer === player) mediaPlayer = null
                    if (cont.isActive) cont.resume(Unit)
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
            if (cont.isActive) cont.resume(Unit)
        }
    }

    /**
     * When completely offline and the phrase wasn't cached yet:
     * Most Android phones don't ship a `fa-IR` offline TTS voice, so if `fa-IR` is missing,
     * we convert the Persian text into vocalized Arabic phonetics (replacing چ->تش, پ->ب, گ->ك)
     * and read it aloud via Android's built-in Arabic offline voice so you still get audible speech!
     */
    private fun speakOfflineFallback(text: String, lang: Lang) {
        val tts = systemTts ?: return
        if (!systemTtsReady) return
        if (lang == Lang.FA) {
            val faLocale = Locale.forLanguageTag("fa-IR")
            val avail = tts.isLanguageAvailable(faLocale)
            if (avail >= TextToSpeech.LANG_AVAILABLE) {
                tts.language = faLocale
                tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "utt_${System.currentTimeMillis()}")
            } else {
                val phoneticAr = IranKnowledgeBase.toArabicPronunciation(text)
                    .replace("چ", "تش")
                    .replace("پ", "ب")
                    .replace("گ", "ك")
                    .replace("ژ", "ج")
                tts.language = Locale.forLanguageTag("ar")
                tts.speak(phoneticAr, TextToSpeech.QUEUE_FLUSH, null, "utt_${System.currentTimeMillis()}")
            }
        } else {
            tts.language = Locale.forLanguageTag("ar")
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "utt_${System.currentTimeMillis()}")
        }
    }

    private fun splitIntoTtsChunks(text: String): List<String> {
        if (text.length <= 220) return listOf(text)
        val out = mutableListOf<String>()
        var current = ""
        for (word in text.split(Regex("\\s+"))) {
            if ((current.length + word.length + 1) > 220) {
                if (current.isNotBlank()) out += current
                current = word
            } else {
                current = if (current.isEmpty()) word else "$current $word"
            }
        }
        if (current.isNotBlank()) out += current
        return out
    }

    private fun sha256HexUpper(input: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(input.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02X".format(it) }

    fun release() {
        stopListening()
        stopSpeaking()
        runCatching { systemTts?.shutdown() }
    }
}
