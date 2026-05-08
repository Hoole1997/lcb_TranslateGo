package com.example.lcb.app.data.remote

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

/**
 * 全局唯一的 Retrofit 客户端工厂。
 *
 * 对外只暴露 [myMemoryApi] 这一个属性；其余实现细节都封在内部。
 * 如果以后要接入其他翻译/词典 API，再加一个属性即可。
 */
object RetrofitFactory {

    private const val MY_MEMORY_BASE_URL = "https://api.mymemory.translated.net/"

    private val json = Json {
        ignoreUnknownKeys = true   // 兼容 MyMemory 返回的多余字段
        coerceInputValues = true
    }

    private val okHttp: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    private val myMemoryRetrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(MY_MEMORY_BASE_URL)
            .client(okHttp)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    val myMemoryApi: MyMemoryApi by lazy { myMemoryRetrofit.create(MyMemoryApi::class.java) }
}
