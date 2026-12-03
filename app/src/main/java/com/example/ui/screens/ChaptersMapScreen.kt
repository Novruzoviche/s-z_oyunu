package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ChapterMeta
import com.example.data.PlayerProgress
import com.example.data.PuzzleRepository
import com.example.ui.components.OrnateGoldCard
import com.example.ui.theme.BakuEmerald
import com.example.ui.theme.BakuGold
import com.example.ui.theme.BakuGoldLight
import com.example.ui.theme.BakuGoldSoft
import com.example.ui.theme.BakuIvory
import com.example.ui.theme.BakuMuted
import com.example.ui.theme.BakuNavyCard
import com.example.ui.theme.BakuNavyDeep
import com.example.ui.theme.BakuNavyElevated
import com.example.ui.theme.BakuNavyLocked

@Composable
fun ChaptersMapScreen(
    chapters: List<ChapterMeta>,
    progress: PlayerProgress,
    onPlayChapter: (Int) -> Unit,
    onPlayStage: (Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeChapterId = progress.activeChapterId
    val listState = rememberLazyListState()

    LaunchedEffect(activeChapterId) {
        val targetIndex = (activeChapterId - 1).coerceIn(0, (chapters.size - 1).coerceAtLeast(0))
        if (targetIndex > 1) {
            listState.scrollToItem((targetIndex - 1).coerceAtLeast(0))
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            itemsIndexed(
                items = chapters,
                key = { _, item -> item.chapterId }
            ) { index, chapter ->
                val isCompleted = progress.isChapterCompleted(chapter.chapterId)
                val isUnlocked = progress.isChapterUnlocked(chapter.chapterId)
                val isActive = isUnlocked && !isCompleted && chapter.chapterId == activeChapterId
                val completedCount = progress.completedStageCount(chapter.chapterId)
                val nextStage = progress.nextStageForChapter(chapter.chapterId)

                Column(modifier = Modifier.fillMaxWidth()) {
                    // Winding roadmap connector line from previous node
                    if (index > 0) {
                        RoadmapConnector(
                            isUnlocked = isUnlocked,
                            isLeftBias = index % 2 == 1
                        )
                    }

                    val startPad = when {
                        index % 2 == 0 -> 0.dp
                        else -> 22.dp
                    }
                    val endPad = when {
                        index % 2 == 1 -> 0.dp
                        else -> 22.dp
                    }

                    ChapterMapNode(
                        chapter = chapter,
                        isCompleted = isCompleted,
                        isActive = isActive,
                        isUnlocked = isUnlocked,
                        completedStages = completedCount,
                        nextStage = nextStage,
                        completedStageSet = progress.completedStagesByChapter[chapter.chapterId].orEmpty(),
                        onPlayChapter = { onPlayChapter(chapter.chapterId) },
                        onPlayStage = { st -> onPlayStage(chapter.chapterId, st) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = startPad, end = endPad)
                    )
                }
            }
        }
    }
}

@Composable
private fun RoadmapConnector(
    isUnlocked: Boolean,
    isLeftBias: Boolean
) {
    val lineColor = if (isUnlocked) BakuGold.copy(alpha = 0.7f) else BakuGoldSoft.copy(alpha = 0.25f)
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(24.dp)
    ) {
        val startX = if (isLeftBias) size.width * 0.42f else size.width * 0.58f
        val endX = if (isLeftBias) size.width * 0.58f else size.width * 0.42f
        drawLine(
            color = lineColor,
            start = Offset(startX, 0f),
            end = Offset(endX, size.height),
            strokeWidth = 2.5.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
        )
    }
}

@Composable
private fun ChapterMapNode(
    chapter: ChapterMeta,
    isCompleted: Boolean,
    isActive: Boolean,
    isUnlocked: Boolean,
    completedStages: Int,
    nextStage: Int,
    completedStageSet: Set<Int>,
    onPlayChapter: () -> Unit,
    onPlayStage: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = when {
        isActive -> BakuNavyElevated.copy(alpha = 0.95f)
        isCompleted -> BakuNavyCard.copy(alpha = 0.92f)
        else -> BakuNavyLocked.copy(alpha = 0.78f)
    }

    OrnateGoldCard(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(enabled = isUnlocked) { onPlayChapter() }
            .testTag("chapter_card_${chapter.chapterId}"),
        isHighlighted = isActive,
        backgroundColor = bgColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    // Chapter number medallion
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                brush = if (isUnlocked) {
                                    Brush.linearGradient(listOf(BakuGold, BakuGoldSoft))
                                } else {
                                    Brush.linearGradient(listOf(BakuNavyCard, BakuNavyDeep))
                                }
                            )
                            .border(
                                1.dp,
                                if (isUnlocked) BakuGoldLight else BakuGoldSoft.copy(alpha = 0.3f),
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isUnlocked) {
                            Text(
                                text = "${chapter.chapterId}",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = BakuNavyDeep,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "Bağlı",
                                tint = BakuMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = chapter.title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = if (isUnlocked) BakuIvory else BakuMuted,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = chapter.theme,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = if (isUnlocked) BakuMuted else BakuMuted.copy(alpha = 0.65f),
                                fontSize = 12.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Right status badge or Play button
                when {
                    isCompleted -> {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = BakuGold.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, BakuGold)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = BakuGoldLight,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "5/5",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = BakuGoldLight,
                                        fontSize = 12.sp
                                    )
                                )
                            }
                        }
                    }
                    isActive -> {
                        Button(
                            onClick = onPlayChapter,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BakuGold,
                                contentColor = BakuNavyDeep
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("play_active_chapter_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Oyna",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                    else -> {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Qıfıllı",
                            tint = BakuMuted.copy(alpha = 0.6f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Stage progress row for unlocked/active/completed chapters
            if (isUnlocked) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isCompleted) {
                            "Tamamlandı • 5/5 Ulduz"
                        } else {
                            "Etap $nextStage/${PuzzleRepository.STAGES_PER_CHAPTER}"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (isCompleted) BakuEmerald else BakuGoldLight,
                            fontWeight = FontWeight.SemiBold
                        )
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (st in 1..PuzzleRepository.STAGES_PER_CHAPTER) {
                            val stageDone = st in completedStageSet
                            val isCurrent = isActive && st == nextStage
                            val chipBg = when {
                                stageDone -> BakuGold.copy(alpha = 0.25f)
                                isCurrent -> BakuGold
                                else -> BakuNavyDeep.copy(alpha = 0.8f)
                            }
                            val chipText = when {
                                isCurrent -> BakuNavyDeep
                                stageDone -> BakuGoldLight
                                else -> BakuMuted
                            }
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(chipBg)
                                    .border(
                                        1.dp,
                                        if (stageDone || isCurrent) BakuGold else BakuGoldSoft.copy(alpha = 0.35f),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable { onPlayStage(st) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (stageDone && !isCurrent) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Etap $st tamamlanıb",
                                        tint = BakuGoldLight,
                                        modifier = Modifier.size(16.dp)
                                    )
                                } else {
                                    Text(
                                        text = "$st",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = chipText,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
