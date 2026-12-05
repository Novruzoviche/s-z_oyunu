package com.example.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEffects
import com.example.data.ArtifactBook
import com.example.data.AzLocale
import com.example.data.ChapterMeta
import com.example.data.PlayerProgress
import com.example.data.ProgressStorage
import com.example.data.PuzzleMode
import com.example.data.PuzzleRepository
import com.example.data.QuestionItem
import com.example.data.QuestionType
import com.example.data.SavedBoardSnapshot
import com.example.data.SeasonalEvent
import com.example.data.StageData
import com.example.data.StageDifficulty
import com.example.data.WeeklyLetterChallenge
import com.example.data.WordInsightsBank
import com.example.data.WordleTileState
import com.example.firebase.LeaderboardDoc
import com.example.firebase.QuestionSubmissionDoc
import com.example.firebase.RaceRoomDoc
import com.example.firebase.SocialRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MainTab {
    OYNA,
    KITABXANA,
    SOSIAL,
    MAGAZA,
    PROFIL
}

enum class AdRewardTarget {
    STORE_COINS
}

data class SimulatedAdState(
    val target: AdRewardTarget,
    val secondsRemaining: Int
)

data class ActivePuzzleState(
    val mode: PuzzleMode = PuzzleMode.CHAPTER,
    val chapterId: Int,
    val chapterTitle: String,
    val stage: StageData,
    val activeRowIndex: Int,
    val activeCellIndex: Int,
    val rowInputs: List<List<String>>,
    val lockedIndices: List<Set<Int>>,
    val solvedRows: Set<Int>,
    val bonusRevealCells: Set<Pair<Int, Int>> = emptySet(),
    val errorRowIndex: Int? = null,
    val bannerMessage: String? = null,
    val isStageCompleted: Boolean = false,
    val coinsEarnedOnWin: Int = 0,
    val speedBonusCoins: Int = 0,
    val justUnlockedBook: ArtifactBook? = null,
    val filteredKeyboardRows: Set<Int> = emptySet(),
    val elapsedSeconds: Int = 0,
    val isTimerActive: Boolean = false,
    val lastSolvedWord: String? = null,
    val lastSolvedWordInfo: String? = null,
    val seasonalEventId: String? = null,
    val weeklyChallengeKey: String? = null,
    val raceRoomCode: String? = null
)

data class DailyWordUiState(
    val dateKey: String = "",
    val targetWord: String = "",
    val attempts: List<String> = emptyList(),
    val currentGuess: String = "",
    val isSolved: Boolean = false,
    val isLost: Boolean = false,
    val errorMessage: String? = null
)

data class GameUiState(
    val currentTab: MainTab = MainTab.OYNA,
    val progress: PlayerProgress = PlayerProgress(),
    val chapterMetas: List<ChapterMeta> = emptyList(),
    val activePuzzle: ActivePuzzleState? = null,
    val dailyWordState: DailyWordUiState? = null,
    val weeklyChallenge: WeeklyLetterChallenge = WordInsightsBank.getWeeklyLetterChallenge(),
    val seasonalEvents: List<SeasonalEvent> = WordInsightsBank.getSeasonalEvents(),
    val selectedBook: ChapterMeta? = null,
    val showSettingsDialog: Boolean = false,
    val simulatedAd: SimulatedAdState? = null,
    val globalToast: String? = null,
    val displayName: String = "Söz Ustası",
    val userEmail: String = "",
    val isSignedIn: Boolean = false,
    val isAdmin: Boolean = false,
    val overallLeaderboard: List<LeaderboardDoc> = emptyList(),
    val weeklyLeaderboard: List<LeaderboardDoc> = emptyList(),
    val activeRaceRoom: RaceRoomDoc? = null,
    val approvedSubmissions: List<QuestionSubmissionDoc> = emptyList(),
    val mySubmissions: List<QuestionSubmissionDoc> = emptyList(),
    val pendingAdminSubmissions: List<QuestionSubmissionDoc> = emptyList(),
    val isSocialBusy: Boolean = false
)

class GameViewModel(
    application: Application,
    val currentUserId: String
) : AndroidViewModel(application) {

    val isSignedIn: Boolean = currentUserId != GUEST_UID && socialRepoUserPresent()

    private val repository = PuzzleRepository(application.applicationContext)
    private val storage = ProgressStorage(application.applicationContext)
    private val socialRepo = SocialRepository(application.applicationContext)
    private val soundEffects = SoundEffects()

    private fun socialRepoUserPresent(): Boolean =
        com.google.firebase.auth.FirebaseAuth.getInstance().currentUser != null

    private val _uiState = MutableStateFlow(
        GameUiState(
            progress = storage.load(),
            chapterMetas = repository.getAllChapterMetas(),
            weeklyChallenge = WordInsightsBank.getWeeklyLetterChallenge(),
            seasonalEvents = WordInsightsBank.getSeasonalEvents(),
            displayName = if (currentUserId != GUEST_UID) socialRepo.currentDisplayName() else "Qonaq Oyunçu",
            userEmail = if (currentUserId != GUEST_UID) socialRepo.auth.currentUser?.email.orEmpty() else "",
            isSignedIn = currentUserId != GUEST_UID
        )
    )
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var adJob: Job? = null
    private var toastJob: Job? = null
    private var bonusAnimJob: Job? = null
    private var errorClearJob: Job? = null
    private var stageTimerJob: Job? = null
    private var raceObserverJob: Job? = null
    private var awardedRaceWinRoomCodes: MutableSet<String> = HashSet()

    init {
        soundEffects.updateMusic(_uiState.value.progress.musicEnabled)
        refreshDailyWeekMetadata()
        if (currentUserId != GUEST_UID) {
            observeSocialStreams()
            syncCloudProgress()
        }
    }

    private fun refreshDailyWeekMetadata() {
        val currentWeek = WordInsightsBank.getCurrentIsoWeekKey()
        val p = _uiState.value.progress
        if (p.weeklyScoreWeekKey != currentWeek) {
            updateAndSaveProgress { it.copy(weeklyScore = 0, weeklyScoreWeekKey = currentWeek) }
        }
    }

    private fun observeSocialStreams() {
        val weekKey = WordInsightsBank.getCurrentIsoWeekKey()

        viewModelScope.launch {
            socialRepo.observeOverallLeaderboard()
                .catch { e -> Log.w("GameViewModel", "Leaderboard overall observe error", e) }
                .collect { list -> _uiState.update { it.copy(overallLeaderboard = list) } }
        }

        viewModelScope.launch {
            socialRepo.observeWeeklyLeaderboard(weekKey)
                .catch { e -> Log.w("GameViewModel", "Leaderboard weekly observe error", e) }
                .collect { list -> _uiState.update { it.copy(weeklyLeaderboard = list) } }
        }

        viewModelScope.launch {
            socialRepo.observeApprovedSubmissions()
                .catch { e -> Log.w("GameViewModel", "Approved submissions observe error", e) }
                .collect { list -> _uiState.update { it.copy(approvedSubmissions = list) } }
        }

        viewModelScope.launch {
            socialRepo.observeMySubmissions(currentUserId)
                .catch { e -> Log.w("GameViewModel", "My submissions observe error", e) }
                .collect { list -> _uiState.update { it.copy(mySubmissions = list) } }
        }

        viewModelScope.launch {
            val isAdmin = socialRepo.checkIsAdmin()
            _uiState.update { it.copy(isAdmin = isAdmin) }
            if (isAdmin) {
                socialRepo.observePendingSubmissionsForAdmin()
                    .catch { e -> Log.w("GameViewModel", "Admin pending observe error", e) }
                    .collect { list -> _uiState.update { it.copy(pendingAdminSubmissions = list) } }
            }
        }
    }

    private fun syncCloudProgress() {
        if (!isSignedIn) return
        viewModelScope.launch {
            socialRepo.syncUserProfileAndLeaderboard(_uiState.value.progress)
                .onFailure { Log.w("GameViewModel", "Cloud sync skipped/failed", it) }
        }
    }

    fun selectTab(tab: MainTab) {
        stageTimerJob?.cancel()
        _uiState.update { it.copy(currentTab = tab, activePuzzle = null, dailyWordState = null) }
    }

    fun openSettings(show: Boolean) {
        _uiState.update { it.copy(showSettingsDialog = show) }
    }

    fun openBook(meta: ChapterMeta?) {
        _uiState.update { it.copy(selectedBook = meta) }
    }

    fun toggleSound(enabled: Boolean) {
        updateAndSaveProgress { it.copy(soundEnabled = enabled) }
    }

    fun toggleMusic(enabled: Boolean) {
        soundEffects.updateMusic(enabled)
        updateAndSaveProgress { it.copy(musicEnabled = enabled) }
    }

    fun toggleTimedMode(enabled: Boolean) {
        updateAndSaveProgress { it.copy(timedModeEnabled = enabled) }
        showToast(
            if (enabled) "Zaman rejimi aktivləşdirildi (Sürət bonusu +40 Jeton)"
            else "Zaman rejimi söndürüldü"
        )
    }

    fun claimDailyLoginReward() {
        val today = WordInsightsBank.getTodayDateKey()
        val p = _uiState.value.progress
        if (p.lastDailyRewardDate == today) {
            showToast("Bugünkü giriş mükafatını artıq almısınız.")
            return
        }
        val yesterday = getYesterdayDateKey()
        val newStreak = when (p.lastPlayDate) {
            yesterday -> p.currentStreak + 1
            today -> p.currentStreak.coerceAtLeast(1)
            else -> 1
        }
        val bonus = 50 + ((newStreak - 1).coerceAtMost(6) * 25)
        val newlyUnlocked = mutableListOf<String>()

        updateAndSaveProgress { cur ->
            val updated = cur.copy(
                coins = cur.coins + bonus,
                currentStreak = newStreak,
                longestStreak = maxOf(cur.longestStreak, newStreak),
                lastPlayDate = today,
                lastDailyRewardDate = today
            )
            val (withBadges, added) = evaluateBadges(updated)
            newlyUnlocked.addAll(added)
            withBadges
        }
        soundEffects.playBonusReveal(_uiState.value.progress.soundEnabled)
        syncCloudProgress()
        val badgeText = if (newlyUnlocked.isNotEmpty()) " • Yeni rozet: ${newlyUnlocked.first()}" else ""
        showToast("Gündəlik Seriya ($newStreak gün): +$bonus Jeton!$badgeText")
    }

    fun startChapter(chapterId: Int) {
        val progress = _uiState.value.progress
        if (!progress.isChapterUnlocked(chapterId)) {
            showToast("Bu bölümü açmaq üçün əvvəlki bölümü tamamlayın.")
            return
        }
        val stageId = progress.nextStageForChapter(chapterId)
        startStage(chapterId, stageId)
    }

    fun startStage(chapterId: Int, stageId: Int) {
        val progress = _uiState.value.progress
        val meta = repository.getChapterMeta(chapterId)
        val stage = repository.getStage(chapterId, stageId)

        val saved = progress.savedBoard
        val canRestore = saved != null &&
            saved.chapterId == chapterId &&
            saved.stageId == stageId &&
            saved.rowInputs.size == stage.questions.size &&
            saved.rowInputs.indices.all { i ->
                saved.rowInputs[i].size == stage.questions[i].answer.length
            }

        val puzzleState = if (canRestore && saved != null) {
            val activeRow = saved.activeRowIndex.coerceIn(0, stage.questions.lastIndex)
            val firstCell = findFirstEditableCell(
                rowInput = saved.rowInputs[activeRow],
                locked = saved.lockedIndices.getOrElse(activeRow) { emptySet() }
            )
            ActivePuzzleState(
                mode = PuzzleMode.CHAPTER,
                chapterId = chapterId,
                chapterTitle = meta.title,
                stage = stage,
                activeRowIndex = activeRow,
                activeCellIndex = firstCell,
                rowInputs = saved.rowInputs,
                lockedIndices = saved.lockedIndices,
                solvedRows = saved.solvedRows,
                isTimerActive = progress.timedModeEnabled
            )
        } else {
            buildFreshPuzzleState(
                mode = PuzzleMode.CHAPTER,
                chapterId = chapterId,
                chapterTitle = meta.title,
                stage = stage,
                timed = progress.timedModeEnabled
            )
        }

        launchPuzzleState(puzzleState)
    }

    fun startWeeklyChallenge() {
        val weekly = WordInsightsBank.getWeeklyLetterChallenge()
        if (weekly.stage.questions.isEmpty()) return
        val puzzleState = buildFreshPuzzleState(
            mode = PuzzleMode.WEEKLY_LETTER,
            chapterId = 0,
            chapterTitle = weekly.title,
            stage = weekly.stage,
            timed = _uiState.value.progress.timedModeEnabled
        ).copy(weeklyChallengeKey = weekly.weekKey)
        launchPuzzleState(puzzleState)
    }

    fun startSeasonalEvent(event: SeasonalEvent) {
        val puzzleState = buildFreshPuzzleState(
            mode = PuzzleMode.SEASONAL,
            chapterId = 0,
            chapterTitle = event.title,
            stage = event.stage,
            timed = _uiState.value.progress.timedModeEnabled
        ).copy(seasonalEventId = event.id)
        launchPuzzleState(puzzleState)
    }

    fun startCommunityStage() {
        if (!isSignedIn) {
            showToast("İcma sualları üçün Ayarlardan Google ilə daxil olun.")
            return
        }
        val approved = _uiState.value.approvedSubmissions
        if (approved.isEmpty()) {
            showToast("Hələ təsdiqlənmiş icma sualı yoxdur. İlk sualı siz göndərin!")
            return
        }
        val items = approved.take(7).mapIndexed { idx, doc ->
            val ans = AzLocale.upper(doc.answer.trim())
            val type = QuestionType.fromRaw(doc.questionType)
            QuestionItem(
                id = 9500 + idx,
                type = type,
                question = doc.questionText,
                answer = ans,
                helperHint = "${ans.length} hərf • Müəllif: ${doc.authorName}",
                wordInfo = doc.wordInfo.ifBlank { WordInsightsBank.getWordInfo(QuestionItem(0, type, doc.questionText, ans)) }
            )
        }
        val stage = StageData(
            stageId = 1,
            letterCount = items.maxOfOrNull { it.answer.length } ?: 6,
            difficulty = StageDifficulty.EASY,
            questions = items,
            isMixedLength = true
        )
        val puzzleState = buildFreshPuzzleState(
            mode = PuzzleMode.COMMUNITY,
            chapterId = 0,
            chapterTitle = "İcma Sualları Mərhələsi",
            stage = stage,
            timed = _uiState.value.progress.timedModeEnabled
        )
        launchPuzzleState(puzzleState)
    }

    fun startRacePuzzle(room: RaceRoomDoc) {
        val stage = repository.buildRaceStage(room.stageSeed)
        val puzzleState = buildFreshPuzzleState(
            mode = PuzzleMode.RACE,
            chapterId = 0,
            chapterTitle = "Dostla Yarış • ${room.id}",
            stage = stage,
            timed = true
        ).copy(raceRoomCode = room.id)
        launchPuzzleState(puzzleState)
    }

    private fun buildFreshPuzzleState(
        mode: PuzzleMode,
        chapterId: Int,
        chapterTitle: String,
        stage: StageData,
        timed: Boolean
    ): ActivePuzzleState {
        val emptyInputs = stage.questions.map { q -> List(q.answer.length) { "" } }
        val emptyLocked = List(stage.questions.size) { emptySet<Int>() }
        return ActivePuzzleState(
            mode = mode,
            chapterId = chapterId,
            chapterTitle = chapterTitle,
            stage = stage,
            activeRowIndex = 0,
            activeCellIndex = 0,
            rowInputs = emptyInputs,
            lockedIndices = emptyLocked,
            solvedRows = emptySet(),
            isTimerActive = timed
        )
    }

    private fun launchPuzzleState(puzzleState: ActivePuzzleState) {
        _uiState.update { it.copy(activePuzzle = puzzleState, dailyWordState = null) }
        stageTimerJob?.cancel()
        if (puzzleState.isTimerActive) {
            stageTimerJob = viewModelScope.launch {
                while (true) {
                    delay(1000L)
                    val cur = _uiState.value.activePuzzle ?: break
                    if (cur.isStageCompleted) break
                    _uiState.update { st ->
                        st.copy(activePuzzle = st.activePuzzle?.copy(elapsedSeconds = cur.elapsedSeconds + 1))
                    }
                }
            }
        }
    }

    fun exitPuzzle() {
        stageTimerJob?.cancel()
        persistCurrentBoardSnapshot()
        _uiState.update { it.copy(activePuzzle = null) }
    }

    fun selectRow(rowIndex: Int) {
        val puzzle = _uiState.value.activePuzzle ?: return
        if (rowIndex !in puzzle.stage.questions.indices) return
        val nextCell = if (rowIndex in puzzle.solvedRows) {
            0
        } else {
            findFirstEditableCell(
                rowInput = puzzle.rowInputs[rowIndex],
                locked = puzzle.lockedIndices[rowIndex]
            )
        }
        _uiState.update {
            it.copy(
                activePuzzle = puzzle.copy(
                    activeRowIndex = rowIndex,
                    activeCellIndex = nextCell,
                    errorRowIndex = null
                )
            )
        }
        soundEffects.playKeyTap(_uiState.value.progress.soundEnabled)
    }

    fun selectCell(rowIndex: Int, cellIndex: Int) {
        val puzzle = _uiState.value.activePuzzle ?: return
        if (rowIndex !in puzzle.stage.questions.indices) return
        val rowSize = puzzle.rowInputs.getOrNull(rowIndex)?.size ?: return
        if (cellIndex !in 0 until rowSize) return

        val locked = puzzle.lockedIndices[rowIndex]
        val targetCell = if (rowIndex in puzzle.solvedRows || cellIndex in locked) {
            findFirstEditableCell(puzzle.rowInputs[rowIndex], locked)
        } else {
            cellIndex
        }

        _uiState.update {
            it.copy(
                activePuzzle = puzzle.copy(
                    activeRowIndex = rowIndex,
                    activeCellIndex = targetCell,
                    errorRowIndex = null
                )
            )
        }
    }

    fun onKeyPressed(rawLetter: String) {
        val state = _uiState.value
        val puzzle = state.activePuzzle ?: return
        if (puzzle.isStageCompleted) return

        val rowIdx = puzzle.activeRowIndex
        if (rowIdx in puzzle.solvedRows) return

        val letter = AzLocale.upper(rawLetter)
        val locked = puzzle.lockedIndices[rowIdx]
        val currentRow = puzzle.rowInputs[rowIdx].toMutableList()

        val targetCell = if (puzzle.activeCellIndex in currentRow.indices && puzzle.activeCellIndex !in locked) {
            puzzle.activeCellIndex
        } else {
            findFirstEditableCell(currentRow, locked)
        }

        if (targetCell !in currentRow.indices || targetCell in locked) return

        currentRow[targetCell] = letter
        soundEffects.playKeyTap(state.progress.soundEnabled)

        val updatedInputs = puzzle.rowInputs.toMutableList()
        updatedInputs[rowIdx] = currentRow

        if (currentRow.all { it.isNotEmpty() }) {
            val guess = AzLocale.upper(currentRow.joinToString(""))
            val expected = AzLocale.upper(puzzle.stage.questions[rowIdx].answer)
            if (guess == expected) {
                handleRowSolved(puzzle, updatedInputs, rowIdx)
            } else {
                handleWrongWord(puzzle, updatedInputs, rowIdx, targetCell)
            }
        } else {
            val nextCursor = findNextEmptyUnlockedCell(currentRow, locked, targetCell)
            val updatedPuzzle = puzzle.copy(
                rowInputs = updatedInputs,
                activeCellIndex = nextCursor,
                errorRowIndex = null
            )
            _uiState.update { it.copy(activePuzzle = updatedPuzzle) }
            persistBoardSnapshot(updatedPuzzle)
        }
    }

    fun onBackspace() {
        val state = _uiState.value
        val puzzle = state.activePuzzle ?: return
        if (puzzle.isStageCompleted) return

        val rowIdx = puzzle.activeRowIndex
        if (rowIdx in puzzle.solvedRows) return

        val locked = puzzle.lockedIndices[rowIdx]
        val currentRow = puzzle.rowInputs[rowIdx].toMutableList()

        var clearIndex: Int? = null
        val cursor = puzzle.activeCellIndex
        if (cursor in currentRow.indices && cursor !in locked && currentRow[cursor].isNotEmpty()) {
            clearIndex = cursor
        } else {
            for (i in (cursor - 1).coerceAtMost(currentRow.lastIndex) downTo 0) {
                if (i !in locked && currentRow[i].isNotEmpty()) {
                    clearIndex = i
                    break
                }
            }
            if (clearIndex == null) {
                for (i in currentRow.lastIndex downTo 0) {
                    if (i !in locked && currentRow[i].isNotEmpty()) {
                        clearIndex = i
                        break
                    }
                }
            }
        }

        if (clearIndex != null) {
            currentRow[clearIndex] = ""
            soundEffects.playKeyTap(state.progress.soundEnabled)
            val updatedInputs = puzzle.rowInputs.toMutableList()
            updatedInputs[rowIdx] = currentRow
            val updatedPuzzle = puzzle.copy(
                rowInputs = updatedInputs,
                activeCellIndex = clearIndex,
                errorRowIndex = null
            )
            _uiState.update { it.copy(activePuzzle = updatedPuzzle) }
            persistBoardSnapshot(updatedPuzzle)
        }
    }

    private fun handleRowSolved(
        puzzle: ActivePuzzleState,
        updatedInputs: List<List<String>>,
        solvedRowIdx: Int
    ) {
        val state = _uiState.value
        soundEffects.playRowSolved(state.progress.soundEnabled)

        val solvedQuestion = puzzle.stage.questions[solvedRowIdx]
        val solvedWord = AzLocale.upper(solvedQuestion.answer)
        val solvedWordInfo = WordInsightsBank.getWordInfo(solvedQuestion)

        val newSolvedRows = puzzle.solvedRows + solvedRowIdx
        val newLocked = puzzle.lockedIndices.mapIndexed { idx, set ->
            if (idx == solvedRowIdx) (0 until puzzle.rowInputs[idx].size).toSet() else set
        }.toMutableList()

        val finalInputs = updatedInputs.map { it.toMutableList() }.toMutableList()

        val bonusCount = puzzle.stage.difficulty.bonusLettersPerSolve
        val revealedCells = LinkedHashSet<Pair<Int, Int>>()

        if (newSolvedRows.size < puzzle.stage.questions.size) {
            val unsolvedRows = puzzle.stage.questions.indices.filter { it !in newSolvedRows }
            var remainingToGrant = bonusCount
            var rrCursor = 0
            var guard = 0

            while (remainingToGrant > 0 && unsolvedRows.isNotEmpty() && guard < 30) {
                val candidateRow = unsolvedRows[rrCursor % unsolvedRows.size]
                val rowLen = finalInputs[candidateRow].size
                val availableCols = (0 until rowLen).filter { col -> col !in newLocked[candidateRow] }
                if (availableCols.size >= 2) {
                    val emptyAvailable = availableCols.filter { col ->
                        finalInputs[candidateRow][col].isEmpty()
                    }
                    val chosenCol = (emptyAvailable.ifEmpty { availableCols }).random()
                    val trueChar = AzLocale.upper(
                        puzzle.stage.questions[candidateRow].answer[chosenCol].toString()
                    )
                    finalInputs[candidateRow][chosenCol] = trueChar
                    newLocked[candidateRow] = newLocked[candidateRow] + chosenCol
                    revealedCells.add(candidateRow to chosenCol)
                    remainingToGrant--
                }
                rrCursor++
                guard++
            }
        }

        if (revealedCells.isNotEmpty()) {
            soundEffects.playBonusReveal(state.progress.soundEnabled)
            scheduleBonusHighlightClear()
        }

        val immutableInputs = finalInputs.map { it.toList() }
        val allSolved = newSolvedRows.size >= puzzle.stage.questions.size

        if (isSignedIn && puzzle.mode == PuzzleMode.RACE && puzzle.raceRoomCode != null) {
            val elapsedMs = (puzzle.elapsedSeconds.coerceAtLeast(1) * 1000L)
            viewModelScope.launch {
                socialRepo.updateRaceProgress(
                    roomCode = puzzle.raceRoomCode,
                    solvedCount = newSolvedRows.size,
                    elapsedMs = elapsedMs,
                    finished = allSolved
                )
            }
        }

        if (allSolved) {
            completeStage(
                puzzle = puzzle,
                inputs = immutableInputs,
                locked = newLocked,
                solvedRows = newSolvedRows,
                solvedWord = solvedWord,
                solvedWordInfo = solvedWordInfo
            )
        } else {
            val nextRow = puzzle.stage.questions.indices.firstOrNull { it !in newSolvedRows } ?: solvedRowIdx
            val nextCell = findFirstEditableCell(immutableInputs[nextRow], newLocked[nextRow])
            val bonusNotice = if (revealedCells.isNotEmpty()) {
                "Afərin! +5 Jeton • Zəncirvari bonus: +${revealedCells.size} hərf"
            } else {
                "Doğru cavab! +5 Jeton"
            }

            val nextPuzzle = puzzle.copy(
                rowInputs = immutableInputs,
                lockedIndices = newLocked,
                solvedRows = newSolvedRows,
                activeRowIndex = nextRow,
                activeCellIndex = nextCell,
                bonusRevealCells = revealedCells,
                errorRowIndex = null,
                bannerMessage = bonusNotice,
                lastSolvedWord = solvedWord,
                lastSolvedWordInfo = solvedWordInfo
            )

            val newlyUnlockedBadges = mutableListOf<String>()
            updateAndSaveProgress { p ->
                val streaked = touchStreakToday(p)
                val weekKey = WordInsightsBank.getCurrentIsoWeekKey()
                val baseWeekly = if (streaked.weeklyScoreWeekKey == weekKey) streaked.weeklyScore else 0
                val updated = streaked.copy(
                    coins = streaked.coins + 5,
                    totalWordsSolved = streaked.totalWordsSolved + 1,
                    weeklyScore = baseWeekly + 20,
                    weeklyScoreWeekKey = weekKey,
                    savedBoard = if (puzzle.mode == PuzzleMode.CHAPTER) {
                        SavedBoardSnapshot(
                            chapterId = puzzle.chapterId,
                            stageId = puzzle.stage.stageId,
                            activeRowIndex = nextRow,
                            rowInputs = immutableInputs,
                            lockedIndices = newLocked,
                            solvedRows = newSolvedRows
                        )
                    } else streaked.savedBoard
                )
                val (withBadges, added) = evaluateBadges(updated)
                newlyUnlockedBadges.addAll(added)
                withBadges
            }
            if (newlyUnlockedBadges.isNotEmpty()) {
                showToast("Yeni Rozet Açıldı: ${newlyUnlockedBadges.first()}!")
            }
            _uiState.update { it.copy(activePuzzle = nextPuzzle) }
        }
    }

    private fun completeStage(
        puzzle: ActivePuzzleState,
        inputs: List<List<String>>,
        locked: List<Set<Int>>,
        solvedRows: Set<Int>,
        solvedWord: String,
        solvedWordInfo: String
    ) {
        stageTimerJob?.cancel()
        val currentProgress = _uiState.value.progress
        val speedBonus = if (puzzle.isTimerActive && puzzle.mode != PuzzleMode.RACE) {
            when {
                puzzle.elapsedSeconds <= 60 -> 40
                puzzle.elapsedSeconds <= 120 -> 20
                else -> 0
            }
        } else 0

        var stageReward = 50
        var chapterBonus = 0
        var newlyUnlockedBook: ArtifactBook? = null
        val updatedMap = currentProgress.completedStagesByChapter.toMutableMap()
        var updatedBooks = currentProgress.unlockedBooks
        var newStagesCompleted = currentProgress.totalStagesCompleted
        var updatedWeeklyKey = currentProgress.completedWeeklyKey
        val updatedSeasonals = currentProgress.completedSeasonalIds.toMutableSet()

        when (puzzle.mode) {
            PuzzleMode.CHAPTER -> {
                val chapterId = puzzle.chapterId
                val stageId = puzzle.stage.stageId
                val prevCompleted = currentProgress.completedStagesByChapter[chapterId].orEmpty()
                val wasAlreadyCompleted = stageId in prevCompleted
                val updatedChapterStages = prevCompleted + stageId
                updatedMap[chapterId] = updatedChapterStages

                val chapterNowCompleted = updatedChapterStages.size >= PuzzleRepository.STAGES_PER_CHAPTER
                newlyUnlockedBook = if (chapterNowCompleted && chapterId !in currentProgress.unlockedBooks) {
                    repository.getChapterMeta(chapterId).artifactBook
                } else null

                if (chapterNowCompleted) updatedBooks = updatedBooks + chapterId
                stageReward = if (wasAlreadyCompleted) 20 else 50
                chapterBonus = if (newlyUnlockedBook != null) 150 else 0
                if (!wasAlreadyCompleted) newStagesCompleted += 1
            }
            PuzzleMode.WEEKLY_LETTER -> {
                val key = puzzle.weeklyChallengeKey
                val alreadyDone = key != null && currentProgress.completedWeeklyKey == key
                stageReward = if (alreadyDone) 30 else _uiState.value.weeklyChallenge.rewardCoins
                if (key != null) updatedWeeklyKey = key
            }
            PuzzleMode.SEASONAL -> {
                val sId = puzzle.seasonalEventId
                val alreadyDone = sId != null && sId in currentProgress.completedSeasonalIds
                val evReward = _uiState.value.seasonalEvents.firstOrNull { it.id == sId }?.rewardCoins ?: 120
                stageReward = if (alreadyDone) 30 else evReward
                if (sId != null) updatedSeasonals.add(sId)
            }
            PuzzleMode.COMMUNITY -> {
                stageReward = 75
            }
            PuzzleMode.RACE -> {
                stageReward = 60
            }
        }

        val totalEarned = 5 + stageReward + chapterBonus + speedBonus
        val newlyUnlockedBadges = mutableListOf<String>()
        val elapsedForRecord = if (puzzle.isTimerActive) puzzle.elapsedSeconds else null

        updateAndSaveProgress { p ->
            val streaked = touchStreakToday(p)
            val weekKey = WordInsightsBank.getCurrentIsoWeekKey()
            val baseWeekly = if (streaked.weeklyScoreWeekKey == weekKey) streaked.weeklyScore else 0
            val fastest = if (elapsedForRecord != null && elapsedForRecord > 0) {
                if (streaked.fastestTimedSeconds == 0) elapsedForRecord
                else minOf(streaked.fastestTimedSeconds, elapsedForRecord)
            } else streaked.fastestTimedSeconds

            val updated = streaked.copy(
                coins = streaked.coins + totalEarned,
                completedStagesByChapter = updatedMap,
                unlockedBooks = updatedBooks,
                totalWordsSolved = streaked.totalWordsSolved + 1,
                totalStagesCompleted = newStagesCompleted,
                completedWeeklyKey = updatedWeeklyKey,
                completedSeasonalIds = updatedSeasonals,
                fastestTimedSeconds = fastest,
                weeklyScore = baseWeekly + 100 + speedBonus,
                weeklyScoreWeekKey = weekKey,
                savedBoard = if (puzzle.mode == PuzzleMode.CHAPTER) null else streaked.savedBoard
            )
            val (withBadges, added) = evaluateBadges(updated, elapsedSec = elapsedForRecord)
            newlyUnlockedBadges.addAll(added)
            withBadges
        }

        syncCloudProgress()
        if (newlyUnlockedBadges.isNotEmpty()) {
            showToast("Yeni Rozet Açıldı: ${newlyUnlockedBadges.first()}!")
        }

        val completedPuzzle = puzzle.copy(
            rowInputs = inputs,
            lockedIndices = locked,
            solvedRows = solvedRows,
            isStageCompleted = true,
            coinsEarnedOnWin = totalEarned,
            speedBonusCoins = speedBonus,
            justUnlockedBook = newlyUnlockedBook,
            lastSolvedWord = solvedWord,
            lastSolvedWordInfo = solvedWordInfo,
            bannerMessage = "Etap tamamlandı! +$totalEarned Jeton"
        )
        _uiState.update { it.copy(activePuzzle = completedPuzzle) }
    }

    fun proceedToNextStageAfterWin() {
        val puzzle = _uiState.value.activePuzzle ?: return
        if (puzzle.mode != PuzzleMode.CHAPTER) {
            exitPuzzle()
            return
        }
        val nextStageId = puzzle.stage.stageId + 1
        if (nextStageId <= PuzzleRepository.STAGES_PER_CHAPTER) {
            startStage(puzzle.chapterId, nextStageId)
        } else {
            val nextChapter = puzzle.chapterId + 1
            if (nextChapter <= PuzzleRepository.TOTAL_CHAPTERS) {
                startStage(nextChapter, 1)
            } else {
                exitPuzzle()
            }
        }
    }

    private fun handleWrongWord(
        puzzle: ActivePuzzleState,
        updatedInputs: List<List<String>>,
        rowIdx: Int,
        lastCellIdx: Int
    ) {
        val state = _uiState.value
        soundEffects.playError(state.progress.soundEnabled)

        val updatedPuzzle = puzzle.copy(
            rowInputs = updatedInputs,
            activeCellIndex = lastCellIdx,
            errorRowIndex = rowIdx,
            bannerMessage = "Yanlış söz! Yenidən yoxlayın"
        )
        _uiState.update { it.copy(activePuzzle = updatedPuzzle) }
        persistBoardSnapshot(updatedPuzzle)

        errorClearJob?.cancel()
        errorClearJob = viewModelScope.launch {
            delay(650L)
            _uiState.update { current ->
                val p = current.activePuzzle
                if (p != null && p.errorRowIndex == rowIdx) {
                    current.copy(activePuzzle = p.copy(errorRowIndex = null))
                } else current
            }
        }
    }

    fun useOneLetterHelper() {
        val state = _uiState.value
        val puzzle = state.activePuzzle ?: return
        if (puzzle.isStageCompleted) return
        if (state.progress.coins < 50) {
            showToast("1 hərf açmaq üçün ən azı 50 Jeton lazımdır.")
            return
        }
        revealOneLetterInActiveRow(costCoins = 50, banner = "1 hərf açıldı (-50 Jeton)")
    }

    fun useAllRowsRandomLetterHelper() {
        val state = _uiState.value
        val puzzle = state.activePuzzle ?: return
        if (puzzle.isStageCompleted) return
        val unsolvedRows = puzzle.stage.questions.indices.filter { it !in puzzle.solvedRows }
        if (unsolvedRows.isEmpty()) return
        if (state.progress.coins < 150) {
            showToast("Bütün cavablara hərf əlavə etmək üçün 150 Jeton lazımdır.")
            return
        }

        val updatedInputs = puzzle.rowInputs.map { it.toMutableList() }.toMutableList()
        val updatedLocked = puzzle.lockedIndices.map { it.toMutableSet() }.toMutableList()
        val updatedSolved = puzzle.solvedRows.toMutableSet()
        val revealedCells = LinkedHashSet<Pair<Int, Int>>()
        var newlySolvedCount = 0
        var lastSolvedQ: QuestionItem? = null

        for (rowIdx in unsolvedRows) {
            val answer = AzLocale.upper(puzzle.stage.questions[rowIdx].answer)
            val rowLen = updatedInputs[rowIdx].size
            val availableCols = (0 until rowLen).filter { col -> col !in updatedLocked[rowIdx] }
            if (availableCols.isEmpty()) continue

            val emptyCols = availableCols.filter { updatedInputs[rowIdx][it].isEmpty() }
            val wrongCols = availableCols.filter { updatedInputs[rowIdx][it] != answer[it].toString() }
            val chosenCol = (emptyCols.ifEmpty { wrongCols.ifEmpty { availableCols } }).random()

            updatedInputs[rowIdx][chosenCol] = answer[chosenCol].toString()
            updatedLocked[rowIdx].add(chosenCol)
            revealedCells.add(rowIdx to chosenCol)

            if (updatedInputs[rowIdx].all { it.isNotEmpty() } &&
                AzLocale.upper(updatedInputs[rowIdx].joinToString("")) == answer
            ) {
                updatedSolved.add(rowIdx)
                updatedLocked[rowIdx].addAll(0 until rowLen)
                newlySolvedCount++
                lastSolvedQ = puzzle.stage.questions[rowIdx]
            }
        }

        updateAndSaveProgress { p ->
            p.copy(
                coins = (p.coins - 150).coerceAtLeast(0),
                totalWordsSolved = p.totalWordsSolved + newlySolvedCount
            )
        }
        soundEffects.playBonusReveal(state.progress.soundEnabled)

        val immutableInputs = updatedInputs.map { it.toList() }
        val immutableLocked = updatedLocked.map { it.toSet() }

        if (updatedSolved.size >= puzzle.stage.questions.size) {
            val q = lastSolvedQ ?: puzzle.stage.questions.last()
            completeStage(
                puzzle = puzzle,
                inputs = immutableInputs,
                locked = immutableLocked,
                solvedRows = updatedSolved,
                solvedWord = AzLocale.upper(q.answer),
                solvedWordInfo = WordInsightsBank.getWordInfo(q)
            )
            return
        }

        val nextActiveRow = if (puzzle.activeRowIndex in updatedSolved) {
            puzzle.stage.questions.indices.firstOrNull { it !in updatedSolved } ?: puzzle.activeRowIndex
        } else {
            puzzle.activeRowIndex
        }
        val nextCell = findFirstEditableCell(immutableInputs[nextActiveRow], immutableLocked[nextActiveRow])

        val nextPuzzle = puzzle.copy(
            activeRowIndex = nextActiveRow,
            activeCellIndex = nextCell,
            rowInputs = immutableInputs,
            lockedIndices = immutableLocked,
            solvedRows = updatedSolved,
            bonusRevealCells = revealedCells,
            errorRowIndex = null,
            bannerMessage = "Bütün cavablara təsadüfi hərf əlavə edildi (-150 Jeton)"
        )
        scheduleBonusHighlightClear()
        _uiState.update { it.copy(activePuzzle = nextPuzzle) }
        persistBoardSnapshot(nextPuzzle)
    }

    fun useKeyboardFilterHelper() {
        val state = _uiState.value
        val puzzle = state.activePuzzle ?: return
        if (puzzle.isStageCompleted) return
        val rowIdx = if (puzzle.activeRowIndex in puzzle.solvedRows) {
            puzzle.stage.questions.indices.firstOrNull { it !in puzzle.solvedRows } ?: return
        } else {
            puzzle.activeRowIndex
        }

        if (rowIdx in puzzle.filteredKeyboardRows) {
            showToast("Bu sətir üçün klaviatura süzgəci artıq aktivdir.")
            return
        }
        if (state.progress.coins < 200) {
            showToast("Klaviatura süzgəci üçün 200 Jeton lazımdır.")
            return
        }

        updateAndSaveProgress { p -> p.copy(coins = (p.coins - 200).coerceAtLeast(0)) }
        soundEffects.playBonusReveal(state.progress.soundEnabled)

        val nextPuzzle = puzzle.copy(
            activeRowIndex = rowIdx,
            filteredKeyboardRows = puzzle.filteredKeyboardRows + rowIdx,
            bannerMessage = "Klaviaturada yalnız cavabın hərfləri qaldı (-200 Jeton)"
        )
        _uiState.update { it.copy(activePuzzle = nextPuzzle) }
    }

    fun useRevealWordHelper() {
        val state = _uiState.value
        val puzzle = state.activePuzzle ?: return
        if (puzzle.isStageCompleted) return
        if (state.progress.coins < 300) {
            showToast("Sözü açmaq üçün 300 Jeton lazımdır.")
            return
        }
        val rowIdx = if (puzzle.activeRowIndex in puzzle.solvedRows) {
            puzzle.stage.questions.indices.firstOrNull { it !in puzzle.solvedRows } ?: return
        } else {
            puzzle.activeRowIndex
        }

        val answer = AzLocale.upper(puzzle.stage.questions[rowIdx].answer)
        val solvedRowChars = answer.map { it.toString() }
        val updatedInputs = puzzle.rowInputs.toMutableList()
        updatedInputs[rowIdx] = solvedRowChars

        updateAndSaveProgress { p -> p.copy(coins = (p.coins - 300).coerceAtLeast(0)) }
        handleRowSolved(puzzle.copy(activeRowIndex = rowIdx), updatedInputs, rowIdx)
    }

    private fun revealOneLetterInActiveRow(costCoins: Int, banner: String) {
        val state = _uiState.value
        val puzzle = state.activePuzzle ?: return
        val rowIdx = if (puzzle.activeRowIndex in puzzle.solvedRows) {
            puzzle.stage.questions.indices.firstOrNull { it !in puzzle.solvedRows } ?: return
        } else {
            puzzle.activeRowIndex
        }

        val locked = puzzle.lockedIndices[rowIdx]
        val currentRow = puzzle.rowInputs[rowIdx].toMutableList()
        val answer = AzLocale.upper(puzzle.stage.questions[rowIdx].answer)

        val candidateIndices = currentRow.indices.filter { it !in locked }
        if (candidateIndices.isEmpty()) return

        val chosenCol = when {
            puzzle.activeCellIndex in candidateIndices && currentRow[puzzle.activeCellIndex].isEmpty() ->
                puzzle.activeCellIndex
            else -> candidateIndices.firstOrNull { currentRow[it].isEmpty() }
                ?: candidateIndices.firstOrNull { currentRow[it] != answer[it].toString() }
                ?: candidateIndices.first()
        }

        currentRow[chosenCol] = answer[chosenCol].toString()
        val updatedInputs = puzzle.rowInputs.toMutableList()
        updatedInputs[rowIdx] = currentRow

        val updatedLocked = puzzle.lockedIndices.toMutableList()
        updatedLocked[rowIdx] = locked + chosenCol

        if (costCoins > 0) {
            updateAndSaveProgress { it.copy(coins = (it.coins - costCoins).coerceAtLeast(0)) }
        }
        soundEffects.playBonusReveal(state.progress.soundEnabled)

        val updatedPuzzle = puzzle.copy(
            activeRowIndex = rowIdx,
            rowInputs = updatedInputs,
            lockedIndices = updatedLocked,
            bonusRevealCells = setOf(rowIdx to chosenCol),
            bannerMessage = banner
        )
        scheduleBonusHighlightClear()

        if (currentRow.all { it.isNotEmpty() } && AzLocale.upper(currentRow.joinToString("")) == answer) {
            handleRowSolved(updatedPuzzle, updatedInputs, rowIdx)
        } else {
            val nextCursor = findFirstEditableCell(currentRow, updatedLocked[rowIdx])
            val withCursor = updatedPuzzle.copy(activeCellIndex = nextCursor)
            _uiState.update { it.copy(activePuzzle = withCursor) }
            persistBoardSnapshot(withCursor)
        }
    }

    // --- DAILY WORD (WORDLE) ---

    fun openDailyWord() {
        val today = WordInsightsBank.getTodayDateKey()
        val target = WordInsightsBank.getDailyWordForDate(today)
        val p = _uiState.value.progress
        val attempts = if (p.dailyWordDate == today) p.dailyWordAttempts else emptyList()
        val solved = p.dailyWordDate == today && p.dailyWordSolved
        val lost = !solved && attempts.size >= 6

        _uiState.update {
            it.copy(
                dailyWordState = DailyWordUiState(
                    dateKey = today,
                    targetWord = target,
                    attempts = attempts,
                    currentGuess = "",
                    isSolved = solved,
                    isLost = lost
                )
            )
        }
    }

    fun closeDailyWord() {
        _uiState.update { it.copy(dailyWordState = null) }
    }

    fun onDailyKeyPress(rawLetter: String) {
        val daily = _uiState.value.dailyWordState ?: return
        if (daily.isSolved || daily.isLost || daily.currentGuess.length >= 5) return
        soundEffects.playKeyTap(_uiState.value.progress.soundEnabled)
        _uiState.update {
            it.copy(
                dailyWordState = daily.copy(
                    currentGuess = daily.currentGuess + AzLocale.upper(rawLetter),
                    errorMessage = null
                )
            )
        }
    }

    fun onDailyBackspace() {
        val daily = _uiState.value.dailyWordState ?: return
        if (daily.isSolved || daily.isLost || daily.currentGuess.isEmpty()) return
        soundEffects.playKeyTap(_uiState.value.progress.soundEnabled)
        _uiState.update {
            it.copy(
                dailyWordState = daily.copy(
                    currentGuess = daily.currentGuess.dropLast(1),
                    errorMessage = null
                )
            )
        }
    }

    fun onDailySubmitGuess() {
        val daily = _uiState.value.dailyWordState ?: return
        if (daily.isSolved || daily.isLost) return
        val guess = AzLocale.upper(daily.currentGuess.trim())
        if (guess.length != 5) {
            soundEffects.playError(_uiState.value.progress.soundEnabled)
            _uiState.update {
                it.copy(dailyWordState = daily.copy(errorMessage = "5 hərfli tam söz daxil edin"))
            }
            return
        }

        val nextAttempts = daily.attempts + guess
        val solved = guess == daily.targetWord
        val lost = !solved && nextAttempts.size >= 6

        val newlyUnlockedBadges = mutableListOf<String>()
        updateAndSaveProgress { p ->
            val streaked = touchStreakToday(p)
            val weekKey = WordInsightsBank.getCurrentIsoWeekKey()
            val baseWeekly = if (streaked.weeklyScoreWeekKey == weekKey) streaked.weeklyScore else 0
            val rewardCoins = if (solved && !p.dailyWordSolved) 100 else 0
            val updated = streaked.copy(
                coins = streaked.coins + rewardCoins,
                totalWordsSolved = if (solved) streaked.totalWordsSolved + 1 else streaked.totalWordsSolved,
                dailyWordDate = daily.dateKey,
                dailyWordAttempts = nextAttempts,
                dailyWordSolved = solved || (p.dailyWordDate == daily.dateKey && p.dailyWordSolved),
                weeklyScore = baseWeekly + if (solved) 120 else 0,
                weeklyScoreWeekKey = weekKey
            )
            val (withBadges, added) = evaluateBadges(updated)
            newlyUnlockedBadges.addAll(added)
            withBadges
        }

        if (solved) {
            soundEffects.playRowSolved(_uiState.value.progress.soundEnabled)
            syncCloudProgress()
            val badgeNote = if (newlyUnlockedBadges.isNotEmpty()) " • Rozet: ${newlyUnlockedBadges.first()}" else ""
            showToast("Gündəlik Söz tapıldı! +100 Jeton$badgeNote")
        } else if (lost) {
            soundEffects.playError(_uiState.value.progress.soundEnabled)
            showToast("Doğru söz: ${daily.targetWord}")
        } else {
            soundEffects.playKeyTap(_uiState.value.progress.soundEnabled)
        }

        _uiState.update {
            it.copy(
                dailyWordState = daily.copy(
                    attempts = nextAttempts,
                    currentGuess = "",
                    isSolved = solved,
                    isLost = lost,
                    errorMessage = null
                )
            )
        }
    }

    fun buildDailyShareText(): String {
        val daily = _uiState.value.dailyWordState ?: return ""
        val scorePart = if (daily.isSolved) "${daily.attempts.size}/6" else "X/6"
        val grid = daily.attempts.joinToString("\n") { guess ->
            WordInsightsBank.evaluateWordleGuess(guess, daily.targetWord).joinToString("") { tile ->
                when (tile) {
                    WordleTileState.CORRECT -> "🟩"
                    WordleTileState.PRESENT -> "🟨"
                    else -> "⬜"
                }
            }
        }
        return "Söz Dünyası • Gündəlik Söz (${daily.dateKey}) $scorePart\n$grid"
    }

    // --- SOCIAL: FRIEND RACE & COMMUNITY SUBMISSIONS ---

    fun createFriendRaceRoom() {
        if (!isSignedIn) {
            showToast("Dostla yarış üçün Ayarlardan Google ilə daxil olun.")
            return
        }
        _uiState.update { it.copy(isSocialBusy = true) }
        viewModelScope.launch {
            val res = socialRepo.createRaceRoom()
            _uiState.update { it.copy(isSocialBusy = false) }
            res.onSuccess { code ->
                observeRaceRoom(code)
                showToast("Yarış otağı yaradıldı: $code")
            }.onFailure { err ->
                showToast(err.message ?: "Otaq yaradılmadı")
            }
        }
    }

    fun joinFriendRaceRoom(codeInput: String) {
        if (!isSignedIn) {
            showToast("Dostla yarış üçün Ayarlardan Google ilə daxil olun.")
            return
        }
        if (codeInput.isBlank()) {
            showToast("Otaq kodunu daxil edin")
            return
        }
        _uiState.update { it.copy(isSocialBusy = true) }
        viewModelScope.launch {
            val res = socialRepo.joinRaceRoom(codeInput)
            _uiState.update { it.copy(isSocialBusy = false) }
            res.onSuccess { code ->
                observeRaceRoom(code)
                showToast("Otağa qoşuldunuz: $code")
            }.onFailure { err ->
                showToast(err.message ?: "Otağa qoşulmaq alınmadı")
            }
        }
    }

    fun leaveRaceRoom() {
        raceObserverJob?.cancel()
        _uiState.update { it.copy(activeRaceRoom = null) }
    }

    private fun observeRaceRoom(roomCode: String) {
        raceObserverJob?.cancel()
        raceObserverJob = viewModelScope.launch {
            socialRepo.observeRaceRoom(roomCode)
                .catch { err ->
                    Log.w("GameViewModel", "Race observe error", err)
                    showToast("Yarış otağı izləməsi dayandı")
                }
                .collect { room ->
                    _uiState.update { it.copy(activeRaceRoom = room) }
                    if (room != null && room.status == "finished" && room.winnerUid == currentUserId) {
                        if (awardedRaceWinRoomCodes.add(room.id)) {
                            updateAndSaveProgress { p ->
                                val weekKey = WordInsightsBank.getCurrentIsoWeekKey()
                                val baseWeekly = if (p.weeklyScoreWeekKey == weekKey) p.weeklyScore else 0
                                p.copy(
                                    coins = p.coins + 150,
                                    weeklyScore = baseWeekly + 150,
                                    weeklyScoreWeekKey = weekKey
                                )
                            }
                            syncCloudProgress()
                            showToast("Yarışda qalib gəldiniz! +150 Jeton")
                        }
                    }
                }
        }
    }

    fun submitCommunityQuestion(
        questionTypeRaw: String,
        questionText: String,
        answer: String,
        wordInfo: String,
        onSuccessClear: () -> Unit
    ) {
        if (!isSignedIn) {
            showToast("Sual göndərmək üçün Ayarlardan Google ilə daxil olun.")
            return
        }
        _uiState.update { it.copy(isSocialBusy = true) }
        viewModelScope.launch {
            val res = socialRepo.submitQuestion(questionTypeRaw, questionText, answer, wordInfo)
            _uiState.update { it.copy(isSocialBusy = false) }
            res.onSuccess {
                val addedBadges = mutableListOf<String>()
                updateAndSaveProgress { p ->
                    val updated = p.copy(submittedQuestionCount = p.submittedQuestionCount + 1)
                    val (withBadges, added) = evaluateBadges(updated, submittedNow = true)
                    addedBadges.addAll(added)
                    withBadges
                }
                syncCloudProgress()
                onSuccessClear()
                val note = if (addedBadges.isNotEmpty()) " • Rozet: ${addedBadges.first()}" else ""
                showToast("Sualınız yoxlama üçün göndərildi!$note")
            }.onFailure { err ->
                showToast(err.message ?: "Sual göndərilə bilmədi")
            }
        }
    }

    fun moderateSubmission(submissionId: String, approve: Boolean) {
        if (!isSignedIn) return
        viewModelScope.launch {
            val status = if (approve) "approved" else "rejected"
            socialRepo.moderateSubmission(submissionId, status)
                .onSuccess {
                    showToast(if (approve) "Sual təsdiqləndi!" else "Sual rədd edildi.")
                }
                .onFailure { err ->
                    showToast(err.message ?: "Əməliyyat uğursuz oldu")
                }
        }
    }

    // --- STORE & ADS ---

    fun startSupportAd(target: AdRewardTarget) {
        val progress = _uiState.value.progress
        if (progress.adFree) {
            applyAdReward(target, instantAdFree = true)
            return
        }
        adJob?.cancel()
        _uiState.update { it.copy(simulatedAd = SimulatedAdState(target = target, secondsRemaining = 3)) }
        adJob = viewModelScope.launch {
            for (sec in 2 downTo 0) {
                delay(1000L)
                if (sec > 0) {
                    _uiState.update { st ->
                        st.copy(simulatedAd = st.simulatedAd?.copy(secondsRemaining = sec))
                    }
                }
            }
            _uiState.update { it.copy(simulatedAd = null) }
            applyAdReward(target, instantAdFree = false)
        }
    }

    private fun applyAdReward(target: AdRewardTarget, instantAdFree: Boolean) {
        when (target) {
            AdRewardTarget.STORE_COINS -> {
                updateAndSaveProgress { it.copy(coins = it.coins + 50) }
                soundEffects.playBonusReveal(_uiState.value.progress.soundEnabled)
                showToast(
                    if (instantAdFree) "Reklamsız Rejim: +50 Jeton əlavə edildi!"
                    else "Təşəkkür edirik! +50 Jeton qazandınız!"
                )
            }
        }
    }

    fun purchaseCoinPack(coinsAmount: Int, priceAzn: String) {
        updateAndSaveProgress { it.copy(coins = it.coins + coinsAmount) }
        soundEffects.playRowSolved(_uiState.value.progress.soundEnabled)
        showToast("+$coinsAmount Jeton hesabınıza əlavə edildi ($priceAzn).")
    }

    fun purchaseAdFree() {
        if (_uiState.value.progress.adFree) {
            showToast("Reklamsız Oyun artıq aktivdir.")
            return
        }
        updateAndSaveProgress { it.copy(adFree = true) }
        soundEffects.playRowSolved(_uiState.value.progress.soundEnabled)
        showToast("Reklamsız Oyun aktivləşdirildi!")
    }

    // --- HELPERS ---

    private fun touchStreakToday(p: PlayerProgress): PlayerProgress {
        val today = WordInsightsBank.getTodayDateKey()
        if (p.lastPlayDate == today) return p
        val yesterday = getYesterdayDateKey()
        val newStreak = if (p.lastPlayDate == yesterday) p.currentStreak + 1 else 1
        return p.copy(
            currentStreak = newStreak,
            longestStreak = maxOf(p.longestStreak, newStreak),
            lastPlayDate = today
        )
    }

    private fun evaluateBadges(
        p: PlayerProgress,
        elapsedSec: Int? = null,
        submittedNow: Boolean = false
    ): Pair<PlayerProgress, List<String>> {
        val owned = p.unlockedBadges.toMutableSet()
        val newlyAddedTitles = ArrayList<String>()

        fun unlock(id: String) {
            if (owned.add(id)) {
                val title = WordInsightsBank.BADGES.firstOrNull { it.id == id }?.title ?: id
                newlyAddedTitles.add(title)
            }
        }

        if (p.isChapterCompleted(3)) unlock("mugham_master")
        if (p.totalWordsSolved >= 30) unlock("proverb_master")
        if (p.totalWordsSolved >= 100) unlock("hundred_words")
        if (p.currentStreak >= 7 || p.longestStreak >= 7) unlock("seven_day_streak")
        if (p.dailyWordSolved) unlock("daily_word_winner")
        if ((elapsedSec != null && elapsedSec in 1..60) || (p.fastestTimedSeconds in 1..60)) {
            unlock("speed_champion")
        }
        val completedChapters = (1..PuzzleRepository.TOTAL_CHAPTERS).count { p.isChapterCompleted(it) }
        if (completedChapters >= 10) unlock("homeland_traveler")
        if (submittedNow || p.submittedQuestionCount >= 1) unlock("people_author")

        return p.copy(unlockedBadges = owned) to newlyAddedTitles
    }

    private fun getYesterdayDateKey(): String {
        val cal = java.util.Calendar.getInstance()
        cal.add(java.util.Calendar.DAY_OF_YEAR, -1)
        return WordInsightsBank.getTodayDateKey(cal)
    }

    private fun findFirstEditableCell(rowInput: List<String>, locked: Set<Int>): Int {
        for (i in rowInput.indices) {
            if (i !in locked && rowInput[i].isEmpty()) return i
        }
        for (i in rowInput.indices) {
            if (i !in locked) return i
        }
        return 0
    }

    private fun findNextEmptyUnlockedCell(
        rowInput: List<String>,
        locked: Set<Int>,
        afterIndex: Int
    ): Int {
        for (i in (afterIndex + 1) until rowInput.size) {
            if (i !in locked && rowInput[i].isEmpty()) return i
        }
        for (i in 0 until afterIndex) {
            if (i !in locked && rowInput[i].isEmpty()) return i
        }
        return findFirstEditableCell(rowInput, locked)
    }

    private fun persistCurrentBoardSnapshot() {
        val puzzle = _uiState.value.activePuzzle ?: return
        if (!puzzle.isStageCompleted && puzzle.mode == PuzzleMode.CHAPTER) {
            persistBoardSnapshot(puzzle)
        }
    }

    private fun persistBoardSnapshot(puzzle: ActivePuzzleState) {
        if (puzzle.mode != PuzzleMode.CHAPTER) return
        updateAndSaveProgress { p ->
            p.copy(
                savedBoard = SavedBoardSnapshot(
                    chapterId = puzzle.chapterId,
                    stageId = puzzle.stage.stageId,
                    activeRowIndex = puzzle.activeRowIndex,
                    rowInputs = puzzle.rowInputs,
                    lockedIndices = puzzle.lockedIndices,
                    solvedRows = puzzle.solvedRows
                )
            )
        }
    }

    private fun updateAndSaveProgress(transform: (PlayerProgress) -> PlayerProgress) {
        _uiState.update { state ->
            val updated = transform(state.progress)
            storage.save(updated)
            state.copy(progress = updated)
        }
    }

    private fun scheduleBonusHighlightClear() {
        bonusAnimJob?.cancel()
        bonusAnimJob = viewModelScope.launch {
            delay(900L)
            _uiState.update { state ->
                state.copy(activePuzzle = state.activePuzzle?.copy(bonusRevealCells = emptySet()))
            }
        }
    }

    fun showToast(message: String) {
        _uiState.update { it.copy(globalToast = message) }
        toastJob?.cancel()
        toastJob = viewModelScope.launch {
            delay(2600L)
            _uiState.update { it.copy(globalToast = null) }
        }
    }

    override fun onCleared() {
        super.onCleared()
        stageTimerJob?.cancel()
        raceObserverJob?.cancel()
        soundEffects.release()
    }

    companion object {
        const val GUEST_UID = "guest"
    }
}
