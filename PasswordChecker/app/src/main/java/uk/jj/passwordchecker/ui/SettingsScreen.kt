// SPDX-License-Identifier: GPL-3.0-only
// Password Checker – Copyright (C) 2026 Jonathan Jackson – torusapps.com
// Forks must keep the torusapps.com credit. See NOTICE.
package uk.jj.passwordchecker.ui

import uk.jj.passwordchecker.Str
import android.app.StatusBarManager
import android.content.ComponentName
import android.content.Intent
import android.graphics.drawable.Icon
import android.net.Uri
import android.os.Build
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.RadioButton
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import uk.jj.passwordchecker.BuildConfigInfo
import uk.jj.passwordchecker.CheckerTile
import uk.jj.passwordchecker.R
import uk.jj.passwordchecker.TorusLinks

@Composable
fun SettingsScreen(vm: AppViewModel) {
    val p = LocalPalette.current
    val ctx = LocalContext.current
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    var licences by remember { mutableStateOf(false) }
    LazyColumn(contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = top + 8.dp, bottom = 28.dp)) {
        item {
            ScreenHeader(Str.t(R.string.settings), Str.t(R.string.nothing_you_type_is_ever_saved))
            SectionTitle(Str.t(R.string.private_by_design))
            GlassCard(border = androidx.compose.ui.graphics.Brush.linearGradient(listOf(Brand.Teal.copy(alpha = 0.6f), Brand.Blue.copy(alpha = 0.4f)))) {
                listOf(
                    Str.t(R.string.no_internet_permission_password_checker_cannot),
                    Str.t(R.string.nothing_you_type_is_saved_logged),
                    Str.t(R.string.screenshots_and_the_recent_apps_preview),
                    Str.t(R.string.the_keyboard_is_told_not_to),
                    Str.t(R.string.everything_typed_is_wiped_as_soon),
                    Str.t(R.string.no_adverts_no_account_no_tracking),
                ).forEach { t ->
                    Row(Modifier.padding(vertical = 5.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Rounded.CheckCircle, null, tint = p.deep(Brand.Teal), modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(t, style = MaterialTheme.typography.bodyMedium, color = p.ink)
                    }
                }
            }
            SectionTitle(Str.t(R.string.appearance))
            Segmented(listOf(Str.t(R.string.system), Str.t(R.string.dark), Str.t(R.string.light)), vm.theme.ordinal) { vm.updateTheme(ThemeMode.entries[it]) }
            Spacer(Modifier.height(12.dp))
            GlassCard(padding = 14.dp) {
                ToggleRow(Str.t(R.string.vibrate_when_the_strength_changes), vm.haptics) { vm.updateHaptics(it) }
                LanguageRow()
                ToggleRow(Str.t(R.string.clear_copied_passwords), vm.clearClipboard, Str.t(R.string.wipes_the_clipboard_30_seconds_after)) { vm.updateClear(it) }
            }
            if (Build.VERSION.SDK_INT >= 33) {
                SectionTitle(Str.t(R.string.quick_settings_tile))
                GlassCard(padding = 14.dp) {
                    LinkRow(Icons.Rounded.TouchApp, Str.t(R.string.add_the_check_a_password_tile), Str.t(R.string.pull_down_from_the_top_of)) {
                        runCatching {
                            ctx.getSystemService(StatusBarManager::class.java).requestAddTileService(
                                ComponentName(ctx, CheckerTile::class.java), Str.t(R.string.check_a_password),
                                Icon.createWithResource(ctx, R.drawable.ic_tile), ctx.mainExecutor,
                            ) { }
                        }
                    }
                }
            }
            SectionTitle(Str.t(R.string.torus_apps))
            GlassCard(padding = 6.dp) {
                LinkRow(Icons.Rounded.Apps, Str.t(R.string.more_apps), Str.t(R.string.every_app_by_torus_apps_at)) { ctx.openLink(TorusLinks.HOME) }
                LinkRow(Icons.Rounded.SystemUpdate, Str.t(R.string.check_for_updates), Str.t(R.string.opens_password_checkers_page_in_your)) { ctx.openLink(TorusLinks.PAGE) }
                LinkRow(Icons.Rounded.Policy, Str.t(R.string.privacy_policy), null) { ctx.openLink(TorusLinks.PRIVACY) }
                LinkRow(Icons.Rounded.Email, Str.t(R.string.send_feedback), TorusLinks.EMAIL) {
                    runCatching { ctx.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${TorusLinks.EMAIL}?subject=Password%20Checker")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                }
                LinkRow(Icons.Rounded.Code, Str.t(R.string.open_source_gpl_3_0), Str.t(R.string.view_source_and_licence)) { ctx.openLink(TorusLinks.SOURCE) }
                LinkRow(Icons.Rounded.Description, Str.t(R.string.licences), Str.t(R.string.the_open_source_parts_this_app)) { licences = true }
            }
            Spacer(Modifier.height(24.dp))
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(Str.f(R.string.password_checker, BuildConfigInfo.versionName(ctx)), style = MaterialTheme.typography.titleSmall, color = p.ink)
                Text(Str.t(R.string.developed_by_jonathan_jackson), style = MaterialTheme.typography.bodySmall, color = p.inkSoft)
                Text(Str.t(R.string.password_checker_by_jonathan_jackson_torusapps), style = MaterialTheme.typography.labelSmall, color = p.inkFaint, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                Text(Str.t(R.string.torus_apps_privacy_by_design), style = MaterialTheme.typography.labelSmall, color = p.inkFaint)
            }
        }
    }
    if (licences) AlertDialog(
        onDismissRequest = { licences = false },
        confirmButton = { TextButton({ licences = false }) { Text(Str.t(R.string.close)) } },
        title = { Text(Str.t(R.string.licences)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                listOf(
                    "zxcvbn4j 1.9.0 — password strength estimation. MIT licence. © Nulab Inc. and the zxcvbn authors (Dropbox).",
                    "Password Vault engine — © Jonathan Jackson.",
                    "100,000 most-used passwords — UK National Cyber Security Centre, via SecLists (MIT licence).",
                    "EFF large word list — Electronic Frontier Foundation, CC BY 3.0.",
                    "Manrope typeface — SIL Open Font License 1.1.",
                    "AndroidX and Jetpack Compose — Apache License 2.0.",
                    "Kotlin — Apache License 2.0.",
                ).forEach { Text(it, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(bottom = 10.dp)) }
            }
        },
    )
}

/** Automatic follows the phone; anything else keeps Password Checker in that language. */
@Composable
private fun LanguageRow() {
    val p = LocalPalette.current
    val ctx = LocalContext.current
    var open by remember { mutableStateOf(false) }
    val now = Str.language()
    Row(
        Modifier.fillMaxWidth().clickable(role = Role.Button) { open = true }.padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(Str.t(R.string.language), style = MaterialTheme.typography.titleSmall, color = p.ink, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(12.dp))
        Text(Str.name(now), style = MaterialTheme.typography.bodyMedium, color = p.deep(Brand.Blue))
    }
    if (open) AlertDialog(
        onDismissRequest = { open = false },
        confirmButton = { TextButton({ open = false }) { Text(Str.t(R.string.close)) } },
        title = { Text(Str.t(R.string.language)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                (listOf("") + Str.LANGUAGES).forEach { tag ->
                    Row(
                        Modifier.fillMaxWidth().selectable(selected = tag == now, role = Role.RadioButton) {
                            open = false
                            if (tag != now) { Str.choose(tag); (ctx as? android.app.Activity)?.recreate() }
                        }.padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = tag == now, onClick = null)
                        Spacer(Modifier.width(14.dp))
                        Text(Str.name(tag), style = MaterialTheme.typography.bodyLarge, color = p.ink)
                    }
                }
            }
        },
    )
}

@Composable
private fun LinkRow(icon: ImageVector, title: String, sub: String?, onClick: () -> Unit) {
    val p = LocalPalette.current
    Row(
        Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick).padding(horizontal = 10.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBadge(icon, Brand.Blue, 38.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = p.ink)
            if (sub != null) Text(sub, style = MaterialTheme.typography.bodySmall, color = p.inkSoft)
        }
        Icon(Icons.AutoMirrored.Rounded.OpenInNew, null, tint = p.inkFaint, modifier = Modifier.size(18.dp))
    }
}
