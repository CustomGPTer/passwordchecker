// SPDX-License-Identifier: GPL-3.0-only
// Password Checker – Copyright (C) 2026 Jonathan Jackson – torusapps.com
// Forks must keep the torusapps.com credit. See NOTICE.
package uk.jj.passwordchecker

import android.graphics.Bitmap
import android.os.Looper
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.core.app.ApplicationProvider
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Assert.assertNotNull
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
import uk.jj.passwordchecker.ui.ShareCard
import uk.jj.passwordchecker.ui.Tab
import uk.jj.passwordchecker.ui.ThemeMode
import java.io.File

/** Renders every main screen to app/build/shots so the layout can be checked by eye. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h914dp-xxhdpi")
class ScreensTest {
    @get:Rule val rule = createComposeRule()
    private val app = ApplicationProvider.getApplicationContext<android.app.Application>()

    private fun vm(): AppViewModel {
        val vm = AppViewModel(app)
        val end = System.currentTimeMillis() + 60_000
        while (!vm.ready && System.currentTimeMillis() < end) { shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(50)); Thread.sleep(20) }
        assertTrue(vm.ready)
        return vm
    }

    /** Waits for the results before the screen is drawn (the compose rule takes over the main dispatcher once content is set). */
    private fun wait(cond: () -> Boolean) {
        val end = System.currentTimeMillis() + 30_000
        while (!cond() && System.currentTimeMillis() < end) { shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(50)); Thread.sleep(20) }
        assertTrue(cond())
    }

    private fun settle() { rule.mainClock.advanceTimeBy(1500); rule.waitForIdle() }

    private fun show(vm: AppViewModel, theme: ThemeMode = ThemeMode.DARK) {
        vm.theme = theme
        rule.setContent { CheckerTheme(vm.theme, motion = false) { AppRoot(vm, {}, {}) } }
    }

    private fun shot(name: String) = rule.onRoot().captureRoboImage("build/shots/$name.png")

    @Test fun checkEmpty() { val vm = vm(); show(vm); rule.waitForIdle(); shot("01_check_empty") }

    @Test @Config(qualifiers = "w411dp-h3200dp-xxhdpi")
    fun checkWeakPasswordLong() {
        val vm = vm(); vm.showPassword = true; vm.setInput("Password1!", external = true)
        wait { vm.result != null }; show(vm); settle()
        assertNotNull(vm.result); shot("02_check_weak_long")
    }

    @Test fun checkWeakPassword() {
        val vm = vm(); vm.setInput("Password1!", external = true)
        wait { vm.result != null }; show(vm); settle(); shot("03_check_weak")
    }

    @Test @Config(qualifiers = "w411dp-h5600dp-xxhdpi")
    fun checkPinLong() {
        val vm = vm(); vm.showPassword = true; vm.setInput("1987", external = true)
        wait { vm.result != null }; show(vm); settle(); shot("04_check_pin_long")
    }

    @Test @Config(qualifiers = "w411dp-h3200dp-xxhdpi")
    fun checkStrongLight() {
        val vm = vm(); vm.setInput("glider-lantern-pebble-cactus-velvet-yonder", external = true)
        wait { vm.result != null }; show(vm, ThemeMode.LIGHT); settle(); shot("05_check_strong_light_long")
    }

    @Test @Config(qualifiers = "w411dp-h2000dp-xxhdpi")
    fun compare() {
        val vm = vm(); vm.compare = true; vm.showPassword = true
        vm.setInput("Summer2024!", external = true); vm.setInputB("glider-lantern-pebble-cactus", external = true)
        wait { vm.result != null && vm.resultB != null }; show(vm); settle(); shot("06_compare_two")
    }

    @Test @Config(qualifiers = "w411dp-h1800dp-xxhdpi")
    fun generate() {
        val vm = vm(); vm.tab = Tab.GENERATE; vm.genMode = GeneratorMode.PASSWORD; vm.generate()
        wait { vm.generatedResult != null }; show(vm); settle(); shot("07_generate")
    }

    @Test @Config(qualifiers = "w411dp-h2600dp-xxhdpi")
    fun learn() { val vm = vm(); vm.tab = Tab.LEARN; show(vm); rule.waitForIdle(); shot("08_learn") }

    @Test @Config(qualifiers = "w411dp-h2000dp-xxhdpi")
    fun settings() { val vm = vm(); vm.tab = Tab.SETTINGS; show(vm); rule.waitForIdle(); shot("09_settings") }

    /** Typing into the real password box reaches the checker, and leaving the app wipes it. */
    @Test fun typingChecksAndWipe() {
        val vm = vm(); show(vm); rule.waitForIdle()
        val root = (rule as androidx.compose.ui.test.junit4.AndroidComposeTestRule<*, *>).activity.window.decorView
        fun find(v: android.view.View): android.widget.EditText? = when (v) {
            is android.widget.EditText -> v
            is android.view.ViewGroup -> (0 until v.childCount).firstNotNullOfOrNull { find(v.getChildAt(it)) }
            else -> null
        }
        val et = find(root)!!
        rule.runOnUiThread { et.setText("Password1!") }
        rule.waitForIdle()
        org.junit.Assert.assertEquals("Password1!", vm.input)
        wait { vm.result != null }
        org.junit.Assert.assertEquals(0, vm.result!!.score)
        rule.runOnUiThread { vm.wipe() }
        rule.waitForIdle()
        org.junit.Assert.assertEquals("", et.text.toString())
        org.junit.Assert.assertEquals(null, vm.result)
    }

    @Test fun opening() {
        rule.mainClock.autoAdvance = false
        rule.setContent { CheckerTheme(ThemeMode.DARK) { CompositionLocalProvider(LocalMotion provides true) { OpeningScreen {} } } }
        for ((i, ms) in listOf(0L, 300L, 700L, 900L, 1300L, 1700L).withIndex()) {
            rule.mainClock.advanceTimeBy(if (i == 0) 16 else ms - listOf(0L, 300L, 700L, 900L, 1300L, 1700L)[i - 1])
            shot("10_opening_${ms}ms")
        }
    }

    @Test fun shareCard() {
        val vm = vm(); vm.setInput("Liverpool2024!", external = true)
        val end = System.currentTimeMillis() + 20_000
        while (vm.result == null && System.currentTimeMillis() < end) { shadowOf(Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(50)); Thread.sleep(20) }
        val bmp = ShareCard.render(app, vm.result!!)
        File("build/shots").mkdirs()
        File("build/shots/11_share_card.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
