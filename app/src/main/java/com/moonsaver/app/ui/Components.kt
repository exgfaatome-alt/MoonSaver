package com.moonsaver.app.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun GlassCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Brush.verticalGradient(listOf(CardTop, CardBottom)))
            .border(1.dp, Color.White.copy(alpha = 0.06f), shape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        content = content,
    )
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        modifier = modifier,
        color = TextMain,
        fontWeight = FontWeight.SemiBold,
        style = MaterialTheme.typography.titleMedium,
    )
}

@Composable
fun MoonLogo(size: Dp = 28.dp, color: Color = Moon) {
    Canvas(
        Modifier
            .size(size)
            .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
    ) {
        val r = this.size.minDimension / 2f
        drawCircle(color, r, center)
        drawCircle(
            Color.Black, r * 0.82f,
            center + Offset(r * 0.48f, -r * 0.38f),
            blendMode = BlendMode.Clear,
        )
    }
}

/** Jauge circulaire animée du niveau de batterie. */
@Composable
fun BatteryGauge(level: Int, charging: Boolean, subtitle: String, modifier: Modifier = Modifier) {
    val animated by animateFloatAsState(level / 100f, tween(900), label = "level")
    val color = levelColor(level)
    val transition = rememberInfiniteTransition(label = "glow")
    val glow by transition.animateFloat(
        initialValue = 0.18f,
        targetValue = 0.5f,
        animationSpec = infiniteRepeatable(tween(1400), RepeatMode.Reverse),
        label = "glowAlpha",
    )
    Box(modifier.size(250.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 18.dp.toPx()
            val inset = stroke / 2f + 14.dp.toPx()
            val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
            val topLeft = Offset(inset, inset)

            drawCircle(
                Brush.radialGradient(
                    listOf(color.copy(alpha = if (charging) glow else 0.16f), Color.Transparent)
                ),
                radius = size.minDimension / 2f,
            )
            // graduations
            val rOuter = size.minDimension / 2f - 2.dp.toPx()
            val rInner = rOuter - 6.dp.toPx()
            for (k in 0..40) {
                val angle = Math.toRadians(135.0 + 270.0 * k / 40.0)
                val on = k / 40f <= animated
                drawLine(
                    if (on) color.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.10f),
                    Offset(center.x + rInner * cos(angle).toFloat(), center.y + rInner * sin(angle).toFloat()),
                    Offset(center.x + rOuter * cos(angle).toFloat(), center.y + rOuter * sin(angle).toFloat()),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
            drawArc(
                Color.White.copy(alpha = 0.07f), 135f, 270f, false, topLeft, arcSize,
                style = Stroke(stroke, cap = StrokeCap.Round),
            )
            drawArc(
                Brush.linearGradient(listOf(color.copy(alpha = 0.55f), color)),
                135f, 270f * animated.coerceAtLeast(0.005f), false, topLeft, arcSize,
                style = Stroke(stroke, cap = StrokeCap.Round),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (charging) Text("⚡", fontSize = 20.sp, color = color)
            Text(
                "$level%",
                fontSize = 56.sp,
                fontWeight = FontWeight.Bold,
                color = TextMain,
            )
            Text(subtitle, color = TextDim, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
fun StatTile(
    icon: ImageVector,
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier
            .clip(shape)
            .background(Brush.verticalGradient(listOf(CardTop, CardBottom)))
            .border(1.dp, Color.White.copy(alpha = 0.06f), shape)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(10.dp))
        Column {
            Text(label, color = TextDim, style = MaterialTheme.typography.labelSmall, maxLines = 1)
            Text(
                value,
                color = TextMain,
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun GradientBar(fraction: Float, color: Color, modifier: Modifier = Modifier, height: Dp = 8.dp) {
    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = 0.07f))
    ) {
        Box(
            Modifier
                .fillMaxWidth(fraction.coerceIn(0.01f, 1f))
                .fillMaxHeight()
                .clip(RoundedCornerShape(50))
                .background(Brush.horizontalGradient(listOf(color.copy(alpha = 0.5f), color)))
        )
    }
}

@Composable
fun SegmentedSelector(
    options: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier
            .clip(RoundedCornerShape(50))
            .background(CardBottom)
            .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(50))
            .padding(4.dp)
    ) {
        options.forEachIndexed { i, label ->
            val sel = i == selected
            Box(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(50))
                    .background(if (sel) Moon else Color.Transparent)
                    .clickable { onSelect(i) }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    label,
                    color = if (sel) Night else TextDim,
                    fontWeight = if (sel) FontWeight.SemiBold else FontWeight.Normal,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Composable
fun SwitchRow(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable { onChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = TextMain, style = MaterialTheme.typography.bodyLarge)
            Text(subtitle, color = TextDim, style = MaterialTheme.typography.bodySmall)
        }
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Night,
                checkedTrackColor = Mint,
                uncheckedThumbColor = TextDim,
                uncheckedTrackColor = CardBottom,
            ),
        )
    }
}

@Composable
fun ActionRow(icon: ImageVector, title: String, subtitle: String, accent: Color = Moon, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) { Icon(icon, null, tint = accent, modifier = Modifier.size(20.dp)) }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = TextMain, style = MaterialTheme.typography.bodyLarge)
            Text(subtitle, color = TextDim, style = MaterialTheme.typography.bodySmall)
        }
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = TextDim)
    }
}

/** Graphique en courbe avec zones de charge surlignées. */
@Composable
fun LineChart(
    points: List<Pair<Long, Float>>,
    startT: Long,
    endT: Long,
    minY: Float,
    maxY: Float,
    color: Color,
    unit: String,
    modifier: Modifier = Modifier,
    chargingSpans: List<Pair<Long, Long>> = emptyList(),
    decimals: Int = 0,
) {
    val tm = rememberTextMeasurer()
    val labelStyle = TextStyle(color = TextDim, fontSize = 10.sp)
    val spanDays = (endT - startT) / 86_400_000L
    val fmt = SimpleDateFormat(if (spanDays >= 2) "dd/MM" else "HH:mm", Locale.FRANCE)

    Canvas(modifier) {
        val left = 36.dp.toPx()
        val bottom = 18.dp.toPx()
        val w = size.width - left
        val h = size.height - bottom
        val range = (endT - startT).coerceAtLeast(1L).toFloat()
        val yRange = (maxY - minY).coerceAtLeast(0.001f)
        fun x(t: Long) = left + (t - startT) / range * w
        fun y(v: Float) = h - (v.coerceIn(minY, maxY) - minY) / yRange * h

        chargingSpans.forEach { (a, b) ->
            val xa = x(a).coerceIn(left, size.width)
            val xb = x(b).coerceIn(left, size.width)
            drawRect(Mint.copy(alpha = 0.08f), Offset(xa, 0f), Size((xb - xa).coerceAtLeast(2f), h))
        }

        for (k in 0..4) {
            val v = minY + yRange * k / 4f
            val yy = y(v)
            drawLine(Color.White.copy(alpha = 0.06f), Offset(left, yy), Offset(size.width, yy), 1f)
            drawText(
                tm,
                (if (decimals == 0) v.roundToInt().toString() else String.format(Locale.US, "%.${decimals}f", v)) + unit,
                topLeft = Offset(0f, (yy - 7.dp.toPx()).coerceIn(0f, h)),
                style = labelStyle,
            )
        }
        for (k in 0..3) {
            val t = startT + ((endT - startT) * k / 3)
            val label = fmt.format(Date(t))
            val tx = (x(t) - 14.dp.toPx()).coerceIn(left - 10.dp.toPx(), size.width - 32.dp.toPx())
            drawText(tm, label, topLeft = Offset(tx, h + 3.dp.toPx()), style = labelStyle)
        }

        // segments (coupés si trou > 1 h dans les relevés)
        val segments = mutableListOf<MutableList<Offset>>()
        var prevT = Long.MIN_VALUE
        points.forEach { (t, v) ->
            if (segments.isEmpty() || t - prevT > 3_600_000L) segments.add(mutableListOf())
            segments.last().add(Offset(x(t), y(v)))
            prevT = t
        }
        segments.forEach { seg ->
            if (seg.size < 2) {
                seg.firstOrNull()?.let { drawCircle(color, 3.dp.toPx(), it) }
                return@forEach
            }
            val line = Path().apply {
                moveTo(seg[0].x, seg[0].y)
                for (k in 1 until seg.size) lineTo(seg[k].x, seg[k].y)
            }
            val fill = Path().apply {
                addPath(line)
                lineTo(seg.last().x, h)
                lineTo(seg.first().x, h)
                close()
            }
            drawPath(fill, Brush.verticalGradient(listOf(color.copy(alpha = 0.28f), Color.Transparent), 0f, h))
            drawPath(line, color, style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round))
        }
    }
}
