// SPDX-License-Identifier: GPL-3.0-only
// Password Checker – Copyright (C) 2026 Jonathan Jackson – torusapps.com
// Forks must keep the torusapps.com credit. See NOTICE.
package uk.jj.passwordchecker.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.EnhancedEncryption
import androidx.compose.material.icons.rounded.HourglassBottom
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import uk.jj.passwordchecker.R
import uk.jj.passwordchecker.TorusLinks
import uk.jj.passwordchecker.engine.Analysis

/** Jonathan Jackson's apps that finish the job a strong password starts. */
enum class PromoApp(
    val title: String,
    val tagline: String,
    @DrawableRes val icon: Int,
    val url: String,
    val tint: Color,
    val features: List<String>,
) {
    VAULT(
        "Password Vault", "The encrypted password manager that never goes online", R.drawable.promo_passwordvault, TorusLinks.VAULT, Color(0xFF3FE0B0),
        listOf(
            "AES-256 encryption with Argon2id key-stretching, so every guess at your master password is slow",
            "Creates and remembers a different strong password for every account",
            "Fingerprint unlock, and copied passwords are wiped from the clipboard",
            "Encrypted backups you keep. No account, no cloud, no internet permission",
        ),
    ),
    FILES(
        "Torus File Manager", "A private file manager with an encrypted vault", R.drawable.promo_torus_file_manager, TorusLinks.FILES, Color(0xFF5BA8FF),
        listOf(
            "An encrypted vault for private photos, documents and backups",
            "Argon2id key-stretching, with the vault key tied to your phone's security chip",
            "Growing waits after wrong passwords, and an optional erase after 10",
            "Every copy checked with SHA-256. No internet permission at all",
        ),
    ),
    LOCK(
        "iLock", "The app locker that cannot go online", R.drawable.promo_ilock, TorusLinks.LOCK, Color(0xFF6E9BFF),
        listOf(
            "A PIN, pattern or fingerprint in front of banking, photos and messages",
            "Logs wrong tries and can take a photo of whoever made them",
            "Guards Settings and app installs, and can stop itself being removed",
            "Hide apps behind a fake crash screen. No internet permission",
        ),
    ),
}

/** Which app helps most with this result, and why. Null when nothing has been checked yet. */
fun recommend(a: Analysis?): Pair<PromoApp, String>? = when {
    a == null -> null
    a.isPin && a.score <= 2 -> PromoApp.LOCK to "Your PIN is all that stands between a thief and every app on your phone. iLock adds a second lock to the apps that matter most."
    a.isPin -> PromoApp.LOCK to "A good PIN guards the phone. iLock gives banking, photos and messages their own lock as well."
    a.leakedRank != null || a.score <= 1 -> PromoApp.VAULT to "Let Password Vault create and remember a different strong password for every account, so one leak can't unlock the rest."
    a.score == 2 -> PromoApp.VAULT to "Password Vault makes passwords like the Very strong ones here, and remembers them for you."
    else -> PromoApp.FILES to "Strong password. Keep your private files just as safe in an encrypted vault on your phone."
}

fun Context.openLink(url: String) {
    try { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (_: ActivityNotFoundException) { }
}

/** The "Protect what matters" section at the bottom of Check and Learn. */
@Composable
fun ProtectSection(analysis: Analysis?) {
    val p = LocalPalette.current
    val pick = recommend(analysis)
    SectionTitle("Protect what matters", "A strong password is step one. Proper encryption keeps your things safe even when someone has your phone or a copy of your files.")
    GlassCard(border = Brand.auroraD.let { Brush.linearGradient(listOf(Brand.Blue.copy(alpha = 0.5f), Brand.Violet.copy(alpha = 0.5f), Brand.Teal.copy(alpha = 0.4f))) }) {
        Text("What proper encryption does", style = MaterialTheme.typography.titleMedium, color = p.ink)
        Spacer(Modifier.height(10.dp))
        Explain(Icons.Rounded.EnhancedEncryption, Brand.Blue, "Scrambles your data", "AES-256 encryption turns files and passwords into noise that is useless without the key.")
        Explain(Icons.Rounded.HourglassBottom, Brand.Violet, "Makes every guess slow", "Key-stretching such as Argon2id makes each guess take real time and memory, so even a cracking farm crawls.")
        Explain(Icons.Rounded.Memory, Brand.Teal, "Uses your phone's security chip", "The key is tied to the phone, and the chip limits wrong tries, so a copy of the files on its own is not enough.")
        Explain(Icons.Rounded.CloudOff, Color(0xFF4ADE80), "Keeps it off the internet", "No cloud and no internet permission means there is no server to hack and nothing to leak.")
        Spacer(Modifier.height(4.dp))
        Text("These apps by Torus Apps do all of this, free and with no adverts.", style = MaterialTheme.typography.bodyMedium, color = p.inkSoft)
    }
    Spacer(Modifier.height(14.dp))
    val order = buildList { pick?.let { add(it.first) }; PromoApp.entries.forEach { if (it !in this) add(it) } }
    order.forEach { app ->
        AppCard(app, if (pick?.first == app) pick.second else null)
        Spacer(Modifier.height(14.dp))
    }
}

@Composable
private fun Explain(icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color, title: String, body: String) {
    val p = LocalPalette.current
    Row(Modifier.padding(bottom = 12.dp), verticalAlignment = Alignment.Top) {
        IconBadge(icon, color, 38.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = p.ink)
            Text(body, style = MaterialTheme.typography.bodySmall, color = p.inkSoft)
        }
    }
}

@Composable
fun AppCard(app: PromoApp, reason: String?) {
    val p = LocalPalette.current
    val ctx = LocalContext.current
    GlassCard(border = if (reason != null) Brush.linearGradient(listOf(app.tint, Brand.Violet)) else null) {
        if (reason != null) {
            Pill("Recommended for you", app.tint, icon = Icons.Rounded.AutoAwesome)
            Spacer(Modifier.height(12.dp))
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painterResource(app.icon), null,
                Modifier.size(58.dp).clip(RoundedCornerShape(16.dp)).border(1.dp, p.stroke, RoundedCornerShape(16.dp)),
            )
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(app.title, style = MaterialTheme.typography.titleLarge, color = p.ink)
                Text(app.tagline, style = MaterialTheme.typography.bodySmall, color = p.inkSoft)
            }
        }
        if (reason != null) {
            Spacer(Modifier.height(12.dp))
            Text(reason, style = MaterialTheme.typography.bodyMedium, color = p.ink)
        }
        Spacer(Modifier.height(12.dp))
        app.features.forEach { f ->
            Row(Modifier.padding(bottom = 8.dp), verticalAlignment = Alignment.Top) {
                Icon(Icons.Rounded.CheckCircle, null, tint = p.deep(app.tint), modifier = Modifier.size(18.dp).padding(top = 1.dp))
                Spacer(Modifier.width(10.dp))
                Text(f, style = MaterialTheme.typography.bodyMedium, color = p.inkSoft, modifier = Modifier.weight(1f))
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AuroraButton("Get it on Torus Apps", Modifier.fillMaxWidth(), icon = Icons.Rounded.Download) { ctx.openLink(app.url) }
        }
    }
}
