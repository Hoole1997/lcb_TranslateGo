package com.example.lcb.app.domain.translator

import com.example.lcb.app.R
import com.example.lcb.app.domain.model.Language
import com.example.lcb.app.domain.model.TranslationResult
import com.google.android.gms.tasks.Task
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.translate.TranslateRemoteModel
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * 离线翻译实现：基于 ML Kit Translation。
 *
 * 工作模式：
 *  - 模型未下载时 [translate] 会自动触发下载；
 *    如果想避免在用户没主动允许的情况下走流量，
 *    可在调用前用 [isAvailable] 判断或在"离线模型管理"页让用户手动下载。
 *  - ML Kit 内部会复用同一对语言的 [Translator] 实例（按 [TranslatorOptions] 缓存），
 *    我们这里也按 (src, tgt) 做了一层简单缓存避免重复创建。
 */
class OfflineTranslator(
    /** 仅在 WiFi 下下载模型 */
    private val requireWifi: Boolean = true,
) : TranslatorEngine {

    private val translatorCache = mutableMapOf<Pair<String, String>, Translator>()

    override suspend fun isAvailable(source: Language, target: Language): Boolean {
        // ML Kit 不直接提供"语言对是否支持"的查询，凡是 [Language] 里枚举到的都支持。
        // 这里始终返回 true，由 [translate] 实际下载/翻译时决定结果。
        if (source == target) return true
        return true
    }

    override suspend fun translate(
        source: Language,
        target: Language,
        text: String,
    ): TranslationResult {
        val trimmed = text.trim()
        if (trimmed.isEmpty() || source == target) {
            return TranslationResult(
                sourceText = trimmed,
                translatedText = trimmed,
                sourceLanguage = source,
                targetLanguage = target,
                fromOffline = true,
            )
        }

        val translator = obtainTranslator(source, target)
        try {
            // 1. 确保模型已下载到本地（如果已下载会立即返回）
            translator.downloadModelIfNeeded(downloadConditions()).awaitUnit()

            // 2. 真正执行翻译
            val translated = translator.translate(trimmed).await()

            return TranslationResult(
                sourceText = trimmed,
                translatedText = translated,
                sourceLanguage = source,
                targetLanguage = target,
                fromOffline = true,
            )
        } catch (e: Exception) {
            throw TranslateException(
                messageResId = R.string.err_translate_offline,
                detail = e.message,
                cause = e,
            )
        }
    }

    private fun obtainTranslator(source: Language, target: Language): Translator {
        val key = source.mlkitCode to target.mlkitCode
        return translatorCache.getOrPut(key) {
            Translation.getClient(
                TranslatorOptions.Builder()
                    .setSourceLanguage(source.mlkitCode)
                    .setTargetLanguage(target.mlkitCode)
                    .build()
            )
        }
    }

    private fun downloadConditions(): DownloadConditions {
        val builder = DownloadConditions.Builder()
        if (requireWifi) builder.requireWifi()
        return builder.build()
    }

    /** 释放所有缓存的 Translator（在 App 退出或不需要离线翻译时调） */
    fun close() {
        translatorCache.values.forEach { it.close() }
        translatorCache.clear()
    }
}

// —— 把 ML Kit 的 Task 转成 suspend 函数 ——

private suspend fun <T> Task<T>.await(): T = suspendCancellableCoroutine { cont ->
    addOnSuccessListener { cont.resume(it) }
    addOnFailureListener { cont.resumeWithException(it) }
    addOnCanceledListener { cont.cancel() }
}

private suspend fun Task<Void>.awaitUnit() {
    suspendCancellableCoroutine<Unit> { cont ->
        addOnSuccessListener { cont.resume(Unit) }
        addOnFailureListener { cont.resumeWithException(it) }
        addOnCanceledListener { cont.cancel() }
    }
}

/** 暴露一下：模型管理需要 [TranslateRemoteModel] 类型，这里给个工厂方法。 */
fun mlkitRemoteModelOf(language: Language): TranslateRemoteModel =
    TranslateRemoteModel.Builder(language.mlkitCode).build()
