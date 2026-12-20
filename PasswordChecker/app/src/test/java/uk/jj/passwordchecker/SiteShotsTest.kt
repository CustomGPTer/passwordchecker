// SPDX-License-Identifier: GPL-3.0-only
// Password Checker – Copyright (C) 2026 Jonathan Jackson – torusapps.com
// Forks must keep the torusapps.com credit. See NOTICE.
package uk.jj.passwordchecker

import android.os.Looper
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollToIndex
import androidx.test.core.app.ApplicationProvider
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import uk.jj.passwordchecker.engine.GeneratorMode
import uk.jj.passwordchecker.ui.AppRoot
import uk.jj.passwordchecker.ui.AppViewModel
import uk.jj.passwordchecker.ui.CheckerTheme
import uk.jj.passwordchecker.ui.LocalMotion
import uk.jj.passwordchecker.ui.OpeningScreen
import uk.jj.passwordchecker.ui.Tab
import uk.jj.passwordchecker.ui.ThemeMode

/** Phone-sized screens for the app's page on torusapps.com, saved to build/site. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h914dp-xxhdpi")
class SiteShotsTest {
    @get:Rule val rule = createComposeRule()
    private val app = ApplicationProvider.getApplicationContext<android.app.Application>()

    private fun vm(): AppViewModel {
        val vm = AppViewModel(app)
        wait { vm.ready }
        return vm
    }

    private fun wait(cond: () -> Boolean) {
        val end = System.currentTimeMillis() + 30_000
        while (!cond() && System.currentTimeMillis() < end) { shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(50)); Thread.sleep(20) }
        assertTrue(cond())
    }

    private fun show(vm: AppViewModel, theme: ThemeMode = ThemeMode.DARK) {
        vm.theme = theme
        rule.setContent { CheckerTheme(vm.theme, motion = false) { AppRoot(vm, {}, {}) } }
        rule.mainClock.advanceTimeBy(1500); rule.waitForIdle()
    }

    private fun scroll(i: Int) { rule.onNode(hasScrollAction()).performScrollToIndex(i); rule.mainClock.advanceTimeBy(1200); rule.waitForIdle() }
    private fun shot(name: String) = rule.onRoot().captureRoboImage("build/site/$name.png")

    private fun checked(text: String, theme: ThemeMode = ThemeMode.DARK, showText: Boolean = true): AppViewModel {
        val vm = vm(); vm.showPassword = showText; vm.setInput(text, external = true)
        wait { vm.result != null }; show(vm, theme); return vm
    }

    @Test fun opening() {
        rule.mainClock.autoAdvance = false
        rule.setContent { CheckerTheme(ThemeMode.DARK) { CompositionLocalProvider(LocalMotion provides true) { OpeningScreen {} } } }
        rule.mainClock.advanceTimeBy(1750); shot("opening")
    }
    @Test fun home() { val vm = vm(); show(vm); shot("home") }
    @Test fun weak() { checked("Summer2024!"); shot("result-weak") }
    @Test fun who() { checked("Summer2024!"); scroll(3); shot("who-could-crack-it") }
    @Test fun pin() { checked("1987"); shot("pin") }
    @Test fun longNumber() { checked("65487654269996545"); shot("long-number") }
    @Test fun pinCards() { checked("583917"); scroll(3); shot("pin-police") }
    @Test fun fix() { checked("Liverpool2024!"); scroll(12); shot("what-to-fix") }
    @Test fun strongLight() { checked("glider-lantern-pebble-cactus-velvet-yonder", ThemeMode.LIGHT, false); shot("strong-light") }
    @Test fun protect() { checked("1987"); scroll(14); shot("protect") }
    @Test fun compareTwo() {
        val vm = vm(); vm.compare = true; vm.showPassword = true
        vm.setInput("Summer2024!", external = true); vm.setInputB("glider-lantern-pebble-cactus", external = true)
        wait { vm.result != null && vm.resultB != null }; show(vm); scroll(2); shot("compare")
    }
    @Test fun generate() {
        val vm = vm(); vm.tab = Tab.GENERATE; vm.genMode = GeneratorMode.PASSPHRASE; vm.generate()
        wait { vm.generatedResult != null }; show(vm); shot("generate")
    }
    @Test fun learn() { val vm = vm(); vm.tab = Tab.LEARN; show(vm); shot("learn") }
    @Test fun settings() { val vm = vm(); vm.tab = Tab.SETTINGS; show(vm); shot("settings") }
}
