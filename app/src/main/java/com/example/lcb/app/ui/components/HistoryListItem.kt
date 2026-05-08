package com.example.lcb.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lcb.app.data.db.HistoryEntity
import com.example.lcb.app.ui.theme.LocalTranslateGoPalette
import com.example.lcb.app.ui.theme.TranslateGoTheme

/**
 * 历史记录单行。
 *
 * 对应 Figma 17015:1966 / 2018：
 *  - 普通态：右侧显示收藏星（点击可切换）
 *  - 编辑态（[editMode] = true）：右侧显示圆形复选框，点击整行进行勾选/取消
 *
 * @param item 数据行
 * @param editMode 是否处于编辑态
 * @param selected 编辑态下是否已选中
 */
@Composable
fun HistoryListItem(
    item: HistoryEntity,
    modifier: Modifier = Modifier,
    editMode: Boolean = false,
    selected: Boolean = false,
    onClick: () -> Unit = {},
    onToggleFavorite: () -> Unit = {},
    onToggleSelect: () -> Unit = {},
) {
    val palette = LocalTranslateGoPalette.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable {
                if (editMode) onToggleSelect() else onClick()
            }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.sourceText,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textPrimary,
                maxLines = 1,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = item.translatedText,
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary,
                maxLines = 1,
            )
        }

        Spacer(Modifier.size(12.dp))

        if (editMode) {
            SelectCheckbox(checked = selected)
        } else {
            Icon(
                imageVector = if (item.isFavorite) Icons.Filled.Star else Icons.Filled.StarBorder,
                contentDescription = "Favorite",
                tint = if (item.isFavorite) palette.favoriteStar else palette.textSecondary,
                modifier = Modifier
                    .size(24.dp)
                    .clickable(onClick = onToggleFavorite),
            )
        }
    }
}

@Composable
private fun SelectCheckbox(checked: Boolean) {
    val palette = LocalTranslateGoPalette.current
    Box(
        modifier = Modifier
            .size(22.dp)
            .border(1.dp, if (checked) MaterialTheme.colorScheme.primary else palette.textSecondary, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (checked) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .background(MaterialTheme.colorScheme.primary, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}

/** 列表分割线（基本是底部一根细线） */
@Composable
fun HistoryRowDivider() {
    HorizontalDivider(
        color = LocalTranslateGoPalette.current.divider,
        thickness = 0.5.dp,
        modifier = Modifier.padding(start = 16.dp),
    )
}

@Preview(showBackground = true)
@Composable
private fun HistoryListItemPreview() {
    TranslateGoTheme {
        Column {
            HistoryListItem(
                item = HistoryEntity(
                    sourceLangCode = "es",
                    targetLangCode = "zh-CN",
                    sourceText = "Hola",
                    translatedText = "你好",
                    isFavorite = true,
                ),
            )
            HistoryRowDivider()
            HistoryListItem(
                item = HistoryEntity(
                    sourceLangCode = "es",
                    targetLangCode = "zh-CN",
                    sourceText = "Hola",
                    translatedText = "你好",
                ),
                editMode = true,
                selected = true,
            )
        }
    }
}
