package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FilterAlt
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.AzLocale
import com.example.data.PuzzleMode
import com.example.data.StageDifficulty
import com.example.firebase.RaceRoomDoc
import com.example.ui.components.OrnateGoldCard
import com.example.ui.theme.BakuCrimson
import com.example.ui.theme.BakuCrimsonSoft
import com.example.ui.theme.BakuEmerald
import com.example.ui.theme.BakuEmeraldSoft
import com.example.ui.theme.BakuGold
import com.example.ui.theme.BakuGoldLight
import com.example.ui.theme.BakuGoldSoft
import com.example.ui.theme.BakuIvory
import com.example.ui.theme.BakuKeyText
import com.example.ui.theme.BakuMuted
import com.example.ui.theme.BakuNavyCard
import com.example.ui.theme.BakuNavyDeep
import com.example.ui.theme.BakuNavyElevated
import com.example.ui.theme.BakuNavyKeyBright
import com.example.ui.theme.BakuNavySurface
import com.example.ui.theme.SeasonalCyan
import com.example.viewmodel.ActivePuzzleState
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun PuzzleGameScreen(
    puzzle: ActivePuzzleState,
    activeRaceRoom: RaceRoomDoc?,
    currentUserId: String,
    onBack: () -> Unit,
    onSelectRow: (Int) -> Unit,
    onSelectCell: (Int, Int) -> Unit,
    onKeyPress: (String) -> Unit,
    onBackspace: () -> Unit,
    onOneLetterHelper: () -> Unit,
    onAllRowsHelper: () -> Unit,
    onFilterKeyboardHelper: () -> Unit,
    onRevealWordHelper: () -> Unit,
    onNextStage: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val totalQuestions = puzzle.stage.questions.size
    val solvedCount = puzzle.solvedRows.size
    val progressFraction = if (totalQuestions > 0) solvedCount.toFloat() / totalQuestions else 0f
    val activeQuestion = puzzle.stage.questions.getOrNull(puzzle.activeRowIndex)
    val allowedKeyboardLetters: Set<Char>? = if (
        activeQuestion != null && puzzle.activeRowIndex in puzzle.filteredKeyboardRows
    ) {
        AzLocale.upper(activeQuestion.answer).toSet()
    } else {
        null
    }
    val boardListState = rememberLazyListState()

    LaunchedEffect(puzzle.activeRowIndex) {
        if (puzzle.activeRowIndex in puzzle.stage.questions.indices) {
            boardListState.animateScrollToItem(puzzle.activeRowIndex)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top In-Game Progress Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .padding(horizontal = 12.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(BakuNavySurface.copy(alpha = 0.85f))
                    .border(1.dp, BakuGoldSoft.copy(alpha = 0.45f), CircleShape)
                    .testTag("puzzle_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = BakuGoldLight,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val headerTitle = when (puzzle.mode) {
                        PuzzleMode.CHAPTER -> "Bölüm ${puzzle.chapterId} • Etap ${puzzle.stage.stageId}/5"
                        else -> puzzle.chapterTitle
                    }
                    Text(
                        text = headerTitle,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = BakuIvory,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (puzzle.isTimerActive) {
                            val mins = puzzle.elapsedSeconds / 60
                            val secs = puzzle.elapsedSeconds % 60
                            val formattedTime = String.format(Locale.US, "%02d:%02d", mins, secs)
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = SeasonalCyan.copy(alpha = 0.18f),
                                border = BorderStroke(1.dp, SeasonalCyan.copy(alpha = 0.7f)),
                                modifier = Modifier.testTag("puzzle_timer_pill")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Timer,
                                        contentDescription = null,
                                        tint = SeasonalCyan,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = formattedTime,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = BakuIvory,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.sp
                                        )
                                    )
                                }
                            }
                        }

                        val diffColor = if (puzzle.stage.difficulty == StageDifficulty.EASY) BakuEmerald else BakuGoldLight
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = diffColor.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, diffColor.copy(alpha = 0.7f))
                        ) {
                            Text(
                                text = "$solvedCount/$totalQuestions",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = diffColor,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                ),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(5.dp))

                LinearProgressIndicator(
                    progress = { progressFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50)),
                    color = BakuGoldLight,
                    trackColor = BakuNavyCard,
                    strokeCap = StrokeCap.Round
                )
            }
        }

        // Live Opponent Strip during Friend Race
        if (puzzle.mode == PuzzleMode.RACE && activeRaceRoom != null) {
            val isHost = activeRaceRoom.hostUid == currentUserId
            val opponentName = if (isHost) (activeRaceRoom.guestName ?: "Rəqib") else activeRaceRoom.hostName
            val opponentSolved = if (isHost) activeRaceRoom.guestSolved else activeRaceRoom.hostSolved
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = BakuNavyCard.copy(alpha = 0.9f),
                border = BorderStroke(1.dp, BakuGoldSoft.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .padding(horizontal = 12.dp, vertical = 2.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Rəqib: $opponentName",
                        style = MaterialTheme.typography.labelSmall.copy(color = BakuMuted)
                    )
                    Text(
                        text = "$opponentSolved / ${activeRaceRoom.questionCount} tapıldı",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = BakuGoldLight,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }

        // Stacked Word Rows Board (supports variable row lengths + vertical scroll)
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .padding(horizontal = 12.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            val maxColCount = (puzzle.rowInputs.maxOfOrNull { it.size } ?: puzzle.stage.letterCount).coerceAtLeast(5)
            val rowSpacing = 6.dp
            val cellSpacing = 4.dp

            val maxTileByWidth = (maxWidth - 20.dp - cellSpacing * (maxColCount - 1)) / maxColCount
            val tileSize: Dp = minOf(maxTileByWidth, 46.dp).coerceAtLeast(32.dp)

            LazyColumn(
                state = boardListState,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("word_board_scroll_list"),
                contentPadding = PaddingValues(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(rowSpacing, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                itemsIndexed(
                    items = puzzle.stage.questions,
                    key = { idx, item -> "${puzzle.chapterId}_${puzzle.stage.stageId}_${item.id}_$idx" }
                ) { rowIdx, _ ->
                    val isRowActive = rowIdx == puzzle.activeRowIndex
                    val isRowSolved = rowIdx in puzzle.solvedRows
                    val isRowError = puzzle.errorRowIndex == rowIdx

                    WordBoardRow(
                        rowNumber = rowIdx + 1,
                        letters = puzzle.rowInputs.getOrElse(rowIdx) { emptyList() },
                        lockedCols = puzzle.lockedIndices.getOrElse(rowIdx) { emptySet() },
                        bonusCols = puzzle.bonusRevealCells.filter { it.first == rowIdx }.map { it.second }.toSet(),
                        isActiveRow = isRowActive,
                        isSolved = isRowSolved,
                        isError = isRowError,
                        activeColIndex = if (isRowActive && !isRowSolved) puzzle.activeCellIndex else -1,
                        tileSize = tileSize,
                        cellSpacing = cellSpacing,
                        onRowClick = { onSelectRow(rowIdx) },
                        onCellClick = { colIdx -> onSelectCell(rowIdx, colIdx) }
                    )
                }
            }
        }

        // Transient status feedback pill
        AnimatedVisibility(
            visible = puzzle.bannerMessage != null,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(180))
        ) {
            val msg = puzzle.bannerMessage.orEmpty()
            val isErr = msg.contains("Yanlış", ignoreCase = true)
            Surface(
                shape = RoundedCornerShape(50),
                color = if (isErr) BakuCrimsonSoft else BakuGold.copy(alpha = 0.2f),
                border = BorderStroke(1.dp, if (isErr) BakuCrimson else BakuGoldLight),
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 2.dp)
            ) {
                Text(
                    text = msg,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = if (isErr) BakuIvory else BakuGoldLight,
                        fontWeight = FontWeight.SemiBold
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
        }

        // Short Educational Word Insight Banner (shown after solving a word)
        AnimatedVisibility(
            visible = puzzle.lastSolvedWord != null && puzzle.lastSolvedWordInfo != null && !puzzle.isStageCompleted,
            enter = fadeIn(tween(220)),
            exit = fadeOut(tween(180))
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = BakuEmeraldSoft,
                border = BorderStroke(1.dp, BakuEmerald.copy(alpha = 0.65f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .padding(horizontal = 12.dp, vertical = 2.dp)
                    .testTag("word_info_banner")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = BakuEmerald,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${puzzle.lastSolvedWord}: ${puzzle.lastSolvedWordInfo}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = BakuIvory,
                            fontSize = 11.sp,
                            lineHeight = 14.sp
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Active Question Panel below board
        if (activeQuestion != null) {
            OrnateGoldCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .padding(horizontal = 12.dp, vertical = 3.dp)
                    .testTag("active_question_panel"),
                isHighlighted = true,
                backgroundColor = BakuNavyElevated.copy(alpha = 0.94f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Sual • ${activeQuestion.answer.length} hərf",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = BakuGoldLight,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = BakuGold.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, BakuGoldSoft.copy(alpha = 0.7f))
                        ) {
                            Text(
                                text = activeQuestion.type.displayLabel,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = BakuGoldLight,
                                    fontSize = 10.sp
                                ),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = activeQuestion.question,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            color = BakuIvory,
                            fontSize = 14.sp,
                            lineHeight = 19.sp
                        ),
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (!activeQuestion.helperHint.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Şərt: ${activeQuestion.helperHint}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = SeasonalCyan,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // 4 Helper Buttons: 1 Hərf (50), Hər Sətir (150), Süzgəc (200), Sözü Aç (300)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .padding(horizontal = 10.dp, vertical = 3.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            HelperCostButton(
                label = stringResource(R.string.btn_helper_one_letter),
                cost = 50,
                icon = Icons.Rounded.Lightbulb,
                accentColor = BakuGoldLight,
                onClick = onOneLetterHelper,
                testTag = "btn_helper_one_letter",
                modifier = Modifier.weight(1f)
            )
            HelperCostButton(
                label = stringResource(R.string.btn_helper_all_rows),
                cost = 150,
                icon = Icons.Rounded.AutoAwesome,
                accentColor = BakuEmerald,
                onClick = onAllRowsHelper,
                testTag = "btn_helper_all_rows",
                modifier = Modifier.weight(1f)
            )
            HelperCostButton(
                label = stringResource(R.string.btn_helper_filter_keys),
                cost = 200,
                icon = Icons.Rounded.FilterAlt,
                accentColor = BakuGold,
                onClick = onFilterKeyboardHelper,
                testTag = "btn_helper_filter_keys",
                modifier = Modifier.weight(1f)
            )
            HelperCostButton(
                label = stringResource(R.string.btn_helper_reveal_word),
                cost = 300,
                icon = Icons.Rounded.Spellcheck,
                accentColor = BakuIvory,
                onClick = onRevealWordHelper,
                testTag = "btn_helper_reveal_word",
                modifier = Modifier.weight(1f)
            )
        }

        // Enlarged 32-Letter Azerbaijani Keyboard
        AzerbaijaniKeyboard(
            allowedLetters = allowedKeyboardLetters,
            onKeyPress = onKeyPress,
            onBackspace = onBackspace,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .padding(horizontal = 4.dp, vertical = 4.dp)
        )
    }

    if (puzzle.isStageCompleted) {
        StageCompletedDialog(
            puzzle = puzzle,
            activeRaceRoom = activeRaceRoom,
            currentUserId = currentUserId,
            onNextStage = onNextStage,
            onBackToMap = onBack
        )
    }
}

@Composable
private fun WordBoardRow(
    rowNumber: Int,
    letters: List<String>,
    lockedCols: Set<Int>,
    bonusCols: Set<Int>,
    isActiveRow: Boolean,
    isSolved: Boolean,
    isError: Boolean,
    activeColIndex: Int,
    tileSize: Dp,
    cellSpacing: Dp,
    onRowClick: () -> Unit,
    onCellClick: (Int) -> Unit
) {
    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(isError) {
        if (isError) {
            val pattern = listOf(-12f, 12f, -9f, 9f, -5f, 5f, 0f)
            for (target in pattern) {
                shakeOffset.animateTo(target, animationSpec = tween(42))
            }
        } else {
            shakeOffset.snapTo(0f)
        }
    }

    val rowBg = when {
        isSolved -> BakuEmeraldSoft
        isActiveRow -> BakuGold.copy(alpha = 0.14f)
        else -> BakuNavyDeep.copy(alpha = 0.45f)
    }
    val rowBorder = when {
        isError -> BakuCrimson
        isSolved -> BakuEmerald.copy(alpha = 0.75f)
        isActiveRow -> BakuGoldLight
        else -> BakuGoldSoft.copy(alpha = 0.25f)
    }

    Row(
        modifier = Modifier
            .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
            .clip(RoundedCornerShape(12.dp))
            .background(rowBg)
            .border(if (isActiveRow || isError) 1.5.dp else 1.dp, rowBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onRowClick)
            .padding(horizontal = 6.dp, vertical = 4.dp)
            .testTag("board_row_$rowNumber"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(cellSpacing)
    ) {
        letters.forEachIndexed { colIdx, ch ->
            val isLocked = colIdx in lockedCols
            val isBonusNew = colIdx in bonusCols
            val isCursor = colIdx == activeColIndex

            val popScale by animateFloatAsState(
                targetValue = if (isBonusNew) 1.12f else 1.0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                ),
                label = "bonus_pop"
            )

            val cellBg = when {
                isSolved -> BakuEmerald.copy(alpha = 0.25f)
                isBonusNew -> BakuGold.copy(alpha = 0.42f)
                isLocked -> BakuGold.copy(alpha = 0.20f)
                isCursor -> BakuNavyElevated
                else -> BakuNavyCard.copy(alpha = 0.92f)
            }

            val cellBorder = when {
                isError -> BakuCrimson
                isSolved -> BakuEmerald
                isCursor -> BakuGoldLight
                isBonusNew || isLocked -> BakuGold
                isActiveRow -> BakuGoldSoft.copy(alpha = 0.7f)
                else -> BakuGoldSoft.copy(alpha = 0.3f)
            }

            val fontSizeSp = when {
                tileSize <= 32.dp -> 14.sp
                tileSize <= 38.dp -> 16.sp
                else -> 18.sp
            }

            Box(
                modifier = Modifier
                    .size(tileSize)
                    .scale(popScale)
                    .clip(RoundedCornerShape(8.dp))
                    .background(cellBg)
                    .border(
                        width = if (isCursor || isBonusNew) 1.8.dp else 1.dp,
                        color = cellBorder,
                        shape = RoundedCornerShape(8.dp)
                    )
                    .clickable { onCellClick(colIdx) }
                    .testTag("cell_${rowNumber}_${colIdx + 1}"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = ch,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = if (isLocked && !isSolved) BakuGoldLight else BakuIvory,
                        fontSize = fontSizeSp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1
                )

                if (isCursor && ch.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 4.dp)
                            .width(tileSize * 0.45f)
                            .height(2.dp)
                            .background(BakuGoldLight, RoundedCornerShape(50))
                    )
                }
            }
        }
    }
}

@Composable
private fun HelperCostButton(
    label: String,
    cost: Int,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(50.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(12.dp),
        color = BakuNavyCard.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.55f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = BakuIvory,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.MonetizationOn,
                    contentDescription = null,
                    tint = BakuGoldLight,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                    text = "$cost",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = BakuGoldLight,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    ),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun AzerbaijaniKeyboard(
    allowedLetters: Set<Char>?,
    onKeyPress: (String) -> Unit,
    onBackspace: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(BakuNavyDeep.copy(alpha = 0.88f))
            .border(1.2.dp, BakuGoldSoft.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
            .padding(horizontal = 4.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            AzLocale.KEYBOARD_ROW_1.forEach { letter ->
                val visible = allowedLetters == null || letter[0] in allowedLetters
                KeyboardLetterKey(
                    letter = letter,
                    isVisible = visible,
                    onClick = { onKeyPress(letter) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            AzLocale.KEYBOARD_ROW_2.forEach { letter ->
                val visible = allowedLetters == null || letter[0] in allowedLetters
                KeyboardLetterKey(
                    letter = letter,
                    isVisible = visible,
                    onClick = { onKeyPress(letter) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            AzLocale.KEYBOARD_ROW_3.forEach { letter ->
                val visible = allowedLetters == null || letter[0] in allowedLetters
                KeyboardLetterKey(
                    letter = letter,
                    isVisible = visible,
                    onClick = { onKeyPress(letter) },
                    modifier = Modifier.weight(1f)
                )
            }

            Surface(
                modifier = Modifier
                    .weight(1.45f)
                    .height(60.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onBackspace)
                    .testTag("key_backspace"),
                shape = RoundedCornerShape(10.dp),
                color = BakuGold.copy(alpha = 0.30f),
                border = BorderStroke(1.2.dp, BakuGoldLight)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Backspace,
                        contentDescription = stringResource(R.string.cd_backspace),
                        tint = BakuKeyText,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun KeyboardLetterKey(
    letter: String,
    isVisible: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!isVisible) {
        Spacer(
            modifier = modifier
                .height(60.dp)
                .testTag("key_hidden_$letter")
        )
        return
    }

    Surface(
        modifier = modifier
            .height(60.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag("key_$letter"),
        shape = RoundedCornerShape(10.dp),
        color = BakuNavyKeyBright.copy(alpha = 0.92f),
        border = BorderStroke(1.2.dp, BakuGoldLight.copy(alpha = 0.72f)),
        shadowElevation = 3.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = letter,
                style = MaterialTheme.typography.titleMedium.copy(
                    color = BakuKeyText,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    shadow = androidx.compose.ui.graphics.Shadow(
                        color = BakuGoldLight.copy(alpha = 0.45f),
                        blurRadius = 6f
                    )
                ),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun StageCompletedDialog(
    puzzle: ActivePuzzleState,
    activeRaceRoom: RaceRoomDoc?,
    currentUserId: String,
    onNextStage: () -> Unit,
    onBackToMap: () -> Unit
) {
    val isRaceWinner = puzzle.mode == PuzzleMode.RACE &&
        activeRaceRoom?.winnerUid == currentUserId

    Dialog(onDismissRequest = {}) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = BakuNavyElevated,
            border = BorderStroke(2.dp, BakuGoldLight),
            shadowElevation = 18.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(BakuGoldLight, BakuGold))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = BakuNavyDeep,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = when {
                        puzzle.mode == PuzzleMode.RACE && isRaceWinner -> "Yarışın Qalibi Oldunuz!"
                        puzzle.mode == PuzzleMode.RACE -> "Yarış Tamamlandı!"
                        puzzle.justUnlockedBook != null -> "Bölüm Tamamlandı!"
                        else -> "Etap Tamamlandı!"
                    },
                    style = MaterialTheme.typography.headlineMedium.copy(
                        color = BakuGoldLight,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    ),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                val bonusLabel = if (puzzle.speedBonusCoins > 0) " (Sürət bonusu +${puzzle.speedBonusCoins})" else ""
                Text(
                    text = "${puzzle.chapterTitle} • +${puzzle.coinsEarnedOnWin} Jeton$bonusLabel",
                    style = MaterialTheme.typography.bodyMedium.copy(color = BakuIvory),
                    textAlign = TextAlign.Center
                )

                if (puzzle.lastSolvedWord != null && puzzle.lastSolvedWordInfo != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = BakuEmeraldSoft,
                        border = BorderStroke(1.dp, BakuEmerald.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = "${puzzle.lastSolvedWord}: ${puzzle.lastSolvedWordInfo}",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = BakuIvory,
                                fontSize = 12.sp
                            ),
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                if (puzzle.justUnlockedBook != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = BakuGold.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, BakuGoldLight)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoStories,
                                contentDescription = null,
                                tint = BakuGoldLight,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Tam Artefakt Kitabı Açıldı!",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = BakuGoldLight,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = puzzle.justUnlockedBook.title,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = BakuIvory,
                                        fontSize = 14.sp
                                    )
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (puzzle.mode == PuzzleMode.CHAPTER) {
                    Button(
                        onClick = onNextStage,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BakuGold,
                            contentColor = BakuNavyDeep
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(vertical = 12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("next_stage_button")
                    ) {
                        Text(
                            text = if (puzzle.stage.stageId < 5) "Növbəti Etap" else "Növbəti Bölüm",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                OutlinedButton(
                    onClick = onBackToMap,
                    border = BorderStroke(1.dp, BakuGoldSoft),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "Geri Qayıt", color = BakuIvory)
                }
            }
        }
    }
}
