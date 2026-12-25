// SPDX-License-Identifier: GPL-3.0-only
// Password Checker – Copyright (C) 2026 Jonathan Jackson – torusapps.com
// Forks must keep the torusapps.com credit. See NOTICE.
package uk.jj.passwordchecker.ui

import uk.jj.passwordchecker.Str
import uk.jj.passwordchecker.R
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val OpeningBg = Color(0xFF070B18)
private val EaseOutCubic = CubicBezierEasing(0.33f, 1f, 0.68f, 1f)
private val EaseOutBack = CubicBezierEasing(0.34f, 1.56f, 0.64f, 1f)
private val EaseInOut = CubicBezierEasing(0.65f, 0f, 0.35f, 1f)

/** Ring radius at the first frame: the same size and place as the Android start screen's icon. */
private const val RING_DP = 57.2f

/**
 * The two-second opening. It starts exactly where Android's start screen leaves off, with the mark in the
 * middle; the ring spins up like a vault dial, clicks into place with a pulse, then the mark lifts and the name appears.
 */
@Composable
fun OpeningScreen(onClick: () -> Unit = {}, onDone: () -> Unit) {
    val motion = LocalMotion.current
    val tick = rememberTick()
    val t = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        coroutineScope {
            if (motion) {
                launch { t.animateTo(1f, tween(2000, easing = LinearEasing)) }
                launch { delay(840); tick() }
                delay(2000)
            } else { t.snapTo(0.8f); delay(700) }
        }
        onDone()
    }
    val v = t.value
    fun seg(a: Float, b: Float) = ((v - a) / (b - a)).coerceIn(0f, 1f)
    val spin = EaseOutCubic.transform(seg(0f, 0.42f))
    val dial = seg(0.02f, 0.2f) * (1f - seg(0.5f, 0.66f))
    val click = seg(0.42f, 0.62f)
    val lift = EaseInOut.transform(seg(0.46f, 0.72f))
    val bloom = EaseOutCubic.transform(seg(0.05f, 0.7f))
    val title = EaseOutCubic.transform(seg(0.56f, 0.82f))
    val tag = EaseOutCubic.transform(seg(0.64f, 0.9f))
    val out = EaseInOut.transform(seg(0.88f, 1f))

    Box(
        Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = 1f - out; val s = 1f + out * 0.04f; scaleX = s; scaleY = s }
            .background(OpeningBg)
            .clickable(remember { MutableInteractionSource() }, null, onClick = onClick)
            .semantics { contentDescription = Str.t(R.string.password_checker_private_offline_instant) },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width; val h = size.height
            // Aurora light from two corners.
            drawCircle(Brush.radialGradient(listOf(Brand.Blue.copy(alpha = 0.36f * bloom), Color.Transparent), Offset(0f, h * 0.1f), w * 1.05f), w * 1.05f, Offset(0f, h * 0.1f))
            drawCircle(Brush.radialGradient(listOf(Brand.Violet.copy(alpha = 0.40f * bloom), Color.Transparent), Offset(w, h * 0.92f), w * 1.1f), w * 1.1f, Offset(w, h * 0.92f))
            drawCircle(Brush.radialGradient(listOf(Brand.Teal.copy(alpha = 0.14f * bloom), Color.Transparent), Offset(w * 0.9f, h * 0.15f), w * 0.6f), w * 0.6f, Offset(w * 0.9f, h * 0.15f))
            // Drifting specks.
            for (k in 0 until 26) {
                val x = ((k * 137.508f) % 100f) / 100f * w
                val y0 = ((k * 61.8f + 13f) % 100f) / 100f * h
                val y = y0 - v * (18f + (k % 5) * 9f).dp.toPx()
                val a = (0.12f + (k % 4) * 0.08f) * bloom * (1f - out)
                drawCircle(if (k % 3 == 0) Brand.Teal.copy(alpha = a) else Color.White.copy(alpha = a), (1f + (k % 3) * 0.6f).dp.toPx(), Offset(x, y))
            }

            val r = RING_DP.dp.toPx()
            val c = Offset(w / 2, h / 2 - lift * 92.dp.toPx())
            val markScale = 1f + click * (1f - click) * 0.18f
            // Halo behind the mark.
            drawCircle(Brush.radialGradient(listOf(Brand.Blue.copy(alpha = 0.30f * bloom), Brand.Violet.copy(alpha = 0.08f * bloom), Color.Transparent), c, r * 2.2f), r * 2.2f, c)
            // The click: a ring of light racing outwards.
            if (click in 0.001f..0.999f) {
                val pr = r * (1.05f + click * 1.4f)
                drawCircle(Brand.Teal.copy(alpha = 0.55f * (1f - click)), pr, c, style = Stroke((3f - 2f * click).dp.toPx()))
            }
            // Vault-dial ticks spinning the other way round the ring.
            if (dial > 0.01f) rotate(-spin * 300f, c) {
                for (k in 0 until 60) {
                    val ang = k / 60f * 2 * PI
                    val long = k % 5 == 0
                    val r1 = r * 1.24f; val r2 = r1 + (if (long) 11f else 6f).dp.toPx()
                    val flash = if (click > 0f) (1f - click) else 0f
                    val col = if (k % 15 == 0) Brand.Teal else Color.White
                    drawLine(
                        col.copy(alpha = (if (long) 0.75f else 0.38f) * dial + flash * 0.4f * dial),
                        Offset(c.x + (cos(ang) * r1).toFloat(), c.y + (sin(ang) * r1).toFloat()),
                        Offset(c.x + (cos(ang) * r2).toFloat(), c.y + (sin(ang) * r2).toFloat()),
                        strokeWidth = (if (long) 2.4f else 1.4f).dp.toPx(), cap = StrokeCap.Round,
                    )
                }
            }
            scale(markScale, c) { drawMark(c, r, spin * 540f, 1f) }
        }
        Column(
            Modifier.offset(y = 74.dp).graphicsLayer { alpha = title; translationY = (1f - title) * 26.dp.toPx() },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("Password Checker", color = Color.White, style = MaterialTheme.typography.headlineLarge, fontSize = 32.sp)
            Spacer(Modifier.height(8.dp))
            Text(
                Str.t(R.string.private_offline_instant), color = Brand.Teal.copy(alpha = tag), style = MaterialTheme.typography.labelLarge,
                letterSpacing = 2.4.sp, fontWeight = FontWeight.ExtraBold,
            )
            Spacer(Modifier.height(30.dp))
            Text(Str.t(R.string.by_torus_apps), color = Color.White.copy(alpha = 0.55f * tag), style = MaterialTheme.typography.labelMedium)
        }
    }
}

/** The torus ring and shield, drawn to match the app icon. [r] is the ring radius, [turn] spins the ring's colours. */
fun DrawScope.drawMark(c: Offset, r: Float, turn: Float, alpha: Float) {
    val u = r / 28f // icon units (the icon is drawn on a 108-unit grid with a ring radius of 28)
    val sw = 6.5f * u
    rotate(turn, c) {
        drawArc(
            Brush.sweepGradient(listOf(Brand.Teal, Brand.Blue, Brand.Violet, Brand.Teal), c), 0f, 360f, false,
            Offset(c.x - r, c.y - r), Size(r * 2, r * 2), alpha = alpha, style = Stroke(sw),
        )
    }
    drawArc(Color.White.copy(alpha = 0.7f * alpha), 200f, 70f, false, Offset(c.x - r, c.y - r), Size(r * 2, r * 2), style = Stroke(2f * u, cap = StrokeCap.Round))
    translate(c.x - 54f * u, c.y - 54f * u) {
        fun x(v: Float) = v * u
        val shield = Path().apply {
            moveTo(x(54f), x(35.5f)); lineTo(x(67.5f), x(40.8f)); lineTo(x(67.5f), x(52f))
            cubicTo(x(67.5f), x(61.2f), x(61.8f), x(67.8f), x(54f), x(71.5f))
            cubicTo(x(46.2f), x(67.8f), x(40.5f), x(61.2f), x(40.5f), x(52f))
            lineTo(x(40.5f), x(40.8f)); close()
        }
        drawPath(shield, Brush.linearGradient(listOf(Color.White, Color(0xFFB9CCFF)), Offset(x(40f), x(35f)), Offset(x(68f), x(72f))), alpha = alpha)
        val key = Color(0xFF0B1230).copy(alpha = alpha)
        drawCircle(key, x(4f), Offset(x(54f), x(50.2f)))
        drawPath(Path().apply { moveTo(x(51.9f), x(52.6f)); lineTo(x(56.1f), x(52.6f)); lineTo(x(57.3f), x(61f)); lineTo(x(50.7f), x(61f)); close() }, key)
    }
}
