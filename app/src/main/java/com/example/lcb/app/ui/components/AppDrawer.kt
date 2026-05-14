package com.example.lcb.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lcb.app.R
import com.example.lcb.app.ui.theme.CardShape
import com.example.lcb.app.ui.theme.LocalTranslateGoPalette
import com.example.lcb.app.ui.theme.TranslateGoTheme

/**
 * 侧边抽屉内容（外层 [androidx.compose.material3.ModalNavigationDrawer] 的 drawerContent）。
 *
 * 对应 Figma 17008:383。
 *
 * @param appLanguageDisplay 当前 App 语言显示文本（如 "English"）
 */
@Composable
fun AppDrawer(
    modifier: Modifier = Modifier,
    appLanguageDisplay: String = "English",
    onFavoriteClick: () -> Unit = {},
    onHistoryClick: () -> Unit = {},
    onOfflineClick: () -> Unit = {},
    onLanguageClick: () -> Unit = {},
    onEmailClick: () -> Unit = {},
    showEmailHint: Boolean = false,
    onFeedbackClick: () -> Unit = {},
    onAboutClick: () -> Unit = {},
) {
    val palette = LocalTranslateGoPalette.current

    Surface(
        modifier = modifier
            .fillMaxHeight()
            .width(280.dp),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 60.dp),
        ) {
            Text(
                text = stringResource(R.string.drawer_welcome_to),
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "${stringResource(R.string.app_name)}: ${stringResource(R.string.drawer_app_subtitle)}",
                style = MaterialTheme.typography.titleMedium,
                color = palette.textPrimary,
            )
            Spacer(Modifier.height(20.dp))

            // 两张并排的快速入口卡
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickEntryCard(
                    icon = Icons.Default.Star,
                    iconTint = MaterialTheme.colorScheme.primary,
                    label = stringResource(R.string.drawer_quick_favorite),
                    modifier = Modifier.weight(1f),
                    onClick = onFavoriteClick,
                )
                QuickEntryCard(
                    icon = Icons.Default.History,
                    iconTint = MaterialTheme.colorScheme.primary,
                    label = stringResource(R.string.drawer_quick_history),
                    modifier = Modifier.weight(1f),
                    onClick = onHistoryClick,
                )
            }

            Spacer(Modifier.height(28.dp))
            Text(
                text = stringResource(R.string.drawer_section_settings),
                style = MaterialTheme.typography.titleSmall,
                color = palette.textPrimary,
            )
            Spacer(Modifier.height(8.dp))

            DrawerSettingRow(
                icon = Icons.Default.Wifi,
                label = stringResource(R.string.drawer_setting_offline),
                onClick = onOfflineClick,
            )
            DrawerSettingRow(
                icon = Icons.Default.Language,
                label = stringResource(R.string.drawer_setting_language),
                trailing = appLanguageDisplay,
                onClick = onLanguageClick,
            )
            DrawerSettingRow(
                icon = Icons.Default.Mail,
                label = stringResource(R.string.drawer_setting_email),
                showHint = showEmailHint,
                onClick = onEmailClick,
            )
            DrawerSettingRow(
                icon = Icons.Default.RateReview,
                label = stringResource(R.string.drawer_setting_feedback),
                onClick = onFeedbackClick,
            )
            DrawerSettingRow(
                icon = Icons.Default.Info,
                label = stringResource(R.string.drawer_setting_about),
                onClick = onAboutClick,
            )

            Spacer(Modifier.weight(1f))
        }
    }
}

/** 抽屉里的快速入口卡（浅蓝色底色 + 图标 + 标签） */
@Composable
private fun QuickEntryCard(
    icon: ImageVector,
    iconTint: Color,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val palette = LocalTranslateGoPalette.current
    Row(
        modifier = modifier
            .height(48.dp)
            .background(palette.primaryLight, CardShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(20.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
    }
}

/** 抽屉里的单行设置项 */
@Composable
private fun DrawerSettingRow(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    trailing: String? = null,
    showHint: Boolean = false,
    onClick: () -> Unit,
) {
    val palette = LocalTranslateGoPalette.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = palette.textPrimary,
            modifier = Modifier.size(20.dp),
        )
        Box(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textPrimary,
            )
            if (showHint) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = 64.dp, y = 0.dp)
                        .size(8.dp)
                        .background(Color(0xFFE53935), CircleShape),
                )
            }
        }
        if (trailing != null) {
            Text(
                text = trailing,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AppDrawerPreview() {
    TranslateGoTheme {
        AppDrawer()
    }
}
