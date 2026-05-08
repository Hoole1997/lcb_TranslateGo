package com.example.lcb.app.domain.model

/**
 * 翻译结果。
 *
 * @param sourceText 用户输入的原文
 * @param translatedText 译文
 * @param transliteration 罗马音/拼音转写（暂未实现，预留字段；ML Kit 不提供，可选接入第三方）
 * @param sourceLanguage 实际使用的源语言（如果用户开启了"自动识别"，这里是识别后的具体语言）
 * @param targetLanguage 目标语言
 * @param fromOffline 是否走离线模型翻译（用于 UI 显示离线标识，可选）
 */
data class TranslationResult(
    val sourceText: String,
    val translatedText: String,
    val transliteration: String? = null,
    val sourceLanguage: Language,
    val targetLanguage: Language,
    val fromOffline: Boolean = false,
)
