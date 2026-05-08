package com.example.lcb.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lcb.app.R
import com.example.lcb.app.domain.model.Language
import com.example.lcb.app.domain.model.TranslationResult
import com.example.lcb.app.ui.theme.LocalTranslateGoPalette
import com.example.lcb.app.ui.theme.TranslatedTextStyle
import com.example.lcb.app.ui.theme.TranslateGoTheme

/**
 * 翻译结果卡片（上方原文区 + 下方译文区 + 底部操作行）。
 *
 * 对应 Figma 16960:3300 / 3383 / 16964:4047 共享的核心区块。
 *
 * @param isSpeaking 是否正在播放译文 TTS（用于切换播放图标的高亮态）
 * @param isFavorite 是否已收藏
 * @param onSpeak 点击译文播放
 * @param onCopy 复制译文
 * @param onFavorite 切换收藏
 * @param onShare 分享
 * @param onDismiss 顶部 X 按钮，清空原文回到输入态
 */
@Composable
fun TranslationResultCard(
    result: TranslationResult,
    modifier: Modifier = Modifier,
    isSpeaking: Boolean = false,
    isFavorite: Boolean = false,
    onSpeakSource: () -> Unit = {},
    onCopySource: () -> Unit = {},
    onSpeak: () -> Unit = {},
    onCopy: () -> Unit = {},
    onFavorite: () -> Unit = {},
    onShare: () -> Unit = {},
    onDismiss: () -> Unit = {},
) {
    val palette = LocalTranslateGoPalette.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
    ) {
        // —— 原文区 ——
        Text(
            text = result.sourceLanguage.displayName,
            style = MaterialTheme.typography.bodySmall,
            color = palette.textSecondary,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = result.sourceText,
            style = MaterialTheme.typography.bodyLarge,
            color = palette.textPrimary,
        )
        Spacer(Modifier.height(12.dp))
        Row(
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            ActionIconButton(
                icon = Icons.AutoMirrored.Filled.VolumeUp,
                contentDescription = stringResource(R.string.cd_play_source),
                onClick = onSpeakSource,
            )
            ActionIconButton(
                icon = Icons.Filled.ContentCopy,
                contentDescription = stringResource(R.string.cd_copy_source),
                onClick = onCopySource,
            )
            Spacer(Modifier.weight(1f))
            ActionIconButton(
                icon = Icons.Filled.Close,
                contentDescription = stringResource(R.string.cd_clear),
                onClick = onDismiss,
            )
        }

        Spacer(Modifier.height(16.dp))
        HorizontalDivider(color = palette.divider)
        Spacer(Modifier.height(16.dp))

        // —— 译文区 ——
        Row(
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = result.targetLanguage.displayName,
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary,
            )
            EngineBadge(fromOffline = result.fromOffline)
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = result.translatedText,
            style = TranslatedTextStyle,
            color = palette.translatedText,
            fontWeight = FontWeight.Bold,
        )

        // 转写（罗马音/拼音），有就显示
        if (!result.transliteration.isNullOrBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = result.transliteration,
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary,
            )
        }

        Spacer(Modifier.height(16.dp))

        // —— 操作行：播放/复制/收藏/分享 ——
        Row(
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            ActionIconButton(
                icon = Icons.AutoMirrored.Filled.VolumeUp,
                contentDescription = stringResource(R.string.cd_play),
                active = isSpeaking,
                onClick = onSpeak,
            )
            ActionIconButton(
                icon = Icons.Filled.ContentCopy,
                contentDescription = stringResource(R.string.cd_copy),
                onClick = onCopy,
            )
            ActionIconButton(
                icon = if (isFavorite) Icons.Filled.Star else Icons.Filled.StarBorder,
                contentDescription = stringResource(R.string.cd_favorite),
                onClick = onFavorite,
                active = isFavorite,
                activeTint = palette.favoriteStar,
            )
            ActionIconButton(
                icon = Icons.Filled.Share,
                contentDescription = stringResource(R.string.cd_share),
                onClick = onShare,
            )
        }
    }
}

/**
 * 显示当前结果的来源引擎："离线" / "在线"。
 *
 * 让用户能在 UI 上一眼确认离线开关是否真的生效。
 */
@Composable
private fun EngineBadge(fromOffline: Boolean) {
    val (label, bg, fg) = if (fromOffline) {
        Triple(stringResource(R.string.badge_offline), androidx.compose.ui.graphics.Color(0xFFE8F5E9), androidx.compose.ui.graphics.Color(0xFF2E7D32))
    } else {
        Triple(stringResource(R.string.badge_online), androidx.compose.ui.graphics.Color(0xFFE3F2FD), androidx.compose.ui.graphics.Color(0xFF1565C0))
    }
    Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = fg,
        modifier = Modifier
            .background(bg, RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp),
    )
}

@Preview(showBackground = true)
@Composable
private fun TranslationResultCardPreview() {
    TranslateGoTheme {
        TranslationResultCard(
            result = TranslationResult(
                sourceText = "Hello, my name is Lucy.",
                translatedText = "안녕하세요, 저는 루시입니다.",
                transliteration = "Annyeonghaseyo, jeoneun rusiimnida.",
                sourceLanguage = Language.English,
                targetLanguage = Language.Korean,
            ),
            isFavorite = true,
            isSpeaking = false,
        )
    }
}
