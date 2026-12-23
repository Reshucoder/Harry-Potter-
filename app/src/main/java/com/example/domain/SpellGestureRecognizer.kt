package com.example.domain

import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Pure-Kotlin single-stroke gesture recognizer tailored for one-thumb wand rune casting.
 * Resamples strokes to 32 equidistant points, normalizes into a square frame while preserving
 * aspect clues, and scores direction-aware similarity against unlocked spell templates.
 */
object SpellGestureRecognizer {

    private const val RESAMPLE_COUNT = 32
    private const val MIN_STROKE_LENGTH = 55f

    fun recognize(
        rawPoints: List<Point2D>,
        allowedSpells: Set<SpellId> = SpellId.entries.toSet(),
        forcedSpell: SpellId? = null
    ): RecognizedSpell {
        if (rawPoints.size < 4 || pathLength(rawPoints) < MIN_STROKE_LENGTH) {
            return RecognizedSpell(null, 0f, CastQuality.FIZZLE)
        }

        val candidates = if (forcedSpell != null) {
            listOf(forcedSpell)
        } else {
            allowedSpells.toList()
        }

        val userResampled = resample(rawPoints, RESAMPLE_COUNT)
        val userNorm = normalize(userResampled)
        val userClosed = isClosedStroke(rawPoints)
        val userDir = directionVector(userNorm)
        val userAspect = boundingAspect(rawPoints)

        var bestSpell: SpellId? = null
        var bestScore = 0f

        for (spell in candidates) {
            val templateRaw = GameCatalog.spellRuneTemplates[spell] ?: continue
            val forwardNorm = normalize(resample(templateRaw, RESAMPLE_COUNT))
            val reverseNorm = forwardNorm.reversed()

            val forwardScore = scoreMatch(userNorm, forwardNorm, userDir, directionVector(forwardNorm))
            val reverseScore = scoreMatch(userNorm, reverseNorm, userDir, directionVector(reverseNorm))
            var score = max(forwardScore, reverseScore)

            // Shape-disambiguation bonuses so distinct gestures never confuse each other
            val closureRatio = startEndDistance(userNorm)
            when (spell) {
                SpellId.AEGIS_WARD -> {
                    val circularity = circularityScore(userNorm)
                    score = score * 0.58f + circularity * 0.42f
                    if (!userClosed && closureRatio > 0.42f) score *= 0.72f
                    if (isDiamondSharp(userNorm)) score *= 0.78f
                }
                SpellId.UMBRA_BANISH -> {
                    if (!userClosed && closureRatio > 0.45f) score *= 0.70f
                    if (isDiamondSharp(userNorm)) score = min(1f, score + 0.14f)
                    else score *= 0.85f
                }
                SpellId.IGNIS_BOLT -> {
                    val zScore = zShapeScore(userNorm)
                    score = score * 0.65f + zScore * 0.35f
                    if (userClosed) score *= 0.68f
                }
                SpellId.GLACIUS_LANCE -> {
                    val vScore = chevronScore(userNorm, pointingDown = true)
                    score = score * 0.62f + vScore * 0.38f
                    if (userClosed) score *= 0.65f
                }
                SpellId.LUMORA_MEND -> {
                    val caretScore = chevronScore(userNorm, pointingDown = false)
                    score = score * 0.62f + caretScore * 0.38f
                    if (userClosed) score *= 0.65f
                }
                SpellId.TEMPEST_ARC -> {
                    val waveBonus = if (userAspect > 1.15f && !userClosed) 0.10f else -0.05f
                    score = (score + waveBonus).coerceIn(0f, 1f)
                }
            }

            if (score > bestScore) {
                bestScore = score
                bestSpell = spell
            }
        }

        val clamped = bestScore.coerceIn(0f, 1f)
        val quality = when {
            clamped >= 0.86f -> CastQuality.MASTERFUL
            clamped >= 0.73f -> CastQuality.POTENT
            clamped >= 0.52f -> CastQuality.CAST
            else -> CastQuality.FIZZLE
        }

        return RecognizedSpell(
            spellId = if (quality == CastQuality.FIZZLE) null else bestSpell,
            score = clamped,
            quality = quality
        )
    }

    private fun scoreMatch(
        a: List<Point2D>,
        b: List<Point2D>,
        dirA: List<Point2D>,
        dirB: List<Point2D>
    ): Float {
        var totalDist = 0f
        for (i in a.indices) {
            totalDist += hypot(a[i].x - b[i].x, a[i].y - b[i].y)
        }
        val avgDist = totalDist / a.size
        val posScore = (1f - avgDist / 0.88f).coerceIn(0f, 1f)

        var cosSum = 0f
        for (i in dirA.indices) {
            val dot = dirA[i].x * dirB[i].x + dirA[i].y * dirB[i].y
            cosSum += ((dot + 1f) * 0.5f)
        }
        val dirScore = (cosSum / dirA.size).coerceIn(0f, 1f)
        return posScore * 0.62f + dirScore * 0.38f
    }

    private fun circularityScore(pts: List<Point2D>): Float {
        val avgR = pts.map { hypot(it.x, it.y) }.average().toFloat().coerceAtLeast(0.01f)
        val variance = pts.map {
            val d = hypot(it.x, it.y) - avgR
            d * d
        }.average().toFloat()
        val std = sqrt(variance)
        val consistency = (1f - std / (avgR * 0.65f)).coerceIn(0f, 1f)
        val closure = (1f - startEndDistance(pts) / 0.9f).coerceIn(0f, 1f)
        return consistency * 0.60f + closure * 0.40f
    }

    private fun isDiamondSharp(pts: List<Point2D>): Boolean {
        // Measure turning corners near 25%, 50%, 75% of stroke
        if (pts.size < 20) return false
        var sharpTurns = 0
        for (i in 3 until pts.size - 3) {
            val v1x = pts[i].x - pts[i - 3].x
            val v1y = pts[i].y - pts[i - 3].y
            val v2x = pts[i + 3].x - pts[i].x
            val v2y = pts[i + 3].y - pts[i].y
            val l1 = hypot(v1x, v1y)
            val l2 = hypot(v2x, v2y)
            if (l1 > 0.01f && l2 > 0.01f) {
                val dot = ((v1x * v2x + v1y * v2y) / (l1 * l2)).coerceIn(-1f, 1f)
                if (dot < 0.45f) sharpTurns++
            }
        }
        return sharpTurns >= 4 && isClosedNormalized(pts)
    }

    private fun zShapeScore(pts: List<Point2D>): Float {
        val firstThird = pts.take(pts.size / 3)
        val lastThird = pts.takeLast(pts.size / 3)
        val startTop = firstThird.map { it.y }.average() < -0.05
        val endBottom = lastThird.map { it.y }.average() > 0.05
        val firstSlope = firstThird.last().x - firstThird.first().x
        val midPt = pts[pts.size / 2]
        val hasDiagonal = kotlin.math.abs(midPt.x) < 0.45f && kotlin.math.abs(midPt.y) < 0.45f
        var s = 0.25f
        if (startTop && endBottom) s += 0.40f
        if (kotlin.math.abs(firstSlope) > 0.20f) s += 0.20f
        if (hasDiagonal) s += 0.15f
        return s.coerceIn(0f, 1f)
    }

    private fun chevronScore(pts: List<Point2D>, pointingDown: Boolean): Float {
        val midIndex = pts.size / 2
        val midSlice = pts.subList(max(0, midIndex - 4), min(pts.size, midIndex + 5))
        val endY = (pts.first().y + pts.last().y) * 0.5f
        val midY = midSlice.map { it.y }.average().toFloat()
        val delta = if (pointingDown) midY - endY else endY - midY
        val span = kotlin.math.abs(pts.last().x - pts.first().x)
        var s = 0.2f
        if (delta > 0.35f) s += 0.55f
        else if (delta > 0.18f) s += 0.32f
        if (span > 0.35f) s += 0.25f
        return s.coerceIn(0f, 1f)
    }

    private fun isClosedStroke(raw: List<Point2D>): Boolean {
        val len = pathLength(raw)
        if (len < 1f) return false
        val endDist = hypot(raw.last().x - raw.first().x, raw.last().y - raw.first().y)
        return endDist < len * 0.26f
    }

    private fun isClosedNormalized(norm: List<Point2D>): Boolean =
        startEndDistance(norm) < 0.42f

    private fun startEndDistance(pts: List<Point2D>): Float =
        hypot(pts.last().x - pts.first().x, pts.last().y - pts.first().y)

    private fun boundingAspect(pts: List<Point2D>): Float {
        val minX = pts.minOf { it.x }
        val maxX = pts.maxOf { it.x }
        val minY = pts.minOf { it.y }
        val maxY = pts.maxOf { it.y }
        val w = (maxX - minX).coerceAtLeast(1f)
        val h = (maxY - minY).coerceAtLeast(1f)
        return w / h
    }

    private fun pathLength(pts: List<Point2D>): Float {
        var total = 0f
        for (i in 1 until pts.size) {
            total += hypot(pts[i].x - pts[i - 1].x, pts[i].y - pts[i - 1].y)
        }
        return total
    }

    private fun resample(raw: List<Point2D>, count: Int): List<Point2D> {
        if (raw.isEmpty()) return emptyList()
        val total = pathLength(raw)
        if (total < 0.001f) return List(count) { raw.first() }
        val interval = total / (count - 1)
        val mutable = raw.toMutableList()
        val output = mutableListOf(mutable.first())
        var accumulated = 0f

        var i = 1
        while (i < mutable.size) {
            val d = hypot(mutable[i].x - mutable[i - 1].x, mutable[i].y - mutable[i - 1].y)
            if (accumulated + d >= interval) {
                val t = ((interval - accumulated) / d).coerceIn(0f, 1f)
                val nx = mutable[i - 1].x + t * (mutable[i].x - mutable[i - 1].x)
                val ny = mutable[i - 1].y + t * (mutable[i].y - mutable[i - 1].y)
                val np = Point2D(nx, ny)
                output.add(np)
                mutable.add(i, np)
                accumulated = 0f
            } else {
                accumulated += d
            }
            i++
        }
        while (output.size < count) output.add(raw.last())
        return output.take(count)
    }

    private fun normalize(pts: List<Point2D>): List<Point2D> {
        val minX = pts.minOf { it.x }
        val maxX = pts.maxOf { it.x }
        val minY = pts.minOf { it.y }
        val maxY = pts.maxOf { it.y }
        val cx = (minX + maxX) * 0.5f
        val cy = (minY + maxY) * 0.5f
        val scale = max(maxX - minX, maxY - minY).coerceAtLeast(1f)
        return pts.map { Point2D((it.x - cx) / scale, (it.y - cy) / scale) }
    }

    private fun directionVector(pts: List<Point2D>): List<Point2D> {
        val result = ArrayList<Point2D>(pts.size - 1)
        for (i in 1 until pts.size) {
            val dx = pts[i].x - pts[i - 1].x
            val dy = pts[i].y - pts[i - 1].y
            val len = hypot(dx, dy).coerceAtLeast(0.0001f)
            result.add(Point2D(dx / len, dy / len))
        }
        return result
    }
}
