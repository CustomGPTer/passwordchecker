// SPDX-License-Identifier: GPL-3.0-only
// Password Checker – Copyright (C) 2026 Jonathan Jackson – torusapps.com
// Forks must keep the torusapps.com credit. See NOTICE.
package uk.jj.passwordchecker

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import uk.jj.passwordchecker.ui.AppRoot
import uk.jj.passwordchecker.ui.AppViewModel
import uk.jj.passwordchecker.ui.CheckerTheme
import uk.jj.passwordchecker.ui.Clip
import uk.jj.passwordchecker.ui.LocalHapticsOn
import uk.jj.passwordchecker.ui.OpeningScreen
import uk.jj.passwordchecker.ui.ShareCard
import uk.jj.passwordchecker.ui.Tab
import uk.jj.passwordchecker.ui.ThemeMode

class MainActivity : ComponentActivity() {
    companion object {
        /** Tests switch the opening screen off so they can tap straight away. */
        @JvmStatic var openingOff = false
        const val ACTION_CHECK = "uk.jj.passwordchecker.CHECK"
    }

    private val vm: AppViewModel by viewModels()

    override fun attachBaseContext(base: android.content.Context) {
        super.attachBaseContext(base)
        Str.apply(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // Nothing on screen can be captured: no screenshots, no screen recording, no recent-apps preview.
        window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 33) setRecentsScreenshotEnabled(false)
        if (intent?.action == ACTION_CHECK) vm.tab = Tab.CHECK
        setContent {
            val dark = when (vm.theme) { ThemeMode.SYSTEM -> isSystemInDarkTheme(); ThemeMode.DARK -> true; ThemeMode.LIGHT -> false }
            LaunchedEffect(dark) {
                enableEdgeToEdge(
                    statusBarStyle = if (dark) SystemBarStyle.dark(android.graphics.Color.TRANSPARENT) else SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
                    navigationBarStyle = if (dark) SystemBarStyle.dark(android.graphics.Color.TRANSPARENT) else SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
                )
            }
            // The Quick Settings tile opens straight to the checker, with no opening screen.
            var opening by rememberSaveable { mutableStateOf(savedInstanceState == null && !openingOff && intent?.action != ACTION_CHECK) }
            CheckerTheme(vm.theme) {
                CompositionLocalProvider(LocalHapticsOn provides vm.haptics) {
                    val ctx = LocalContext.current
                    Box(Modifier.fillMaxSize()) {
                        AppRoot(
                            vm,
                            onShare = { a -> markSharing(); runCatching { ShareCard.share(ctx, a) } },
                            onCopy = { s -> Clip.copy(ctx, s, vm.clearClipboard); android.widget.Toast.makeText(ctx, if (vm.clearClipboard) Str.t(R.string.copied_cleared_in_30_seconds) else Str.t(R.string.copied), android.widget.Toast.LENGTH_SHORT).show() },
                        )
                        if (opening) OpeningScreen(onDone = { opening = false })
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.action == ACTION_CHECK) { vm.compare = false; vm.tab = Tab.CHECK }
    }

    override fun onStop() {
        super.onStop()
        // Leaving the app wipes everything typed (but not while the share sheet is open over a result).
        if (!isChangingConfigurations && !sharing) vm.wipe()
        sharing = false
    }

    override fun onResume() {
        super.onResume()
        sharing = false // back from the share sheet: leaving the app wipes again
    }

    private var sharing = false
    fun markSharing() { sharing = true }
}
