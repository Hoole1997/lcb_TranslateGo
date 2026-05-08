package com.example.lcb.app.feature.translate

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.lcb.app.R
import com.example.lcb.app.data.repo.TranslationRepository
import com.example.lcb.app.di.ServiceLocator
import com.example.lcb.app.domain.model.Language
import com.example.lcb.app.domain.model.TranslationResult
import com.example.lcb.app.domain.translator.MlKitModelManager
import com.example.lcb.app.domain.translator.TranslateException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** 翻译过程的 4 种状态。 */
sealed interface TranslateUiPhase {
    data object Idle : TranslateUiPhase
    data object Loading : TranslateUiPhase
    data class Success(val result: TranslationResult, val historyId: Long?) : TranslateUiPhase
    data class Error(val message: String) : TranslateUiPhase
}

data class TranslateUiState(
    val source: Language = Language.DEFAULT_SOURCE,
    val target: Language = Language.DEFAULT_TARGET,
    val inputText: String = "",
    val phase: TranslateUiPhase = TranslateUiPhase.Idle,
    val isFavorite: Boolean = false,
)

/** 给"语言选择弹层"用的派生状态。 */
data class LanguagePickerData(
    val offlineMode: Boolean = false,
    val downloaded: Set<Language> = emptySet(),
    val downloading: Set<Language> = emptySet(),
)

/**
 * 文本/语音翻译共用的 ViewModel。
 *
 * 用法：
 *  - UI 端用 [updateInput] 输入文本，内部 400ms 防抖后自动调 [submit]
 *  - 语音端识别完成后直接调 [translateImmediately]（不防抖）
 *  - [toggleFavorite]、[clear] 是页面交互
 */
class TranslateViewModel(application: Application) : AndroidViewModel(application) {

    private val repo: TranslationRepository = ServiceLocator.translationRepository(application)
    private val settings = ServiceLocator.settings(application)
    private val modelManager: MlKitModelManager = ServiceLocator.modelManager()
    private val app = application

    private val _uiState = MutableStateFlow(TranslateUiState())
    val uiState: StateFlow<TranslateUiState> = _uiState.asStateFlow()

    private val _downloaded = MutableStateFlow<Set<Language>>(emptySet())
    val pickerData: StateFlow<LanguagePickerData> = combine(
        settings.offlineMode,
        _downloaded.asStateFlow(),
        modelManager.downloadingLanguages,
    ) { offline, downloaded, downloading ->
        LanguagePickerData(offline, downloaded, downloading)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LanguagePickerData(),
    )

    private var debounceJob: Job? = null
    private var translateJob: Job? = null
    private var requestSeq: Long = 0L
    private var lastHistoryId: Long? = null

    init {
        viewModelScope.launch {
            val src = settings.sourceLanguage.first()
            val tgt = settings.targetLanguage.first()
            _uiState.update { it.copy(source = src, target = tgt) }
        }
        refreshDownloadedModels()
    }

    fun updateInput(text: String) {
        _uiState.update { it.copy(inputText = text) }
        debounceJob?.cancel()
        translateJob?.cancel()
        val seq = ++requestSeq
        if (text.isBlank()) {
            _uiState.update { it.copy(phase = TranslateUiPhase.Idle) }
            return
        }
        _uiState.update { it.copy(phase = TranslateUiPhase.Idle) }
        debounceJob = viewModelScope.launch {
            delay(400)
            startSubmit(seq)
        }
    }

    fun translateImmediately(text: String) {
        debounceJob?.cancel()
        translateJob?.cancel()
        val seq = ++requestSeq
        _uiState.update { it.copy(inputText = text) }
        startSubmit(seq)
    }

    private fun startSubmit(seq: Long) {
        translateJob?.cancel()
        translateJob = viewModelScope.launch { submit(seq) }
    }

    private suspend fun submit(seq: Long) {
        val current = _uiState.value
        val text = current.inputText.trim()
        if (text.isEmpty() || seq != requestSeq) return

        _uiState.update { it.copy(phase = TranslateUiPhase.Loading) }
        try {
            val src = settings.sourceLanguage.first()
            val tgt = settings.targetLanguage.first()
            if (seq != requestSeq) return
            _uiState.update {
                if (seq == requestSeq) it.copy(source = src, target = tgt) else it
            }
            val saved = repo.translateAndSave(src, tgt, text)
            if (seq == requestSeq && _uiState.value.inputText.trim() == text) {
                lastHistoryId = saved.historyId
                _uiState.update {
                    it.copy(
                        phase = TranslateUiPhase.Success(saved.result, historyId = saved.historyId),
                        isFavorite = false,
                    )
                }
            }
        } catch (_: CancellationException) {
            return
        } catch (e: Throwable) {
            if (seq == requestSeq && _uiState.value.inputText.trim() == text) {
                _uiState.update { it.copy(phase = TranslateUiPhase.Error(formatTranslateError(e))) }
            }
        }
    }

    private fun formatTranslateError(error: Throwable): String {
        if (error is TranslateException) {
            val message = app.getString(error.messageResId)
            val detail = error.detail?.takeIf { it.isNotBlank() }
            return if (detail == null) message else app.getString(
                R.string.err_translate_with_detail,
                message,
                detail,
            )
        }
        return error.message?.takeIf { it.isNotBlank() }
            ?: app.getString(R.string.err_translate_failed)
    }

    fun clear() {
        debounceJob?.cancel()
        translateJob?.cancel()
        requestSeq++
        lastHistoryId = null
        _uiState.update {
            it.copy(inputText = "", phase = TranslateUiPhase.Idle, isFavorite = false)
        }
    }

    fun toggleFavorite() = viewModelScope.launch {
        val historyId = when (val phase = _uiState.value.phase) {
            is TranslateUiPhase.Success -> phase.historyId ?: lastHistoryId
            else -> lastHistoryId
        } ?: return@launch
        val favorite = !_uiState.value.isFavorite
        repo.toggleFavorite(historyId, favorite)
        _uiState.update { it.copy(isFavorite = favorite) }
    }

    fun swap() = viewModelScope.launch {
        debounceJob?.cancel()
        translateJob?.cancel()
        val current = _uiState.value
        val oldSource = current.source
        val oldTarget = current.target
        settings.swapLanguages()

        when (val phase = current.phase) {
            is TranslateUiPhase.Success -> {
                val swappedResult = TranslationResult(
                    sourceText = phase.result.translatedText,
                    translatedText = phase.result.sourceText,
                    transliteration = null,
                    sourceLanguage = oldTarget,
                    targetLanguage = oldSource,
                    fromOffline = phase.result.fromOffline,
                )
                lastHistoryId = null
                requestSeq++
                _uiState.update {
                    it.copy(
                        source = oldTarget,
                        target = oldSource,
                        inputText = phase.result.translatedText,
                        phase = TranslateUiPhase.Success(swappedResult, historyId = null),
                        isFavorite = false,
                    )
                }
            }
            else -> {
                _uiState.update {
                    it.copy(
                        source = oldTarget,
                        target = oldSource,
                        isFavorite = false,
                    )
                }
                val text = current.inputText
                if (text.isNotBlank()) translateImmediately(text)
            }
        }
    }

    // —— 语言选择相关 ——

    fun pickSource(lang: Language) = viewModelScope.launch {
        settings.setSourceLanguage(lang)
        _uiState.update { it.copy(source = lang) }
        if (_uiState.value.inputText.isNotBlank()) translateImmediately(_uiState.value.inputText)
    }

    fun pickTarget(lang: Language) = viewModelScope.launch {
        settings.setTargetLanguage(lang)
        _uiState.update { it.copy(target = lang) }
        if (_uiState.value.inputText.isNotBlank()) translateImmediately(_uiState.value.inputText)
    }

    fun downloadModel(lang: Language) = viewModelScope.launch {
        runCatching { modelManager.downloadModel(lang) }
            .onSuccess { _downloaded.update { it + lang } }
    }

    fun refreshDownloadedModels() = viewModelScope.launch {
        runCatching { modelManager.downloadedLanguages() }
            .onSuccess { _downloaded.value = it }
    }
}
