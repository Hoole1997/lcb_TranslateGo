package com.example.lcb.app.domain.tts

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import com.example.lcb.app.R
import com.example.lcb.app.domain.model.Language
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

/**
 * 文字转语音管理器。
 *
 * 关键设计：
 *  - [TextToSpeech] 初始化是异步的，第一次构造后几百毫秒内 [speak] 会"丢请求"。
 *    本类用 [pendingSpeak] 兜住一次"等引擎就绪后回放"，避免用户首次点击没反应。
 *  - 当前 TTS 引擎不支持目标语言时，过去的实现是静默 return；现在通过 [errors]
 *    把原因抛给 UI 显示 Toast（已在 [TextTranslateScreen]/[VoiceTranslateScreen] 接入）。
 *  - 进入 [speak] 立即把 [isSpeaking] 翻 true，不再死等 onStart 回调（部分设备会延迟）。
 */
class TtsManager(context: Context) {

    private val appContext = context.applicationContext

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    /** 失败原因（"该语言未安装 TTS 数据" 等），UI 端订阅展示提示。 */
    private val _errors = MutableSharedFlow<String>(
        extraBufferCapacity = 4,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    val errors: SharedFlow<String> = _errors.asSharedFlow()

    private var tts: TextToSpeech? = null
    private var ready: Boolean = false

    /** 引擎就绪前的待播放请求（只保留最后一个，避免回放过期内容） */
    private var pendingSpeak: Pair<String, Language>? = null

    init {
        tts = TextToSpeech(appContext) { status ->
            ready = status == TextToSpeech.SUCCESS
            Log.i(TAG, "TTS init status=$status ready=$ready")
            if (!ready) {
                _errors.tryEmit(appContext.getString(R.string.err_tts_engine_not_available))
                return@TextToSpeech
            }
            // 引擎刚就绪，回放最近一次被丢掉的请求
            pendingSpeak?.let { (text, lang) ->
                pendingSpeak = null
                Log.i(TAG, "replay pending speak lang=${lang.code}")
                doSpeak(text, lang)
            }
        }.apply {
            setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    _isSpeaking.value = true
                }

                override fun onDone(utteranceId: String?) {
                    _isSpeaking.value = false
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    Log.w(TAG, "TTS onError(legacy) id=$utteranceId")
                    _isSpeaking.value = false
                    _errors.tryEmit(appContext.getString(R.string.err_tts_playback_failed))
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    Log.w(TAG, "TTS onError id=$utteranceId code=$errorCode")
                    _isSpeaking.value = false
                    _errors.tryEmit(appContext.getString(R.string.err_tts_playback_failed_code, errorCode))
                }
            })
        }
    }

    /** 播放一段文字，自动按目标语言切换 TTS Locale。 */
    fun speak(text: String, language: Language) {
        if (text.isBlank()) return
        if (!ready) {
            // 引擎还没初始化好，先记下，就绪后自动回放
            Log.i(TAG, "speak deferred (not ready) lang=${language.code}")
            pendingSpeak = text to language
            return
        }
        doSpeak(text, language)
    }

    private fun doSpeak(text: String, language: Language) {
        val engine = tts ?: return

        val locale = Locale.forLanguageTag(language.ttsLocale)
        val result = engine.setLanguage(locale)
        Log.i(TAG, "setLanguage tag=${language.ttsLocale} result=$result")
        when (result) {
            TextToSpeech.LANG_MISSING_DATA -> {
                _isSpeaking.value = false
                _errors.tryEmit(appContext.getString(R.string.err_tts_data_missing, language.displayName))
                return
            }
            TextToSpeech.LANG_NOT_SUPPORTED -> {
                _isSpeaking.value = false
                _errors.tryEmit(appContext.getString(R.string.err_tts_language_not_supported, language.displayName))
                return
            }
        }

        // 立即翻 true，不依赖 onStart（部分设备会延迟回调，导致按钮高亮不变）
        _isSpeaking.value = true
        val utteranceId = "tts_${System.currentTimeMillis()}"
        val rc = engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        Log.i(TAG, "speak rc=$rc id=$utteranceId len=${text.length}")
        if (rc == TextToSpeech.ERROR) {
            _isSpeaking.value = false
            _errors.tryEmit(appContext.getString(R.string.err_tts_speak_call_failed))
        }
    }

    fun stop() {
        tts?.stop()
        _isSpeaking.value = false
        pendingSpeak = null
    }

    fun release() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        ready = false
        pendingSpeak = null
    }

    private companion object {
        const val TAG = "TranslateGo/TTS"
    }
}
