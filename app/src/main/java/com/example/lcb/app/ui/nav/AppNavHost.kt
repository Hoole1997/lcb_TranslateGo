package com.example.lcb.app.ui.nav

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.lcb.app.ad.AdPositions
import com.example.lcb.app.di.ServiceLocator
import com.example.lcb.app.feature.about.AboutScreen
import com.example.lcb.app.feature.feedback.FeedbackScreen
import com.example.lcb.app.feature.history.FavoritesScreen
import com.example.lcb.app.feature.history.HistoryScreen
import com.example.lcb.app.feature.home.HomeScreen
import com.example.lcb.app.feature.offline.OfflineModelsScreen
import com.example.lcb.app.feature.settings.AppLanguageScreen
import com.example.lcb.app.feature.settings.EmailBindingScreen
import com.example.lcb.app.feature.translate.TextTranslateScreen
import com.example.lcb.app.feature.translate.VoiceTranslateScreen
import com.example.lcb.app.ui.components.AppDrawer
import com.example.lcb.app.utils.findFragmentActivity
import com.example.lcb.app.utils.loadInterstitialThen
import kotlinx.coroutines.launch

/**
 * 全局导航宿主。
 *
 *  - 外层用 [ModalNavigationDrawer] 包住，所有页面共享同一个左滑抽屉
 *  - [NavHost] 以 Home 为起点
 *  - 抽屉里的入口通过 [navigate] + [closeDrawer] 联动
 */
@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val settings = ServiceLocator.settings(context)
    val activity = remember(context) { context.findFragmentActivity() }
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val isHome = currentRoute == Route.Home

    LaunchedEffect(navBackStackEntry) {
        if (navBackStackEntry == null) {
            navController.navigate(Route.Home) {
                launchSingleTop = true
            }
        }
    }

    // 当前 App 语言显示文本（抽屉里 Language 行的 trailing）
    val appLocaleTag by settings.appLocaleTag.collectAsState(initial = null)
    val translationEmail by settings.translationEmail.collectAsState(initial = null)
    val showEmailHint = translationEmail.isNullOrBlank()
    val appLanguageDisplay = appLocaleTag?.let { tag ->
        // 简单映射：tag → 友好名（如 zh-CN → "简体中文"）
        com.example.lcb.app.domain.model.Language.entries
            .firstOrNull { it.code.equals(tag, ignoreCase = true) }
            ?.displayName ?: tag
    } ?: "English"

    /** 抽屉里的入口共用：先关抽屉，再切换路由（避免新页面依然遮挡） */
    fun navigateAndClose(route: String, withAd: Boolean = true) {
        coroutineScope.launch { drawerState.close() }
        val navigate = {
            navController.navigate(route) {
                launchSingleTop = true
            }
        }
        if (withAd) {
            activity?.loadInterstitialThen(AdPositions.DRAWER_NAVIGATION) {
                navigate()
            } ?: navigate()
        } else {
            navigate()
        }
    }

    fun backToPreviousOrHome() {
        val popped = navController.popBackStack()
        if (!popped) {
            navController.navigate(Route.Home) {
                launchSingleTop = true
            }
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = isHome || drawerState.isOpen,
        drawerContent = {
            AppDrawer(
                appLanguageDisplay = appLanguageDisplay,
                onFavoriteClick = { navigateAndClose(Route.Favorites) },
                onHistoryClick = { navigateAndClose(Route.History) },
                onOfflineClick = { navigateAndClose(Route.OfflineModels) },
                onLanguageClick = { navigateAndClose(Route.AppLanguage) },
                onEmailClick = { navigateAndClose(Route.EmailBinding, withAd = false) },
                showEmailHint = showEmailHint,
                onFeedbackClick = { navigateAndClose(Route.Feedback) },
                onAboutClick = { navigateAndClose(Route.About, withAd = false) },
            )
        },
    ) {
        NavHost(
            navController = navController,
            startDestination = Route.Home,
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
        ) {
            composable(Route.Home) {
                HomeScreen(
                    onMenuClick = { coroutineScope.launch { drawerState.open() } },
                    showMenuHint = showEmailHint,
                    onTapInput = {
                        activity?.loadInterstitialThen(AdPositions.HOME_TEXT_TRANSLATE) {
                            navController.navigate(Route.TextTranslate)
                        } ?: navController.navigate(Route.TextTranslate)
                    },
                    onTapVoice = {
                        activity?.loadInterstitialThen(AdPositions.HOME_VOICE_TRANSLATE) {
                            navController.navigate(Route.VoiceTranslate)
                        } ?: navController.navigate(Route.VoiceTranslate)
                    },
                )
            }
            composable(Route.TextTranslate) {
                TextTranslateScreen(onBack = ::backToPreviousOrHome)
            }
            composable(Route.VoiceTranslate) {
                VoiceTranslateScreen(onBack = ::backToPreviousOrHome)
            }
            composable(Route.History) {
                HistoryScreen(onBack = ::backToPreviousOrHome)
            }
            composable(Route.Favorites) {
                FavoritesScreen(onBack = ::backToPreviousOrHome)
            }
            composable(Route.About) {
                AboutScreen(onBack = ::backToPreviousOrHome)
            }
            composable(Route.AppLanguage) {
                AppLanguageScreen(onBack = ::backToPreviousOrHome)
            }
            composable(Route.EmailBinding) {
                EmailBindingScreen(
                    onBack = ::backToPreviousOrHome,
                    onSaved = {
                        navController.navigate(Route.Home) {
                            popUpTo(Route.Home) {
                                inclusive = false
                            }
                            launchSingleTop = true
                        }
                    },
                )
            }
            composable(Route.OfflineModels) {
                OfflineModelsScreen(onBack = ::backToPreviousOrHome)
            }
            composable(Route.Feedback) {
                FeedbackScreen(onBack = ::backToPreviousOrHome)
            }
        }
    }
}
