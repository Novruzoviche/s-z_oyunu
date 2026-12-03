package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PlayerProgress
import com.example.ui.components.OrnateGoldCard
import com.example.ui.theme.BakuEmerald
import com.example.ui.theme.BakuGold
import com.example.ui.theme.BakuGoldLight
import com.example.ui.theme.BakuGoldSoft
import com.example.ui.theme.BakuIvory
import com.example.ui.theme.BakuMuted
import com.example.ui.theme.BakuNavyCard
import com.example.ui.theme.BakuNavyDeep

@Composable
fun ProfileScreen(
    progress: PlayerProgress,
    onToggleSound: (Boolean) -> Unit,
    onToggleMusic: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val completedChapters = (1..50).count { progress.isChapterCompleted(it) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OrnateGoldCard(isHighlighted = true) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(BakuGold.copy(alpha = 0.2f))
                                .border(1.5.dp, BakuGoldLight, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = BakuGoldLight,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = "Söz Ustası",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    color = BakuIvory,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = "Aktiv Bölüm: ${progress.activeChapterId}/50 • Tamamlanan Bölüm: $completedChapters",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = BakuGoldLight,
                                    fontSize = 13.sp
                                )
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Oyun Statistikası",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = BakuGoldLight,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatBox(
                        icon = Icons.Rounded.Spellcheck,
                        label = "Tapılan sözlər",
                        value = progress.totalWordsSolved.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    StatBox(
                        icon = Icons.Rounded.AutoStories,
                        label = "Açılan kitablar",
                        value = "${progress.unlockedBooks.size}/50",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatBox(
                        icon = Icons.Rounded.CheckCircle,
                        label = "Tamamlanan etaplar",
                        value = "${progress.totalStagesCompleted}/250",
                        modifier = Modifier.weight(1f)
                    )
                    StatBox(
                        icon = Icons.Rounded.MonetizationOn,
                        label = "Jeton balansı",
                        value = progress.coins.toString(),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Səs və Musiqi Ayarları",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = BakuGoldLight,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            item {
                OrnateGoldCard(backgroundColor = BakuNavyCard.copy(alpha = 0.92f)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        AudioToggleRow(
                            icon = Icons.Rounded.VolumeUp,
                            title = "Səs effektləri",
                            subtitle = "Klaviatura və zəncirvari bonus səsləri",
                            checked = progress.soundEnabled,
                            onCheckedChange = onToggleSound,
                            testTag = "profile_sound_switch"
                        )
                        AudioToggleRow(
                            icon = Icons.Rounded.MusicNote,
                            title = "Musiqi",
                            subtitle = "Sakit Şərq ahəngli fon musiqisi",
                            checked = progress.musicEnabled,
                            onCheckedChange = onToggleMusic,
                            testTag = "profile_music_switch"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatBox(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    OrnateGoldCard(
        modifier = modifier,
        backgroundColor = BakuNavyCard.copy(alpha = 0.9f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = BakuGoldLight,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(
                    color = BakuIvory,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp
                )
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = BakuMuted
                )
            )
        }
    }
}

@Composable
fun AudioToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = BakuGoldLight,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = BakuIvory,
                        fontSize = 15.sp
                    )
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = BakuMuted
                    )
                )
            }
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = BakuNavyDeep,
                checkedTrackColor = BakuGoldLight,
                uncheckedThumbColor = BakuMuted,
                uncheckedTrackColor = BakuNavyDeep,
                uncheckedBorderColor = BakuGoldSoft
            )
        )
    }
}
