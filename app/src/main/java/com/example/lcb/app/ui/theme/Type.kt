package com.example.lcb.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * 设计 Token —— 字体阶梯（基于 Figma 设计稿提取）。
 *
 * 设计稿中标题用 Poppins Bold，正文用 Roboto；为了零依赖、好维护，
 * 这里统一用系统默认字体（Android 上即 Roboto）+ 不同 [FontWeight] 来贴近设计。
 * 如未来要严格还原，把 Poppins 字体放到 res/font/ 下，把 [TitleFontFamily] 换成对应 FontFamily 即可。
 */
private val DefaultFontFamily = FontFamily.Default
private val TitleFontFamily = FontFamily.Default // 后续接入 Poppins 时改这一行

val TranslateGoTypography = Typography(
    // 主标题（顶栏 "TranslateGo" / "Text Translate" / "History" / "About"）
    titleLarge = TextStyle(
        fontFamily = TitleFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.sp,
    ),
    // 次级标题（关于页"TranslateGo"展示名、对话框标题"Tips"）
    titleMedium = TextStyle(
        fontFamily = TitleFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 22.sp,
    ),
    // 小标题（设置分组标题"Settings"、抽屉欢迎语下的副标题）
    titleSmall = TextStyle(
        fontFamily = DefaultFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 20.sp,
    ),
    // 大正文（翻译结果原文）
    bodyLarge = TextStyle(
        fontFamily = DefaultFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
    ),
    // 正文（设置项标签、列表项原文）
    bodyMedium = TextStyle(
        fontFamily = DefaultFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    // 小正文（转写、辅助说明）
    bodySmall = TextStyle(
        fontFamily = DefaultFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
    // 标签（按钮文案、语言胶囊里的"English / Korean"）
    labelLarge = TextStyle(
        fontFamily = DefaultFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = DefaultFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 16.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = DefaultFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
    ),
)

/**
 * 私有的"占位文本"样式（首页中部的"Type text to translate"）。
 * Material 的 displayMedium 默认太大，单独提一个常量出来。
 */
val PlaceholderTextStyle = TextStyle(
    fontFamily = DefaultFontFamily,
    fontWeight = FontWeight.Medium,
    fontSize = 24.sp,
    lineHeight = 28.sp,
)

/**
 * 译文主样式（蓝色加粗大字号），用在 [TranslationResultCard] 里。
 */
val TranslatedTextStyle = TextStyle(
    fontFamily = DefaultFontFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 18.sp,
    lineHeight = 26.sp,
)
