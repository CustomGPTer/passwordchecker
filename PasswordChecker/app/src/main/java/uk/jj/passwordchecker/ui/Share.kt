// SPDX-License-Identifier: GPL-3.0-only
// Password Checker – Copyright (C) 2026 Jonathan Jackson – torusapps.com
// Forks must keep the torusapps.com credit. See NOTICE.
package uk.jj.passwordchecker.ui

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.SweepGradient
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.PersistableBundle
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import uk.jj.passwordchecker.R
import uk.jj.passwordchecker.engine.Analysis
import uk.jj.passwordchecker.engine.ScenarioId
import uk.jj.passwordchecker.engine.Scenarios
import java.io.File

/** Draws a result card (never the password itself) and hands it to the share sheet. */
object ShareCard {
    fun render(context: Context, a: Analysis): Bitmap {
        val w = 1080; val h = 1350
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val cv = Canvas(bmp)
        val font = runCatching { ResourcesCompat.getFont(context, R.font.manrope) }.getOrNull()
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = font }
        cv.drawColor(0xFF070B18.toInt())
        p.shader = RadialGradient(0f, 0f, w * 1.1f, 0x665B8CFF, 0x005B8CFF, Shader.TileMode.CLAMP); cv.drawRect(0f, 0f, w.toFloat(), h.toFloat(), p)
        p.shader = RadialGradient(w.toFloat(), h.toFloat(), w * 1.1f, 0x669B6BFF, 0x009B6BFF, Shader.TileMode.CLAMP); cv.drawRect(0f, 0f, w.toFloat(), h.toFloat(), p)
        p.shader = null

        val col = DarkPalette.level(a.score).toArgb()
        // Ring
        val cx = w / 2f; val cy = 360f; val r = 170f
        p.style = Paint.Style.STROKE; p.strokeWidth = 34f; p.strokeCap = Paint.Cap.ROUND
        p.color = 0xFF161E42.toInt(); cv.drawCircle(cx, cy, r, p)
        p.shader = SweepGradient(cx, cy, intArrayOf(col and 0x88FFFFFF.toInt(), col, col), null)
        cv.save(); cv.rotate(-90f, cx, cy)
        cv.drawArc(RectF(cx - r, cy - r, cx + r, cy + r), 0f, 360f * (a.score + 1) / 5f, false, p)
        cv.restore(); p.shader = null; p.style = Paint.Style.FILL
        p.textAlign = Paint.Align.CENTER
        p.color = col; p.textSize = 120f; p.isFakeBoldText = true
        cv.drawText("${a.score}", cx, cy + 40f, p)
        p.isFakeBoldText = false; p.textSize = 34f; p.color = 0xFF6C769F.toInt()
        cv.drawText("of 4", cx, cy + 92f, p)
        p.color = col; p.textSize = 76f; p.isFakeBoldText = true
        cv.drawText(a.label, cx, 640f, p)
        p.isFakeBoldText = false; p.textSize = 34f; p.color = 0xFFA7B0D6.toInt()
        cv.drawText((if (a.isPin) "My phone PIN" else "My password") + " would take…", cx, 700f, p)

        // Four key attackers
        val picks = if (a.isPin) listOf(ScenarioId.FRIEND, ScenarioId.THIEF, ScenarioId.POLICE, ScenarioId.ONLINE) else listOf(ScenarioId.ONLINE, ScenarioId.LEAK_SLOW, ScenarioId.GPU, ScenarioId.FARM)
        var y = 790f
        p.textAlign = Paint.Align.LEFT
        for (id in picks) {
            val o = a.outcomes.first { it.scenario.id == id }
            val line = if (id == ScenarioId.POLICE) o.lines.last() else o.lines.first()
            val lc = DarkPalette.level(Scenarios.band(line.seconds)).toArgb()
            p.color = 0xFF0E1430.toInt(); cv.drawRoundRect(RectF(90f, y - 60f, w - 90f, y + 36f), 28f, 28f, p)
            p.color = lc; cv.drawCircle(140f, y - 12f, 12f, p)
            p.color = 0xFFEEF2FF.toInt(); p.textSize = 34f; p.isFakeBoldText = false
            cv.drawText(o.scenario.title + if (id == ScenarioId.POLICE) " (older phone)" else "", 172f, y, p)
            p.textAlign = Paint.Align.RIGHT; p.color = lc; p.isFakeBoldText = true
            val t = Scenarios.short(line.seconds)
            cv.drawText(t, w - 120f, y, p)
            p.textAlign = Paint.Align.LEFT; p.isFakeBoldText = false
            y += 118f
        }
        // Footer
        p.shader = LinearGradient(0f, 0f, w.toFloat(), 0f, intArrayOf(Brand.Blue.toArgb(), Brand.Violet.toArgb(), Brand.Teal.toArgb()), null, Shader.TileMode.CLAMP)
        cv.drawRect(0f, h - 10f, w.toFloat(), h.toFloat(), p); p.shader = null
        p.textAlign = Paint.Align.CENTER; p.color = 0xFFEEF2FF.toInt(); p.textSize = 36f; p.isFakeBoldText = true
        cv.drawText("Checked privately with Password Checker", cx, h - 110f, p)
        p.isFakeBoldText = false; p.color = 0xFF22D3B6.toInt(); p.textSize = 30f
        cv.drawText("torusapps.com  ·  the password never leaves the phone", cx, h - 62f, p)
        return bmp
    }

    fun share(context: Context, a: Analysis) {
        val dir = File(context.cacheDir, "shared").apply { mkdirs() }
        dir.listFiles()?.forEach { it.delete() }
        val f = File(dir, "password-check.png")
        f.outputStream().use { render(context, a).compress(Bitmap.CompressFormat.PNG, 100, it) }
        val uri = FileProvider.getUriForFile(context, context.packageName + ".files", f)
        val send = Intent(Intent.ACTION_SEND).setType("image/png").putExtra(Intent.EXTRA_STREAM, uri)
            .putExtra(Intent.EXTRA_TEXT, "How long would my password take to crack? Checked privately with Password Checker: https://torusapps.com/passwordchecker/")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        context.startActivity(Intent.createChooser(send, "Share result").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}

/** Copies a generated password, marks it sensitive so Android hides it in previews, and clears it after 30 seconds. */
object Clip {
    private val handler = Handler(Looper.getMainLooper())
    private var pending: Runnable? = null

    private var ours = false
    private var listening = false

    fun copy(context: Context, text: String, clearAfter: Boolean) {
        val cm = context.applicationContext.getSystemService(ClipboardManager::class.java) ?: return
        if (!listening) {
            listening = true
            // If something else is copied before the 30 seconds are up, leave it alone.
            cm.addPrimaryClipChangedListener { if (!ours) { pending?.let(handler::removeCallbacks); pending = null }; ours = false }
        }
        val clip = ClipData.newPlainText("Password", text)
        clip.description.extras = PersistableBundle().apply {
            if (Build.VERSION.SDK_INT >= 33) putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true) else putBoolean("android.content.extra.IS_SENSITIVE", true)
        }
        ours = true
        cm.setPrimaryClip(clip)
        pending?.let(handler::removeCallbacks)
        pending = null
        if (clearAfter) {
            val r = Runnable { runCatching { cm.clearPrimaryClip() }; pending = null }
            pending = r
            handler.postDelayed(r, 30_000)
        }
    }
}
