package com.example

import com.example.data.curriculum.ArabicExtendedCurriculum
import com.example.data.curriculum.ArabicLettersCurriculum
import com.example.model.BrainGameType
import com.example.model.HarakaType
import com.example.model.LearningLevel
import com.example.model.TracePoint
import com.example.model.WordCategory
import com.example.tracing.TracingEvaluator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class BustanLogicUnitTest {

    @Test
    fun curriculum_covers_all_28_letters_and_21_numbers() {
        assertEquals(28, ArabicLettersCurriculum.allLetters.size)
        assertEquals(21, ArabicLettersCurriculum.allNumbers.size)
        assertEquals("٠", ArabicLettersCurriculum.allNumbers.first().arabicIndic)
        assertEquals("٢٠", ArabicLettersCurriculum.allNumbers.last().arabicIndic)

        val ba = ArabicLettersCurriculum.allLetters.first { it.id == "ba" }
        assertEquals("بَ", ba.withHaraka(HarakaType.FATHA))
        assertEquals("بـ", ba.initialForm)
    }

    @Test
    fun extended_curriculum_covers_9_word_categories_stories_and_8_brain_games() {
        val coveredCategories = ArabicExtendedCurriculum.worldWords.map { it.category }.toSet()
        assertEquals(WordCategory.entries.toSet(), coveredCategories)
        assertEquals(4, ArabicExtendedCurriculum.stories.size)
        assertEquals(8, BrainGameType.entries.size)
    }

    @Test
    fun math_generator_produces_valid_options_for_all_levels() {
        val rng = Random(42)
        LearningLevel.entries.forEach { lvl ->
            repeat(10) {
                val q = ArabicExtendedCurriculum.generateMathQuestion(lvl, true, rng)
                assertTrue(q.correctOption in q.options)
                assertEquals(3, q.options.size)
            }
        }
    }

    @Test
    fun tracing_evaluator_rewards_accurate_tracing_and_rejects_scribble() {
        val ba = ArabicLettersCurriculum.allLetters.first { it.id == "ba" }
        // Accurate tracing along expected strokes
        val goodPaths = ba.strokes.map { stroke -> stroke.points }
        val goodResult = TracingEvaluator.evaluate(goodPaths, ba.strokes)
        assertFalse(goodResult.isScribble)
        assertEquals(3, goodResult.earnedStars)

        // Chaotic scribble across the entire canvas
        val scribblePath = buildList {
            for (i in 0..80) {
                val x = if (i % 2 == 0) 0.05f else 0.95f
                val y = (i % 10) * 0.1f
                add(TracePoint(x, y))
            }
        }
        val scribbleResult = TracingEvaluator.evaluate(listOf(scribblePath), ba.strokes)
        assertTrue(scribbleResult.isScribble)
        assertEquals(0, scribbleResult.earnedStars)
    }
}
