// SPDX-License-Identifier: GPL-3.0-only
// Password Checker – Copyright (C) 2026 Jonathan Jackson – torusapps.com
// Forks must keep the torusapps.com credit. See NOTICE.
package uk.jj.passwordchecker.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.TextUnit
import uk.jj.passwordchecker.Str
import android.annotation.SuppressLint
import android.graphics.Typeface
import android.text.InputType
import android.text.method.PasswordTransformationMethod
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.res.ResourcesCompat
import androidx.core.widget.doAfterTextChanged
import uk.jj.passwordchecker.R

/** Whether to buzz lightly when the strength level changes. */
val LocalHapticsOn = staticCompositionLocalOf { true }

@Composable
fun rememberTick(): () -> Unit {
    val h = LocalHapticFeedback.current
    val on = LocalHapticsOn.current
    return remember(h, on) { { if (on) h.performHapticFeedback(HapticFeedbackType.TextHandleMove) } }
}

/** Soft aurora glow behind every screen. */
@Composable
fun AuroraBackground(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val p = LocalPalette.current
    Box(modifier.fillMaxSize().background(p.bg)) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            drawCircle(Brush.radialGradient(listOf(p.glowA.copy(alpha = if (p.dark) 0.55f else 0.9f), Color.Transparent), Offset(w * 0.05f, 0f), w * 0.95f), w * 0.95f, Offset(w * 0.05f, 0f))
            drawCircle(Brush.radialGradient(listOf(p.glowB.copy(alpha = if (p.dark) 0.45f else 0.8f), Color.Transparent), Offset(w * 1.0f, w * 0.25f), w * 0.8f), w * 0.8f, Offset(w, w * 0.25f))
        }
        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    padding: Dp = 18.dp,
    border: Brush? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val p = LocalPalette.current
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (p.dark) p.surface.copy(alpha = 0.86f) else p.surface)
            .border(1.dp, border ?: Brush.linearGradient(listOf(p.stroke, p.stroke)), shape)
            .let { if (onClick != null) it.clickable(onClick = onClick) else it }
            .padding(padding),
        content = content,
    )
}

@Composable
fun SectionTitle(title: String, sub: String? = null, modifier: Modifier = Modifier) {
    val p = LocalPalette.current
    Column(modifier.padding(top = 26.dp, bottom = 12.dp)) {
        Text(title, style = MaterialTheme.typography.titleLarge, color = p.ink)
        if (sub != null) Text(sub, style = MaterialTheme.typography.bodyMedium, color = p.inkSoft, modifier = Modifier.padding(top = 3.dp))
    }
}

@Composable
fun Pill(text: String, tone: Color, modifier: Modifier = Modifier, icon: ImageVector? = null) {
    val color = LocalPalette.current.deep(tone)
    Row(
        modifier.clip(CircleShape).background(color.copy(alpha = 0.16f)).border(1.dp, color.copy(alpha = 0.35f), CircleShape).padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) { Icon(icon, null, tint = color, modifier = Modifier.size(14.dp)); Spacer(Modifier.width(5.dp)) }
        Text(text, color = color, style = MaterialTheme.typography.labelMedium)
    }
}

/**
 * A short label. English is drawn exactly as [Text] draws it. The other languages have longer words, so the letters
 * get slightly smaller when a word would otherwise be split across two lines or cut off.
 */
@Composable
fun FitText(
    text: String, modifier: Modifier = Modifier, color: Color = Color.Unspecified, style: TextStyle, fontSize: TextUnit = TextUnit.Unspecified,
    fontWeight: FontWeight? = null, textAlign: TextAlign? = null, maxLines: Int = Int.MAX_VALUE,
) {
    if (Str.english()) {
        Text(text, modifier, color = color, fontSize = fontSize, fontWeight = fontWeight, textAlign = textAlign, maxLines = maxLines, style = style)
        return
    }
    val full = style.merge(fontSize = fontSize, fontWeight = fontWeight, textAlign = textAlign ?: TextAlign.Unspecified)
    val measurer = rememberTextMeasurer()
    BoxWithConstraints(modifier) {
        val width = constraints.maxWidth
        val fitted = remember(text, full, width, measurer) {
            generateSequence(1f) { it - 0.05f }.takeWhile { it > 0.65f }.map { full.copy(fontSize = full.fontSize * it) }.let { sizes ->
                sizes.firstOrNull { s -> measurer.measure(text, s, maxLines = maxLines, constraints = Constraints(maxWidth = width)).let { !it.hasVisualOverflow && !splitsAWord(it) } } ?: sizes.last()
            }
        }
        Text(text, color = color, maxLines = maxLines, style = fitted)
    }
}

private fun splitsAWord(r: TextLayoutResult): Boolean {
    val t = r.layoutInput.text.text
    return (0 until r.lineCount - 1).any { i -> val e = r.getLineEnd(i); e in 1 until t.length && inWord(t[e - 1]) && inWord(t[e]) }
}

/** Letters, digits and the vowel signs Hindi writes around them. Chinese may break anywhere. */
private fun inWord(c: Char) = !Character.isIdeographic(c.code) && (c.isLetterOrDigit() || Character.getType(c) in listOf(Character.NON_SPACING_MARK.toInt(), Character.COMBINING_SPACING_MARK.toInt()))

/** Gradient call-to-action button. */
@Composable
fun AuroraButton(text: String, modifier: Modifier = Modifier, icon: ImageVector? = null, enabled: Boolean = true, onClick: () -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier
            .heightIn(min = 54.dp)
            .clip(shape)
            .background(if (enabled) Brand.auroraD else Brush.linearGradient(listOf(Color(0xFF555B77), Color(0xFF555B77))))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (icon != null) { Icon(icon, null, tint = Color.White, modifier = Modifier.size(20.dp)); Spacer(Modifier.width(8.dp)) }
        FitText(text, color = Color.White, style = MaterialTheme.typography.labelLarge, fontSize = 15.sp)
    }
}

@Composable
fun GhostButton(text: String, modifier: Modifier = Modifier, icon: ImageVector? = null, onClick: () -> Unit) {
    val p = LocalPalette.current
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier
            .heightIn(min = 54.dp)
            .clip(shape)
            .background(p.surfaceHi)
            .border(1.dp, p.stroke, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (icon != null) { Icon(icon, null, tint = p.ink, modifier = Modifier.size(20.dp)); Spacer(Modifier.width(8.dp)) }
        FitText(text, color = p.ink, style = MaterialTheme.typography.labelLarge, fontSize = 15.sp)
    }
}

/** A row of equal segments, like "Check one | Compare two". */
@Composable
fun Segmented(options: List<String>, selected: Int, modifier: Modifier = Modifier, onSelect: (Int) -> Unit) {
    val p = LocalPalette.current
    Row(
        modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(p.surfaceHi).border(1.dp, p.stroke, RoundedCornerShape(16.dp)).padding(4.dp),
    ) {
        options.forEachIndexed { i, label ->
            val on = i == selected
            Box(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (on) Brand.auroraD else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent)))
                    .clickable(role = Role.Tab) { onSelect(i) }
                    .padding(vertical = 11.dp),
                contentAlignment = Alignment.Center,
            ) {
                FitText(label, if (Str.english()) Modifier else Modifier.padding(horizontal = 4.dp), style = MaterialTheme.typography.labelLarge, color = if (on) Color.White else p.inkSoft, textAlign = TextAlign.Center)
            }
        }
    }
}

/**
 * The password box. A plain Android text field so the keyboard can be told not to learn or suggest
 * what is typed, autofill is switched off and nothing is ever saved.
 */
@SuppressLint("SetTextI18n")
@Composable
fun SecureField(
    value: String,
    version: Int,
    hint: String,
    onChange: (String) -> Unit,
    show: Boolean,
    onShow: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    accent: Color = Brand.Blue,
) {
    val p = LocalPalette.current
    val field = remember { arrayOfNulls<EditText>(1) }
    val shape = RoundedCornerShape(20.dp)
    val borderColor by animateColorAsState(if (value.isEmpty()) p.stroke else accent.copy(alpha = 0.7f), tween(300), label = "border")
    Row(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (p.dark) Color(0xFF0A1028) else p.surface)
            .border(1.5.dp, borderColor, shape)
            .padding(start = 18.dp, end = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val ink = p.ink.toArgb(); val faint = p.inkFaint.toArgb()
        AndroidView(
            modifier = Modifier.weight(1f).heightIn(min = 60.dp).semantics { contentDescription = hint },
            factory = { ctx ->
                EditText(ctx).apply {
                    field[0] = this
                    tag = "" // the text this box last reported, so set-up changes are never mistaken for typing
                    background = null
                    setPadding(0, 0, 0, 0)
                    textSize = 19f
                    gravity = Gravity.CENTER_VERTICAL
                    isSingleLine = true
                    importantForAutofill = View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS
                    imeOptions = EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING or EditorInfo.IME_ACTION_DONE or EditorInfo.IME_FLAG_NO_EXTRACT_UI
                    runCatching { typeface = ResourcesCompat.getFont(ctx, R.font.manrope) }
                    doAfterTextChanged { e -> val s = e?.toString() ?: ""; if (s != (tag as? String)) { tag = s; onChange(s) } }
                }
            },
            update = { et ->
                et.hint = hint
                et.setTextColor(ink); et.setHintTextColor(faint)
                val type = if (show) InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
                else InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
                if (et.inputType != type) {
                    val sel = et.selectionEnd
                    et.inputType = type
                    et.transformationMethod = if (show) null else PasswordTransformationMethod.getInstance()
                    runCatching { et.typeface = ResourcesCompat.getFont(et.context, R.font.manrope) ?: Typeface.DEFAULT }
                    et.setSelection(sel.coerceIn(0, et.length()))
                }
                // Only text set from outside the box (a sample, the generator, a wipe) is pushed in, so fast typing is never undone.
                if (et.getTag(R.id.field_version) != version && et.text.toString() != value) {
                    et.tag = value
                    et.setText(value); et.setSelection(value.length)
                }
                et.setTag(R.id.field_version, version)
            },
        )
        if (value.isNotEmpty()) IconButton(onClick = { field[0]?.setText("") ?: onChange("") }) {
            Icon(Icons.Rounded.Close, Str.t(R.string.clear), tint = p.inkFaint)
        }
        IconButton(onClick = { onShow(!show) }) {
            Icon(if (show) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility, if (show) Str.t(R.string.hide_password) else Str.t(R.string.show_password), tint = p.inkSoft)
        }
    }
}

/** The big animated ring: 0–4 fills, colour moves from red to teal. */
@Composable
fun StrengthRing(score: Int?, modifier: Modifier = Modifier, size: Dp = 168.dp, stroke: Dp = 14.dp, center: @Composable BoxScope.() -> Unit = {}) {
    val p = LocalPalette.current
    val target = if (score == null) 0f else (score + 1) / 5f
    val sweep by animateFloatAsState(target, tween(650, easing = FastOutSlowInEasing), label = "sweep")
    val color by animateColorAsState(if (score == null) p.inkFaint else p.level(score), tween(450), label = "col")
    val spin = remember { Animatable(0f) }
    LaunchedEffect(score) { spin.snapTo(0f); spin.animateTo(1f, tween(900)) }
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val sw = stroke.toPx()
            val d = this.size.minDimension - sw
            val tl = Offset(sw / 2, sw / 2)
            // Track with 5 notches.
            drawArc(p.surfaceHi, 0f, 360f, false, tl, Size(d, d), style = Stroke(sw, cap = StrokeCap.Round))
            // Glow behind the arc.
            drawCircle(Brush.radialGradient(listOf(color.copy(alpha = 0.22f), Color.Transparent)), this.size.minDimension * 0.62f)
            rotate(-90f) {
                drawArc(
                    Brush.sweepGradient(listOf(color.copy(alpha = 0.55f), color, color)),
                    0f, 360f * sweep, false, tl, Size(d, d), style = Stroke(sw, cap = StrokeCap.Round),
                )
                for (k in 1 until 5) {
                    val a = Math.toRadians(k * 72.0)
                    val r = d / 2
                    val c = Offset(this.size.width / 2, this.size.height / 2)
                    drawCircle(p.bg, sw * 0.16f, Offset(c.x + (r * kotlin.math.cos(a)).toFloat(), c.y + (r * kotlin.math.sin(a)).toFloat()))
                }
            }
        }
        center()
    }
}

/** A small horizontal bar on a log scale. */
@Composable
fun TimeBar(fraction: Float, color: Color, modifier: Modifier = Modifier) {
    val p = LocalPalette.current
    val f by animateFloatAsState(fraction, tween(700, easing = FastOutSlowInEasing), label = "bar")
    Box(modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(p.surfaceHi)) {
        Box(Modifier.fillMaxWidth(f).height(8.dp).clip(CircleShape).background(Brush.horizontalGradient(listOf(color.copy(alpha = 0.55f), color))))
    }
}

/** A round icon badge with a soft tinted background. */
@Composable
fun IconBadge(icon: ImageVector, tone: Color, size: Dp = 44.dp) {
    val color = LocalPalette.current.deep(tone)
    Box(
        Modifier.size(size).clip(RoundedCornerShape(14.dp)).background(Brush.linearGradient(listOf(color.copy(alpha = 0.28f), color.copy(alpha = 0.10f))))
            .border(1.dp, color.copy(alpha = 0.35f), RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, null, tint = color, modifier = Modifier.size(size * 0.5f)) }
}

@Composable
fun RowScope.Gap(w: Dp) = Spacer(Modifier.width(w))

@Composable
fun ColumnScope.VGap(h: Dp) = Spacer(Modifier.height(h))
