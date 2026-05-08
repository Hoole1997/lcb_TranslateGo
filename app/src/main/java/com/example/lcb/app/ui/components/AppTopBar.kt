package com.example.lcb.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lcb.app.R
import com.example.lcb.app.ui.theme.LocalTranslateGoPalette
import com.example.lcb.app.ui.theme.TranslateGoTheme

/**
 * 通用顶栏。
 *
 * 与 Figma 中的导航栏对齐：
 *  - 左侧固定显示一个图标（菜单/返回二选一）
 *  - 中间标题水平居中
 *  - 右侧可选 [trailing]（如"Edit"按钮）
 *
 * @param title 标题文案
 * @param onMenu 点击左上 ☰ 菜单回调（与 onBack 互斥，优先使用 onBack）
 * @param onBack 点击左上 ← 返回回调
 * @param trailing 右上区域 Composable（用于 "Edit" / "Delete" 文字按钮）
 */
@Composable
fun AppTopBar(
    title: String,
    modifier: Modifier = Modifier,
    onMenu: (() -> Unit)? = null,
    onBack: (() -> Unit)? = null,
    showMenuHint: Boolean = false,
    trailing: @Composable (() -> Unit)? = null,
) {
    val palette = LocalTranslateGoPalette.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 8.dp),
    ) {
        // 左侧图标
        Box(modifier = Modifier.align(Alignment.CenterStart)) {
            when {
                onBack != null -> IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = palette.textPrimary,
                    )
                }
                onMenu != null -> IconButton(onClick = onMenu) {
                    Box {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = stringResource(R.string.cd_menu),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        if (showMenuHint) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = 2.dp, y = (-2).dp)
                                    .size(8.dp)
                                    .background(Color(0xFFE53935), CircleShape),
                            )
                        }
                    }
                }
                else -> Spacer(Modifier.size(48.dp))
            }
        }

        // 居中标题
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = palette.textPrimary,
            modifier = Modifier.align(Alignment.Center),
        )

        // 右侧 trailing
        Box(modifier = Modifier.align(Alignment.CenterEnd)) {
            if (trailing != null) trailing() else Spacer(Modifier.width(48.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AppTopBarPreview() {
    TranslateGoTheme {
        AppTopBar(title = "TranslateGo", onMenu = {})
    }
}
