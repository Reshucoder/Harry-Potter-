package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.GameCatalog
import com.example.domain.HouseId
import com.example.domain.Point2D
import com.example.domain.SpellId
import com.example.ui.theme.BrassHairline
import com.example.ui.theme.CandleGold
import com.example.ui.theme.CandleGoldBright
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.SmokedBasalt
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GothicCard(
    modifier: Modifier = Modifier,
    borderColor: Color = BrassHairline.copy(alpha = 0.72f),
    backgroundColor: Color = SmokedBasalt.copy(alpha = 0.88f),
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = backgroundColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 4.dp
    ) {
        content()
    }
}

/**
 * Ambient floating candlelit dust & gold ember overlay drawn smoothly with Canvas.
 */
@Composable
fun CandleEmberOverlay(modifier: Modifier = Modifier) {
    val infinite = rememberInfiniteTransition(label = "embers")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
        label = "phase"
    )
    val seeds = remember {
        List(22) { i ->
            floatArrayOf(
                ((i * 43 + 17) % 100) / 100f,
                ((i * 61 + 9) % 100) / 100f,
                2.0f + (i % 4) * 1.1f,
                0.5f + (i % 5) * 0.25f
            )
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        for (s in seeds) {
            val yFrac = (s[1] - phase * s[3]).let { if (it < 0f) it + 1f else it }
            val xFrac = s[0] + sin((phase * 6.283f + s[1] * 8f).toDouble()).toFloat() * 0.025f
            val alpha = (sin(yFrac * Math.PI).toFloat() * 0.55f).coerceIn(0f, 0.55f)
            val center = Offset(xFrac * w, yFrac * h)
            drawCircle(
                color = CandleGoldBright.copy(alpha = alpha * 0.35f),
                radius = s[2] * 2.8f,
                center = center
            )
            drawCircle(
                color = CandleGold.copy(alpha = alpha),
                radius = s[2],
                center = center
            )
        }
    }
}

/**
 * Custom vector House Crest shield badge unique to each of the 4 Alderwyck houses.
 */
@Composable
fun HouseCrestBadge(
    houseId: HouseId,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Shield body
        val shield = Path().apply {
            moveTo(w * 0.5f, h * 0.05f)
            lineTo(w * 0.90f, h * 0.19f)
            cubicTo(w * 0.92f, h * 0.58f, w * 0.72f, h * 0.84f, w * 0.5f, h * 0.96f)
            cubicTo(w * 0.28f, h * 0.84f, w * 0.08f, h * 0.58f, w * 0.10f, h * 0.19f)
            close()
        }
        drawPath(
            path = shield,
            brush = Brush.verticalGradient(listOf(houseId.primaryColor, houseId.darkColor))
        )
        drawPath(
            path = shield,
            color = CandleGold,
            style = Stroke(width = w * 0.06f, join = StrokeJoin.Round)
        )

        // Inner house symbol
        val symbol = Path()
        when (houseId) {
            HouseId.EMBERCREST -> {
                // Flame / Phoenix wing sigil
                symbol.moveTo(w * 0.50f, h * 0.24f)
                symbol.quadraticTo(w * 0.72f, h * 0.44f, w * 0.50f, h * 0.74f)
                symbol.quadraticTo(w * 0.28f, h * 0.44f, w * 0.50f, h * 0.24f)
                symbol.close()
            }
            HouseId.ASTRAQUILL -> {
                // Four-point star & quill tip
                symbol.moveTo(w * 0.50f, h * 0.22f)
                symbol.lineTo(w * 0.57f, h * 0.44f)
                symbol.lineTo(w * 0.76f, h * 0.50f)
                symbol.lineTo(w * 0.57f, h * 0.56f)
                symbol.lineTo(w * 0.50f, h * 0.76f)
                symbol.lineTo(w * 0.43f, h * 0.56f)
                symbol.lineTo(w * 0.24f, h * 0.50f)
                symbol.lineTo(w * 0.43f, h * 0.44f)
                symbol.close()
            }
            HouseId.THORNWICK -> {
                // Wyvern diamond crown
                symbol.moveTo(w * 0.50f, h * 0.22f)
                symbol.lineTo(w * 0.70f, h * 0.48f)
                symbol.lineTo(w * 0.50f, h * 0.76f)
                symbol.lineTo(w * 0.30f, h * 0.48f)
                symbol.close()
            }
            HouseId.OAKHAVEN -> {
                // Oak crest antlers / chevron
                symbol.moveTo(w * 0.26f, h * 0.62f)
                symbol.lineTo(w * 0.50f, h * 0.26f)
                symbol.lineTo(w * 0.74f, h * 0.62f)
                symbol.lineTo(w * 0.50f, h * 0.48f)
                symbol.close()
            }
        }
        drawPath(symbol, color = CandleGoldBright)
    }
}

/**
 * Miniature glowing spell rune shape preview matching the exact draw-to-cast gesture.
 */
@Composable
fun SpellRuneGlyph(
    spellId: SpellId,
    modifier: Modifier = Modifier,
    color: Color = spellId.color,
    strokeWidthDp: Float = 2.5f
) {
    Canvas(modifier = modifier) {
        val pts = GameCatalog.spellRuneTemplates[spellId] ?: return@Canvas
        val pad = size.minDimension * 0.14f
        val drawW = size.width - pad * 2f
        val drawH = size.height - pad * 2f
        val path = Path().apply {
            pts.forEachIndexed { i, p ->
                val x = pad + p.x * drawW
                val y = pad + p.y * drawH
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
        }
        drawPath(
            path = path,
            color = color.copy(alpha = 0.28f),
            style = Stroke(width = strokeWidthDp.dp.toPx() * 2.3f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = strokeWidthDp.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        // Starting point dot so players see stroke direction clearly
        val start = pts.first()
        drawCircle(
            color = CandleGoldBright,
            radius = strokeWidthDp.dp.toPx() * 0.9f,
            center = Offset(pad + start.x * drawW, pad + start.y * drawH)
        )
    }
}

/**
 * Interactive Draw-to-Cast Glowing Rune Slate.
 * Supports optional ghost hint guide for practicing a specific spell rune.
 */
@Composable
fun WandGestureSlate(
    modifier: Modifier = Modifier,
    hintSpell: SpellId? = null,
    accentColor: Color = CandleGold,
    onStrokeCompleted: (List<Point2D>) -> Unit
) {
    val activeStroke = remember { mutableStateListOf<Point2D>() }
    var lastFadeStroke by remember { mutableStateOf<List<Point2D>>(emptyList()) }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        ObsidianDeep.copy(alpha = 0.62f),
                        ObsidianDeep.copy(alpha = 0.88f)
                    )
                )
            )
            .border(
                width = 1.25.dp,
                brush = Brush.linearGradient(
                    listOf(CandleGold.copy(alpha = 0.65f), BrassHairline.copy(alpha = 0.4f), CandleGold.copy(alpha = 0.55f))
                ),
                shape = RoundedCornerShape(18.dp)
            )
            .semantics { contentDescription = "Interactive wand spell gesture canvas" }
            .testTag("wand_gesture_slate")
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset ->
                        activeStroke.clear()
                        activeStroke.add(Point2D(offset.x, offset.y))
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        activeStroke.add(Point2D(change.position.x, change.position.y))
                    },
                    onDragEnd = {
                        val snapshot = activeStroke.toList()
                        lastFadeStroke = snapshot
                        activeStroke.clear()
                        onStrokeCompleted(snapshot)
                    },
                    onDragCancel = {
                        activeStroke.clear()
                    }
                )
            }
    ) {
        // Subtle arcane compass ring watermark + optional ghost hint rune
        Canvas(modifier = Modifier.fillMaxSize().padding(12.dp)) {
            val cx = size.width * 0.5f
            val cy = size.height * 0.5f
            val r = size.minDimension * 0.40f
            drawCircle(
                color = CandleGold.copy(alpha = 0.11f),
                radius = r,
                center = Offset(cx, cy),
                style = Stroke(width = 1.2.dp.toPx())
            )
            drawCircle(
                color = CandleGold.copy(alpha = 0.08f),
                radius = r * 0.72f,
                center = Offset(cx, cy),
                style = Stroke(width = 1.dp.toPx())
            )

            // Cardinal tick marks
            for (i in 0 until 8) {
                val a = (i / 8.0) * Math.PI * 2.0
                drawLine(
                    color = CandleGold.copy(alpha = 0.14f),
                    start = Offset(cx + (r * 0.90f * cos(a)).toFloat(), cy + (r * 0.90f * sin(a)).toFloat()),
                    end = Offset(cx + (r * 1.06f * cos(a)).toFloat(), cy + (r * 1.06f * sin(a)).toFloat()),
                    strokeWidth = 1.5.dp.toPx()
                )
            }

            if (hintSpell != null) {
                val pts = GameCatalog.spellRuneTemplates[hintSpell].orEmpty()
                if (pts.isNotEmpty()) {
                    val drawSize = size.minDimension * 0.72f
                    val ox = (size.width - drawSize) * 0.5f
                    val oy = (size.height - drawSize) * 0.5f
                    val hintPath = Path().apply {
                        pts.forEachIndexed { idx, p ->
                            val x = ox + p.x * drawSize
                            val y = oy + p.y * drawSize
                            if (idx == 0) moveTo(x, y) else lineTo(x, y)
                        }
                    }
                    drawPath(
                        path = hintPath,
                        color = hintSpell.color.copy(alpha = 0.30f),
                        style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                    val s = pts.first()
                    drawCircle(
                        color = hintSpell.color.copy(alpha = 0.75f),
                        radius = 6.dp.toPx(),
                        center = Offset(ox + s.x * drawSize, oy + s.y * drawSize)
                    )
                }
            }
        }

        // Live glowing wand stroke ribbon
        Canvas(modifier = Modifier.fillMaxSize()) {
            val drawList = if (activeStroke.isNotEmpty()) activeStroke else lastFadeStroke
            if (drawList.size >= 2) {
                val strokeAlpha = if (activeStroke.isNotEmpty()) 1f else 0.32f
                val path = Path().apply {
                    moveTo(drawList.first().x, drawList.first().y)
                    for (i in 1 until drawList.size) {
                        lineTo(drawList[i].x, drawList[i].y)
                    }
                }
                drawPath(
                    path = path,
                    color = accentColor.copy(alpha = 0.32f * strokeAlpha),
                    style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                drawPath(
                    path = path,
                    color = CandleGoldBright.copy(alpha = strokeAlpha),
                    style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                val tip = drawList.last()
                drawCircle(
                    color = Color.White.copy(alpha = 0.92f * strokeAlpha),
                    radius = 7.dp.toPx(),
                    center = Offset(tip.x, tip.y)
                )
                drawCircle(
                    color = accentColor.copy(alpha = 0.45f * strokeAlpha),
                    radius = 18.dp.toPx(),
                    center = Offset(tip.x, tip.y)
                )
            }
        }
    }
}
