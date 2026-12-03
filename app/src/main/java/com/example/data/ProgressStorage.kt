package com.example.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

data class SavedBoardSnapshot(
    val chapterId: Int,
    val stageId: Int,
    val activeRowIndex: Int,
    val rowInputs: List<List<String>>,
    val lockedIndices: List<Set<Int>>,
    val solvedRows: Set<Int>
)

data class PlayerProgress(
    val coins: Int = 1250,
    val completedStagesByChapter: Map<Int, Set<Int>> = emptyMap(),
    val unlockedBooks: Set<Int> = emptySet(),
    val totalWordsSolved: Int = 0,
    val totalStagesCompleted: Int = 0,
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val adFree: Boolean = false,
    val savedBoard: SavedBoardSnapshot? = null
) {
    fun completedStageCount(chapterId: Int): Int =
        completedStagesByChapter[chapterId]?.size ?: 0

    fun isChapterCompleted(chapterId: Int): Boolean =
        completedStageCount(chapterId) >= PuzzleRepository.STAGES_PER_CHAPTER

    fun isChapterUnlocked(chapterId: Int): Boolean {
        if (chapterId <= 1) return true
        return isChapterCompleted(chapterId - 1)
    }

    fun nextStageForChapter(chapterId: Int): Int {
        val done = completedStagesByChapter[chapterId].orEmpty()
        for (stage in 1..PuzzleRepository.STAGES_PER_CHAPTER) {
            if (stage !in done) return stage
        }
        return 1
    }

    val activeChapterId: Int
        get() {
            for (ch in 1..PuzzleRepository.TOTAL_CHAPTERS) {
                if (!isChapterCompleted(ch)) return ch
            }
            return PuzzleRepository.TOTAL_CHAPTERS
        }
}

class ProgressStorage(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("soz_dunyasi_storage", Context.MODE_PRIVATE)

    fun load(): PlayerProgress {
        val coins = prefs.getInt(KEY_COINS, 1250)
        val totalWords = prefs.getInt(KEY_TOTAL_WORDS, 0)
        val totalStages = prefs.getInt(KEY_TOTAL_STAGES, 0)
        val soundEnabled = prefs.getBoolean(KEY_SOUND, true)
        val musicEnabled = prefs.getBoolean(KEY_MUSIC, true)
        val adFree = prefs.getBoolean(KEY_AD_FREE, false)

        val completedMap = HashMap<Int, Set<Int>>()
        val completedJson = prefs.getString(KEY_COMPLETED_MAP, null)
        if (!completedJson.isNullOrEmpty()) {
            try {
                val obj = JSONObject(completedJson)
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val chId = key.toIntOrNull() ?: continue
                    val arr = obj.getJSONArray(key)
                    val set = HashSet<Int>(arr.length())
                    for (i in 0 until arr.length()) {
                        set.add(arr.getInt(i))
                    }
                    completedMap[chId] = set
                }
            } catch (_: Exception) {
            }
        }

        val unlockedBooks = HashSet<Int>()
        val booksJson = prefs.getString(KEY_UNLOCKED_BOOKS, null)
        if (!booksJson.isNullOrEmpty()) {
            try {
                val arr = JSONArray(booksJson)
                for (i in 0 until arr.length()) {
                    unlockedBooks.add(arr.getInt(i))
                }
            } catch (_: Exception) {
            }
        }

        val savedBoard = parseBoardSnapshot(prefs.getString(KEY_SAVED_BOARD, null))

        return PlayerProgress(
            coins = coins,
            completedStagesByChapter = completedMap,
            unlockedBooks = unlockedBooks,
            totalWordsSolved = totalWords,
            totalStagesCompleted = totalStages,
            soundEnabled = soundEnabled,
            musicEnabled = musicEnabled,
            adFree = adFree,
            savedBoard = savedBoard
        )
    }

    fun save(progress: PlayerProgress) {
        val completedObj = JSONObject()
        progress.completedStagesByChapter.forEach { (chId, stages) ->
            val arr = JSONArray()
            stages.sorted().forEach { arr.put(it) }
            completedObj.put(chId.toString(), arr)
        }

        val booksArr = JSONArray()
        progress.unlockedBooks.sorted().forEach { booksArr.put(it) }

        val boardStr = progress.savedBoard?.let { serializeBoardSnapshot(it) }

        prefs.edit()
            .putInt(KEY_COINS, progress.coins)
            .putString(KEY_COMPLETED_MAP, completedObj.toString())
            .putString(KEY_UNLOCKED_BOOKS, booksArr.toString())
            .putInt(KEY_TOTAL_WORDS, progress.totalWordsSolved)
            .putInt(KEY_TOTAL_STAGES, progress.totalStagesCompleted)
            .putBoolean(KEY_SOUND, progress.soundEnabled)
            .putBoolean(KEY_MUSIC, progress.musicEnabled)
            .putBoolean(KEY_AD_FREE, progress.adFree)
            .putString(KEY_SAVED_BOARD, boardStr)
            .apply()
    }

    private fun serializeBoardSnapshot(snapshot: SavedBoardSnapshot): String {
        val obj = JSONObject()
        obj.put("chapterId", snapshot.chapterId)
        obj.put("stageId", snapshot.stageId)
        obj.put("activeRowIndex", snapshot.activeRowIndex)

        val rowsArr = JSONArray()
        snapshot.rowInputs.forEach { row ->
            val rArr = JSONArray()
            row.forEach { rArr.put(it) }
            rowsArr.put(rArr)
        }
        obj.put("rowInputs", rowsArr)

        val lockedArr = JSONArray()
        snapshot.lockedIndices.forEach { set ->
            val lArr = JSONArray()
            set.sorted().forEach { lArr.put(it) }
            lockedArr.put(lArr)
        }
        obj.put("lockedIndices", lockedArr)

        val solvedArr = JSONArray()
        snapshot.solvedRows.sorted().forEach { solvedArr.put(it) }
        obj.put("solvedRows", solvedArr)

        return obj.toString()
    }

    private fun parseBoardSnapshot(raw: String?): SavedBoardSnapshot? {
        if (raw.isNullOrEmpty()) return null
        return try {
            val obj = JSONObject(raw)
            val chapterId = obj.getInt("chapterId")
            val stageId = obj.getInt("stageId")
            val activeRow = obj.getInt("activeRowIndex")

            val rowsArr = obj.getJSONArray("rowInputs")
            val rowInputs = ArrayList<List<String>>(rowsArr.length())
            for (i in 0 until rowsArr.length()) {
                val rArr = rowsArr.getJSONArray(i)
                val row = ArrayList<String>(rArr.length())
                for (j in 0 until rArr.length()) {
                    row.add(rArr.getString(j))
                }
                rowInputs.add(row)
            }

            val lockedArr = obj.getJSONArray("lockedIndices")
            val lockedIndices = ArrayList<Set<Int>>(lockedArr.length())
            for (i in 0 until lockedArr.length()) {
                val lArr = lockedArr.getJSONArray(i)
                val set = HashSet<Int>(lArr.length())
                for (j in 0 until lArr.length()) {
                    set.add(lArr.getInt(j))
                }
                lockedIndices.add(set)
            }

            val solvedArr = obj.getJSONArray("solvedRows")
            val solvedRows = HashSet<Int>(solvedArr.length())
            for (i in 0 until solvedArr.length()) {
                solvedRows.add(solvedArr.getInt(i))
            }

            SavedBoardSnapshot(
                chapterId = chapterId,
                stageId = stageId,
                activeRowIndex = activeRow,
                rowInputs = rowInputs,
                lockedIndices = lockedIndices,
                solvedRows = solvedRows
            )
        } catch (_: Exception) {
            null
        }
    }

    companion object {
        private const val KEY_COINS = "coins"
        private const val KEY_COMPLETED_MAP = "completed_map"
        private const val KEY_UNLOCKED_BOOKS = "unlocked_books"
        private const val KEY_TOTAL_WORDS = "total_words"
        private const val KEY_TOTAL_STAGES = "total_stages"
        private const val KEY_SOUND = "sound_enabled"
        private const val KEY_MUSIC = "music_enabled"
        private const val KEY_AD_FREE = "ad_free"
        private const val KEY_SAVED_BOARD = "saved_board"
    }
}
