package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AzLocale
import com.example.firebase.AuthHelper
import com.example.firebase.LeaderboardDoc
import com.example.firebase.QuestionSubmissionDoc
import com.example.firebase.RaceRoomDoc
import com.example.ui.components.OrnateGoldCard
import kotlinx.coroutines.launch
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
import com.example.ui.theme.SeasonalCyan

private enum class SocialSubTab(val label: String) {
    RACE("Dostla Yarış"),
    LEADERBOARD("Liderlər"),
    COMMUNITY("Sual Göndər")
}

@Composable
fun SocialScreen(
    currentUserId: String,
    isSignedIn: Boolean,
    isAdmin: Boolean,
    isSocialBusy: Boolean,
    activeRaceRoom: RaceRoomDoc?,
    overallLeaderboard: List<LeaderboardDoc>,
    weeklyLeaderboard: List<LeaderboardDoc>,
    approvedSubmissions: List<QuestionSubmissionDoc>,
    mySubmissions: List<QuestionSubmissionDoc>,
    pendingAdminSubmissions: List<QuestionSubmissionDoc>,
    onCreateRaceRoom: () -> Unit,
    onJoinRaceRoom: (String) -> Unit,
    onLeaveRaceRoom: () -> Unit,
    onStartRacePuzzle: (RaceRoomDoc) -> Unit,
    onStartCommunityStage: () -> Unit,
    onSubmitQuestion: (String, String, String, String, () -> Unit) -> Unit,
    onModerateSubmission: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    if (!isSignedIn) {
        val context = LocalContext.current
        val scope = rememberCoroutineScope()
        var isSigningIn by remember { mutableStateOf(false) }
        var authError by remember { mutableStateOf<String?>(null) }

        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            OrnateGoldCard(
                isHighlighted = true,
                modifier = Modifier.widthIn(max = 520.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Groups,
                        contentDescription = null,
                        tint = BakuGoldLight,
                        modifier = Modifier.size(40.dp)
                    )
                    Text(
                        text = "Sosial Bölmə Üçün Giriş",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = BakuIvory,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "Dostlarla canlı yarış, həftəlik liderlər cədvəli və icma sualları üçün Google hesabınızla daxil olun. İstənilən vaxt Ayarlardan da daxil ola bilərsiniz.",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = BakuMuted,
                            fontSize = 13.sp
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
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("social_google_sign_in_button")
                    ) {
                        if (isSigningIn) {
                            CircularProgressIndicator(
                                color = BakuNavyDeep,
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "Giriş edilir...", fontWeight = FontWeight.Bold)
                        } else {
                            Icon(imageVector = Icons.AutoMirrored.Rounded.Login, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "Google ilə Daxil Ol", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        return
    }

    var selectedSubTab by remember { mutableStateOf(SocialSubTab.RACE) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(6.dp))

        // Segmented Sub-Tab Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(BakuNavyDeep.copy(alpha = 0.85f))
                .border(1.dp, BakuGoldSoft.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            SocialSubTab.entries.forEach { tab ->
                val selected = selectedSubTab == tab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) BakuGold else androidx.compose.ui.graphics.Color.Transparent)
                        .clickable { selectedSubTab = tab }
                        .padding(vertical = 8.dp)
                        .testTag("social_subtab_${tab.name}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (selected) BakuNavyDeep else BakuIvory,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        when (selectedSubTab) {
            SocialSubTab.RACE -> FriendRaceSection(
                currentUserId = currentUserId,
                isBusy = isSocialBusy,
                activeRaceRoom = activeRaceRoom,
                onCreateRaceRoom = onCreateRaceRoom,
                onJoinRaceRoom = onJoinRaceRoom,
                onLeaveRaceRoom = onLeaveRaceRoom,
                onStartRacePuzzle = onStartRacePuzzle
            )
            SocialSubTab.LEADERBOARD -> LeaderboardSection(
                currentUserId = currentUserId,
                overallLeaderboard = overallLeaderboard,
                weeklyLeaderboard = weeklyLeaderboard
            )
            SocialSubTab.COMMUNITY -> CommunityQuestionsSection(
                isAdmin = isAdmin,
                isBusy = isSocialBusy,
                approvedCount = approvedSubmissions.size,
                mySubmissions = mySubmissions,
                pendingAdminSubmissions = pendingAdminSubmissions,
                onStartCommunityStage = onStartCommunityStage,
                onSubmitQuestion = onSubmitQuestion,
                onModerateSubmission = onModerateSubmission
            )
        }
    }
}

@Composable
private fun FriendRaceSection(
    currentUserId: String,
    isBusy: Boolean,
    activeRaceRoom: RaceRoomDoc?,
    onCreateRaceRoom: () -> Unit,
    onJoinRaceRoom: (String) -> Unit,
    onLeaveRaceRoom: () -> Unit,
    onStartRacePuzzle: (RaceRoomDoc) -> Unit
) {
    var joinCode by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 600.dp),
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (activeRaceRoom == null) {
            item {
                OrnateGoldCard(isHighlighted = true) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Groups,
                                contentDescription = null,
                                tint = BakuGoldLight,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Dostla Canlı Söz Yarışı",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = BakuIvory,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                        Text(
                            text = "Eyni 5 sualı eyni anda həll edin. Kim daha tez bitirsə, qalib gəlir və +150 Jeton qazanır!",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = BakuMuted,
                                fontSize = 13.sp
                            )
                        )
                        Button(
                            onClick = onCreateRaceRoom,
                            enabled = !isBusy,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BakuGold,
                                contentColor = BakuNavyDeep
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("create_race_room_button")
                        ) {
                            Icon(imageVector = Icons.Rounded.AddCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Yeni Yarış Otağı Yarat", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                OrnateGoldCard(backgroundColor = BakuNavyCard.copy(alpha = 0.92f)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Dostunun Otağına Qoşul",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = BakuGoldLight,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        OutlinedTextField(
                            value = joinCode,
                            onValueChange = { joinCode = it.uppercase(AzLocale.LOCALE).take(8) },
                            label = { Text("Otaq kodu (məs. AZ4829)", color = BakuMuted) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = BakuIvory,
                                unfocusedTextColor = BakuIvory,
                                focusedBorderColor = BakuGoldLight,
                                unfocusedBorderColor = BakuGoldSoft
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("join_race_code_input")
                        )
                        Button(
                            onClick = { onJoinRaceRoom(joinCode) },
                            enabled = !isBusy && joinCode.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SeasonalCyan,
                                contentColor = BakuNavyDeep
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("join_race_room_button")
                        ) {
                            Text(text = "Otağa Qoşul", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            item {
                val isFinished = activeRaceRoom.status == "finished"
                val isPlaying = activeRaceRoom.status == "playing"
                val isWinner = activeRaceRoom.winnerUid == currentUserId

                OrnateGoldCard(
                    isHighlighted = true,
                    backgroundColor = BakuNavyElevated.copy(alpha = 0.95f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Otaq Kodu: ${activeRaceRoom.id}",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        color = BakuGoldLight,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = when (activeRaceRoom.status) {
                                        "waiting" -> "Dostunuzun qoşulması gözlənilir..."
                                        "playing" -> "Yarış aktivdir — uğurlar!"
                                        else -> if (isWinner) "Siz qalib gəldiniz! (+150 Jeton)" else "Yarış başa çatdı"
                                    },
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = if (isFinished && isWinner) BakuEmerald else BakuIvory
                                    )
                                )
                            }
                        }

                        // Host Progress
                        RaceParticipantRow(
                            name = activeRaceRoom.hostName,
                            solved = activeRaceRoom.hostSolved,
                            total = activeRaceRoom.questionCount
                        )
                        // Guest Progress
                        RaceParticipantRow(
                            name = activeRaceRoom.guestName ?: "Gözlənilir...",
                            solved = activeRaceRoom.guestSolved,
                            total = activeRaceRoom.questionCount
                        )

                        if (isPlaying) {
                            Button(
                                onClick = { onStartRacePuzzle(activeRaceRoom) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BakuGold,
                                    contentColor = BakuNavyDeep
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("start_race_puzzle_button")
                            ) {
                                Icon(imageVector = Icons.Rounded.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = "Yarışa Başla / Davam Et", fontWeight = FontWeight.Bold)
                            }
                        }

                        OutlinedButton(
                            onClick = onLeaveRaceRoom,
                            border = BorderStroke(1.dp, BakuGoldSoft),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(text = "Otaqdan Çıx", color = BakuIvory)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RaceParticipantRow(name: String, solved: Int, total: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = name, style = MaterialTheme.typography.labelLarge.copy(color = BakuIvory))
            Text(text = "$solved/$total", style = MaterialTheme.typography.labelLarge.copy(color = BakuGoldLight))
        }
        LinearProgressIndicator(
            progress = { (solved.toFloat() / total.coerceAtLeast(1)).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50)),
            color = BakuEmerald,
            trackColor = BakuNavyDeep,
            strokeCap = StrokeCap.Round
        )
    }
}

@Composable
private fun LeaderboardSection(
    currentUserId: String,
    overallLeaderboard: List<LeaderboardDoc>,
    weeklyLeaderboard: List<LeaderboardDoc>
) {
    var showWeekly by remember { mutableStateOf(true) }
    val itemsList = if (showWeekly) weeklyLeaderboard else overallLeaderboard

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 600.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { showWeekly = true }
                    .testTag("leaderboard_weekly_tab"),
                shape = RoundedCornerShape(10.dp),
                color = if (showWeekly) BakuGold else BakuNavyCard,
                border = BorderStroke(1.dp, BakuGoldSoft)
            ) {
                Text(
                    text = "Həftəlik Cədvəl",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = if (showWeekly) BakuNavyDeep else BakuIvory,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 12.dp)
                )
            }
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { showWeekly = false }
                    .testTag("leaderboard_overall_tab"),
                shape = RoundedCornerShape(10.dp),
                color = if (!showWeekly) BakuGold else BakuNavyCard,
                border = BorderStroke(1.dp, BakuGoldSoft)
            ) {
                Text(
                    text = "Ümumi Cədvəl",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = if (!showWeekly) BakuNavyDeep else BakuIvory,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 12.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (itemsList.isEmpty()) {
            OrnateGoldCard {
                Text(
                    text = "Hələ sıralama məlumatı yoxdur. İlk sözü taparaq cədvələ başçılıq edin!",
                    style = MaterialTheme.typography.bodyMedium.copy(color = BakuMuted),
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(itemsList, key = { _, doc -> doc.userId.ifBlank { doc.id } }) { idx, doc ->
                    val isMe = doc.userId == currentUserId
                    val scoreValue = if (showWeekly) doc.weeklyScore else doc.totalScore
                    OrnateGoldCard(
                        isHighlighted = isMe || idx == 0,
                        backgroundColor = if (isMe) BakuNavyElevated.copy(alpha = 0.96f) else BakuNavyCard.copy(alpha = 0.92f)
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
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(if (idx < 3) BakuGold else BakuNavyDeep),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${idx + 1}",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            color = if (idx < 3) BakuNavyDeep else BakuIvory,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = if (isMe) "${doc.displayName} (Siz)" else doc.displayName,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            color = BakuIvory,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${doc.wordsSolved} söz • ${doc.streak} gün seriya",
                                        style = MaterialTheme.typography.labelSmall.copy(color = BakuMuted)
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.EmojiEvents,
                                    contentDescription = null,
                                    tint = BakuGoldLight,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "$scoreValue xal",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = BakuGoldLight,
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

@Composable
private fun CommunityQuestionsSection(
    isAdmin: Boolean,
    isBusy: Boolean,
    approvedCount: Int,
    mySubmissions: List<QuestionSubmissionDoc>,
    pendingAdminSubmissions: List<QuestionSubmissionDoc>,
    onStartCommunityStage: () -> Unit,
    onSubmitQuestion: (String, String, String, String, () -> Unit) -> Unit,
    onModerateSubmission: (String, Boolean) -> Unit
) {
    var selectedType by remember { mutableStateOf("classic") }
    var questionText by remember { mutableStateOf("") }
    var answerText by remember { mutableStateOf("") }
    var wordInfoText by remember { mutableStateOf("") }

    val typeOptions = listOf(
        "classic" to "Klassik",
        "idiom" to "Deyim",
        "poem" to "Şeir",
        "synonym" to "Sinonimlər",
        "antonym" to "Antonimlər",
        "dialect" to "Dialekt"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 600.dp),
        contentPadding = PaddingValues(bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Button(
                onClick = onStartCommunityStage,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BakuEmerald,
                    contentColor = BakuNavyDeep
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("play_community_stage_button")
            ) {
                Icon(imageVector = Icons.Rounded.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Təsdiqlənmiş İcma Suallarını Oyna ($approvedCount)",
                    fontWeight = FontWeight.Bold
                )
            }
        }

        item {
            OrnateGoldCard(isHighlighted = true) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Yeni Sual Təklif Et",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = BakuGoldLight,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        typeOptions.forEach { (raw, label) ->
                            val active = selectedType == raw
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (active) BakuGold else BakuNavyDeep,
                                border = BorderStroke(1.dp, BakuGoldSoft),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { selectedType = raw }
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (active) BakuNavyDeep else BakuIvory,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = questionText,
                        onValueChange = { questionText = it.take(240) },
                        label = { Text("Sual mətni (5–240 simvol)", color = BakuMuted) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = BakuIvory,
                            unfocusedTextColor = BakuIvory,
                            focusedBorderColor = BakuGoldLight,
                            unfocusedBorderColor = BakuGoldSoft
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("submit_question_text_input")
                    )

                    OutlinedTextField(
                        value = answerText,
                        onValueChange = { answerText = AzLocale.upper(it).take(7) },
                        label = { Text("Cavab (5–7 Azərbaycan hərfi)", color = BakuMuted) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = BakuIvory,
                            unfocusedTextColor = BakuIvory,
                            focusedBorderColor = BakuGoldLight,
                            unfocusedBorderColor = BakuGoldSoft
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("submit_question_answer_input")
                    )

                    OutlinedTextField(
                        value = wordInfoText,
                        onValueChange = { wordInfoText = it.take(240) },
                        label = { Text("Söz haqqında qısa izah (isteğe bağlı)", color = BakuMuted) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = BakuIvory,
                            unfocusedTextColor = BakuIvory,
                            focusedBorderColor = BakuGoldLight,
                            unfocusedBorderColor = BakuGoldSoft
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            onSubmitQuestion(
                                selectedType,
                                questionText,
                                answerText,
                                wordInfoText
                            ) {
                                questionText = ""
                                answerText = ""
                                wordInfoText = ""
                            }
                        },
                        enabled = !isBusy && questionText.trim().length >= 5 && answerText.trim().length in 5..7,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BakuGold,
                            contentColor = BakuNavyDeep
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("submit_question_button")
                    ) {
                        Icon(imageVector = Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Təsdiqə Göndər", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (isAdmin && pendingAdminSubmissions.isNotEmpty()) {
            item {
                Text(
                    text = "Moderator Təsdiq Paneli (${pendingAdminSubmissions.size})",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = SeasonalCyan,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
            items(pendingAdminSubmissions, key = { "admin_${it.id}" }) { doc ->
                OrnateGoldCard(isHighlighted = true, backgroundColor = BakuNavyElevated.copy(alpha = 0.96f)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${doc.authorName} • ${doc.questionType} • ${doc.answer}",
                            style = MaterialTheme.typography.labelLarge.copy(color = BakuGoldLight, fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = doc.questionText,
                            style = MaterialTheme.typography.bodyMedium.copy(color = BakuIvory)
                        )
                        if (doc.wordInfo.isNotBlank()) {
                            Text(
                                text = doc.wordInfo,
                                style = MaterialTheme.typography.labelSmall.copy(color = BakuMuted)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onModerateSubmission(doc.id, true) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BakuEmerald,
                                    contentColor = BakuNavyDeep
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(imageVector = Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Təsdiqlə", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { onModerateSubmission(doc.id, false) },
                                border = BorderStroke(1.dp, BakuCrimson),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(imageVector = Icons.Rounded.Close, contentDescription = null, tint = BakuCrimson, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Rədd Et", color = BakuIvory)
                            }
                        }
                    }
                }
            }
        }

        if (mySubmissions.isNotEmpty()) {
            item {
                Text(
                    text = "Mənim Göndərdiklərim",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = BakuGoldLight,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
            items(mySubmissions, key = { "my_${it.id}" }) { doc ->
                OrnateGoldCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = doc.answer,
                                style = MaterialTheme.typography.labelLarge.copy(color = BakuGoldLight, fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = doc.questionText,
                                style = MaterialTheme.typography.bodyMedium.copy(color = BakuIvory, fontSize = 12.sp),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        val (statusLabel, statusColor) = when (doc.status) {
                            "approved" -> "Təsdiqləndi" to BakuEmerald
                            "rejected" -> "Rədd edildi" to BakuCrimson
                            else -> "Gözləyir" to BakuGoldLight
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = statusColor.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, statusColor)
                        ) {
                            Text(
                                text = statusLabel,
                                style = MaterialTheme.typography.labelSmall.copy(color = statusColor, fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
