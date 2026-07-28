package com.example.lcb.app.ui.components

import android.view.View
import android.widget.FrameLayout
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.example.lcb.app.utils.findFragmentActivity
import com.example.lcb.app.utils.loadNative

@Composable
fun BusinessNativeAd(
    position: String,
    modifier: Modifier = Modifier,
    adKey: Any? = Unit,
    condition: () -> Boolean = { true },
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findFragmentActivity() }
    val container = remember(context) { FrameLayout(context) }

    AndroidView(
        factory = { container },
        modifier = modifier,
    )

    LaunchedEffect(activity, container, adKey) {
        val host = activity
        if (host == null) {
            container.visibility = View.GONE
            return@LaunchedEffect
        }
        container.removeAllViews()
        host.loadNative(
            container = container,
            position = position,
            condition = condition,
        )
    }
}
