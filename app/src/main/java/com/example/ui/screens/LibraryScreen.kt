package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ChapterMeta
import com.example.data.PlayerProgress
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
fun LibraryScreen(
    chapters: List<ChapterMeta>,
    progress: PlayerProgress,
    onBookClick: (ChapterMeta) -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "gold_shimmer")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(BakuNavyCard.copy(alpha = 0.88f))
                .border(1.dp, BakuGoldSoft.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.AutoStories,
                    contentDescription = null,
                    tint = BakuGoldLight,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Artefakt Kitabxanası",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = BakuIvory,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "Bölümləri tamamlayaraq tarixi kitabları açın",
                        style = MaterialTheme.typography.labelSmall.copy(color = BakuMuted)
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = BakuGold.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, BakuGold)
            ) {
                Text(
                    text = "${progress.unlockedBooks.size}/50",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = BakuGoldLight,
                        fontSize = 12.sp
                    ),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 148.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(
                items = chapters,
                key = { it.chapterId }
            ) { meta ->
                val isUnlocked = meta.chapterId in progress.unlockedBooks
                ArtifactBookShelfCard(
                    meta = meta,
                    isUnlocked = isUnlocked,
                    glowAlpha = glowAlpha,
                    onClick = { onBookClick(meta) }
                )
            }
        }
    }
}

@Composable
private fun ArtifactBookShelfCard(
    meta: ChapterMeta,
    isUnlocked: Boolean,
    glowAlpha: Float,
    onClick: () -> Unit
) {
    val borderColor = if (isUnlocked) {
        BakuGoldLight.copy(alpha = glowAlpha)
    } else {
        BakuGoldSoft.copy(alpha = 0.25f)
    }
    val cardBrush = if (isUnlocked) {
        Brush.verticalGradient(
            listOf(
                BakuNavyElevated.copy(alpha = 0.96f),
                BakuNavyCard.copy(alpha = 0.96f)
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                BakuNavyLocked.copy(alpha = 0.85f),
                BakuNavyDeep.copy(alpha = 0.90f)
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(152.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(cardBrush)
            .border(if (isUnlocked) 1.5.dp else 1.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(12.dp)
            .testTag("book_card_${meta.chapterId}")
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Bölüm ${meta.chapterId}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = if (isUnlocked) BakuGoldLight else BakuMuted.copy(alpha = 0.65f),
                        fontWeight = FontWeight.Bold
                    )
                )

                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(
                            if (isUnlocked) BakuGold.copy(alpha = 0.2f) else BakuNavyCard.copy(alpha = 0.6f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isUnlocked) Icons.Rounded.MenuBook else Icons.Rounded.Lock,
                        contentDescription = if (isUnlocked) "Açıq kitab" else "Bağlı kitab",
                        tint = if (isUnlocked) BakuGoldLight else BakuMuted.copy(alpha = 0.6f),
                        modifier = Modifier.size(17.dp)
                    )
                }
            }

            Column {
                Text(
                    text = meta.artifactBook.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = if (isUnlocked) BakuIvory else BakuMuted,
                        fontSize = 14.sp,
                        lineHeight = 18.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isUnlocked) meta.artifactBook.subtitle else "Bölüm ${meta.chapterId} tamamlandıqda açılır",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = if (isUnlocked) BakuGoldLight.copy(alpha = 0.85f) else BakuMuted.copy(alpha = 0.6f),
                        fontSize = 11.sp
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
