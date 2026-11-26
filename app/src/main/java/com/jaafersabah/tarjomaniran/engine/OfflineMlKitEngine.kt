package com.jaafersabah.tarjomaniran.engine

import com.google.android.gms.tasks.Task
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.common.model.RemoteModelManager
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.TranslateRemoteModel
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions
import com.jaafersabah.tarjomaniran.model.Lang
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class OfflineMlKitEngine {

    private val modelManager = RemoteModelManager.getInstance()

    private val arToFaTranslator: Translator by lazy {
        Translation.getClient(
            TranslatorOptions.Builder()
                .setSourceLanguage(TranslateLanguage.ARABIC)
                .setTargetLanguage(TranslateLanguage.PERSIAN)
                .build()
        )
    }

    private val faToArTranslator: Translator by lazy {
        Translation.getClient(
            TranslatorOptions.Builder()
                .setSourceLanguage(TranslateLanguage.PERSIAN)
                .setTargetLanguage(TranslateLanguage.ARABIC)
                .build()
        )
    }

    suspend fun areBothModelsDownloaded(): Boolean = runCatching {
        val arModel = TranslateRemoteModel.Builder(TranslateLanguage.ARABIC).build()
        val faModel = TranslateRemoteModel.Builder(TranslateLanguage.PERSIAN).build()
        val arReady = modelManager.isModelDownloaded(arModel).awaitTask()
        val faReady = modelManager.isModelDownloaded(faModel).awaitTask()
        arReady && faReady
    }.getOrDefault(false)

    suspend fun downloadBothModels() {
        val conditions = DownloadConditions.Builder().build()
        arToFaTranslator.downloadModelIfNeeded(conditions).awaitTask()
        faToArTranslator.downloadModelIfNeeded(conditions).awaitTask()
    }

    suspend fun translateOffline(text: String, from: Lang, to: Lang): String {
        val translator = if (from == Lang.AR && to == Lang.FA) arToFaTranslator else faToArTranslator
        return translator.translate(text).awaitTask()
    }

    fun close() {
        runCatching { arToFaTranslator.close() }
        runCatching { faToArTranslator.close() }
    }
}

private suspend fun <T> Task<T>.awaitTask(): T = suspendCancellableCoroutine { cont ->
    addOnSuccessListener { result ->
        if (cont.isActive) cont.resume(result)
    }
    addOnFailureListener { exc ->
        if (cont.isActive) cont.resumeWithException(exc)
    }
    addOnCanceledListener {
        if (cont.isActive) cont.cancel()
    }
}
