package com.example.lcb.app.feature.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.lcb.app.data.prefs.SettingsRepository
import com.example.lcb.app.di.ServiceLocator
import com.example.lcb.app.domain.model.Language
import com.example.lcb.app.domain.translator.MlKitModelManager
import com.example.lcb.app.feature.translate.LanguagePickerData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** 首页 UI 状态。 */
data class HomeUiState(
    val source: Language = Language.DEFAULT_SOURCE,
    val target: Language = Language.DEFAULT_TARGET,
)

/**
 * 首页 ViewModel：负责"语言选择 + 交换 + 离线模型管理"。
 * 翻译功能放在文本/语音两个翻译页里。
 */
class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val settings: SettingsRepository = ServiceLocator.settings(application)
    private val modelManager: MlKitModelManager = ServiceLocator.modelManager()

    val uiState: StateFlow<HomeUiState> = combine(
        settings.sourceLanguage,
        settings.targetLanguage,
    ) { src, tgt -> HomeUiState(source = src, target = tgt) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000),
            initialValue = HomeUiState(),
        )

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

    init {
        refreshDownloadedModels()
    }

    fun swap() = viewModelScope.launch { settings.swapLanguages() }

    fun setSource(lang: Language) = viewModelScope.launch { settings.setSourceLanguage(lang) }

    fun setTarget(lang: Language) = viewModelScope.launch { settings.setTargetLanguage(lang) }

    fun downloadModel(lang: Language) = viewModelScope.launch {
        runCatching { modelManager.downloadModel(lang) }
            .onSuccess { _downloaded.update { it + lang } }
    }

    fun refreshDownloadedModels() = viewModelScope.launch {
        runCatching { modelManager.downloadedLanguages() }
            .onSuccess { _downloaded.value = it }
    }
}
