// SPDX-License-Identifier: GPL-3.0-only
// Password Checker – Copyright (C) 2026 Jonathan Jackson – torusapps.com
// Forks must keep the torusapps.com credit. See NOTICE.
package uk.jj.passwordchecker.ui

import uk.jj.passwordchecker.Str
import uk.jj.passwordchecker.R
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uk.jj.passwordchecker.engine.GeneratorMode
import uk.jj.passwordchecker.engine.ScenarioId
import uk.jj.passwordchecker.engine.Scenarios
import kotlin.math.roundToInt

@Composable
fun GenerateScreen(vm: AppViewModel, onCopy: (String) -> Unit) {
    val p = LocalPalette.current
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    LaunchedEffect(vm.ready) { if (vm.ready && vm.generated == null) vm.generate() }
    LazyColumn(contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = top + 8.dp, bottom = 28.dp)) {
        item {
            ScreenHeader(Str.t(R.string.make_a_strong_one), Str.t(R.string.created_on_this_phone_with_password))
            Spacer(Modifier.height(18.dp))
            val modes = listOf(GeneratorMode.PASSPHRASE, GeneratorMode.PASSWORD, GeneratorMode.PIN)
            Segmented(listOf(Str.t(R.string.passphrase), Str.t(R.string.password), Str.t(R.string.pin)), modes.indexOf(vm.genMode)) { vm.genMode = modes[it]; vm.generate() }
            Spacer(Modifier.height(16.dp))
            val g = vm.generated
            val r = vm.generatedResult
            GlassCard(border = androidx.compose.ui.graphics.Brush.linearGradient(listOf(Brand.Blue.copy(alpha = 0.6f), Brand.Violet.copy(alpha = 0.6f)))) {
                Text(
                    if (g == null) AnnotatedString(vm.genError?.let(Words::show) ?: Str.t(R.string.getting_ready)) else colourise(g, p.ink, p.deep(Brand.Blue), p.deep(Brand.Violet)),
                    style = MaterialTheme.typography.headlineSmall, fontFamily = FontFamily.Monospace, fontSize = if ((g?.length ?: 0) > 28) 19.sp else 23.sp,
                    lineHeight = 30.sp, modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp),
                )
                Spacer(Modifier.height(12.dp))
                if (r != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        StrengthRing(r.score, size = 46.dp, stroke = 6.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(Words.show(r.label), style = MaterialTheme.typography.titleSmall, color = p.level(r.score))
                            val farm = r.outcomes.first { it.scenario.id == if (r.isPin) ScenarioId.THIEF else ScenarioId.FARM }
                            Text(Str.f(if (r.isPin) R.string.thief_time else R.string.farm_time, Words.time(farm.fastest)), style = MaterialTheme.typography.bodySmall, color = p.inkSoft)
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AuroraButton(Str.t(R.string.t_new), Modifier.weight(1f), icon = Icons.Rounded.Casino, enabled = vm.ready) { vm.generate() }
                    GhostButton(Str.t(R.string.copy), Modifier.weight(1f), icon = Icons.Rounded.ContentCopy) { g?.let(onCopy) }
                }
                Spacer(Modifier.height(10.dp))
                GhostButton(Str.t(R.string.check_it), Modifier.fillMaxWidth(), icon = Icons.Rounded.Shield) { vm.checkGenerated() }
            }
        }
        item {
            SectionTitle(Str.t(R.string.options))
            GlassCard {
                when (vm.genMode) {
                    GeneratorMode.PASSPHRASE -> {
                        SliderRow(Str.t(R.string.words), vm.genWords, 4..12) { vm.genWords = it; vm.generate() }
                        Hint(Str.t(R.string.six_random_words_from_a_list))
                    }
                    GeneratorMode.PASSWORD -> {
                        SliderRow(Str.t(R.string.length), vm.genLength, 8..64) { vm.genLength = it; vm.generate() }
                        ToggleRow(Str.t(R.string.capital_letters), vm.genUpper) { vm.genUpper = it; vm.generate() }
                        ToggleRow(Str.t(R.string.small_letters), vm.genLower) { vm.genLower = it; vm.generate() }
                        ToggleRow(Str.t(R.string.numbers), vm.genDigits) { vm.genDigits = it; vm.generate() }
                        ToggleRow(Str.t(R.string.symbols), vm.genSymbols) { vm.genSymbols = it; vm.generate() }
                        ToggleRow(Str.t(R.string.avoid_look_alikes_0_o_1), vm.genAvoidConfusing) { vm.genAvoidConfusing = it; vm.generate() }
                    }
                    GeneratorMode.PIN -> {
                        SliderRow(Str.t(R.string.digits), vm.genPin, 6..12) { vm.genPin = it; vm.generate() }
                        Hint(Str.t(R.string.repeats_runs_like_1234_and_other))
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                if (vm.clearClipboard) Str.t(R.string.copied_passwords_are_cleared_from_the) else Str.t(R.string.clipboard_clearing_is_off_in_settings),
                style = MaterialTheme.typography.bodySmall, color = p.inkFaint,
            )
        }
        item { Spacer(Modifier.height(8.dp)); ProtectSection(vm.generatedResult) ; Footer() }
    }
}

/** Digits in blue, symbols in violet, letters in the normal colour, so the password is easy to read back. */
private fun colourise(s: String, ink: Color, blue: Color = Brand.Blue, violet: Color = Brand.Violet) = buildAnnotatedString {
    s.forEach { ch ->
        val c = when { ch.isDigit() -> blue; ch.isLetter() -> ink; else -> violet }
        withStyle(SpanStyle(color = c)) { append(ch) }
    }
}

@Composable
private fun Hint(t: String) {
    Text(t, style = MaterialTheme.typography.bodySmall, color = LocalPalette.current.inkSoft, modifier = Modifier.padding(top = 4.dp))
}

@Composable
private fun SliderRow(label: String, value: Int, range: IntRange, onChange: (Int) -> Unit) {
    val p = LocalPalette.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.titleSmall, color = p.ink, modifier = Modifier.weight(1f))
        Text("$value", style = MaterialTheme.typography.titleMedium, color = p.deep(Brand.Blue))
    }
    Slider(
        value = value.toFloat(), onValueChange = { val v = it.roundToInt(); if (v != value) onChange(v) },
        valueRange = range.first.toFloat()..range.last.toFloat(), steps = range.last - range.first - 1,
        colors = SliderDefaults.colors(thumbColor = Brand.Blue, activeTrackColor = Brand.Blue, inactiveTrackColor = p.surfaceHi, activeTickColor = Color.Transparent, inactiveTickColor = Color.Transparent),
    )
}

@Composable
fun ToggleRow(label: String, value: Boolean, sub: String? = null, onChange: (Boolean) -> Unit) {
    val p = LocalPalette.current
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.titleSmall, color = p.ink)
            if (sub != null) Text(sub, style = MaterialTheme.typography.bodySmall, color = p.inkSoft)
        }
        Switch(value, onChange, colors = SwitchDefaults.colors(checkedTrackColor = Brand.Blue, checkedThumbColor = Color.White, uncheckedTrackColor = p.surfaceHi, uncheckedBorderColor = p.stroke))
    }
}
