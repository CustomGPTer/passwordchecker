// SPDX-License-Identifier: GPL-3.0-only
// Password Checker – Copyright (C) 2026 Jonathan Jackson – torusapps.com
// Forks must keep the torusapps.com credit. See NOTICE.
package uk.jj.passwordchecker.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import uk.jj.passwordchecker.Str
import uk.jj.passwordchecker.engine.Analysis

/** The main screens with a bottom bar docked to the bottom edge. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppRoot(vm: AppViewModel, onShare: (Analysis) -> Unit, onCopy: (String) -> Unit) {
    val p = LocalPalette.current
    AuroraBackground {
        // While the keyboard is up the bar steps aside so the results stay in view.
        val keyboard = WindowInsets.isImeVisible
        Column(Modifier.fillMaxSize().imePadding()) {
            Box(Modifier.weight(1f).fillMaxWidth()) {
                AnimatedContent(vm.tab, transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(160)) }, label = "tab") { t ->
                    when (t) {
                        Tab.CHECK -> CheckScreen(vm, onShare)
                        Tab.GENERATE -> GenerateScreen(vm, onCopy)
                        Tab.LEARN -> LearnScreen(vm)
                        Tab.SETTINGS -> SettingsScreen(vm)
                    }
                }
            }
            if (!keyboard) Box(Modifier.fillMaxWidth().height(1.dp).background(p.stroke))
            if (!keyboard) NavigationBar(
                containerColor = if (p.dark) Color(0xFF0B1126) else p.surface,
                tonalElevation = 0.dp,
                windowInsets = WindowInsets.navigationBars,
            ) {
                Tab.entries.forEach { t ->
                    val icon = when (t) {
                        Tab.CHECK -> Icons.Rounded.Shield
                        Tab.GENERATE -> Icons.Rounded.Casino
                        Tab.LEARN -> Icons.Rounded.MenuBook
                        Tab.SETTINGS -> Icons.Rounded.Settings
                    }
                    NavigationBarItem(
                        selected = vm.tab == t,
                        onClick = { vm.tab = t },
                        icon = { Icon(icon, null) },
                        label = { FitText(Str.t(t.label), style = MaterialTheme.typography.labelMedium) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = if (p.dark) Color.White else p.ink,
                            indicatorColor = if (p.dark) Brand.Blue.copy(alpha = 0.85f) else Color(0xFF3563E9),
                            unselectedIconColor = p.inkFaint,
                            unselectedTextColor = p.inkFaint,
                        ),
                    )
                }
            }
        }
    }
}
