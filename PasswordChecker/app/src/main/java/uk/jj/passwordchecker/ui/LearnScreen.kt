// SPDX-License-Identifier: GPL-3.0-only
// Password Checker – Copyright (C) 2026 Jonathan Jackson – torusapps.com
// Forks must keep the torusapps.com credit. See NOTICE.
package uk.jj.passwordchecker.ui

import uk.jj.passwordchecker.Str
import uk.jj.passwordchecker.R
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

val Lessons get() = listOf(
    Lesson(
        Icons.Rounded.Key, Brand.Blue, Str.t(R.string.how_cracking_really_works), Str.t(R.string.attackers_dont_try_every_password_they),
        Str.t(R.string.they_start_with_passwords_from_earlier),
    ),
    Lesson(
        Icons.Rounded.Straighten, Brand.Violet, Str.t(R.string.length_beats_symbols), Str.t(R.string.every_extra_character_multiplies_the_work),
        Str.t(R.string.adding_one_random_character_makes_a),
    ),
    Lesson(
        Icons.Rounded.TextFields, Brand.Teal, Str.t(R.string.passphrases_are_easy_and_strong), Str.t(R.string.six_random_words_beat_a_complicated),
        Str.t(R.string.a_passphrase_like_glider_lantern_pebble),
    ),
    Lesson(
        Icons.Rounded.VerifiedUser, Color(0xFF4ADE80), Str.t(R.string.turn_on_two_step_login), Str.t(R.string.a_leaked_password_alone_is_no),
        Str.t(R.string.switch_it_on_for_email_banking),
    ),
    Lesson(
        Icons.Rounded.LinkOff, Color(0xFFFF8A3D), Str.t(R.string.never_reuse_a_password), Str.t(R.string.one_leak_shouldnt_open_every_door),
        Str.t(R.string.when_a_website_is_hacked_criminals),
    ),
    Lesson(
        Icons.Rounded.Dialpad, Color(0xFFFF5470), Str.t(R.string.better_phone_pins), Str.t(R.string.six_digits_or_more_and_nothing),
        Str.t(R.string.avoid_birthdays_years_repeats_like_1111),
    ),
)

@Composable
fun LearnScreen(vm: AppViewModel) {
    val p = LocalPalette.current
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    LazyColumn(contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = top + 8.dp, bottom = 28.dp)) {
        item {
            ScreenHeader(Str.t(R.string.stay_a_step_ahead), Str.t(R.string.six_short_lessons_that_make_the))
            Spacer(Modifier.height(18.dp))
        }
        items(Lessons) { l -> LessonCard(l); Spacer(Modifier.height(12.dp)) }
        item {
            SectionTitle(Str.t(R.string.how_we_work_out_the_times), Str.t(R.string.estimates_for_an_average_attack_a))
        }
        items(Scenarios.all) { s ->
            if (Scenarios.all.first { it.group == s.group } === s) GroupHeader(s.group)
            GlassCard(padding = 16.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(s.id.icon(), Brand.Blue, 38.dp)
                    Spacer(Modifier.width(12.dp))
                    Text(Words.show(s.title), style = MaterialTheme.typography.titleSmall, color = p.ink)
                }
                Spacer(Modifier.height(8.dp))
                Text(Words.show(s.method), style = MaterialTheme.typography.bodySmall, color = p.inkSoft)
            }
            Spacer(Modifier.height(10.dp))
        }
        item {
            GlassCard(padding = 16.dp) {
                Text(Str.t(R.string.where_the_strength_comes_from), style = MaterialTheme.typography.titleSmall, color = p.ink)
                Spacer(Modifier.height(6.dp))
                Text(
                    Str.t(R.string.three_checks_run_on_your_phone),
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
                FitText(l.title, style = MaterialTheme.typography.titleMedium, color = p.ink)
                Text(l.lead, style = MaterialTheme.typography.bodySmall, color = p.inkSoft)
            }
            Icon(Icons.Rounded.ExpandMore, if (open) Str.t(R.string.hide) else Str.t(R.string.read_more), tint = p.inkFaint, modifier = Modifier.rotate(if (open) 180f else 0f))
        }
        AnimatedVisibility(open) {
            Text(l.body, style = MaterialTheme.typography.bodyMedium, color = p.ink, modifier = Modifier.padding(top = 12.dp))
        }
    }
}
