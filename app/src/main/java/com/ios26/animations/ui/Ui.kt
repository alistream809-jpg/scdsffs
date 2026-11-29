package com.ios26.animations.ui

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

val LocalLang = compositionLocalOf { 0 }

/** Inline localisation: English (default), Turkish, Azerbaijani. */
@Composable
fun t(en: String, tr: String, az: String): String = when (LocalLang.current) {
    1 -> tr
    2 -> az
    else -> en
}

fun fmt(v: Float, d: Int = 1): String = String.format(Locale.US, "%.${d}f", v)

@Immutable
class GlassColors(val dark: Boolean) {
    val accent = Color(0xFF0A84FF)
    val green = Color(0xFF30D158)
    val orange = Color(0xFFFF9F0A)
    val red = Color(0xFFFF453A)
    val bgTop = if (dark) Color(0xFF0B0B14) else Color(0xFFF2F4FA)
    val bgBottom = if (dark) Color(0xFF14142B) else Color(0xFFE4E8F5)
    val blobA = Color(0xFF5E5CE6).copy(alpha = if (dark) 0.35f else 0.22f)
    val blobB = Color(0xFF0A84FF).copy(alpha = if (dark) 0.30f else 0.20f)
    val cardTop = if (dark) Color.White.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.75f)
    val cardBottom = if (dark) Color.White.copy(alpha = 0.05f) else Color.White.copy(alpha = 0.45f)
    val strokeTop = if (dark) Color.White.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.95f)
    val strokeBottom = if (dark) Color.White.copy(alpha = 0.04f) else Color.White.copy(alpha = 0.25f)
    val chip = if (dark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.06f)
    val text = if (dark) Color.White else Color(0xFF111118)
    val sub = if (dark) Color.White.copy(alpha = 0.62f) else Color.Black.copy(alpha = 0.55f)
}

val LocalGlass = staticCompositionLocalOf { GlassColors(true) }

@Composable
fun IosTheme(dark: Boolean, content: @Composable () -> Unit) {
    val g = remember(dark) { GlassColors(dark) }
    val scheme = if (dark) {
        darkColorScheme(primary = g.accent, background = g.bgBottom, surface = Color(0xFF1C1C2E), onSurface = g.text, onBackground = g.text)
    } else {
        lightColorScheme(primary = g.accent, background = g.bgBottom, surface = Color.White, onSurface = g.text, onBackground = g.text)
    }
    val type = Typography(
        headlineLarge = TextStyle(fontSize = 32.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.6).sp),
        titleLarge = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold),
        titleMedium = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.SemiBold),
        bodyMedium = TextStyle(fontSize = 15.sp),
        bodySmall = TextStyle(fontSize = 13.sp),
        labelSmall = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium)
    )
    MaterialTheme(colorScheme = scheme, typography = type) {
        CompositionLocalProvider(LocalGlass provides g, content = content)
    }
}

@Composable
fun GlassBackground(content: @Composable BoxScope.() -> Unit) {
    val g = LocalGlass.current
    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(g.bgTop, g.bgBottom)))
            .drawBehind {
                val r = size.width * 0.9f
                val c1 = Offset(size.width * 0.1f, size.height * 0.08f)
                val c2 = Offset(size.width * 0.95f, size.height * 0.55f)
                drawCircle(Brush.radialGradient(listOf(g.blobA, Color.Transparent), center = c1, radius = r), radius = r, center = c1)
                drawCircle(Brush.radialGradient(listOf(g.blobB, Color.Transparent), center = c2, radius = r), radius = r, center = c2)
            },
        content = content
    )
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    padding: Dp = 18.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val g = LocalGlass.current
    val shape = RoundedCornerShape(26.dp)
    Column(
        modifier
            .fillMaxWidth()
            .then(
                if (!g.dark) Modifier.shadow(10.dp, shape, ambientColor = Color(0x14000000), spotColor = Color(0x1A000000))
                else Modifier
            )
            .clip(shape)
            .background(Brush.verticalGradient(listOf(g.cardTop, g.cardBottom)))
            .border(1.dp, Brush.verticalGradient(listOf(g.strokeTop, g.strokeBottom)), shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(padding),
        content = content
    )
}

@Composable
fun SectionLabel(text: String) {
    val g = LocalGlass.current
    Text(text.uppercase(), color = g.sub, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp)
}

@Composable
fun Pill(text: String, selected: Boolean, onClick: () -> Unit) {
    val g = LocalGlass.current
    val bg by animateColorAsState(if (selected) g.accent else g.chip, tween(200), label = "pill")
    Text(
        text,
        color = if (selected) Color.White else g.text,
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
        maxLines = 1,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp)
    )
}

@Composable
fun PillRow(items: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        itemsIndexed(items) { i, label -> Pill(label, i == selected) { onSelect(i) } }
    }
}

@Composable
fun GlassSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    unit: String = "",
    decimals: Int = 0,
    scale: Float = 1f,
    onCommit: (Float) -> Unit
) {
    val g = LocalGlass.current
    var local by remember(value) { mutableFloatStateOf(value) }
    Column {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(label, color = g.text, fontSize = 15.sp, modifier = Modifier.weight(1f))
            Text(fmt(local * scale, decimals) + unit, color = g.accent, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }
        Slider(
            value = local,
            onValueChange = { local = it },
            onValueChangeFinished = { onCommit(local) },
            valueRange = range,
            colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = g.accent, inactiveTrackColor = g.chip)
        )
    }
}

@Composable
fun SwitchRow(label: String, checked: Boolean, sub: String? = null, onChange: (Boolean) -> Unit) {
    val g = LocalGlass.current
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f).padding(end = 12.dp)) {
            Text(label, color = g.text, fontSize = 15.sp)
            if (sub != null) Text(sub, color = g.sub, fontSize = 12.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedTrackColor = g.green, checkedThumbColor = Color.White, checkedBorderColor = Color.Transparent,
                uncheckedTrackColor = g.chip, uncheckedThumbColor = Color.White, uncheckedBorderColor = Color.Transparent
            )
        )
    }
}

@Composable
fun GlassButton(text: String, modifier: Modifier = Modifier, primary: Boolean = false, enabled: Boolean = true, onClick: () -> Unit) {
    val g = LocalGlass.current
    val shape = RoundedCornerShape(50)
    val brush = if (primary) Brush.horizontalGradient(listOf(Color(0xFF0A84FF), Color(0xFF5E5CE6)))
    else Brush.horizontalGradient(listOf(g.chip, g.chip))
    Box(
        modifier
            .alpha(if (enabled) 1f else 0.4f)
            .heightIn(min = 44.dp)
            .clip(shape)
            .background(brush)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = if (primary) Color.White else g.text, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, maxLines = 1)
    }
}

@Composable
fun StatusTile(title: String, value: String, state: Int, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null) {
    val g = LocalGlass.current
    val dot = when (state) {
        0 -> g.green
        1 -> g.orange
        else -> g.red
    }
    GlassCard(modifier.heightIn(min = 84.dp), padding = 14.dp, onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(dot))
            Spacer(Modifier.width(8.dp))
            Text(title, color = g.sub, fontSize = 12.sp, maxLines = 1)
        }
        Spacer(Modifier.height(6.dp))
        Text(value, color = g.text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 2)
    }
}

@Composable
fun BottomBar(current: Screen, onSelect: (Screen) -> Unit, modifier: Modifier = Modifier) {
    val g = LocalGlass.current
    val items = listOf(
        Screen.Home to t("Home", "Ana Sayfa", "Ana səhifə"),
        Screen.Animate to t("Animate", "Animasyon", "Animasiya"),
        Screen.Blur to t("Blur", "Bulanıklık", "Bulanıqlıq"),
        Screen.Speed to t("Speed", "Hız", "Sürət"),
        Screen.Gesture to t("Gestures", "Hareket", "Jest")
    )
    val shape = RoundedCornerShape(32.dp)
    Row(
        modifier
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .fillMaxWidth()
            .clip(shape)
            .background(if (g.dark) Color(0xE61C1C2E) else Color(0xE6FFFFFF))
            .border(1.dp, Brush.verticalGradient(listOf(g.strokeTop, g.strokeBottom)), shape)
            .padding(6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        items.forEach { (sc, label) ->
            val sel = sc == current
            val tint by animateColorAsState(if (sel) g.accent else g.sub, tween(200), label = "tab")
            Column(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(26.dp))
                    .background(if (sel) g.accent.copy(alpha = 0.16f) else Color.Transparent)
                    .clickable { onSelect(sc) }
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                TabIcon(sc, tint)
                Text(label, color = tint, fontSize = 11.sp, maxLines = 1)
            }
        }
    }
}

@Composable
fun TabIcon(sc: Screen, tint: Color) {
    when (sc) {
        Screen.Home -> Icon(Icons.Filled.Home, contentDescription = null, tint = tint, modifier = Modifier.size(24.dp))
        Screen.Animate -> Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = tint, modifier = Modifier.size(24.dp))
        else -> Canvas(Modifier.size(24.dp)) {
            val w = size.width
            val h = size.height
            when (sc) {
                Screen.Blur -> {
                    drawCircle(tint.copy(alpha = 0.45f), radius = w * 0.3f, center = Offset(w * 0.36f, h * 0.5f))
                    drawCircle(tint, radius = w * 0.3f, center = Offset(w * 0.64f, h * 0.5f), style = Stroke(width = 2.5f))
                }
                Screen.Speed -> {
                    drawArc(
                        tint, startAngle = 150f, sweepAngle = 240f, useCenter = false,
                        topLeft = Offset(2f, 2f), size = Size(w - 4f, h - 4f),
                        style = Stroke(width = 3f, cap = StrokeCap.Round)
                    )
                    drawLine(tint, Offset(w * 0.5f, h * 0.55f), Offset(w * 0.74f, h * 0.3f), strokeWidth = 3f, cap = StrokeCap.Round)
                }
                else -> {
                    drawCircle(tint, radius = 3.5f, center = Offset(w * 0.3f, h * 0.7f))
                    drawLine(tint, Offset(w * 0.3f, h * 0.7f), Offset(w * 0.82f, h * 0.25f), strokeWidth = 3f, cap = StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.82f, h * 0.25f), Offset(w * 0.82f, h * 0.5f), strokeWidth = 3f, cap = StrokeCap.Round)
                    drawLine(tint, Offset(w * 0.82f, h * 0.25f), Offset(w * 0.57f, h * 0.25f), strokeWidth = 3f, cap = StrokeCap.Round)
                }
            }
        }
    }
}
