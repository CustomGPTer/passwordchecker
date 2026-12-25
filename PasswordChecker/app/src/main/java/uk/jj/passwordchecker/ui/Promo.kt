// SPDX-License-Identifier: GPL-3.0-only
// Password Checker – Copyright (C) 2026 Jonathan Jackson – torusapps.com
// Forks must keep the torusapps.com credit. See NOTICE.
package uk.jj.passwordchecker.ui

import uk.jj.passwordchecker.Str
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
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
    @StringRes private val taglineId: Int,
    @DrawableRes val icon: Int,
    val url: String,
    val tint: Color,
    private val featureIds: List<Int>,
) {
    VAULT(
        "Password Vault", R.string.promo_vault_tagline, R.drawable.promo_passwordvault, TorusLinks.VAULT, Color(0xFF3FE0B0),
        listOf(
            R.string.promo_vault_1,
            R.string.promo_vault_2,
            R.string.promo_vault_3,
            R.string.promo_vault_4,
        ),
    ),
    FILES(
        "Torus File Manager", R.string.promo_files_tagline, R.drawable.promo_torus_file_manager, TorusLinks.FILES, Color(0xFF5BA8FF),
        listOf(
            R.string.promo_files_1,
            R.string.promo_files_2,
            R.string.promo_files_3,
            R.string.promo_files_4,
        ),
    ),
    LOCK(
        "iLock", R.string.promo_lock_tagline, R.drawable.promo_ilock, TorusLinks.LOCK, Color(0xFF6E9BFF),
        listOf(
            R.string.promo_lock_1,
            R.string.promo_lock_2,
            R.string.promo_lock_3,
            R.string.promo_lock_4,
        ),
    );

    val tagline: String get() = Str.t(taglineId)
    val features: List<String> get() = featureIds.map { Str.t(it) }
}

/** Which app helps most with this result, and why. Null when nothing has been checked yet. */
fun recommend(a: Analysis?): Pair<PromoApp, String>? = when {
    a == null -> null
    a.isPin && a.score <= 2 -> PromoApp.LOCK to Str.t(R.string.your_pin_is_all_that_stands)
    a.isPin -> PromoApp.LOCK to Str.t(R.string.a_good_pin_guards_the_phone)
    a.leakedRank != null || a.score <= 1 -> PromoApp.VAULT to Str.t(R.string.let_password_vault_create_and_remember)
    a.score == 2 -> PromoApp.VAULT to Str.t(R.string.password_vault_makes_passwords_like_the)
    else -> PromoApp.FILES to Str.t(R.string.strong_password_keep_your_private_files)
}

fun Context.openLink(url: String) {
    try { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (_: ActivityNotFoundException) { }
}

/** The "Protect what matters" section at the bottom of Check and Learn. */
@Composable
fun ProtectSection(analysis: Analysis?) {
    val p = LocalPalette.current
    val pick = recommend(analysis)
    SectionTitle(Str.t(R.string.protect_what_matters), Str.t(R.string.a_strong_password_is_step_one))
    GlassCard(border = Brand.auroraD.let { Brush.linearGradient(listOf(Brand.Blue.copy(alpha = 0.5f), Brand.Violet.copy(alpha = 0.5f), Brand.Teal.copy(alpha = 0.4f))) }) {
        Text(Str.t(R.string.what_proper_encryption_does), style = MaterialTheme.typography.titleMedium, color = p.ink)
        Spacer(Modifier.height(10.dp))
        Explain(Icons.Rounded.EnhancedEncryption, Brand.Blue, Str.t(R.string.scrambles_your_data), Str.t(R.string.aes_256_encryption_turns_files_and))
        Explain(Icons.Rounded.HourglassBottom, Brand.Violet, Str.t(R.string.makes_every_guess_slow), Str.t(R.string.key_stretching_such_as_argon2id_makes))
        Explain(Icons.Rounded.Memory, Brand.Teal, Str.t(R.string.uses_your_phones_security_chip), Str.t(R.string.the_key_is_tied_to_the))
        Explain(Icons.Rounded.CloudOff, Color(0xFF4ADE80), Str.t(R.string.keeps_it_off_the_internet), Str.t(R.string.no_cloud_and_no_internet_permission))
        Spacer(Modifier.height(4.dp))
        Text(Str.t(R.string.these_apps_by_torus_apps_do), style = MaterialTheme.typography.bodyMedium, color = p.inkSoft)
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
            FitText(title, style = MaterialTheme.typography.titleSmall, color = p.ink)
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
            Pill(Str.t(R.string.recommended_for_you), app.tint, icon = Icons.Rounded.AutoAwesome)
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
                FitText(app.tagline, style = MaterialTheme.typography.bodySmall, color = p.inkSoft)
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
                FitText(f, style = MaterialTheme.typography.bodyMedium, color = p.inkSoft, modifier = Modifier.weight(1f))
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AuroraButton(Str.t(R.string.get_it_on_torus_apps), Modifier.fillMaxWidth(), icon = Icons.Rounded.Download) { ctx.openLink(app.url) }
        }
    }
}
