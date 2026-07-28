package com.example.lcb.app.feature.translate

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import android.widget.Toast
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lcb.app.R
import com.example.lcb.app.ad.AdPositions
import com.example.lcb.app.di.ServiceLocator
import com.example.lcb.app.ui.components.AppTopBar
import com.example.lcb.app.ui.components.BusinessNativeAd
import com.example.lcb.app.ui.components.LanguagePickerSheet
import com.example.lcb.app.ui.components.LanguageSelectorRow
import com.example.lcb.app.ui.components.TranslationResultCard
import com.example.lcb.app.ui.theme.LocalTranslateGoPalette
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import java.util.Locale

private const val SPEECH_TAG = "TranslateGo/Speech"

/**
 * 语音翻译页（Figma 16964:4047）。
 *
 * 流程：
 *  1. 进入页面，请求 RECORD_AUDIO 权限
 *  2. 点底部蓝色波形按钮开始录音 / 再点一次停止
 *  3. SpeechRecognizer 识别完成 → 触发翻译 → 显示结果
 *
 * 这里启用了 partial results 实时把识别中的片段反显出来——用户能直观确认麦克风
 * 在真的采集；同时通过 onRmsChanged 拿到声压驱动波形按钮的呼吸幅度。
 */
@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun VoiceTranslateScreen(
    onBack: () -> Unit,
    viewModel: TranslateViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val pickerData by viewModel.pickerData.collectAsState()
    val palette = LocalTranslateGoPalette.current
    val context = LocalContext.current

    val tts = remember { ServiceLocator.ttsManager(context) }
    val isSpeaking by tts.isSpeaking.collectAsState()

    LaunchedEffect(tts) {
        tts.errors.collect { msg -> Toast.makeText(context, msg, Toast.LENGTH_SHORT).show() }
    }
    LaunchedEffect(Unit) { viewModel.refreshDownloadedModels() }

    val micPermission = rememberPermissionState(Manifest.permission.RECORD_AUDIO)

    var pickerForSource by remember { mutableStateOf<Boolean?>(null) }
    var listening by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var partialText by remember { mutableStateOf("") }
    var voiceLevel by remember { mutableStateOf(0f) } // 0..1

    val recognizer = remember {
        val available = SpeechRecognizer.isRecognitionAvailable(context)
        Log.i(SPEECH_TAG, "isRecognitionAvailable=$available")
        if (available) SpeechRecognizer.createSpeechRecognizer(context) else null
    }

    DisposableEffect(recognizer) {
        recognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                Log.i(SPEECH_TAG, "onReadyForSpeech")
            }

            override fun onBeginningOfSpeech() {
                Log.i(SPEECH_TAG, "onBeginningOfSpeech")
            }

            override fun onRmsChanged(rmsdB: Float) {
                // rmsdB 大致 -2 到 10 dB，归一化到 0..1 给波形按钮
                val norm = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
                voiceLevel = norm
            }

            override fun onBufferReceived(buffer: ByteArray?) {}

            override fun onEndOfSpeech() {
                Log.i(SPEECH_TAG, "onEndOfSpeech")
                listening = false
                voiceLevel = 0f
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val list = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val text = list?.firstOrNull().orEmpty()
                if (text.isNotBlank()) {
                    partialText = text
                    Log.d(SPEECH_TAG, "partial=$text")
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) {}

            override fun onError(errorCode: Int) {
                listening = false
                voiceLevel = 0f
                val msg = mapSpeechError(context, errorCode)
                Log.w(SPEECH_TAG, "onError code=$errorCode msg=$msg")
                error = msg
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            }

            override fun onResults(results: Bundle?) {
                listening = false
                voiceLevel = 0f
                val list = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val text = list?.firstOrNull().orEmpty()
                Log.i(SPEECH_TAG, "onResults text=\"$text\"")
                partialText = ""
                if (text.isNotBlank()) {
                    error = null
                    viewModel.translateImmediately(text)
                } else {
                    error = context.getString(R.string.voice_no_content)
                    Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
                }
            }
        })
        onDispose { recognizer?.destroy() }
    }

    fun startListening() {
        if (recognizer == null) {
            error = context.getString(R.string.voice_no_service)
            Toast.makeText(context, error, Toast.LENGTH_LONG).show()
            return
        }
        error = null
        partialText = ""
        val locale = state.source.ttsLocale
        Log.i(SPEECH_TAG, "startListening locale=$locale")
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, locale)
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE,
                Locale.forLanguageTag(locale).toLanguageTag(),
            )
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, context.packageName)
        }
        listening = true
        recognizer.startListening(intent)
    }

    fun toggleListening() {
        if (listening) {
            Log.i(SPEECH_TAG, "stopListening (user)")
            recognizer?.stopListening()
            listening = false
            voiceLevel = 0f
        } else {
            if (micPermission.status.isGranted) {
                startListening()
            } else {
                Log.i(SPEECH_TAG, "request RECORD_AUDIO permission")
                micPermission.launchPermissionRequest()
            }
        }
    }

    // 权限授予后自动开录，避免"点击 → 弹框 → 同意 → 又得再点一次"
    LaunchedEffect(micPermission.status.isGranted) {
        if (micPermission.status.isGranted && !listening && state.phase is TranslateUiPhase.Idle) {
            // 不主动开始，只在用户已经点过一次 mic 按钮但被权限拦下的情况下才生效——
            // 这里靠 UI 的下一次手动点击触发即可，避免一进页面就开录的副作用。
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding(),
    ) {
        AppTopBar(title = stringResource(R.string.screen_voice_translate_title), onBack = onBack)
        Spacer(Modifier.height(8.dp))
        LanguageSelectorRow(
            source = state.source,
            target = state.target,
            onPickSource = { pickerForSource = true },
            onPickTarget = { pickerForSource = false },
            onSwap = { viewModel.swap() },
        )
        Spacer(Modifier.height(16.dp))
        HorizontalDivider(color = palette.divider)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
            Spacer(Modifier.height(16.dp))
            when (val phase = state.phase) {
                TranslateUiPhase.Idle -> {
                    when {
                        listening && partialText.isNotEmpty() -> LiveTranscript(partialText)
                        listening -> CenteredHint(
                            stringResource(R.string.voice_listening_with_lang, state.source.displayName)
                        )
                        error != null -> ErrorBanner(error!!)
                        else -> CenteredHint(stringResource(R.string.voice_tap_to_start))
                    }
                }
                TranslateUiPhase.Loading -> CenteredHint(stringResource(R.string.voice_translating))
                is TranslateUiPhase.Error -> ErrorBanner(phase.message)
                is TranslateUiPhase.Success -> {
                    TranslationResultCard(
                        result = phase.result,
                        isSpeaking = isSpeaking,
                        isFavorite = state.isFavorite,
                        onSpeakSource = { tts.speak(phase.result.sourceText, phase.result.sourceLanguage) },
                        onCopySource = { copyToClipboardVoice(context, phase.result.sourceText) },
                        onSpeak = {
                            if (isSpeaking) tts.stop()
                            else tts.speak(phase.result.translatedText, phase.result.targetLanguage)
                        },
                        onCopy = { copyToClipboardVoice(context, phase.result.translatedText) },
                        onFavorite = { viewModel.toggleFavorite() },
                        onShare = { shareTextVoice(context, phase.result.translatedText) },
                        onDismiss = { viewModel.clear() },
                    )
                    Spacer(Modifier.height(16.dp))
                    BusinessNativeAd(
                        position = AdPositions.VOICE_TRANSLATE_RESULT,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        adKey = phase.historyId ?: phase.result.translatedText,
                    )
                    Spacer(Modifier.height(24.dp))
                }
            }
        }

        // 底部波形按钮（声压驱动呼吸幅度）
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp),
            contentAlignment = Alignment.Center,
        ) {
            VoiceWaveButtonReactive(
                isListening = listening,
                level = voiceLevel,
                onClick = ::toggleListening,
            )
        }
    }

    pickerForSource?.let { isSource ->
        LanguagePickerSheet(
            visible = true,
            title = stringResource(
                if (isSource) R.string.picker_title_source else R.string.picker_title_target
            ),
            selected = if (isSource) state.source else state.target,
            offlineMode = pickerData.offlineMode,
            downloaded = pickerData.downloaded,
            downloading = pickerData.downloading,
            onPick = { lang ->
                if (isSource) viewModel.pickSource(lang) else viewModel.pickTarget(lang)
            },
            onRequestDownload = { viewModel.downloadModel(it) },
            onDismiss = { pickerForSource = null },
        )
    }
}

/** 实时识别中的部分结果——让用户即时看到"麦克风在工作"。 */
@Composable
private fun LiveTranscript(text: String) {
    val palette = LocalTranslateGoPalette.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = palette.textPrimary,
        )
    }
}

/** 声压驱动的波形按钮（替换原来纯节奏呼吸版）。 */
@Composable
private fun VoiceWaveButtonReactive(
    isListening: Boolean,
    level: Float,
    onClick: () -> Unit,
) {
    // 声压做插值，让动效跟得上但不抖
    val animatedLevel by animateFloatAsState(
        targetValue = if (isListening) level else 0f,
        label = "voiceLevel",
    )
    val outerScale = if (isListening) 1f + animatedLevel * 0.4f else 1f
    val outerAlpha = if (isListening) 0.2f + animatedLevel * 0.4f else 0.18f

    Box(
        modifier = Modifier.size(120.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size((92 * outerScale).dp)
                .alpha(outerAlpha)
                .background(MaterialTheme.colorScheme.primary, CircleShape),
        )
        Box(
            modifier = Modifier
                .size(64.dp)
                .background(MaterialTheme.colorScheme.primary, CircleShape)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.GraphicEq,
                contentDescription = stringResource(
                    if (isListening) R.string.cd_listening else R.string.cd_tap_to_speak
                ),
                tint = Color.White,
                modifier = Modifier.size(28.dp),
            )
        }
    }
}

@Composable
private fun CenteredHint(text: String) {
    val palette = LocalTranslateGoPalette.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textSecondary,
        )
    }
}

@Composable
private fun ErrorBanner(message: String) {
    val palette = LocalTranslateGoPalette.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.dangerRed,
        )
    }
}

private fun copyToClipboardVoice(context: Context, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    cm.setPrimaryClip(ClipData.newPlainText("translation", text))
}

private fun shareTextVoice(context: Context, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "Share"))
}

private fun mapSpeechError(context: Context, code: Int): String = when (code) {
    SpeechRecognizer.ERROR_AUDIO -> context.getString(R.string.err_speech_audio)
    SpeechRecognizer.ERROR_CLIENT -> context.getString(R.string.err_speech_client)
    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> context.getString(R.string.err_speech_permissions)
    SpeechRecognizer.ERROR_NETWORK -> context.getString(R.string.err_speech_network)
    SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> context.getString(R.string.err_speech_network_timeout)
    SpeechRecognizer.ERROR_NO_MATCH -> context.getString(R.string.err_speech_no_match)
    SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> context.getString(R.string.err_speech_busy)
    SpeechRecognizer.ERROR_SERVER -> context.getString(R.string.err_speech_server)
    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> context.getString(R.string.err_speech_timeout)
    else -> context.getString(R.string.err_speech_general, code)
}
