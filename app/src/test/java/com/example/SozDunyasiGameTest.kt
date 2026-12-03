package com.example

import com.example.data.AzLocale
import com.example.data.ExtendedQuestionBank
import com.example.data.StageDifficulty
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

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
    fun extendedChapters6To50AreAllValidAndNonDuplicatePerStage() {
        val metas = ExtendedQuestionBank.getAllExtendedMetas()
        assertEquals(45, metas.size)
        assertEquals(6, metas.first().chapterId)
        assertEquals(50, metas.last().chapterId)

        for (chapterId in 6..50) {
            for (stageId in 1..5) {
                val stage = ExtendedQuestionBank.buildStage(chapterId, stageId)
                val expectedLen = when (stageId) {
                    1 -> 5
                    2 -> 7
                    3 -> 6
                    4 -> 5
                    else -> 7
                }
                val expectedDiff = when (stageId) {
                    2, 4 -> StageDifficulty.HARD
                    else -> StageDifficulty.EASY
                }
                assertEquals(expectedLen, stage.letterCount)
                assertEquals(expectedDiff, stage.difficulty)
                assertEquals(7, stage.questions.size)

                val seen = HashSet<String>()
                for (q in stage.questions) {
                    assertTrue(
                        "Invalid answer '${q.answer}' in Ch$chapterId St$stageId",
                        AzLocale.isValidAnswer(q.answer, expectedLen)
                    )
                    assertTrue(
                        "Duplicate answer '${q.answer}' in Ch$chapterId St$stageId",
                        seen.add(q.answer)
                    )
                }
            }
        }
    }
}
