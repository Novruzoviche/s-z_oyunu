package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BadgeDefinition
import com.example.data.PlayerProgress
import com.example.data.WordInsightsBank
import com.example.firebase.AuthHelper
import com.example.ui.components.OrnateGoldCard
import com.example.ui.theme.BakuCrimson
import com.example.ui.theme.BakuEmerald
import com.example.ui.theme.BakuGold
import com.example.ui.theme.BakuGoldLight
import com.example.ui.theme.BakuGoldSoft
import com.example.ui.theme.BakuIvory
import com.example.ui.theme.BakuMuted
import com.example.ui.theme.BakuNavyCard
import com.example.ui.theme.BakuNavyDeep
import com.example.ui.theme.BakuNavyLocked
import com.example.ui.theme.SeasonalCyan
import com.example.ui.theme.StreakFlame
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    progress: PlayerProgress,
    isSignedIn: Boolean,
    displayName: String,
    userEmail: String,
    onToggleSound: (Boolean) -> Unit,
    onToggleMusic: (Boolean) -> Unit,
    onToggleTimedMode: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val completedChapters = (1..50).count { progress.isChapterCompleted(it) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isSigningIn by remember { mutableStateOf(false) }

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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = displayName,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    color = BakuIvory,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (userEmail.isNotBlank()) {
                                Text(
                                    text = userEmail,
                                    style = MaterialTheme.typography.labelSmall.copy(color = BakuMuted),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = "Aktiv Bölüm: ${progress.activeChapterId}/50 • Tamamlanan: $completedChapters",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = BakuGoldLight,
                                    fontSize = 12.sp
                                )
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Oyun Statistikası və Seriya",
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
                        icon = Icons.Rounded.LocalFireDepartment,
                        label = "Seriya (Rekord: ${progress.longestStreak})",
                        value = "${progress.currentStreak} gün",
                        iconTint = StreakFlame,
                        modifier = Modifier.weight(1f)
                    )
                    StatBox(
                        icon = Icons.Rounded.MonetizationOn,
                        label = "Jeton • Xal: ${progress.totalScore}",
                        value = progress.coins.toString(),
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
                        icon = Icons.Rounded.Timer,
                        label = "Ən sürətli etap",
                        value = if (progress.fastestTimedSeconds > 0) "${progress.fastestTimedSeconds} san" else "—",
                        iconTint = SeasonalCyan,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Badges Section
            item {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Rozetlər (${progress.unlockedBadges.size}/${WordInsightsBank.BADGES.size})",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = BakuGoldLight,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    WordInsightsBank.BADGES.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            pair.forEach { badge ->
                                BadgeCard(
                                    badge = badge,
                                    isUnlocked = badge.id in progress.unlockedBadges,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Oyun və Səs Ayarları",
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
                            icon = Icons.Rounded.Timer,
                            title = "Zaman rejimi",
                            subtitle = "Etapları saniyəölçənlə bitirib sürət bonusu qazan",
                            checked = progress.timedModeEnabled,
                            onCheckedChange = onToggleTimedMode,
                            testTag = "profile_timed_switch"
                        )
                        AudioToggleRow(
                            icon = Icons.AutoMirrored.Rounded.VolumeUp,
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

            item {
                if (isSignedIn) {
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                AuthHelper.signOut(context)
                            }
                        },
                        border = BorderStroke(1.dp, BakuCrimson.copy(alpha = 0.7f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = BakuIvory),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_sign_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = null,
                            tint = BakuCrimson,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Hesabdan Çıxış Et",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                } else {
                    Button(
                        onClick = {
                            if (!isSigningIn) {
                                isSigningIn = true
                                scope.launch {
                                    AuthHelper.signInWithGoogle(context)
                                    isSigningIn = false
                                }
                            }
                        },
                        enabled = !isSigningIn,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BakuGold,
                            contentColor = BakuNavyDeep
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_google_sign_in_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Login,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isSigningIn) "Giriş edilir..." else "Google ilə Daxil Ol",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BadgeCard(
    badge: BadgeDefinition,
    isUnlocked: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.testTag("badge_card_${badge.id}"),
        shape = RoundedCornerShape(14.dp),
        color = if (isUnlocked) BakuNavyCard.copy(alpha = 0.94f) else BakuNavyLocked.copy(alpha = 0.7f),
        border = BorderStroke(
            1.dp,
            if (isUnlocked) BakuGoldLight else BakuGoldSoft.copy(alpha = 0.25f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(if (isUnlocked) BakuGold.copy(alpha = 0.22f) else BakuNavyDeep),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isUnlocked) Icons.Rounded.MilitaryTech else Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = if (isUnlocked) BakuGoldLight else BakuMuted.copy(alpha = 0.55f),
                    modifier = Modifier.size(19.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = badge.title,
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = if (isUnlocked) BakuIvory else BakuMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = badge.description,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = if (isUnlocked) BakuEmerald else BakuMuted.copy(alpha = 0.7f),
                        fontSize = 10.sp,
                        lineHeight = 13.sp
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun StatBox(
    icon: ImageVector,
    label: String,
    value: String,
    iconTint: androidx.compose.ui.graphics.Color = BakuGoldLight,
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
                tint = iconTint,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(
                    color = BakuIvory,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(color = BakuMuted),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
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
