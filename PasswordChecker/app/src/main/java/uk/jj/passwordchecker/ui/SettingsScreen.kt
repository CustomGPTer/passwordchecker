// SPDX-License-Identifier: GPL-3.0-only
// Password Checker – Copyright (C) 2026 Jonathan Jackson – torusapps.com
// Forks must keep the torusapps.com credit. See NOTICE.
package uk.jj.passwordchecker.ui

import android.app.StatusBarManager
import android.content.ComponentName
import android.content.Intent
import android.graphics.drawable.Icon
import android.net.Uri
import android.os.Build
import androidx.compose.foundation.clickable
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
            ScreenHeader("Settings", "Nothing you type is ever saved. Only these choices are.")
            SectionTitle("Private by design")
            GlassCard(border = androidx.compose.ui.graphics.Brush.linearGradient(listOf(Brand.Teal.copy(alpha = 0.6f), Brand.Blue.copy(alpha = 0.4f)))) {
                listOf(
                    "No internet permission: Password Checker cannot go online",
                    "Nothing you type is saved, logged or sent",
                    "Screenshots and the recent-apps preview are blocked",
                    "The keyboard is told not to learn or suggest what you type",
                    "Everything typed is wiped as soon as you leave the app",
                    "No adverts, no account, no tracking",
                ).forEach { t ->
                    Row(Modifier.padding(vertical = 5.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Rounded.CheckCircle, null, tint = p.deep(Brand.Teal), modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(t, style = MaterialTheme.typography.bodyMedium, color = p.ink)
                    }
                }
            }
            SectionTitle("Appearance")
            Segmented(listOf("System", "Dark", "Light"), vm.theme.ordinal) { vm.updateTheme(ThemeMode.entries[it]) }
            Spacer(Modifier.height(12.dp))
            GlassCard(padding = 14.dp) {
                ToggleRow("Vibrate when the strength changes", vm.haptics) { vm.updateHaptics(it) }
                ToggleRow("Clear copied passwords", vm.clearClipboard, "Wipes the clipboard 30 seconds after you copy from the generator") { vm.updateClear(it) }
            }
            if (Build.VERSION.SDK_INT >= 33) {
                SectionTitle("Quick Settings tile")
                GlassCard(padding = 14.dp) {
                    LinkRow(Icons.Rounded.TouchApp, "Add the Check a password tile", "Pull down from the top of the screen and tap to check straight away") {
                        runCatching {
                            ctx.getSystemService(StatusBarManager::class.java).requestAddTileService(
                                ComponentName(ctx, CheckerTile::class.java), "Check a password",
                                Icon.createWithResource(ctx, R.drawable.ic_tile), ctx.mainExecutor,
                            ) { }
                        }
                    }
                }
            }
            SectionTitle("Torus Apps")
            GlassCard(padding = 6.dp) {
                LinkRow(Icons.Rounded.Apps, "More apps", "Every app by Torus Apps, at torusapps.com") { ctx.openLink(TorusLinks.HOME) }
                LinkRow(Icons.Rounded.SystemUpdate, "Check for updates", "Opens Password Checker's page in your browser") { ctx.openLink(TorusLinks.PAGE) }
                LinkRow(Icons.Rounded.Policy, "Privacy policy", null) { ctx.openLink(TorusLinks.PRIVACY) }
                LinkRow(Icons.Rounded.Email, "Send feedback", TorusLinks.EMAIL) {
                    runCatching { ctx.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${TorusLinks.EMAIL}?subject=Password%20Checker")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                }
                LinkRow(Icons.Rounded.Code, "Open source (GPL-3.0)", "View source and licence") { ctx.openLink(TorusLinks.SOURCE) }
                LinkRow(Icons.Rounded.Description, "Licences", "The open-source parts this app uses") { licences = true }
            }
            Spacer(Modifier.height(24.dp))
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Password Checker ${BuildConfigInfo.versionName(ctx)}", style = MaterialTheme.typography.titleSmall, color = p.ink)
                Text(TorusLinks.DEVELOPER, style = MaterialTheme.typography.bodySmall, color = p.inkSoft)
                Text(TorusLinks.CREDIT, style = MaterialTheme.typography.labelSmall, color = p.inkFaint, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                Text("Torus Apps · Privacy by design", style = MaterialTheme.typography.labelSmall, color = p.inkFaint)
            }
        }
    }
    if (licences) AlertDialog(
        onDismissRequest = { licences = false },
        confirmButton = { TextButton({ licences = false }) { Text("Close") } },
        title = { Text("Licences") },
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
