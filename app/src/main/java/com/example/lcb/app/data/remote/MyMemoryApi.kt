package com.example.lcb.app.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

/**
 * MyMemory 公益翻译接口。
 *
 *  - 文档：https://mymemory.translated.net/doc/spec.php
 *  - 限额：每天每 IP 5000 字（填邮箱可到 50000，参数 `de=email@example.com`）
 *  - 无需 API Key
 *
 * 用法：`GET /get?q=hello&langpair=en|zh-CN`
 */
interface MyMemoryApi {

    @GET("get")
    suspend fun translate(
        @Query("q") text: String,
        @Query("langpair") langPair: String, // 形如 "en|zh-CN"
        @Query("de") email: String? = null,  // 可选：填邮箱提升日额度到 5 万字
    ): MyMemoryResponse
}
