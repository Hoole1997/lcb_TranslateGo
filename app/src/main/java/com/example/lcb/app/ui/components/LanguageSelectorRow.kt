package com.example.lcb.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lcb.app.domain.model.Language
import com.example.lcb.app.ui.theme.LocalTranslateGoPalette
import com.example.lcb.app.ui.theme.PillShape
import com.example.lcb.app.ui.theme.TranslateGoTheme

/**
 * 顶部语言选择行：[源语言胶囊] ⇄ [目标语言胶囊]
 *
 * 设计参考 Figma 16956:3075 顶部那一行。
 */
@Composable
fun LanguageSelectorRow(
    source: Language,
    target: Language,
    modifier: Modifier = Modifier,
    onPickSource: () -> Unit = {},
    onPickTarget: () -> Unit = {},
    onSwap: () -> Unit = {},
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LanguagePill(
            language = source,
            modifier = Modifier.weight(1f),
            onClick = onPickSource,
        )
        SwapButton(onClick = onSwap)
        LanguagePill(
            language = target,
            modifier = Modifier.weight(1f),
            onClick = onPickTarget,
        )
    }
}

/** 单独的语言胶囊按钮：边框 + 显示语言名 + 下拉箭头 */
@Composable
private fun LanguagePill(
    language: Language,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val palette = LocalTranslateGoPalette.current
    Row(
        modifier = modifier
            .height(44.dp)
            .border(BorderStroke(1.dp, palette.divider), PillShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = language.displayName,
            style = MaterialTheme.typography.labelLarge,
            color = palette.textPrimary,
        )
        Icon(
            imageVector = Icons.Default.KeyboardArrowDown,
            contentDescription = null,
            tint = palette.textPrimary,
            modifier = Modifier.size(20.dp),
        )
    }
}

/** 中间圆形 swap 按钮 */
@Composable
private fun SwapButton(onClick: () -> Unit) {
    val palette = LocalTranslateGoPalette.current
    Box(
        modifier = Modifier
            .size(44.dp)
            .border(BorderStroke(1.dp, palette.divider), CircleShape)
            .background(MaterialTheme.colorScheme.background, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Default.SwapHoriz,
            contentDescription = "Swap",
            tint = palette.textPrimary,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LanguageSelectorRowPreview() {
    TranslateGoTheme {
        LanguageSelectorRow(
            source = Language.English,
            target = Language.Korean,
        )
    }
}
