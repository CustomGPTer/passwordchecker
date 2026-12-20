// SPDX-License-Identifier: GPL-3.0-only
// Password Checker – Copyright (C) 2026 Jonathan Jackson – torusapps.com
// Forks must keep the torusapps.com credit. See NOTICE.
package uk.jj.passwordchecker.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import uk.jj.passwordchecker.engine.Scenarios

data class Lesson(val icon: ImageVector, val color: Color, val title: String, val lead: String, val body: String)

val Lessons = listOf(
    Lesson(
        Icons.Rounded.Key, Brand.Blue, "How cracking really works", "Attackers don't try every password. They try the likely ones first.",
        "They start with passwords from earlier leaks, then dictionary words, names, places and dates, then the same again with capitals, numbers on the end and swaps like @ for a. " +
            "Only after all that do they try random combinations. That's why P@ssw0rd! falls in seconds, however clever it looks.",
    ),
    Lesson(
        Icons.Rounded.Straighten, Brand.Violet, "Length beats symbols", "Every extra character multiplies the work.",
        "Adding one random character makes a password dozens of times harder to crack. Adding a symbol to a short word barely helps, because attackers try that automatically. " +
            "Twenty small letters chosen at random are far stronger than eight characters full of symbols.",
    ),
    Lesson(
        Icons.Rounded.TextFields, Brand.Teal, "Passphrases are easy and strong", "Six random words beat a complicated password.",
        "A passphrase like glider-lantern-pebble-cactus-velvet-yonder is easy to picture and type. Even if an attacker knows the word list, a cracking farm would need decades, and against a well-protected file it's practically impossible. " +
            "Let a generator pick the words: people tend to choose words that go together, and attackers know it.",
    ),
    Lesson(
        Icons.Rounded.VerifiedUser, Color(0xFF4ADE80), "Turn on two-step login", "A leaked password alone is no longer enough.",
        "Switch it on for email, banking and social media. Even if someone learns your password, they also need the code from your phone or a security key. " +
            "Your email account matters most, because it can reset every other password.",
    ),
    Lesson(
        Icons.Rounded.LinkOff, Color(0xFFFF8A3D), "Never reuse a password", "One leak shouldn't open every door.",
        "When a website is hacked, criminals try the same email and password on banks, shops and email straight away. " +
            "Use a different password for every account. A password manager such as Password Vault remembers them for you.",
    ),
    Lesson(
        Icons.Rounded.Dialpad, Color(0xFFFF5470), "Better phone PINs", "Six digits or more, and nothing about you.",
        "Avoid birthdays, years, repeats like 1111, runs like 1234 and shapes on the keypad like 2580. Use at least six digits. " +
            "Some phones can wipe themselves after too many wrong tries; turn that on if yours can, and keep a backup.",
    ),
)

@Composable
fun LearnScreen(vm: AppViewModel) {
    val p = LocalPalette.current
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    LazyColumn(contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = top + 8.dp, bottom = 28.dp)) {
        item {
            ScreenHeader("Stay a step ahead", "Six short lessons that make the biggest difference, then how every time in the app is worked out.")
            Spacer(Modifier.height(18.dp))
        }
        items(Lessons) { l -> LessonCard(l); Spacer(Modifier.height(12.dp)) }
        item {
            SectionTitle("How we work out the times", "Estimates for an average attack. A lucky attacker can be faster; a careful one slower.")
        }
        items(Scenarios.all) { s ->
            if (Scenarios.all.first { it.group == s.group } === s) GroupHeader(s.group)
            GlassCard(padding = 16.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(s.id.icon(), Brand.Blue, 38.dp)
                    Spacer(Modifier.width(12.dp))
                    Text(s.title, style = MaterialTheme.typography.titleSmall, color = p.ink)
                }
                Spacer(Modifier.height(8.dp))
                Text(s.method, style = MaterialTheme.typography.bodySmall, color = p.inkSoft)
            }
            Spacer(Modifier.height(10.dp))
        }
        item {
            GlassCard(padding = 16.dp) {
                Text("Where the strength comes from", style = MaterialTheme.typography.titleSmall, color = p.ink)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Three checks run on your phone and the lowest answer wins: Password Vault's checker (common passwords, repeats, keyboard runs, dates and words), " +
                        "the zxcvbn pattern matcher (names, words, swapped letters, keyboard shapes, years and sequences) and the UK National Cyber Security Centre's list of the 100,000 most-used leaked passwords. " +
                        "PINs are judged by the order attackers really try PINs in: the most common first, then patterns, then dates.",
                    style = MaterialTheme.typography.bodySmall, color = p.inkSoft,
                )
            }
        }
        item { ProtectSection(vm.result) ; Footer() }
    }
}

@Composable
private fun LessonCard(l: Lesson) {
    val p = LocalPalette.current
    var open by rememberSaveable(l.title) { mutableStateOf(false) }
    GlassCard(Modifier.animateContentSize(), onClick = { open = !open }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(l.icon, l.color, 50.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(l.title, style = MaterialTheme.typography.titleMedium, color = p.ink)
                Text(l.lead, style = MaterialTheme.typography.bodySmall, color = p.inkSoft)
            }
            Icon(Icons.Rounded.ExpandMore, if (open) "Hide" else "Read more", tint = p.inkFaint, modifier = Modifier.rotate(if (open) 180f else 0f))
        }
        AnimatedVisibility(open) {
            Text(l.body, style = MaterialTheme.typography.bodyMedium, color = p.ink, modifier = Modifier.padding(top = 12.dp))
        }
    }
}
