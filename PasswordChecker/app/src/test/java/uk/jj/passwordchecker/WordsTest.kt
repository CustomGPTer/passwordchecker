// SPDX-License-Identifier: GPL-3.0-only
// Password Checker – Copyright (C) 2026 Jonathan Jackson – torusapps.com
// Forks must keep the torusapps.com credit. See NOTICE.
package uk.jj.passwordchecker

import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import uk.jj.passwordchecker.engine.Scenarios
import uk.jj.passwordchecker.ui.Words
import java.io.File

/** The engine works in English; these check that everything it can say is shown in every language, and that English is untouched. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class WordsTest {
    private val app = ApplicationProvider.getApplicationContext<android.app.Application>()
    @Before fun start() { Str.init(app) }
    @After fun end() { Str.choose("en") }

    private val samples = listOf(
        "1234", "0000", "1212", "2580", "1998", "2512", "250698", "123456", "987654", "121212", "11111111", "4826", "482615", "1234567890123456", "73920184650293847", "19900101", "112233", "1221", "7410", "011990",
        "password", "Password1", "P@ssw0rd!", "drowssap", "liverpool", "Liverpool2024!", "qwerty", "qwertyuiop", "zxcvbn", "1qaz2wsx3edc", "asdfghjkl;'", "aaaaaaa", "abcabcabcabc", "abcdefgh", "zyxwvu", "michael", "smith", "Michael1985", "starwars", "25/12/1998",
        "1998", "2024summer", "correct horse battery staple", "glider-lantern-pebble-cactus-velvet-yonder", "k7#Pq9!zVm2&Lx4@", "SUNSHINE", "  ", "пароль123", "密码1234", "monkey", "monkeymonkey", "M1ch4el", "leahcim", "xK9", "a", "jennifer2019!", "letmein", "football99", "charlie-brown", "wsxedcrfv",
    )

    @Test fun everythingTheEngineSaysHasATranslation() {
        val said = LinkedHashSet<String>()
        Scenarios.all.forEach { said += it.title; said += it.who; said += it.method; said += it.group.title; said += it.group.sub }
        for (s in samples) EngineTest.analyzer.analyse(s)?.let { r ->
            said += r.label; r.parts.forEach { said += it.kind }; r.findings.forEach { said += it.text }
            r.outcomes.forEach { o -> o.lines.forEach { l -> l.label?.let { said += it } } }
        }
        Str.choose("de")
        val same = setOf("Name")
        val missing = said.filter { it.isNotBlank() && it !in same && Words.show(it) == it }
        assertEquals("not translated: $missing", 0, missing.size)
        assertTrue(said.size > 60)
    }

    @Test fun englishIsTheEnginesOwnWords() {
        Str.choose("en")
        for (id in Words.exact) assertEquals(id.key, Str.t(id.value))
        for (s in listOf(0.0, 0.5, 1.0, 1.5, 59.0, 61.0, 5_400.0, 90_000.0, 3e6, 4e7, 1e9, 1e12, 1e15, 1e19)) { assertEquals(Scenarios.human(s), Words.time(s)); assertEquals(Scenarios.short(s), Words.shortTime(s)) }
        for (g in listOf(1.0, 5.0, 1e4, 2.4e7, 3e13, 1e20)) assertEquals(Scenarios.guessWords(g), Words.guesses(g))
        assertEquals("%1\$s with swapped letters", app.resources.getString(R.string.part_swapped_letters))
        assertEquals("%1\$s backwards", app.resources.getString(R.string.part_backwards))
        assertEquals("%1\$s-digit PIN", app.resources.getString(R.string.part_digit_pin))
    }

    @Test fun numbersReadProperlyInEveryLanguage() {
        val out = StringBuilder()
        for (l in Str.LANGUAGES) {
            Str.choose(l); out.append("== $l\n")
            for (s in listOf(0.5, 1.0, 1.5, 2.0, 5.0, 21.0, 90.0, 5_400.0, 7_200.0, 90_000.0, 3e6, 4e7, 1.6e8, 1e10, 2e12, 4e13, 3e15, 1e19)) out.append(Words.time(s)).append(" | ")
            out.append('\n')
            for (g in listOf(1.0, 2.0, 21.0, 1e4, 2.4e7, 3e9, 3e13, 1e20)) out.append(Words.guesses(g)).append(" | ")
            out.append('\n')
            for (t in listOf(0.31, 0.7, 2.0, 5.0, 7.4, 10.5, 14.0)) out.append(Str.f(R.string.harder_to_crack, "B", Words.times(t))).append(" | ")
            out.append('\n')
        }
        File("build/words.txt").writeText(out.toString())
    }
}
