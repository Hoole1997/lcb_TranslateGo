package com.example.lcb.app.domain.translator

import com.example.lcb.app.data.remote.MyMemoryApi
import com.example.lcb.app.R
import com.example.lcb.app.domain.model.Language
import com.example.lcb.app.domain.model.TranslationResult

/**
 * 在线翻译实现：基于 MyMemory（免费公益接口）。
 *
 * 注意：
 *  - 同源同目标语言时不调网络，直接返回原文（避免浪费日额度）。
 *  - 失败时抛 [TranslateException]，上层可降级到 [OfflineTranslator]。
 */
class OnlineTranslator(
    private val api: MyMemoryApi,
    /** 可选：填一个邮箱可以把日额度从 5000 字提升到 50000 字 */
    private val contactEmailProvider: suspend () -> String? = { null },
) : TranslatorEngine {

    override suspend fun isAvailable(source: Language, target: Language): Boolean = true

    override suspend fun translate(
        source: Language,
        target: Language,
        text: String,
    ): TranslationResult {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) {
            return TranslationResult(
                sourceText = text,
                translatedText = "",
                sourceLanguage = source,
                targetLanguage = target,
                fromOffline = false,
            )
        }
        if (source == target) {
            return TranslationResult(
                sourceText = trimmed,
                translatedText = trimmed,
                sourceLanguage = source,
                targetLanguage = target,
                fromOffline = false,
            )
        }

        val response = try {
            api.translate(
                text = trimmed,
                langPair = "${source.code}|${target.code}",
                email = contactEmailProvider()?.takeIf { it.isNotBlank() },
            )
        } catch (e: Exception) {
            throw TranslateException(
                messageResId = R.string.err_translate_online_request,
                detail = e.message,
                cause = e,
            )
        }

        if (response.responseStatus != 200 || response.responseData?.translatedText.isNullOrEmpty()) {
            throw TranslateException(
                messageResId = R.string.err_translate_service,
                detail = response.responseDetails?.takeIf { it.isNotBlank() },
            )
        }

        return TranslationResult(
            sourceText = trimmed,
            translatedText = response.responseData!!.translatedText.orEmpty(),
            sourceLanguage = source,
            targetLanguage = target,
            fromOffline = false,
        )
    }
}

/** 翻译过程中的统一异常类型，便于上层 catch。 */
class TranslateException(
    val messageResId: Int,
    val detail: String? = null,
    cause: Throwable? = null,
) : Exception(detail, cause)
