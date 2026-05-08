package com.example.lcb.app.feature.settings

import android.app.Application
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lcb.app.R
import com.example.lcb.app.di.ServiceLocator
import com.example.lcb.app.ui.components.AppTopBar
import com.example.lcb.app.ui.components.LanguageRadioItem
import com.example.lcb.app.ui.theme.LocalTranslateGoPalette
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** App 内 UI 语言选项（仅控制界面文案；翻译能力的语言列表见 [Language]）。 */
private data class AppLocale(val tag: String, val display: String)

private val SUPPORTED_APP_LOCALES = listOf(
    AppLocale("en", "English"),
    AppLocale("zh-CN", "简体中文"),
    AppLocale("ja", "日本語"),
    AppLocale("ko", "한국어"),
    AppLocale("id", "Indonesia"),
    AppLocale("ms", "Melayu"),
    AppLocale("de", "Deutsch"),
    AppLocale("fr", "Français"),
    AppLocale("es", "Español"),
    AppLocale("vi", "Tiếng Việt"),
)

class AppLanguageViewModel(application: Application) : AndroidViewModel(application) {
    private val settings = ServiceLocator.settings(application)
    val currentTag = settings.appLocaleTag.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = null,
    )

    fun choose(tag: String) = viewModelScope.launch {
        settings.setAppLocaleTag(tag)
    }
}

/** App 语言设置页（Figma 17012:597）。 */
@Composable
fun AppLanguageScreen(
    onBack: () -> Unit,
    viewModel: AppLanguageViewModel = viewModel(),
) {
    val palette = LocalTranslateGoPalette.current
    val current by viewModel.currentTag.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding(),
    ) {
        AppTopBar(title = stringResource(R.string.screen_choose_language_title), onBack = onBack)
        Text(
            text = stringResource(R.string.choose_lang_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textPrimary,
            modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 12.dp),
        )
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(SUPPORTED_APP_LOCALES, key = { it.tag }) { locale ->
                LanguageRadioItem(
                    label = locale.display,
                    selected = current?.equals(locale.tag, ignoreCase = true) == true,
                    onClick = { viewModel.choose(locale.tag) },
                )
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}
