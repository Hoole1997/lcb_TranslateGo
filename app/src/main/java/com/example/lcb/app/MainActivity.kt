package com.example.lcb.app

import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.lcb.app.ui.nav.AppNavHost
import com.example.lcb.app.ui.theme.TranslateGoTheme

/**
 * 单 Activity 入口：所有页面都用 Compose 渲染。
 *
 * 模板里原本的 setContentView(R.layout.activity_main_home) 已被替换为 setContent { AppNavHost() }。
 * 保留 FragmentActivity 作为父类，便于复用广告 SDK 的 FragmentActivity 扩展方法。
 */
class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    (application as? LcbAppDelegateProvider)
                        ?.appDelegate
                        ?.openMainActivity()
                }
            },
        )
        // 让内容延伸到状态栏/导航栏后面，由 Compose 主题处理顶/底部安全区
        enableEdgeToEdge()
        setContent {
            TranslateGoTheme {
                AppNavHost()
            }
        }
    }
}
