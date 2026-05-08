package com.example.lcb.app.domain.model

import com.google.mlkit.nl.translate.TranslateLanguage

/**
 * 应用支持的语言枚举。
 *
 * 三种 code 共存的原因：
 *  - [code]：MyMemory 在线接口接受的 BCP-47 风格 code（中文用 zh-CN）
 *  - [mlkitCode]：ML Kit Translation API 接受的 code（中文用 zh）
 *  - [ttsLocale]：Android TTS 用的 java.util.Locale 标识
 *
 * Figma 顶部胶囊里显示的是 [displayName]（English / Korean），
 * App 语言设置列表里显示的是 [nativeName]（中文 / 한국어）。
 */
enum class Language(
    val code: String,
    val mlkitCode: String,
    val ttsLocale: String,
    val displayName: String,
    val nativeName: String,
) {
    English("en", TranslateLanguage.ENGLISH, "en-US", "English", "English"),
    ChineseSimplified("zh-CN", TranslateLanguage.CHINESE, "zh-CN", "Chinese", "简体中文"),
    Korean("ko", TranslateLanguage.KOREAN, "ko-KR", "Korean", "한국어"),
    Japanese("ja", TranslateLanguage.JAPANESE, "ja-JP", "Japanese", "日本語"),
    Spanish("es", TranslateLanguage.SPANISH, "es-ES", "Spanish", "Español"),
    French("fr", TranslateLanguage.FRENCH, "fr-FR", "French", "Français"),
    German("de", TranslateLanguage.GERMAN, "de-DE", "German", "Deutsch"),
    Italian("it", TranslateLanguage.ITALIAN, "it-IT", "Italian", "Italiano"),
    Russian("ru", TranslateLanguage.RUSSIAN, "ru-RU", "Russian", "Русский"),
    Portuguese("pt", TranslateLanguage.PORTUGUESE, "pt-PT", "Portuguese", "Português"),
    Arabic("ar", TranslateLanguage.ARABIC, "ar", "Arabic", "العربية"),
    Hindi("hi", TranslateLanguage.HINDI, "hi-IN", "Hindi", "हिन्दी"),
    Thai("th", TranslateLanguage.THAI, "th-TH", "Thai", "ไทย"),
    Vietnamese("vi", TranslateLanguage.VIETNAMESE, "vi-VN", "Vietnamese", "Tiếng Việt"),
    Indonesian("id", TranslateLanguage.INDONESIAN, "id-ID", "Indonesia", "Bahasa Indonesia"),
    Malay("ms", TranslateLanguage.MALAY, "ms-MY", "Melayu", "Bahasa Melayu"),
    Turkish("tr", TranslateLanguage.TURKISH, "tr-TR", "Turkish", "Türkçe"),
    Dutch("nl", TranslateLanguage.DUTCH, "nl-NL", "Dutch", "Nederlands"),
    Polish("pl", TranslateLanguage.POLISH, "pl-PL", "Polish", "Polski"),
    Ukrainian("uk", TranslateLanguage.UKRAINIAN, "uk-UA", "Ukrainian", "Українська"),
    Danish("da", TranslateLanguage.DANISH, "da-DK", "Danish", "Dansk"),
    ;

    companion object {
        /** 通过 MyMemory code 反查；找不到时回退到英文。 */
        fun fromCode(code: String?): Language =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: English

        /** 通过 ML Kit code 反查。 */
        fun fromMlkitCode(code: String?): Language =
            entries.firstOrNull { it.mlkitCode.equals(code, ignoreCase = true) } ?: English

        /** 默认源语言：英文。 */
        val DEFAULT_SOURCE: Language = English

        /** 默认目标语言：中文。 */
        val DEFAULT_TARGET: Language = ChineseSimplified
    }
}
