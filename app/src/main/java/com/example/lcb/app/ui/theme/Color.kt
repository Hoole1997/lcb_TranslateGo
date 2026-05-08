package com.example.lcb.app.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * 设计 Token —— 颜色（基于 Figma 设计稿提取，硬编码统一管理）。
 *
 * 用法：
 *  - Material 主题相关的颜色（primary/surface/onSurface 等）请走 [androidx.compose.material3.MaterialTheme.colorScheme]
 *  - 业务私有色（如收藏星色、删除红、抽屉浅蓝卡片）直接引用 [TranslateGoColors.xxx]
 */
object TranslateGoColors {
    // —— 品牌色 ——
    val Primary = Color(0xFF1A8FFF)            // 主色：亮蓝（首页麦克风按钮、译文重点色、选中态）
    val PrimaryDark = Color(0xFF0070D8)        // 主色按下/深一档（按需使用）
    val PrimaryLight = Color(0xFFE8F3FF)       // 主色 12% 浅底（侧边栏 Favorite/History 卡片底色）

    // —— 文本 ——
    val TextPrimary = Color(0xFF333333)        // 主要文字（标题、原文）
    val TextSecondary = Color(0xFF999999)      // 次要文字（标签、转写、副标题）
    val TextPlaceholder = Color(0xFFBFBFBF)    // 输入框占位符
    val TextDisabled = Color(0xFFCCCCCC)       // 禁用状态文字

    // —— 边框 / 分割线 ——
    val Divider = Color(0xFFEFEFEF)            // 通用分割线、胶囊按钮边框
    val DividerLight = Color(0xFFF5F5F5)       // 极浅分割（行间）

    // —— 背景 ——
    val Background = Color(0xFFFFFFFF)         // 全局背景
    val Surface = Color(0xFFFFFFFF)            // 卡片背景
    val SurfaceVariant = Color(0xFFF7F7F7)     // 次级背景（语言列表 chip 底色）

    // —— 状态色 ——
    val FavoriteStar = Color(0xFFF5A623)       // 收藏星色（橙）
    val DangerRed = Color(0xFFFF4D4F)          // 删除/警告红
    val Success = Color(0xFF52C41A)            // 成功/已下载绿（备用）

    // —— 蒙层 ——
    val Scrim = Color(0x80000000)              // 50% 黑色（对话框背景遮罩）
}

// ——— Compose 暗色版本（暂用品牌主色 + 反色，后续如需细化可再调） ———
object TranslateGoColorsDark {
    val Primary = Color(0xFF4DA8FF)
    val PrimaryDark = Color(0xFF1A8FFF)
    val PrimaryLight = Color(0xFF1A2B3D)

    val TextPrimary = Color(0xFFEAEAEA)
    val TextSecondary = Color(0xFFB0B0B0)
    val TextPlaceholder = Color(0xFF7A7A7A)
    val TextDisabled = Color(0xFF555555)

    val Divider = Color(0xFF2A2A2A)
    val DividerLight = Color(0xFF1F1F1F)

    val Background = Color(0xFF121212)
    val Surface = Color(0xFF1A1A1A)
    val SurfaceVariant = Color(0xFF222222)

    val FavoriteStar = Color(0xFFF5A623)
    val DangerRed = Color(0xFFFF6B6B)
    val Success = Color(0xFF73D13D)

    val Scrim = Color(0x99000000)
}
