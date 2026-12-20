// SPDX-License-Identifier: GPL-3.0-only
// Password Checker – Copyright (C) 2026 Jonathan Jackson – torusapps.com
// Forks must keep the torusapps.com credit. See NOTICE.
package uk.jj.passwordchecker.ui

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
            Text("by Torus Apps", style = MaterialTheme.typography.labelMedium, color = p.inkFaint)
        }
        Pill("Offline", Brand.Teal, icon = Icons.Rounded.WifiOff)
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
            ScreenHeader("How long would it take to crack?", "Type a password or PIN. It is checked on this phone, never saved and never sent.")
            Spacer(Modifier.height(18.dp))
            Segmented(listOf("Check one", "Compare two"), if (vm.compare) 1 else 0) { vm.compare = it == 1 }
            Spacer(Modifier.height(14.dp))
        }
        if (!vm.compare) {
            item {
                SecureField(vm.input, vm.inputVersion, "Password or PIN", { vm.setInput(it) }, vm.showPassword, { vm.showPassword = it })
                Spacer(Modifier.height(16.dp))
            }
            if (a == null) {
                item { EmptyState(vm) }
            } else {
                item { ResultCard(a) }
                if (a.numeric) item { NumberNote(a) }
                if (a.parts.isNotEmpty()) item { AttackerSees(a, vm.showPassword) }
                item { SectionTitle("Who could crack it?", "Two very different kinds of attack. Tap a card to see how we worked it out.") }
                items(a.outcomes, key = { it.scenario.id }) { o ->
                    if (a.outcomes.first { it.scenario.group == o.scenario.group } === o) GroupHeader(o.scenario.group)
                    ScenarioCard(o)
                    Spacer(Modifier.height(12.dp))
                }
                item { Findings(a) }
                item {
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AuroraButton("Make a strong one", Modifier.weight(1f), icon = Icons.Rounded.Casino) { vm.tab = Tab.GENERATE }
                        GhostButton("Share", icon = Icons.Rounded.Share) { onShare(a) }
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
        Text("Developed by Jonathan Jackson", style = MaterialTheme.typography.labelMedium, color = p.inkFaint)
        Text("Torus Apps · Privacy by design", style = MaterialTheme.typography.labelSmall, color = p.inkFaint)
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
                Text("Nothing checked yet", style = MaterialTheme.typography.titleMedium, color = p.ink)
                Text("You'll see its strength, who could crack it and how long it would take.", style = MaterialTheme.typography.bodySmall, color = p.inkSoft)
            }
        }
        Spacer(Modifier.height(16.dp))
        Text("TRY AN EXAMPLE", style = MaterialTheme.typography.labelSmall, color = p.inkFaint)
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
        PrivacyLine(Icons.Rounded.WifiOff, "No internet permission. It can't send anything.")
        PrivacyLine(Icons.Rounded.PrivacyTip, "Nothing is saved, and screenshots are blocked.")
        PrivacyLine(Icons.Rounded.CheckCircle, "Wiped the moment you leave the app.")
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
                    Text("of 4", style = MaterialTheme.typography.labelMedium, color = p.inkFaint)
                }
            }
            Spacer(Modifier.width(18.dp))
            Column(Modifier.weight(1f)) {
                Text(a.label, style = MaterialTheme.typography.headlineSmall, color = c, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(4.dp))
                Text("About ${Scenarios.guessWords(a.guesses)} to crack" + if (a.isPin) ", rated as a phone PIN." else ".", style = MaterialTheme.typography.bodyMedium, color = p.inkSoft)
            }
        }
        Spacer(Modifier.height(14.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (a.leakedRank != null) Pill("In leaked lists", p.level(0), icon = Icons.Rounded.Warning)
            if (a.isPin) Pill("PIN mode", Brand.Blue)
            Pill("${a.length} characters", p.inkSoft)
            Pill("≈ ${a.bits.roundToLong()} bits", p.inkSoft)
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
                Text(if (a.isPin) "Rated as a phone PIN" else "Rated as a password, not a PIN", style = MaterialTheme.typography.titleSmall, color = p.ink)
                Spacer(Modifier.height(4.dp))
                Text(
                    if (a.isPin) "Numbers of up to 16 digits are rated as a phone PIN. A phone makes attackers wait after wrong tries, so a PIN is rated against someone who has your phone. " +
                        "Used as a website password, the same number would be much weaker: see \"If your password leaks or a file is copied\" below." +
                        (if (a.length == 16) " One more digit and it would be rated as a password instead, which is why a 17-digit number can score far lower." else "")
                    else "Android PINs can be at most 16 digits, so a longer number is rated as a password that could leak, with no phone slowing attackers down. " +
                        "That's why it can score far lower than a slightly shorter number rated as a PIN. Runs like 654 or 999 and date-like chunks make numbers quicker to guess.",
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
    SectionTitle("How an attacker sees it", "Attackers don't guess letter by letter. They try whole pieces like these.")
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        a.parts.forEach { part ->
            val random = part.kind == "Random characters"
            val col = p.deep(if (random) Brand.Teal else if (part.kind.startsWith("Common")) p.level(0) else Brand.Violet)
            Column(
                Modifier.clip(RoundedCornerShape(14.dp)).background(col.copy(alpha = 0.12f)).border(1.dp, col.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Text(if (show) part.token else "•".repeat(part.token.length.coerceAtMost(16)), style = MaterialTheme.typography.titleSmall, color = p.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(part.kind, style = MaterialTheme.typography.labelSmall, color = col)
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
            Text(g.title, style = MaterialTheme.typography.titleMedium, color = p.ink)
            Text(g.sub, style = MaterialTheme.typography.bodySmall, color = p.inkSoft)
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
                Text(o.scenario.title, style = MaterialTheme.typography.titleSmall, color = p.ink)
                Text(o.scenario.who, style = MaterialTheme.typography.bodySmall, color = p.inkSoft, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            Icon(Icons.Rounded.ExpandMore, if (open) "Hide details" else "Show details", tint = p.inkFaint, modifier = Modifier.rotate(if (open) 180f else 0f))
        }
        o.lines.forEach { l ->
            val lc = p.level(Scenarios.band(l.seconds))
            Spacer(Modifier.height(12.dp))
            if (l.label != null) Text(l.label, style = MaterialTheme.typography.labelMedium, color = p.inkFaint)
            Text(Scenarios.human(l.seconds), style = MaterialTheme.typography.titleLarge, color = lc, fontSize = 21.sp)
            Spacer(Modifier.height(6.dp))
            TimeBar(Scenarios.barFraction(l.seconds), lc)
        }
        AnimatedVisibility(open) {
            Column(Modifier.padding(top = 14.dp)) {
                Text("How we worked this out", style = MaterialTheme.typography.labelLarge, color = p.ink)
                Spacer(Modifier.height(4.dp))
                Text(o.scenario.method, style = MaterialTheme.typography.bodySmall, color = p.inkSoft)
                Spacer(Modifier.height(6.dp))
                Text("Guesses needed: about " + Scenarios.guessWords(o.lines.first().guesses) + ".", style = MaterialTheme.typography.bodySmall, color = p.inkSoft)
            }
        }
    }
}

@Composable
private fun Findings(a: Analysis) {
    val p = LocalPalette.current
    if (a.findings.isEmpty()) return
    SectionTitle(if (a.score >= 3) "Why it holds up" else "What to fix")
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
                Text(f.text, style = MaterialTheme.typography.bodyMedium, color = p.ink, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun CompareInputs(vm: AppViewModel) {
    val p = LocalPalette.current
    Text("PASSWORD A", style = MaterialTheme.typography.labelSmall, color = p.deep(Brand.Blue))
    Spacer(Modifier.height(6.dp))
    SecureField(vm.input, vm.inputVersion, "First password or PIN", { vm.setInput(it) }, vm.showPassword, { vm.showPassword = it }, accent = Brand.Blue)
    Spacer(Modifier.height(14.dp))
    Text("PASSWORD B", style = MaterialTheme.typography.labelSmall, color = p.deep(Brand.Violet))
    Spacer(Modifier.height(6.dp))
    SecureField(vm.inputB, vm.inputVersion, "Second password or PIN", { vm.setInputB(it) }, vm.showPassword, { vm.showPassword = it }, accent = Brand.Violet)
    Spacer(Modifier.height(16.dp))
    if (vm.result == null && vm.resultB == null)
        Text("Type two passwords to see which one would last longer, and by how much.", style = MaterialTheme.typography.bodyMedium, color = p.inkSoft)
}

@Composable
private fun CompareResult(a: Analysis?, b: Analysis?) {
    val p = LocalPalette.current
    if (a == null && b == null) return
    GlassCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Side("A", a, Brand.Blue, Modifier.weight(1f))
            Text("vs", style = MaterialTheme.typography.titleMedium, color = p.inkFaint)
            Side("B", b, Brand.Violet, Modifier.weight(1f))
        }
        if (a != null && b != null) {
            Spacer(Modifier.height(14.dp))
            val diff = log10(b.guesses) - log10(a.guesses)
            val verdict = when {
                kotlin.math.abs(diff) < 0.3 -> "They're about as hard as each other to crack."
                else -> {
                    val (w, n) = if (diff > 0) "B" to diff else "A" to -diff
                    "$w is " + times(n) + " harder to crack."
                }
            }
            Text(verdict, style = MaterialTheme.typography.titleMedium, color = p.ink)
            Spacer(Modifier.height(12.dp))
            Scenarios.all.forEachIndexed { i, s ->
                if (i == 0 || Scenarios.all[i - 1].group != s.group)
                    Text(s.group.title.uppercase(), style = MaterialTheme.typography.labelSmall, color = p.deep(Brand.Blue), modifier = Modifier.padding(top = if (i == 0) 0.dp else 10.dp, bottom = 2.dp))
                val ta = a.outcomes[i].lines.first().seconds
                val tb = b.outcomes[i].lines.first().seconds
                Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(s.id.icon(), null, tint = p.inkFaint, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(s.title, style = MaterialTheme.typography.bodySmall, color = p.inkSoft, modifier = Modifier.weight(1.1f))
                    Text(Scenarios.short(ta), style = MaterialTheme.typography.labelMedium, color = p.level(Scenarios.band(ta)), modifier = Modifier.weight(1f), maxLines = 2)
                    Text(Scenarios.short(tb), style = MaterialTheme.typography.labelMedium, color = p.level(Scenarios.band(tb)), modifier = Modifier.weight(1f), maxLines = 2)
                }
            }
            Spacer(Modifier.height(6.dp))
            Text("Forever means longer than the universe has existed.", style = MaterialTheme.typography.labelSmall, color = p.inkFaint)
        }
    }
}

private fun times(log: Double): String {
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
        Text(a?.label ?: "Waiting", style = MaterialTheme.typography.titleSmall, color = if (a == null) p.inkFaint else p.level(a.score))
    }
}
