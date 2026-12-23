package com.example

import com.example.domain.CastQuality
import com.example.domain.GameCatalog
import com.example.domain.HouseId
import com.example.domain.Point2D
import com.example.domain.SpellGestureRecognizer
import com.example.domain.SpellId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SpellGestureRecognizerTest {

    private fun scaleTemplate(spellId: SpellId, size: Float = 260f): List<Point2D> {
        val raw = GameCatalog.spellRuneTemplates[spellId]!!
        // Interpolate along segments to simulate realistic drag events
        val out = mutableListOf<Point2D>()
        for (i in 0 until raw.lastIndex) {
            val a = raw[i]
            val b = raw[i + 1]
            for (s in 0 until 6) {
                val t = s / 6f
                out.add(Point2D((a.x + (b.x - a.x) * t) * size, (a.y + (b.y - a.y) * t) * size))
            }
        }
        out.add(Point2D(raw.last().x * size, raw.last().y * size))
        return out
    }

    @Test
    fun recognizesAllSixRuneTemplatesAccurately() {
        for (spell in SpellId.entries) {
            val stroke = scaleTemplate(spell)
            val result = SpellGestureRecognizer.recognize(stroke, SpellId.entries.toSet())
            assertEquals("Expected $spell for its template stroke, got ${result.spellId} (${result.score})", spell, result.spellId)
            assertNotEquals(CastQuality.FIZZLE, result.quality)
            assertTrue("Expected high confidence for $spell, got ${result.score}", result.score >= 0.72f)
        }
    }

    @Test
    fun rejectsMicroTapAsFizzle() {
        val tinyTap = listOf(Point2D(10f, 10f), Point2D(12f, 12f), Point2D(13f, 11f), Point2D(14f, 12f))
        val result = SpellGestureRecognizer.recognize(tinyTap)
        assertEquals(CastQuality.FIZZLE, result.quality)
    }

    @Test
    fun sortingAssignsExpectedHouse() {
        val answers = GameCatalog.sortingQuestions.associate { it.id to 0 } // Always Embercrest option
        assertEquals(HouseId.EMBERCREST, GameCatalog.computeSortedHouse(answers))
        val astraAnswers = GameCatalog.sortingQuestions.associate { it.id to 1 }
        assertEquals(HouseId.ASTRAQUILL, GameCatalog.computeSortedHouse(astraAnswers))
    }
}
