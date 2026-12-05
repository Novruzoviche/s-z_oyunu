package com.example.ui.components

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.ChapterMeta
import com.example.data.PlayerProgress
import com.example.data.PuzzleRepository
import com.example.firebase.AuthHelper
import com.example.ui.screens.AudioToggleRow
import com.example.ui.theme.BakuCrimson
import com.example.ui.theme.BakuEmerald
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
import kotlinx.coroutines.launch

@Composable
fun ArtifactBookDialog(
    meta: ChapterMeta,
    completedStages: Int,
    isUnlocked: Boolean,
    onDismiss: () -> Unit
) {
    val stagesDone = if (isUnlocked) PuzzleRepository.STAGES_PER_CHAPTER else completedStages.coerceIn(0, 5)
    val segments = buildBookSegments(meta, stagesDone)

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
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Bölüm ${meta.chapterId} Artefaktı • $stagesDone/5",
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
                        imageVector = if (stagesDone > 0) Icons.Rounded.AutoStories else Icons.Rounded.Lock,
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

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    segments.forEachIndexed { idx, segmentText ->
                        val unlocked = (idx + 1) <= stagesDone
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = BakuNavyDeep.copy(alpha = if (unlocked) 0.90f else 0.55f),
                            border = BorderStroke(
                                1.dp,
                                if (unlocked) BakuEmerald.copy(alpha = 0.6f) else BakuGoldSoft.copy(alpha = 0.25f)
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(11.dp)
                            ) {
                                Text(
                                    text = if (unlocked) "Parça ${idx + 1}/5 (Açılıb)" else "Parça ${idx + 1}/5 (Etap ${idx + 1} ilə açılır)",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (unlocked) BakuEmerald else BakuMuted,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (unlocked) segmentText else "Bu hissəni oxumaq üçün Bölüm ${meta.chapterId}-in ${idx + 1}-ci etapını tamamlayın.",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = if (unlocked) BakuIvory else BakuMuted.copy(alpha = 0.7f),
                                        fontSize = 13.sp,
                                        lineHeight = 19.sp
                                    )
                                )
                            }
                        }
                    }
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

private fun buildBookSegments(meta: ChapterMeta, stagesDone: Int): List<String> {
    val full = meta.artifactBook.unlockedContent.trim()
    val sentences = full.split(Regex("(?<=[.!?])\\s+")).filter { it.isNotBlank() }
    return listOf(
        "Mövzu girişi: ${meta.theme}.",
        sentences.getOrNull(0) ?: full,
        sentences.getOrNull(1) ?: "${meta.artifactBook.title} — ${meta.artifactBook.subtitle}.",
        sentences.getOrNull(2) ?: "Bu irs Azərbaycanın mədəni yaddaşında mühüm yer tutur.",
        if (stagesDone >= 5) "Tam Xəzinə: $full" else full
    )
}

@Composable
fun SettingsDialog(
    progress: PlayerProgress,
    isSignedIn: Boolean,
    displayName: String,
    userEmail: String,
    onToggleSound: (Boolean) -> Unit,
    onToggleMusic: (Boolean) -> Unit,
    onToggleTimedMode: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isSigningIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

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
                    .verticalScroll(rememberScrollState())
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
                    icon = Icons.AutoMirrored.Rounded.VolumeUp,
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
                AudioToggleRow(
                    icon = Icons.Rounded.Timer,
                    title = "Zaman rejimi",
                    subtitle = "Sürətli həll üçün əlavə Jeton bonusu",
                    checked = progress.timedModeEnabled,
                    onCheckedChange = onToggleTimedMode,
                    testTag = "dialog_timed_switch"
                )

                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = BakuNavyDeep.copy(alpha = 0.85f),
                    border = BorderStroke(
                        1.dp,
                        if (isSignedIn) BakuEmerald.copy(alpha = 0.6f) else BakuGoldSoft.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.AccountCircle,
                                contentDescription = null,
                                tint = if (isSignedIn) BakuEmerald else BakuGoldLight,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isSignedIn) "Google Hesabı Bağlıdır" else "Google ilə Giriş",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = BakuIvory,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                            )
                        }

                        if (isSignedIn) {
                            Text(
                                text = if (userEmail.isNotBlank()) "$displayName ($userEmail)" else displayName,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = BakuGoldLight,
                                    fontSize = 13.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Bulud sinxronizasiyası, dostla yarış və liderlər cədvəli aktivdir.",
                                style = MaterialTheme.typography.labelSmall.copy(color = BakuEmerald)
                            )
                            OutlinedButton(
                                onClick = {
                                    scope.launch {
                                        AuthHelper.signOut(context)
                                    }
                                },
                                border = BorderStroke(1.dp, BakuCrimson.copy(alpha = 0.7f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = BakuIvory),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("settings_google_sign_out_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Logout,
                                    contentDescription = null,
                                    tint = BakuCrimson,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Hesabdan Çıxış Et",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        } else {
                            Text(
                                text = "Qonaq rejimində rahat oynaya bilərsiniz. Google ilə daxil olsanız irəliləyişiniz buludda saxlanar, dostlarla yarış və liderlər cədvəli açılar.",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = BakuMuted,
                                    fontSize = 12.sp,
                                    lineHeight = 17.sp
                                )
                            )
                            if (authError != null) {
                                Text(
                                    text = authError.orEmpty(),
                                    style = MaterialTheme.typography.labelSmall.copy(color = BakuCrimson)
                                )
                            }
                            Button(
                                onClick = {
                                    if (!isSigningIn) {
                                        isSigningIn = true
                                        authError = null
                                        scope.launch {
                                            val res = AuthHelper.signInWithGoogle(context)
                                            isSigningIn = false
                                            res.onFailure { err ->
                                                authError = err.message ?: "Google ilə giriş alınmadı"
                                            }
                                        }
                                    }
                                },
                                enabled = !isSigningIn,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BakuGold,
                                    contentColor = BakuNavyDeep
                                ),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(vertical = 10.dp, horizontal = 14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("settings_google_sign_in_button")
                            ) {
                                if (isSigningIn) {
                                    CircularProgressIndicator(
                                        color = BakuNavyDeep,
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Giriş edilir...",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.Login,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Google ilə Daxil Ol",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                            }
                        }
                    }
                }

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
