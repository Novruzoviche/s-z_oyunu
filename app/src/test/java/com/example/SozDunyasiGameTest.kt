package com.example

import com.example.data.AzLocale
import com.example.data.AzerbaijanRegions
import com.example.data.ExtendedQuestionBank
import com.example.data.StageDifficulty
import com.example.data.WordInsightsBank
import com.example.data.WordleTileState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.util.Calendar

class SozDunyasiGameTest {

    @Test
    fun keyboardHasExact32AzerbaijaniLettersAndNoW() {
        val allKeys = AzLocale.KEYBOARD_ROW_1 + AzLocale.KEYBOARD_ROW_2 + AzLocale.KEYBOARD_ROW_3
        assertEquals(32, allKeys.size)
        assertEquals(32, AzLocale.ALL_LETTERS.size)
        assertFalse(AzLocale.ALL_LETTERS.contains('W'))
        assertEquals("İ", AzLocale.upper("i"))
        assertEquals("I", AzLocale.upper("ı"))
        assertEquals("Ə", AzLocale.upper("ə"))
        assertEquals("i", AzLocale.lower("İ"))
        assertEquals("ı", AzLocale.lower("I"))
    }

    @Test
    fun packChapters1To5JsonHasValidAzerbaijaniAnswers() {
        val jsonFile = listOf(
            File("src/main/assets/soz_dunyasi_bolum_1_5.json"),
            File("app/src/main/assets/soz_dunyasi_bolum_1_5.json")
        ).first { it.exists() }

        val text = jsonFile.readText(Charsets.UTF_8)
        val answerRegex = Regex(""""answer"\s*:\s*"([^"]+)"""")
        val answers = answerRegex.findAll(text).map { AzLocale.upper(it.groupValues[1].trim()) }.toList()
        assertEquals(175, answers.size)

        for (ans in answers) {
            assertTrue("Length out of 5..7 for '$ans'", ans.length in 5..7)
            assertTrue(
                "Answer '$ans' contains non-Azerbaijani letters",
                ans.all { it in AzLocale.ALL_LETTERS }
            )
        }
    }

    @Test
    fun extendedChapters6To50AreAllValidAndMixedStagesSupported() {
        val metas = ExtendedQuestionBank.getAllExtendedMetas()
        assertEquals(45, metas.size)
        assertEquals(6, metas.first().chapterId)
        assertEquals(50, metas.last().chapterId)

        for (chapterId in 6..50) {
            for (stageId in 1..5) {
                val stage = ExtendedQuestionBank.buildStage(chapterId, stageId)
                assertEquals(7, stage.questions.size)

                val isMixed = stageId == 5 && chapterId % 2 == 0
                assertEquals(isMixed, stage.isMixedLength)

                val expectedLen = when (stageId) {
                    1 -> 5
                    2 -> 7
                    3 -> 6
                    4 -> 5
                    else -> 7
                }
                val expectedDiff = when {
                    isMixed -> StageDifficulty.EASY
                    stageId == 2 || stageId == 4 -> StageDifficulty.HARD
                    else -> StageDifficulty.EASY
                }
                assertEquals(expectedDiff, stage.difficulty)

                val seen = HashSet<String>()
                for (q in stage.questions) {
                    if (isMixed) {
                        assertTrue(
                            "Mixed answer '${q.answer}' invalid in Ch$chapterId St$stageId",
                            q.answer.length in 5..7 && AzLocale.isValidAnswer(q.answer, q.answer.length)
                        )
                    } else {
                        assertTrue(
                            "Invalid answer '${q.answer}' in Ch$chapterId St$stageId",
                            AzLocale.isValidAnswer(q.answer, expectedLen)
                        )
                    }
                    assertTrue(
                        "Duplicate answer '${q.answer}' in Ch$chapterId St$stageId",
                        seen.add(q.answer)
                    )
                }
            }
        }
    }

    @Test
    fun wordInsightsPoolsDailyWordleSeasonalAndWeeklyChallengeAreValid() {
        assertTrue(WordInsightsBank.DAILY_WORD_POOL.size >= 30)
        WordInsightsBank.DAILY_WORD_POOL.forEach { w ->
            assertTrue("Invalid daily word $w", AzLocale.isValidAnswer(w, 5))
        }

        // Duplicate-letter Wordle evaluation check
        val eval = WordInsightsBank.evaluateWordleGuess("QONAQ", "QAVAL")
        assertEquals(WordleTileState.CORRECT, eval[0]) // Q
        assertEquals(WordleTileState.ABSENT, eval[1])  // O
        assertEquals(WordleTileState.ABSENT, eval[2])  // N
        assertEquals(WordleTileState.CORRECT, eval[3]) // A
        assertEquals(WordleTileState.ABSENT, eval[4])  // second Q already matched at 0

        // Seasonal Events
        val events = WordInsightsBank.getSeasonalEvents(Calendar.getInstance())
        assertEquals(4, events.size)
        events.forEach { ev ->
            assertEquals(7, ev.stage.questions.size)
            ev.stage.questions.forEach { q ->
                assertTrue(
                    "Invalid seasonal answer ${q.answer}",
                    q.answer.length in 5..7 && AzLocale.isValidAnswer(q.answer, q.answer.length)
                )
            }
        }

        // Weekly Special Letter Challenge
        val weekly = WordInsightsBank.getWeeklyLetterChallenge(Calendar.getInstance())
        assertEquals(7, weekly.stage.questions.size)
        weekly.stage.questions.forEach { q ->
            assertTrue(
                "Weekly answer '${q.answer}' missing letter '${weekly.targetLetter}'",
                q.answer.contains(weekly.targetLetter)
            )
            assertTrue(AzLocale.isValidAnswer(q.answer, q.answer.length))
        }

        // Poem, Synonym/Antonym, Dialect pools
        val specialPools = WordInsightsBank.PUBLIC_DOMAIN_POEM_COMPLETIONS +
            WordInsightsBank.SYNONYM_AND_ANTONYM_POOL +
            WordInsightsBank.DIALECT_AND_REGIONAL_POOL
        specialPools.forEach { q ->
            assertTrue(
                "Invalid specialty answer '${q.answer}'",
                q.answer.length in 5..7 && AzLocale.isValidAnswer(q.answer, q.answer.length)
            )
        }

        // Azerbaijan Regions cover all chapters 1..50
        val coveredChapters = AzerbaijanRegions.ALL_REGIONS.flatMap { it.chapterRange.toList() }.toSet()
        for (ch in 1..50) {
            assertTrue("Chapter $ch not mapped to any Azerbaijan region", ch in coveredChapters)
        }
    }
}
