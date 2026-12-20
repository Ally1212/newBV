package dev.frost819.newbv.app

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.os.Build
import android.os.Bundle
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.doOnPreDraw
import dagger.hilt.android.AndroidEntryPoint
import dev.frost819.newbv.R
import dev.frost819.newbv.app.ui.navigation.AppNavHost
import dev.frost819.newbv.core.interaction.InteractionTracker
import dev.frost819.newbv.core.interaction.LocalInteractionTracker
import dev.frost819.newbv.core.log.Loggers
import dev.frost819.newbv.core.theme.BVTheme
import dev.frost819.newbv.core.theme.SystemBarsEffect
import dev.frost819.newbv.core.theme.ThemeMode
import dev.frost819.newbv.data.datastore.Prefs
import javax.inject.Inject

/**
 * 主 Activity（单 Activity 架构）。
 *
 * 职责：
 * - SplashScreen 显示
 * - 交互模式追踪（触屏/遥控器）
 * - Navigation 宿主（[AppNavHost]）
 * - 主题模式 + density 从 Prefs 实时读取
 *
 * 系统启动窗显示至首页首帧，随后直接淡出，不创建第二个 Compose 启动页。
 * 所有页面通过 Navigation-Compose 导航，不启动新 Activity。
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val logger = Loggers.get("MainActivity")
    private var launchArtwork: View? = null

    @Inject
    lateinit var interactionTracker: InteractionTracker

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        splashScreen.setOnExitAnimationListener { it.remove() }

        setContent {
            val themeMode by Prefs.themeModeFlow.collectAsState()
            val density by Prefs.densityFlow.collectAsState()

            val coreThemeMode =
                when (themeMode) {
                    dev.frost819.newbv.data.datastore.ThemeMode.FollowSystem -> ThemeMode.FollowSystem
                    dev.frost819.newbv.data.datastore.ThemeMode.Dark -> ThemeMode.Dark
                    dev.frost819.newbv.data.datastore.ThemeMode.Light -> ThemeMode.Light
                }

            BVTheme(themeMode = coreThemeMode, density = density) {
                SystemBarsEffect()
                CompositionLocalProvider(
                    LocalInteractionTracker provides interactionTracker,
                ) {
                    Surface(modifier = Modifier.fillMaxSize()) {
                        AppNavHost(onContentReady = ::dismissLaunchArtwork)
                    }
                }
            }
        }
        if (savedInstanceState == null &&
            (Build.VERSION.SDK_INT < Build.VERSION_CODES.O || ValueAnimator.areAnimatorsEnabled())
        ) {
            showLaunchArtwork()
        }
    }

    private fun showLaunchArtwork() {
        val content = findViewById<ViewGroup>(android.R.id.content)
        val artwork = layoutInflater.inflate(R.layout.launch_artwork, content, false)
        launchArtwork = artwork
        content.addView(artwork)
        artwork.doOnPreDraw {
            artwork
                .findViewById<View>(R.id.launch_mascot)
                .animate()
                .scaleX(1f)
                .scaleY(1f)
                .setInterpolator(DecelerateInterpolator())
                .setDuration(SPLASH_RISE_MILLIS)
                .start()
            artwork.postDelayed(::dismissLaunchArtwork, SPLASH_READY_BUDGET_MILLIS)
        }
    }

    private fun dismissLaunchArtwork() {
        val artwork = launchArtwork ?: return
        launchArtwork = null
        artwork
            .animate()
            .alpha(0f)
            .setDuration(SPLASH_EXIT_MILLIS)
            .withEndAction { (artwork.parent as? ViewGroup)?.removeView(artwork) }
            .start()
    }

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        if (event.actionMasked == MotionEvent.ACTION_DOWN) dismissLaunchArtwork()
        return super.dispatchTouchEvent(event)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        interactionTracker.onTouch()
        return super.onTouchEvent(event)
    }

    @SuppressLint("RestrictedApi")
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN) {
            dismissLaunchArtwork()
            interactionTracker.onDpadKey()
            logger.info { "[INPUT] keyDown keyCode=${KeyEvent.keyCodeToString(event.keyCode)}" }
        }
        return super.dispatchKeyEvent(event)
    }

    private companion object {
        const val SPLASH_RISE_MILLIS = 340L
        const val SPLASH_READY_BUDGET_MILLIS = 450L
        const val SPLASH_EXIT_MILLIS = 140L
    }
}
