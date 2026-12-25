// SPDX-License-Identifier: GPL-3.0-only
// Password Checker – Copyright (C) 2026 Jonathan Jackson – torusapps.com
// Forks must keep the torusapps.com credit. See NOTICE.
package uk.jj.passwordchecker.ui

import uk.jj.passwordchecker.Str
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FolderZip
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocalPolice
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.PhonelinkLock
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.TipsAndUpdates
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import uk.jj.passwordchecker.R
import uk.jj.passwordchecker.engine.Analysis
import uk.jj.passwordchecker.engine.Group
import uk.jj.passwordchecker.engine.Outcome
import uk.jj.passwordchecker.engine.ScenarioId
import uk.jj.passwordchecker.engine.Scenarios
import kotlin.math.log10
import kotlin.math.roundToLong

fun ScenarioId.icon(): ImageVector = when (this) {
    ScenarioId.FRIEND -> Icons.Rounded.People
    ScenarioId.THIEF -> Icons.Rounded.DirectionsRun
    ScenarioId.ONLINE -> Icons.Rounded.Language
    ScenarioId.POLICE -> Icons.Rounded.LocalPolice
    ScenarioId.LEAK_SLOW -> Icons.Rounded.Storage
    ScenarioId.FILE -> Icons.Rounded.FolderZip
    ScenarioId.GPU -> Icons.Rounded.Memory
    ScenarioId.FARM -> Icons.Rounded.Dns
}

/** The app icon, drawn live so it stays sharp at any size. */
@Composable
fun BrandMark(size: androidx.compose.ui.unit.Dp) {
    androidx.compose.foundation.Canvas(
        Modifier.size(size).clip(RoundedCornerShape(size * 0.28f))
            .background(androidx.compose.ui.graphics.Brush.linearGradient(listOf(Color(0xFF101A3A), Color(0xFF0A1026), Color(0xFF1A0F3A)))),
    ) {
        drawCircle(androidx.compose.ui.graphics.Brush.radialGradient(listOf(Color(0x405B8CFF), Color.Transparent)), this.size.minDimension * 0.45f)
        drawMark(center, this.size.minDimension * 28f / 108f, 0f, 1f)
    }
}

@Composable
fun ScreenHeader(title: String, sub: String) {
    val p = LocalPalette.current
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
        BrandMark(42.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("Password Checker", style = MaterialTheme.typography.titleMedium, color = p.ink)
            Text(Str.t(R.string.by_torus_apps), style = MaterialTheme.typography.labelMedium, color = p.inkFaint)
        }
        Pill(Str.t(R.string.offline), Brand.Teal, icon = Icons.Rounded.WifiOff)
    }
    Spacer(Modifier.height(22.dp))
    Text(title, style = MaterialTheme.typography.headlineMedium, color = p.ink)
    Spacer(Modifier.height(6.dp))
    Text(sub, style = MaterialTheme.typography.bodyMedium, color = p.inkSoft)
}

@Composable
fun CheckScreen(vm: AppViewModel, onShare: (Analysis) -> Unit) {
    val p = LocalPalette.current
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val tick = rememberTick()
    val a = vm.result
    LaunchedEffect(a?.score) { if (a != null) tick() }
    val list = rememberLazyListState()
    LazyColumn(state = list, contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = top + 8.dp, bottom = 28.dp)) {
        item {
            ScreenHeader(Str.t(R.string.how_long_would_it_take_to), Str.t(R.string.type_a_password_or_pin_it))
            Spacer(Modifier.height(18.dp))
            Segmented(listOf(Str.t(R.string.check_one), Str.t(R.string.compare_two)), if (vm.compare) 1 else 0) { vm.compare = it == 1 }
            Spacer(Modifier.height(14.dp))
        }
        if (!vm.compare) {
            item {
                SecureField(vm.input, vm.inputVersion, Str.t(R.string.password_or_pin), { vm.setInput(it) }, vm.showPassword, { vm.showPassword = it })
                Spacer(Modifier.height(16.dp))
            }
            if (a == null) {
                item { EmptyState(vm) }
            } else {
                item { ResultCard(a) }
                if (a.numeric) item { NumberNote(a) }
                if (a.parts.isNotEmpty()) item { AttackerSees(a, vm.showPassword) }
                item { SectionTitle(Str.t(R.string.who_could_crack_it), Str.t(R.string.two_very_different_kinds_of_attack)) }
                items(a.outcomes, key = { it.scenario.id }) { o ->
                    if (a.outcomes.first { it.scenario.group == o.scenario.group } === o) GroupHeader(o.scenario.group)
                    ScenarioCard(o)
                    Spacer(Modifier.height(12.dp))
                }
                item { Findings(a) }
                item {
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AuroraButton(Str.t(R.string.make_a_strong_one), Modifier.weight(1f), icon = Icons.Rounded.Casino) { vm.tab = Tab.GENERATE }
                        GhostButton(Str.t(R.string.share), icon = Icons.Rounded.Share) { onShare(a) }
                    }
                }
            }
        } else {
            item { CompareInputs(vm) }
            item { CompareResult(vm.result, vm.resultB) }
        }
        item { ProtectSection(if (vm.compare) null else a) }
        item { Footer() }
    }
}

@Composable
fun Footer() {
    val p = LocalPalette.current
    Column(Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(Str.t(R.string.developed_by_jonathan_jackson), style = MaterialTheme.typography.labelMedium, color = p.inkFaint)
        Text(Str.t(R.string.torus_apps_privacy_by_design), style = MaterialTheme.typography.labelSmall, color = p.inkFaint)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EmptyState(vm: AppViewModel) {
    val p = LocalPalette.current
    GlassCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            StrengthRing(null, size = 74.dp, stroke = 8.dp) {
                Icon(Icons.Rounded.PhonelinkLock, null, tint = p.deep(Brand.Blue), modifier = Modifier.size(28.dp))
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(Str.t(R.string.nothing_checked_yet), style = MaterialTheme.typography.titleMedium, color = p.ink)
                Text(Str.t(R.string.youll_see_its_strength_who_could), style = MaterialTheme.typography.bodySmall, color = p.inkSoft)
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(Str.t(R.string.try_an_example), style = MaterialTheme.typography.labelSmall, color = p.inkFaint)
        Spacer(Modifier.height(8.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("password123", "1234", "Liverpool2024!", "glider-lantern-pebble-cactus-velvet-yonder").forEach { s ->
                Box(
                    Modifier.clip(CircleShape).background(p.surfaceHi).border(1.dp, p.stroke, CircleShape)
                        .clickable(role = Role.Button) { vm.showPassword = true; vm.setInput(s, external = true) }
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                ) { Text(s, style = MaterialTheme.typography.labelMedium, color = p.ink, maxLines = 1, overflow = TextOverflow.Ellipsis) }
            }
        }
        Spacer(Modifier.height(16.dp))
        PrivacyLine(Icons.Rounded.WifiOff, Str.t(R.string.no_internet_permission_it_cant_send))
        PrivacyLine(Icons.Rounded.PrivacyTip, Str.t(R.string.nothing_is_saved_and_screenshots_are))
        PrivacyLine(Icons.Rounded.CheckCircle, Str.t(R.string.wiped_the_moment_you_leave_the))
    }
}

@Composable
private fun PrivacyLine(icon: ImageVector, text: String) {
    val p = LocalPalette.current
    Row(Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = p.deep(Brand.Teal), modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, color = p.inkSoft)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ResultCard(a: Analysis) {
    val p = LocalPalette.current
    val c = p.level(a.score)
    GlassCard(border = androidx.compose.ui.graphics.Brush.linearGradient(listOf(c.copy(alpha = 0.7f), c.copy(alpha = 0.15f)))) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            StrengthRing(a.score, size = 124.dp, stroke = 12.dp) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${a.score}", style = MaterialTheme.typography.displaySmall, color = c, fontWeight = FontWeight.ExtraBold)
                    Text(Str.t(R.string.of_4), style = MaterialTheme.typography.labelMedium, color = p.inkFaint)
                }
            }
            Spacer(Modifier.width(18.dp))
            Column(Modifier.weight(1f)) {
                FitText(Words.show(a.label), style = MaterialTheme.typography.headlineSmall, color = c, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(4.dp))
                Text(Str.f(if (a.isPin) R.string.crack_about_pin else R.string.crack_about, Words.guesses(a.guesses)), style = MaterialTheme.typography.bodyMedium, color = p.inkSoft)
            }
        }
        Spacer(Modifier.height(14.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (a.leakedRank != null) Pill(Str.t(R.string.in_leaked_lists), p.level(0), icon = Icons.Rounded.Warning)
            if (a.isPin) Pill(Str.t(R.string.pin_mode), Brand.Blue)
            Pill(Str.q(R.plurals.characters, a.length, a.length), p.inkSoft)
            Pill(Str.q(R.plurals.bits, a.bits.roundToLong().toInt(), a.bits.roundToLong()), p.inkSoft)
        }
    }
}

/** Why a number can rate very differently depending on its length: up to 16 digits is a phone PIN, longer is a password. */
@Composable
fun NumberNote(a: Analysis) {
    val p = LocalPalette.current
    Spacer(Modifier.height(12.dp))
    GlassCard(padding = 16.dp, border = androidx.compose.ui.graphics.Brush.linearGradient(listOf(Brand.Blue.copy(alpha = 0.5f), Brand.Blue.copy(alpha = 0.15f)))) {
        Row(verticalAlignment = Alignment.Top) {
            Icon(Icons.Rounded.Info, null, tint = p.deep(Brand.Blue), modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(if (a.isPin) Str.t(R.string.rated_as_a_phone_pin) else Str.t(R.string.rated_as_a_password_not_a), style = MaterialTheme.typography.titleSmall, color = p.ink)
                Spacer(Modifier.height(4.dp))
                Text(
                    if (a.isPin) Str.t(if (a.length == 16) R.string.number_note_pin_16 else R.string.number_note_pin)
                    else Str.t(R.string.android_pins_can_be_at_most),
                    style = MaterialTheme.typography.bodySmall, color = p.inkSoft,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AttackerSees(a: Analysis, show: Boolean) {
    val p = LocalPalette.current
    SectionTitle(Str.t(R.string.how_an_attacker_sees_it), Str.t(R.string.attackers_dont_guess_letter_by_letter))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        a.parts.forEach { part ->
            val random = part.kind == "Random characters"
            val col = p.deep(if (random) Brand.Teal else if (part.kind.startsWith("Common")) p.level(0) else Brand.Violet)
            Column(
                Modifier.clip(RoundedCornerShape(14.dp)).background(col.copy(alpha = 0.12f)).border(1.dp, col.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Text(if (show) part.token else "•".repeat(part.token.length.coerceAtMost(16)), style = MaterialTheme.typography.titleSmall, color = p.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(Words.show(part.kind), style = MaterialTheme.typography.labelSmall, color = col)
            }
        }
    }
}

/** "If someone has your phone" / "If your password leaks or a file is copied", above each group of cards. */
@Composable
fun GroupHeader(g: Group) {
    val p = LocalPalette.current
    Row(Modifier.padding(top = 6.dp, bottom = 12.dp), verticalAlignment = Alignment.Top) {
        Box(Modifier.size(width = 4.dp, height = 40.dp).clip(RoundedCornerShape(2.dp)).background(p.deep(if (g == Group.PHONE) Brand.Teal else Brand.Violet)))
        Spacer(Modifier.width(12.dp))
        Column {
            Text(Words.show(g.title), style = MaterialTheme.typography.titleMedium, color = p.ink)
            Text(Words.show(g.sub), style = MaterialTheme.typography.bodySmall, color = p.inkSoft)
        }
    }
}

@Composable
fun ScenarioCard(o: Outcome) {
    val p = LocalPalette.current
    var open by rememberSaveable(o.scenario.id) { mutableStateOf(false) }
    val band = Scenarios.band(o.fastest)
    val c = p.level(band)
    GlassCard(Modifier.animateContentSize(), padding = 16.dp, onClick = { open = !open }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(o.scenario.id.icon(), c)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                FitText(Words.show(o.scenario.title), style = MaterialTheme.typography.titleSmall, color = p.ink)
                Text(Words.show(o.scenario.who), style = MaterialTheme.typography.bodySmall, color = p.inkSoft, maxLines = if (Str.english()) 2 else 4, overflow = TextOverflow.Ellipsis)
            }
            Icon(Icons.Rounded.ExpandMore, if (open) Str.t(R.string.hide_details) else Str.t(R.string.show_details), tint = p.inkFaint, modifier = Modifier.rotate(if (open) 180f else 0f))
        }
        o.lines.forEach { l ->
            val lc = p.level(Scenarios.band(l.seconds))
            Spacer(Modifier.height(12.dp))
            if (l.label != null) Text(Words.show(l.label), style = MaterialTheme.typography.labelMedium, color = p.inkFaint)
            FitText(Words.time(l.seconds), style = MaterialTheme.typography.titleLarge, color = lc, fontSize = 21.sp)
            Spacer(Modifier.height(6.dp))
            TimeBar(Scenarios.barFraction(l.seconds), lc)
        }
        AnimatedVisibility(open) {
            Column(Modifier.padding(top = 14.dp)) {
                Text(Str.t(R.string.how_we_worked_this_out), style = MaterialTheme.typography.labelLarge, color = p.ink)
                Spacer(Modifier.height(4.dp))
                Text(Words.show(o.scenario.method), style = MaterialTheme.typography.bodySmall, color = p.inkSoft)
                Spacer(Modifier.height(6.dp))
                Text(Str.f(R.string.guesses_needed, Words.guesses(o.lines.first().guesses)), style = MaterialTheme.typography.bodySmall, color = p.inkSoft)
            }
        }
    }
}

@Composable
private fun Findings(a: Analysis) {
    val p = LocalPalette.current
    if (a.findings.isEmpty()) return
    SectionTitle(if (a.score >= 3) Str.t(R.string.why_it_holds_up) else Str.t(R.string.what_to_fix))
    GlassCard {
        a.findings.forEachIndexed { i, f ->
            if (i > 0) Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.Top) {
                val (icon, col) = when {
                    f.good -> Icons.Rounded.CheckCircle to p.level(4)
                    f.severe -> Icons.Rounded.Warning to p.level(0)
                    else -> Icons.Rounded.TipsAndUpdates to p.level(2)
                }
                Icon(icon, null, tint = col, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(12.dp))
                Text(Words.show(f.text), style = MaterialTheme.typography.bodyMedium, color = p.ink, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun CompareInputs(vm: AppViewModel) {
    val p = LocalPalette.current
    Text(Str.t(R.string.password_a), style = MaterialTheme.typography.labelSmall, color = p.deep(Brand.Blue))
    Spacer(Modifier.height(6.dp))
    SecureField(vm.input, vm.inputVersion, Str.t(R.string.first_password_or_pin), { vm.setInput(it) }, vm.showPassword, { vm.showPassword = it }, accent = Brand.Blue)
    Spacer(Modifier.height(14.dp))
    Text(Str.t(R.string.password_b), style = MaterialTheme.typography.labelSmall, color = p.deep(Brand.Violet))
    Spacer(Modifier.height(6.dp))
    SecureField(vm.inputB, vm.inputVersion, Str.t(R.string.second_password_or_pin), { vm.setInputB(it) }, vm.showPassword, { vm.showPassword = it }, accent = Brand.Violet)
    Spacer(Modifier.height(16.dp))
    if (vm.result == null && vm.resultB == null)
        Text(Str.t(R.string.type_two_passwords_to_see_which), style = MaterialTheme.typography.bodyMedium, color = p.inkSoft)
}

@Composable
private fun CompareResult(a: Analysis?, b: Analysis?) {
    val p = LocalPalette.current
    if (a == null && b == null) return
    GlassCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Side("A", a, Brand.Blue, Modifier.weight(1f))
            Text(Str.t(R.string.vs), style = MaterialTheme.typography.titleMedium, color = p.inkFaint)
            Side("B", b, Brand.Violet, Modifier.weight(1f))
        }
        if (a != null && b != null) {
            Spacer(Modifier.height(14.dp))
            val diff = log10(b.guesses) - log10(a.guesses)
            val verdict = when {
                kotlin.math.abs(diff) < 0.3 -> Str.t(R.string.theyre_about_as_hard_as_each)
                else -> {
                    val (w, n) = if (diff > 0) "B" to diff else "A" to -diff
                    Str.f(R.string.harder_to_crack, w, Words.times(n))
                }
            }
            Text(verdict, style = MaterialTheme.typography.titleMedium, color = p.ink)
            Spacer(Modifier.height(12.dp))
            Scenarios.all.forEachIndexed { i, s ->
                if (i == 0 || Scenarios.all[i - 1].group != s.group)
                    Text(Words.show(s.group.title).uppercase(Str.locale()), style = MaterialTheme.typography.labelSmall, color = p.deep(Brand.Blue), modifier = Modifier.padding(top = if (i == 0) 0.dp else 10.dp, bottom = 2.dp))
                val ta = a.outcomes[i].lines.first().seconds
                val tb = b.outcomes[i].lines.first().seconds
                Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(s.id.icon(), null, tint = p.inkFaint, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    FitText(Words.show(s.title), style = MaterialTheme.typography.bodySmall, color = p.inkSoft, modifier = Modifier.weight(1.1f))
                    FitText(Words.shortTime(ta), style = MaterialTheme.typography.labelMedium, color = p.level(Scenarios.band(ta)), modifier = Modifier.weight(1f), maxLines = 2)
                    FitText(Words.shortTime(tb), style = MaterialTheme.typography.labelMedium, color = p.level(Scenarios.band(tb)), modifier = Modifier.weight(1f), maxLines = 2)
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(Str.t(R.string.forever_means_longer_than_the_universe), style = MaterialTheme.typography.labelSmall, color = p.inkFaint)
        }
    }
}

/** "about 2.4 times", in English. [Words.times] shows it in the other languages. */
internal fun times(log: Double): String {
    val x = Math.pow(10.0, log)
    return when {
        x < 10 -> String.format(java.util.Locale.UK, "about %.1f times", x).replace(".0 ", " ")
        x < 1e6 -> String.format(java.util.Locale.UK, "about %,d times", x.roundToLong())
        x < 1e9 -> String.format(java.util.Locale.UK, "about %.0f million times", x / 1e6)
        x < 1e12 -> String.format(java.util.Locale.UK, "about %.0f billion times", x / 1e9)
        else -> "more than a trillion times"
    }
}

@Composable
private fun Side(name: String, a: Analysis?, accent: Color, modifier: Modifier) {
    val p = LocalPalette.current
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(name, style = MaterialTheme.typography.labelLarge, color = p.deep(accent))
        Spacer(Modifier.height(6.dp))
        StrengthRing(a?.score, size = 86.dp, stroke = 9.dp) {
            Text(a?.score?.toString() ?: "–", style = MaterialTheme.typography.headlineSmall, color = if (a == null) p.inkFaint else p.level(a.score))
        }
        Spacer(Modifier.height(6.dp))
        FitText(if (a == null) Str.t(R.string.waiting) else Words.show(a.label), style = MaterialTheme.typography.titleSmall, color = if (a == null) p.inkFaint else p.level(a.score))
    }
}
