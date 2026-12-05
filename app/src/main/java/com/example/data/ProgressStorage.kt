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
    val savedBoard: SavedBoardSnapshot? = null,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val lastPlayDate: String? = null,
    val lastDailyRewardDate: String? = null,
    val timedModeEnabled: Boolean = false,
    val fastestTimedSeconds: Int = 0,
    val unlockedBadges: Set<String> = emptySet(),
    val dailyWordDate: String? = null,
    val dailyWordAttempts: List<String> = emptyList(),
    val dailyWordSolved: Boolean = false,
    val completedWeeklyKey: String? = null,
    val completedSeasonalIds: Set<String> = emptySet(),
    val submittedQuestionCount: Int = 0,
    val weeklyScore: Int = 0,
    val weeklyScoreWeekKey: String? = null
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

    val totalScore: Int
        get() = totalWordsSolved * 20 + totalStagesCompleted * 80 + completedSeasonalIds.size * 120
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

        val unlockedBooks = parseIntSet(prefs.getString(KEY_UNLOCKED_BOOKS, null))
        val unlockedBadges = parseStringSet(prefs.getString(KEY_UNLOCKED_BADGES, null))
        val dailyAttempts = parseStringList(prefs.getString(KEY_DAILY_WORD_ATTEMPTS, null))
        val completedSeasonals = parseStringSet(prefs.getString(KEY_COMPLETED_SEASONALS, null))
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
            savedBoard = savedBoard,
            currentStreak = prefs.getInt(KEY_CURRENT_STREAK, 0),
            longestStreak = prefs.getInt(KEY_LONGEST_STREAK, 0),
            lastPlayDate = prefs.getString(KEY_LAST_PLAY_DATE, null),
            lastDailyRewardDate = prefs.getString(KEY_LAST_DAILY_REWARD_DATE, null),
            timedModeEnabled = prefs.getBoolean(KEY_TIMED_MODE, false),
            fastestTimedSeconds = prefs.getInt(KEY_FASTEST_TIMED_SEC, 0),
            unlockedBadges = unlockedBadges,
            dailyWordDate = prefs.getString(KEY_DAILY_WORD_DATE, null),
            dailyWordAttempts = dailyAttempts,
            dailyWordSolved = prefs.getBoolean(KEY_DAILY_WORD_SOLVED, false),
            completedWeeklyKey = prefs.getString(KEY_COMPLETED_WEEKLY, null),
            completedSeasonalIds = completedSeasonals,
            submittedQuestionCount = prefs.getInt(KEY_SUBMITTED_COUNT, 0),
            weeklyScore = prefs.getInt(KEY_WEEKLY_SCORE, 0),
            weeklyScoreWeekKey = prefs.getString(KEY_WEEKLY_SCORE_KEY, null)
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
            .putInt(KEY_CURRENT_STREAK, progress.currentStreak)
            .putInt(KEY_LONGEST_STREAK, progress.longestStreak)
            .putString(KEY_LAST_PLAY_DATE, progress.lastPlayDate)
            .putString(KEY_LAST_DAILY_REWARD_DATE, progress.lastDailyRewardDate)
            .putBoolean(KEY_TIMED_MODE, progress.timedModeEnabled)
            .putInt(KEY_FASTEST_TIMED_SEC, progress.fastestTimedSeconds)
            .putString(KEY_UNLOCKED_BADGES, toJsonArrayString(progress.unlockedBadges.sorted()))
            .putString(KEY_DAILY_WORD_DATE, progress.dailyWordDate)
            .putString(KEY_DAILY_WORD_ATTEMPTS, toJsonArrayString(progress.dailyWordAttempts))
            .putBoolean(KEY_DAILY_WORD_SOLVED, progress.dailyWordSolved)
            .putString(KEY_COMPLETED_WEEKLY, progress.completedWeeklyKey)
            .putString(KEY_COMPLETED_SEASONALS, toJsonArrayString(progress.completedSeasonalIds.sorted()))
            .putInt(KEY_SUBMITTED_COUNT, progress.submittedQuestionCount)
            .putInt(KEY_WEEKLY_SCORE, progress.weeklyScore)
            .putString(KEY_WEEKLY_SCORE_KEY, progress.weeklyScoreWeekKey)
            .apply()
    }

    private fun toJsonArrayString(items: List<String>): String {
        val arr = JSONArray()
        items.forEach { arr.put(it) }
        return arr.toString()
    }

    private fun parseIntSet(raw: String?): Set<Int> {
        val set = HashSet<Int>()
        if (raw.isNullOrEmpty()) return set
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) set.add(arr.getInt(i))
        } catch (_: Exception) {
        }
        return set
    }

    private fun parseStringSet(raw: String?): Set<String> {
        val set = HashSet<String>()
        if (raw.isNullOrEmpty()) return set
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) set.add(arr.getString(i))
        } catch (_: Exception) {
        }
        return set
    }

    private fun parseStringList(raw: String?): List<String> {
        val list = ArrayList<String>()
        if (raw.isNullOrEmpty()) return list
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) list.add(arr.getString(i))
        } catch (_: Exception) {
        }
        return list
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
        private const val KEY_CURRENT_STREAK = "current_streak"
        private const val KEY_LONGEST_STREAK = "longest_streak"
        private const val KEY_LAST_PLAY_DATE = "last_play_date"
        private const val KEY_LAST_DAILY_REWARD_DATE = "last_daily_reward_date"
        private const val KEY_TIMED_MODE = "timed_mode_enabled"
        private const val KEY_FASTEST_TIMED_SEC = "fastest_timed_seconds"
        private const val KEY_UNLOCKED_BADGES = "unlocked_badges"
        private const val KEY_DAILY_WORD_DATE = "daily_word_date"
        private const val KEY_DAILY_WORD_ATTEMPTS = "daily_word_attempts"
        private const val KEY_DAILY_WORD_SOLVED = "daily_word_solved"
        private const val KEY_COMPLETED_WEEKLY = "completed_weekly_key"
        private const val KEY_COMPLETED_SEASONALS = "completed_seasonal_ids"
        private const val KEY_SUBMITTED_COUNT = "submitted_question_count"
        private const val KEY_WEEKLY_SCORE = "weekly_score"
        private const val KEY_WEEKLY_SCORE_KEY = "weekly_score_week_key"
    }
}
