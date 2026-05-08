package com.example.lcb.app.ui.nav

/**
 * 路由常量集中管理。所有 [androidx.navigation.compose.NavHost] 路径都从这里取，
 * 避免代码里散落字符串字面量。
 */
object Route {
    const val Home = "home"
    const val TextTranslate = "text_translate"
    const val VoiceTranslate = "voice_translate"
    const val History = "history"
    const val Favorites = "favorites"
    const val About = "about"
    const val AppLanguage = "app_language"
    const val EmailBinding = "email_binding"
    const val OfflineModels = "offline_models"
    const val Feedback = "feedback"
}
