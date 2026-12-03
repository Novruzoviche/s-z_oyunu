package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEffects
import com.example.data.ArtifactBook
import com.example.data.AzLocale
import com.example.data.ChapterMeta
import com.example.data.PlayerProgress
import com.example.data.ProgressStorage
import com.example.data.PuzzleRepository
import com.example.data.SavedBoardSnapshot
import com.example.data.StageData
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MainTab {
    OYNA,
    KITABXANA,
    MAGAZA,
    PROFIL
}

enum class AdRewardTarget {
    STORE_COINS,
    IN_GAME_HINT
}

data class SimulatedAdState(
    val target: AdRewardTarget,
    val secondsRemaining: Int
)

data class ActivePuzzleState(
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
    val justUnlockedBook: ArtifactBook? = null
)

data class GameUiState(
    val currentTab: MainTab = MainTab.OYNA,
    val progress: PlayerProgress = PlayerProgress(),
    val chapterMetas: List<ChapterMeta> = emptyList(),
    val activePuzzle: ActivePuzzleState? = null,
    val selectedBook: ChapterMeta? = null,
    val showSettingsDialog: Boolean = false,
    val simulatedAd: SimulatedAdState? = null,
    val globalToast: String? = null
)

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PuzzleRepository(application.applicationContext)
    private val storage = ProgressStorage(application.applicationContext)
    private val soundEffects = SoundEffects()

    private val _uiState = MutableStateFlow(
        GameUiState(
            progress = storage.load(),
            chapterMetas = repository.getAllChapterMetas()
        )
    )
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var adJob: Job? = null
    private var toastJob: Job? = null
    private var bonusAnimJob: Job? = null
    private var errorClearJob: Job? = null

    init {
        soundEffects.updateMusic(_uiState.value.progress.musicEnabled)
    }

    fun selectTab(tab: MainTab) {
        _uiState.update { it.copy(currentTab = tab, activePuzzle = null) }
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
        val puzzleState = if (
            saved != null &&
            saved.chapterId == chapterId &&
            saved.stageId == stageId &&
            saved.rowInputs.size == stage.questions.size &&
            saved.rowInputs.all { it.size == stage.letterCount }
        ) {
            val activeRow = saved.activeRowIndex.coerceIn(0, stage.questions.lastIndex)
            val firstCell = findFirstEditableCell(
                rowInput = saved.rowInputs[activeRow],
                locked = saved.lockedIndices.getOrElse(activeRow) { emptySet() }
            )
            ActivePuzzleState(
                chapterId = chapterId,
                chapterTitle = meta.title,
                stage = stage,
                activeRowIndex = activeRow,
                activeCellIndex = firstCell,
                rowInputs = saved.rowInputs,
                lockedIndices = saved.lockedIndices,
                solvedRows = saved.solvedRows
            )
        } else {
            val emptyInputs = List(stage.questions.size) { List(stage.letterCount) { "" } }
            val emptyLocked = List(stage.questions.size) { emptySet<Int>() }
            ActivePuzzleState(
                chapterId = chapterId,
                chapterTitle = meta.title,
                stage = stage,
                activeRowIndex = 0,
                activeCellIndex = 0,
                rowInputs = emptyInputs,
                lockedIndices = emptyLocked,
                solvedRows = emptySet()
            )
        }

        _uiState.update { it.copy(activePuzzle = puzzleState) }
    }

    fun exitPuzzle() {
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
        if (cellIndex !in 0 until puzzle.stage.letterCount) return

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

        // Check if row is now full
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
            // Scan leftwards first, then rightwards if nothing to left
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

        val newSolvedRows = puzzle.solvedRows + solvedRowIdx
        val newLocked = puzzle.lockedIndices.mapIndexed { idx, set ->
            if (idx == solvedRowIdx) (0 until puzzle.stage.letterCount).toSet() else set
        }.toMutableList()

        val finalInputs = updatedInputs.map { it.toMutableList() }.toMutableList()

        // Chain Bonus Letter Mechanic:
        // Reveal 2 letters on Easy ("asan") or 1 letter on Hard ("cetin")
        // NEVER reveal the last remaining non-locked cell of an unsolved word!
        val bonusCount = puzzle.stage.difficulty.bonusLettersPerSolve
        val revealedCells = LinkedHashSet<Pair<Int, Int>>()

        if (newSolvedRows.size < puzzle.stage.questions.size) {
            val unsolvedRows = puzzle.stage.questions.indices.filter { it !in newSolvedRows }
            var remainingToGrant = bonusCount
            var rrCursor = 0
            var guard = 0

            while (remainingToGrant > 0 && unsolvedRows.isNotEmpty() && guard < 30) {
                val candidateRow = unsolvedRows[rrCursor % unsolvedRows.size]
                val availableCols = (0 until puzzle.stage.letterCount).filter { col ->
                    col !in newLocked[candidateRow]
                }
                // CRITICAL GUARD: must have >= 2 non-locked cells so bonus never auto-solves a word!
                if (availableCols.size >= 2) {
                    // Prefer a cell that is currently empty so user keeps existing guesses if possible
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

        if (allSolved) {
            completeStage(puzzle, immutableInputs, newLocked, newSolvedRows)
        } else {
            val nextRow = puzzle.stage.questions.indices.firstOrNull { it !in newSolvedRows } ?: solvedRowIdx
            val nextCell = findFirstEditableCell(immutableInputs[nextRow], newLocked[nextRow])
            val bonusNotice = if (revealedCells.isNotEmpty()) {
                "Afərin! Zəncirvari bonus: +${revealedCells.size} hərf açıldı"
            } else {
                "Doğru cavab!"
            }

            val nextPuzzle = puzzle.copy(
                rowInputs = immutableInputs,
                lockedIndices = newLocked,
                solvedRows = newSolvedRows,
                activeRowIndex = nextRow,
                activeCellIndex = nextCell,
                bonusRevealCells = revealedCells,
                errorRowIndex = null,
                bannerMessage = bonusNotice
            )

            updateAndSaveProgress { p ->
                p.copy(
                    totalWordsSolved = p.totalWordsSolved + 1,
                    savedBoard = SavedBoardSnapshot(
                        chapterId = puzzle.chapterId,
                        stageId = puzzle.stage.stageId,
                        activeRowIndex = nextRow,
                        rowInputs = immutableInputs,
                        lockedIndices = newLocked,
                        solvedRows = newSolvedRows
                    )
                )
            }
            _uiState.update { it.copy(activePuzzle = nextPuzzle) }
        }
    }

    private fun completeStage(
        puzzle: ActivePuzzleState,
        inputs: List<List<String>>,
        locked: List<Set<Int>>,
        solvedRows: Set<Int>
    ) {
        val currentProgress = _uiState.value.progress
        val chapterId = puzzle.chapterId
        val stageId = puzzle.stage.stageId

        val prevCompleted = currentProgress.completedStagesByChapter[chapterId].orEmpty()
        val wasAlreadyCompletedStage = stageId in prevCompleted
        val updatedChapterStages = prevCompleted + stageId
        val updatedMap = currentProgress.completedStagesByChapter.toMutableMap()
        updatedMap[chapterId] = updatedChapterStages

        val chapterNowCompleted = updatedChapterStages.size >= PuzzleRepository.STAGES_PER_CHAPTER
        val newlyUnlockedBook = if (chapterNowCompleted && chapterId !in currentProgress.unlockedBooks) {
            repository.getChapterMeta(chapterId).artifactBook
        } else {
            null
        }

        val updatedBooks = if (chapterNowCompleted) {
            currentProgress.unlockedBooks + chapterId
        } else {
            currentProgress.unlockedBooks
        }

        val stageReward = if (wasAlreadyCompletedStage) 20 else 50
        val chapterBonus = if (newlyUnlockedBook != null) 150 else 0
        val totalEarned = stageReward + chapterBonus

        updateAndSaveProgress { p ->
            p.copy(
                coins = p.coins + totalEarned,
                completedStagesByChapter = updatedMap,
                unlockedBooks = updatedBooks,
                totalWordsSolved = p.totalWordsSolved + 1,
                totalStagesCompleted = if (wasAlreadyCompletedStage) p.totalStagesCompleted else p.totalStagesCompleted + 1,
                savedBoard = null
            )
        }

        val completedPuzzle = puzzle.copy(
            rowInputs = inputs,
            lockedIndices = locked,
            solvedRows = solvedRows,
            isStageCompleted = true,
            coinsEarnedOnWin = totalEarned,
            justUnlockedBook = newlyUnlockedBook,
            bannerMessage = "Etap tamamlandı! +$totalEarned Jeton"
        )
        _uiState.update { it.copy(activePuzzle = completedPuzzle) }
    }

    fun proceedToNextStageAfterWin() {
        val puzzle = _uiState.value.activePuzzle ?: return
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

    fun useHint() {
        val state = _uiState.value
        val puzzle = state.activePuzzle ?: return
        if (puzzle.isStageCompleted) return
        if (state.progress.coins < 100) {
            showToast("İpucu üçün ən azı 100 Jeton lazımdır.")
            return
        }
        revealOneLetterInActiveRow(costCoins = 100, banner = "İpucu ilə 1 hərf açıldı")
    }

    fun useRetry() {
        val state = _uiState.value
        val puzzle = state.activePuzzle ?: return
        if (puzzle.isStageCompleted) return
        if (state.progress.coins < 50) {
            showToast("Yenidən cəhd üçün 50 Jeton lazımdır.")
            return
        }

        val rowIdx = puzzle.activeRowIndex
        val locked = puzzle.lockedIndices[rowIdx]
        val updatedInputs = puzzle.rowInputs.mapIndexed { idx, row ->
            if (idx == rowIdx && idx !in puzzle.solvedRows) {
                row.mapIndexed { col, ch -> if (col in locked) ch else "" }
            } else {
                row
            }
        }
        val firstCell = findFirstEditableCell(updatedInputs[rowIdx], locked)

        updateAndSaveProgress { p ->
            p.copy(coins = p.coins - 50)
        }

        val updatedPuzzle = puzzle.copy(
            rowInputs = updatedInputs,
            activeCellIndex = firstCell,
            errorRowIndex = null,
            bannerMessage = "Sətir təmizləndi, yenidən cəhd edin"
        )
        _uiState.update { it.copy(activePuzzle = updatedPuzzle) }
        persistBoardSnapshot(updatedPuzzle)
        soundEffects.playBonusReveal(state.progress.soundEnabled)
    }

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
            AdRewardTarget.IN_GAME_HINT -> {
                revealOneLetterInActiveRow(
                    costCoins = 0,
                    banner = if (instantAdFree) "Reklamsız Dəstək: 1 hərf açıldı" else "Dəstək mükafatı: 1 hərf açıldı"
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

        val candidateIndices = (0 until puzzle.stage.letterCount).filter { it !in locked }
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

        // If the entire row is now filled and matches, mark it solved!
        if (currentRow.all { it.isNotEmpty() } && AzLocale.upper(currentRow.joinToString("")) == answer) {
            handleRowSolved(updatedPuzzle, updatedInputs, rowIdx)
        } else {
            val nextCursor = findFirstEditableCell(currentRow, updatedLocked[rowIdx])
            val withCursor = updatedPuzzle.copy(activeCellIndex = nextCursor)
            _uiState.update { it.copy(activePuzzle = withCursor) }
            persistBoardSnapshot(withCursor)
        }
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
        if (!puzzle.isStageCompleted) {
            persistBoardSnapshot(puzzle)
        }
    }

    private fun persistBoardSnapshot(puzzle: ActivePuzzleState) {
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
            delay(2400L)
            _uiState.update { it.copy(globalToast = null) }
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundEffects.release()
    }
}
