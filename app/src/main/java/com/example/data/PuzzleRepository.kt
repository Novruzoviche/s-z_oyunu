package com.example.data

import org.json.JSONObject

class PuzzleRepository(private val context: android.content.Context) {

    private var cachedPackChapters: List<ChapterData>? = null
    private var cachedAllMetas: List<ChapterMeta>? = null

    private fun loadPackChapters(): List<ChapterData> {
        cachedPackChapters?.let { return it }

        val jsonText = context.assets.open("soz_dunyasi_bolum_1_5.json")
            .bufferedReader(Charsets.UTF_8)
            .use { it.readText() }

        val root = JSONObject(jsonText)
        val chaptersArray = root.getJSONArray("chapters")
        val parsed = ArrayList<ChapterData>(chaptersArray.length())

        for (i in 0 until chaptersArray.length()) {
            val cObj = chaptersArray.getJSONObject(i)
            val chapterId = cObj.getInt("chapter_id")
            val title = cObj.getString("title")
            val theme = cObj.getString("theme")
            val bookObj = cObj.getJSONObject("artifact_book")
            val book = ArtifactBook(
                title = bookObj.getString("title"),
                subtitle = bookObj.getString("subtitle"),
                unlockedContent = bookObj.getString("unlocked_content")
            )
            val meta = ChapterMeta(
                chapterId = chapterId,
                title = title,
                theme = theme,
                artifactBook = book
            )

            val stagesArray = cObj.getJSONArray("stages")
            val stages = ArrayList<StageData>(stagesArray.length())
            for (sIdx in 0 until stagesArray.length()) {
                val sObj = stagesArray.getJSONObject(sIdx)
                val stageId = sObj.getInt("stage_id")
                val letterCount = sObj.getInt("letter_count")
                val difficulty = StageDifficulty.fromRaw(sObj.getString("difficulty"))
                val qArray = sObj.getJSONArray("questions")
                val questions = ArrayList<QuestionItem>(qArray.length())
                for (qIdx in 0 until qArray.length()) {
                    val qObj = qArray.getJSONObject(qIdx)
                    val baseItem = QuestionItem(
                        id = qObj.getInt("id"),
                        type = QuestionType.fromRaw(qObj.getString("type")),
                        question = qObj.getString("question"),
                        answer = AzLocale.upper(qObj.getString("answer").trim())
                    )
                    questions.add(
                        baseItem.copy(wordInfo = WordInsightsBank.getWordInfo(baseItem))
                    )
                }
                stages.add(
                    StageData(
                        stageId = stageId,
                        letterCount = letterCount,
                        difficulty = difficulty,
                        questions = questions
                    )
                )
            }
            parsed.add(ChapterData(meta = meta, stages = stages))
        }

        cachedPackChapters = parsed
        return parsed
    }

    fun getAllChapterMetas(): List<ChapterMeta> {
        cachedAllMetas?.let { return it }
        val packMetas = loadPackChapters().map { it.meta }
        val extendedMetas = ExtendedQuestionBank.getAllExtendedMetas()
        val combined = packMetas + extendedMetas
        cachedAllMetas = combined
        return combined
    }

    fun getChapterMeta(chapterId: Int): ChapterMeta {
        return getAllChapterMetas().firstOrNull { it.chapterId == chapterId }
            ?: getAllChapterMetas().first()
    }

    fun getStage(chapterId: Int, stageId: Int): StageData {
        val pack = loadPackChapters()
        val inPack = pack.firstOrNull { it.meta.chapterId == chapterId }
        if (inPack != null) {
            return inPack.stages.firstOrNull { it.stageId == stageId } ?: inPack.stages.first()
        }
        return ExtendedQuestionBank.buildStage(chapterId, stageId)
    }

    /**
     * Builds a deterministic 5-question stage shared by both participants in a Friend Race room.
     */
    fun buildRaceStage(stageSeed: Int): StageData {
        val pack = loadPackChapters()
        val pool = ArrayList<QuestionItem>()
        pack.forEach { ch ->
            ch.stages.forEach { st ->
                pool.addAll(st.questions)
            }
        }
        pool.addAll(WordInsightsBank.SYNONYM_AND_ANTONYM_POOL)
        pool.addAll(WordInsightsBank.DIALECT_AND_REGIONAL_POOL)

        val valid = pool.filter { AzLocale.isValidAnswer(it.answer, it.answer.length) && it.answer.length in 5..7 }
        val chosen = ArrayList<QuestionItem>(5)
        val seen = HashSet<String>()
        val start = kotlin.math.abs(stageSeed) % valid.size
        var idx = start
        var guard = 0
        while (chosen.size < 5 && guard < valid.size * 2) {
            val item = valid[idx % valid.size]
            val ans = AzLocale.upper(item.answer)
            if (seen.add(ans)) {
                chosen.add(
                    item.copy(
                        id = chosen.size + 1,
                        answer = ans,
                        helperHint = "${ans.length} hərf • İlk hərf '${ans.first()}'",
                        wordInfo = WordInsightsBank.getWordInfo(item)
                    )
                )
            }
            idx += 7
            guard++
        }
        return StageData(
            stageId = 1,
            letterCount = chosen.maxOfOrNull { it.answer.length } ?: 6,
            difficulty = StageDifficulty.EASY,
            questions = chosen,
            isMixedLength = true
        )
    }

    companion object {
        const val TOTAL_CHAPTERS = 50
        const val STAGES_PER_CHAPTER = 5
    }
}
