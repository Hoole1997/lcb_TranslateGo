package com.example.lcb.app.domain.translator

import com.example.lcb.app.domain.model.Language
import com.example.lcb.app.domain.model.TranslationResult

/**
 * 翻译引擎统一接口。
 *
 * 上层（ViewModel / Repository）只依赖这个接口，
 * 不关心具体走在线（MyMemory）还是离线（ML Kit）。
 *
 * 路由逻辑放在 [CompositeTranslator] 里。
 */
interface TranslatorEngine {

    /** 是否当前可用（如离线模型未下载、网络断开等情况返回 false） */
    suspend fun isAvailable(source: Language, target: Language): Boolean

    /** 执行一次翻译。失败时直接抛异常（让上层用 try/catch 或 Result 包装）。 */
    suspend fun translate(
        source: Language,
        target: Language,
        text: String,
    ): TranslationResult
}
