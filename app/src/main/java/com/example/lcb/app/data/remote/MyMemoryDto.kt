package com.example.lcb.app.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * MyMemory `/get` 接口的响应 DTO。
 *
 * 实际返回字段比这个多，这里只取我们需要的。kotlinx.serialization 默认忽略未知字段。
 *
 * 示例响应（成功）：
 * ```
 * {
 *   "responseData": { "translatedText": "你好", "match": 0.85 },
 *   "responseStatus": 200,
 *   "responseDetails": ""
 * }
 * ```
 */
@Serializable
data class MyMemoryResponse(
    @SerialName("responseData") val responseData: ResponseData? = null,
    @SerialName("responseStatus") val responseStatus: Int = 0,
    @SerialName("responseDetails") val responseDetails: String? = null,
) {
    @Serializable
    data class ResponseData(
        @SerialName("translatedText") val translatedText: String? = null,
        @SerialName("match") val match: Double? = null,
    )
}
