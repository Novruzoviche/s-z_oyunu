package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AzerbaijanMapRegion
import com.example.data.AzerbaijanRegions
import com.example.data.ChapterMeta
import com.example.data.PlayerProgress
import com.example.data.PuzzleRepository
import com.example.data.SeasonalEvent
import com.example.data.WeeklyLetterChallenge
import com.example.data.WordInsightsBank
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
import com.example.ui.theme.MapCaspianWater
import com.example.ui.theme.MapRegionActive
import com.example.ui.theme.MapRegionDone
import com.example.ui.theme.MapRegionLocked
import com.example.ui.theme.SeasonalCyan
import com.example.ui.theme.StreakFlame

@Composable
fun ChaptersMapScreen(
    chapters: List<ChapterMeta>,
    progress: PlayerProgress,
    weeklyChallenge: WeeklyLetterChallenge,
    seasonalEvents: List<SeasonalEvent>,
    onClaimDailyReward: () -> Unit,
    onOpenDailyWord: () -> Unit,
    onStartWeeklyChallenge: () -> Unit,
    onStartSeasonalEvent: (SeasonalEvent) -> Unit,
    onToggleTimedMode: (Boolean) -> Unit,
    onPlayChapter: (Int) -> Unit,
    onPlayStage: (Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeChapterId = progress.activeChapterId
    val listState = rememberLazyListState()
    var showAzerbaijanMap by remember { mutableStateOf(false) }
    var selectedRegion by remember { mutableStateOf(AzerbaijanRegions.regionForChapter(activeChapterId)) }

    LaunchedEffect(activeChapterId) {
        selectedRegion = AzerbaijanRegions.regionForChapter(activeChapterId)
    }

    val todayKey = WordInsightsBank.getTodayDateKey()
    val dailyRewardAvailable = progress.lastDailyRewardDate != todayKey
    val dailyWordDone = progress.dailyWordDate == todayKey && progress.dailyWordSolved
    val weeklyDone = progress.completedWeeklyKey == weeklyChallenge.weekKey

    val visibleChapters = if (showAzerbaijanMap) {
        chapters.filter { it.chapterId in selectedRegion.chapterRange }
    } else {
        chapters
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
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 1. Daily Login / Streak Card
            item {
                OrnateGoldCard(
                    isHighlighted = dailyRewardAvailable,
                    backgroundColor = BakuNavyElevated.copy(alpha = 0.94f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(StreakFlame.copy(alpha = 0.22f))
                                    .border(1.dp, StreakFlame, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = StreakFlame,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Seriya: ${progress.currentStreak} gün • Gündəlik Giriş",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = BakuIvory,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = if (dailyRewardAvailable) "Bugünkü bonusu indi götürün!" else "Bugünkü giriş mükafatı alındı",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (dailyRewardAvailable) BakuGoldLight else BakuEmerald
                                    )
                                )
                            }
                        }

                        Button(
                            onClick = onClaimDailyReward,
                            enabled = dailyRewardAvailable,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BakuGold,
                                contentColor = BakuNavyDeep
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("daily_reward_button")
                        ) {
                            Text(
                                text = if (dailyRewardAvailable) "Al" else "Alınıb",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            )
                        }
                    }
                }
            }

            // 2. Daily Word + Weekly Special Letter + Optional Timer Cards
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SpecialModeTile(
                        title = "Gündəlik Söz",
                        subtitle = if (dailyWordDone) "Həll edildi (+100)" else "5 hərfli Wordle",
                        accent = if (dailyWordDone) BakuEmerald else BakuGoldLight,
                        icon = Icons.Rounded.CalendarToday,
                        onClick = onOpenDailyWord,
                        testTag = "open_daily_word_card",
                        modifier = Modifier.weight(1f)
                    )
                    SpecialModeTile(
                        title = "Həftənin Hərfi: '${weeklyChallenge.targetLetter}'",
                        subtitle = if (weeklyDone) "Tamamlandı" else "Xüsusi çağırış (+${weeklyChallenge.rewardCoins})",
                        accent = if (weeklyDone) BakuEmerald else SeasonalCyan,
                        icon = Icons.Rounded.AutoAwesome,
                        onClick = onStartWeeklyChallenge,
                        testTag = "open_weekly_letter_card",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 3. Seasonal Festivals Carousel (Novruz, 28 May, Qarabağ Zəfəri, Yeni il)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Mövsümi Fəsillər",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = BakuGoldLight,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(seasonalEvents, key = { it.id }) { ev ->
                            val isCompleted = ev.id in progress.completedSeasonalIds
                            SeasonalEventCard(
                                event = ev,
                                isCompleted = isCompleted,
                                onClick = { onStartSeasonalEvent(ev) }
                            )
                        }
                    }
                }
            }

            // 4. Zaman Rejimi Quick Toggle + View Mode Toggle (Yol Xəritəsi vs Azərbaycan Xəritəsi)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = BakuNavyCard.copy(alpha = 0.9f),
                        border = BorderStroke(1.dp, BakuGoldSoft.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Timer,
                                contentDescription = null,
                                tint = if (progress.timedModeEnabled) SeasonalCyan else BakuMuted,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Zaman rejimi",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = BakuIvory,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Switch(
                                checked = progress.timedModeEnabled,
                                onCheckedChange = onToggleTimedMode,
                                modifier = Modifier.testTag("map_timed_mode_switch"),
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = BakuNavyDeep,
                                    checkedTrackColor = SeasonalCyan,
                                    uncheckedThumbColor = BakuMuted,
                                    uncheckedTrackColor = BakuNavyDeep
                                )
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        MapTogglePill(
                            label = "Yol",
                            icon = Icons.Rounded.Route,
                            selected = !showAzerbaijanMap,
                            onClick = { showAzerbaijanMap = false },
                            testTag = "toggle_roadmap_view"
                        )
                        MapTogglePill(
                            label = "Xəritə",
                            icon = Icons.Rounded.Map,
                            selected = showAzerbaijanMap,
                            onClick = { showAzerbaijanMap = true },
                            testTag = "toggle_azerbaijan_map_view"
                        )
                    }
                }
            }

            // 5. Interactive Azerbaijan Map Canvas (when "Xəritə" view active)
            if (showAzerbaijanMap) {
                item {
                    AzerbaijanInteractiveMapCard(
                        progress = progress,
                        selectedRegion = selectedRegion,
                        onSelectRegion = { selectedRegion = it }
                    )
                }
            }

            // 6. Chapter Nodes (full 1..50 roadmap OR filtered by clicked region)
            itemsIndexed(
                items = visibleChapters,
                key = { _, item -> item.chapterId }
            ) { index, chapter ->
                val isCompleted = progress.isChapterCompleted(chapter.chapterId)
                val isUnlocked = progress.isChapterUnlocked(chapter.chapterId)
                val isActive = isUnlocked && !isCompleted && chapter.chapterId == activeChapterId
                val completedCount = progress.completedStageCount(chapter.chapterId)
                val nextStage = progress.nextStageForChapter(chapter.chapterId)

                Column(modifier = Modifier.fillMaxWidth()) {
                    if (index > 0 && !showAzerbaijanMap) {
                        RoadmapConnector(
                            isUnlocked = isUnlocked,
                            isLeftBias = index % 2 == 1
                        )
                    }

                    val startPad = if (!showAzerbaijanMap && index % 2 == 1) 18.dp else 0.dp
                    val endPad = if (!showAzerbaijanMap && index % 2 == 0) 18.dp else 0.dp

                    ChapterMapNode(
                        chapter = chapter,
                        regionName = AzerbaijanRegions.regionForChapter(chapter.chapterId).name,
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
private fun SpecialModeTile(
    title: String,
    subtitle: String,
    accent: androidx.compose.ui.graphics.Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    OrnateGoldCard(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        isHighlighted = true,
        backgroundColor = BakuNavyCard.copy(alpha = 0.94f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    color = BakuIvory,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = accent,
                    fontSize = 11.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SeasonalEventCard(
    event: SeasonalEvent,
    isCompleted: Boolean,
    onClick: () -> Unit
) {
    val borderColor = when {
        isCompleted -> BakuEmerald
        event.isActiveNow -> BakuGoldLight
        else -> BakuGoldSoft.copy(alpha = 0.55f)
    }
    Surface(
        modifier = Modifier
            .width(196.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("seasonal_card_${event.id}"),
        shape = RoundedCornerShape(14.dp),
        color = BakuNavyCard.copy(alpha = 0.92f),
        border = BorderStroke(if (event.isActiveNow) 1.5.dp else 1.dp, borderColor)
    ) {
        Column(modifier = Modifier.padding(11.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Celebration,
                    contentDescription = null,
                    tint = if (event.isActiveNow) BakuGoldLight else SeasonalCyan,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (isCompleted) "Bitdi" else if (event.isActiveNow) "Aktiv!" else event.dateWindowLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = if (isCompleted) BakuEmerald else BakuGoldLight,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    )
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = event.title,
                style = MaterialTheme.typography.titleMedium.copy(
                    color = BakuIvory,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "+${event.rewardCoins} Jeton",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = BakuMuted,
                    fontSize = 11.sp
                )
            )
        }
    }
}

@Composable
private fun MapTogglePill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) BakuGold else BakuNavyCard.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, if (selected) BakuGoldLight else BakuGoldSoft.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) BakuNavyDeep else BakuIvory,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = if (selected) BakuNavyDeep else BakuIvory,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}

@Composable
private fun AzerbaijanInteractiveMapCard(
    progress: PlayerProgress,
    selectedRegion: AzerbaijanMapRegion,
    onSelectRegion: (AzerbaijanMapRegion) -> Unit
) {
    OrnateGoldCard(
        isHighlighted = true,
        backgroundColor = BakuNavyElevated.copy(alpha = 0.96f),
        modifier = Modifier.testTag("azerbaijan_interactive_map")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "Azərbaycan Söz Xəritəsi",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = BakuGoldLight,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = "Bölgələri tamamladıqca xəritə rənglənir • Bölgəyə toxunun",
                style = MaterialTheme.typography.labelSmall.copy(color = BakuMuted)
            )
            Spacer(modifier = Modifier.height(10.dp))

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(225.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MapCaspianWater)
                    .border(1.dp, BakuGoldSoft.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
            ) {
                val mapW = maxWidth
                val mapH = maxHeight

                // Stylized map contour + connecting cultural routes
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Caspian Sea shimmer on east side
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(MapCaspianWater, BakuNavyDeep),
                            startX = w * 0.68f,
                            endX = w
                        ),
                        topLeft = Offset(w * 0.68f, 0f)
                    )

                    // Stylized Azerbaijan mainland & Nakhchivan silhouette
                    val mainland = Path().apply {
                        moveTo(w * 0.16f, h * 0.30f)
                        lineTo(w * 0.48f, h * 0.10f)
                        lineTo(w * 0.66f, h * 0.16f)
                        lineTo(w * 0.84f, h * 0.42f)
                        lineTo(w * 0.68f, h * 0.58f)
                        lineTo(w * 0.67f, h * 0.86f)
                        lineTo(w * 0.50f, h * 0.82f)
                        lineTo(w * 0.32f, h * 0.70f)
                        lineTo(w * 0.22f, h * 0.52f)
                        close()
                    }
                    drawPath(mainland, color = BakuNavyCard.copy(alpha = 0.72f))
                    drawPath(mainland, color = BakuGoldLight.copy(alpha = 0.55f), style = Stroke(width = 1.6.dp.toPx()))

                    val nakhchivan = Path().apply {
                        moveTo(w * 0.11f, h * 0.71f)
                        lineTo(w * 0.27f, h * 0.70f)
                        lineTo(w * 0.29f, h * 0.86f)
                        lineTo(w * 0.13f, h * 0.85f)
                        close()
                    }
                    drawPath(nakhchivan, color = BakuNavyCard.copy(alpha = 0.72f))
                    drawPath(nakhchivan, color = BakuGoldLight.copy(alpha = 0.55f), style = Stroke(width = 1.6.dp.toPx()))

                    // Cultural travel route lines connecting regions
                    for (i in 0 until AzerbaijanRegions.ALL_REGIONS.lastIndex) {
                        val a = AzerbaijanRegions.ALL_REGIONS[i]
                        val b = AzerbaijanRegions.ALL_REGIONS[i + 1]
                        drawLine(
                            color = BakuGold.copy(alpha = 0.35f),
                            start = Offset(w * a.normX, h * a.normY),
                            end = Offset(w * b.normX, h * b.normY),
                            strokeWidth = 1.4.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                        )
                    }
                }

                // Region Nodes
                AzerbaijanRegions.ALL_REGIONS.forEach { region ->
                    val completedInRegion = region.chapterRange.count { progress.isChapterCompleted(it) }
                    val totalInRegion = region.chapterRange.count()
                    val isDone = completedInRegion >= totalInRegion
                    val isPartial = completedInRegion > 0 || region.chapterRange.any { progress.isChapterUnlocked(it) }
                    val isSelected = selectedRegion.id == region.id

                    val nodeColor = when {
                        isDone -> MapRegionDone
                        isPartial -> MapRegionActive
                        else -> MapRegionLocked
                    }

                    val xOff = (mapW * region.normX) - 34.dp
                    val yOff = (mapH * region.normY) - 18.dp

                    Surface(
                        modifier = Modifier
                            .offset(x = xOff, y = yOff)
                            .clip(RoundedCornerShape(50))
                            .clickable { onSelectRegion(region) }
                            .testTag("map_region_${region.id}"),
                        shape = RoundedCornerShape(50),
                        color = nodeColor.copy(alpha = 0.94f),
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) BakuIvory else BakuGoldLight
                        ),
                        shadowElevation = if (isSelected) 6.dp else 2.dp
                    ) {
                        Text(
                            text = "${region.name.substringBefore(" ")} ($completedInRegion/$totalInRegion)",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = BakuIvory,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            maxLines = 1,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Seçilmiş bölgə: ${selectedRegion.name} — ${selectedRegion.subtitle} (Bölüm ${selectedRegion.chapterRange.first}–${selectedRegion.chapterRange.last})",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = BakuGoldLight,
                    fontWeight = FontWeight.SemiBold
                )
            )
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
            .height(20.dp)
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
    regionName: String,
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
                            text = "$regionName • ${chapter.theme}",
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
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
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

            if (isUnlocked) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isCompleted) {
                            "Tamamlandı • Kitab 5/5"
                        } else {
                            "Etap $nextStage/${PuzzleRepository.STAGES_PER_CHAPTER} • Kitab $completedStages/5"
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
