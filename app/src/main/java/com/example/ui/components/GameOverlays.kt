package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.ChapterMeta
import com.example.data.PlayerProgress
import com.example.ui.screens.AudioToggleRow
import com.example.ui.theme.BakuGold
import com.example.ui.theme.BakuGoldLight
import com.example.ui.theme.BakuGoldSoft
import com.example.ui.theme.BakuIvory
import com.example.ui.theme.BakuMuted
import com.example.ui.theme.BakuNavyCard
import com.example.ui.theme.BakuNavyDeep
import com.example.ui.theme.BakuNavyElevated
import com.example.viewmodel.AdRewardTarget
import com.example.viewmodel.SimulatedAdState

@Composable
fun ArtifactBookDialog(
    meta: ChapterMeta,
    isUnlocked: Boolean,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = BakuNavyElevated,
            border = BorderStroke(1.5.dp, BakuGoldLight),
            shadowElevation = 16.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Bölüm ${meta.chapterId} Artefaktı",
                        style = MaterialTheme.typography.labelLarge.copy(color = BakuGoldLight)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Bağla",
                            tint = BakuMuted
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(BakuGold.copy(alpha = 0.18f))
                        .border(1.5.dp, BakuGoldLight, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isUnlocked) Icons.Rounded.AutoStories else Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = BakuGoldLight,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = meta.artifactBook.title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = BakuIvory,
                        fontWeight = FontWeight.Bold
                    ),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = meta.artifactBook.subtitle,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = BakuGoldLight,
                        fontSize = 13.sp
                    ),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = BakuNavyDeep.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, BakuGoldSoft.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = if (isUnlocked) {
                            meta.artifactBook.unlockedContent
                        } else {
                            "Bu artefakt kitabı hələ bağlıdır. Kitabı açmaq və tarixi məlumatı oxumaq üçün ${meta.chapterId}-ci bölümün bütün 5 etapını tamamlayın."
                        },
                        style = MaterialTheme.typography.bodyLarge.copy(
                            color = BakuIvory,
                            lineHeight = 22.sp,
                            fontSize = 14.sp
                        ),
                        modifier = Modifier.padding(14.dp),
                        textAlign = TextAlign.Start
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BakuGold,
                        contentColor = BakuNavyDeep
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Bağla",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsDialog(
    progress: PlayerProgress,
    onToggleSound: (Boolean) -> Unit,
    onToggleMusic: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = BakuNavyCard,
            border = BorderStroke(1.5.dp, BakuGold),
            shadowElevation = 14.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Ayarlar",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = BakuGoldLight,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Bağla",
                            tint = BakuMuted
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                AudioToggleRow(
                    icon = Icons.Rounded.VolumeUp,
                    title = "Səs effektləri",
                    subtitle = "Düymə və bonus səsləri",
                    checked = progress.soundEnabled,
                    onCheckedChange = onToggleSound,
                    testTag = "dialog_sound_switch"
                )
                AudioToggleRow(
                    icon = Icons.Rounded.MusicNote,
                    title = "Musiqi",
                    subtitle = "Şərq ahəngli fon səsi",
                    checked = progress.musicEnabled,
                    onCheckedChange = onToggleMusic,
                    testTag = "dialog_music_switch"
                )

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BakuGold,
                        contentColor = BakuNavyDeep
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Yadda Saxla",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

@Composable
fun SimulatedAdOverlay(
    adState: SimulatedAdState
) {
    val rewardText = when (adState.target) {
        AdRewardTarget.STORE_COINS -> "+50 Jeton hazırlanır"
        AdRewardTarget.IN_GAME_HINT -> "1 pulsuz hərf hazırlanır"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BakuNavyDeep.copy(alpha = 0.92f)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = BakuNavyElevated,
            border = BorderStroke(1.5.dp, BakuGoldLight),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayCircle,
                    contentDescription = null,
                    tint = BakuGoldLight,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Mükafatlı Reklam",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = BakuIvory,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = rewardText,
                    style = MaterialTheme.typography.bodyMedium.copy(color = BakuGoldLight)
                )
                Spacer(modifier = Modifier.height(20.dp))

                Box(contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        color = BakuGoldLight,
                        trackColor = BakuGoldSoft.copy(alpha = 0.25f),
                        modifier = Modifier.size(64.dp),
                        strokeWidth = 4.dp
                    )
                    Text(
                        text = "${adState.secondsRemaining}",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            color = BakuIvory,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Zəhmət olmasa ${adState.secondsRemaining} saniyə gözləyin...",
                    style = MaterialTheme.typography.labelSmall.copy(color = BakuMuted)
                )
            }
        }
    }
}
