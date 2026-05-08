package com.example.lcb.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * 设计 Token —— 圆角形状。
 *
 *  - [PillShape]：胶囊（语言选择按钮、Good/Bad 反馈按钮）
 *  - [CardShape]：通用卡片（侧边栏入口卡、对话框）
 *  - [ButtonShape]：普通按钮（Cancel/Confirm 等）
 *  - [InputShape]：搜索框
 */
val PillShape = RoundedCornerShape(percent = 50)
val CardShape = RoundedCornerShape(16.dp)
val ButtonShape = RoundedCornerShape(24.dp)
val InputShape = RoundedCornerShape(12.dp)

val TranslateGoShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = CardShape,
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)
