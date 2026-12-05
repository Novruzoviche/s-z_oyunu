package com.example

import android.app.Application
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.firebase.AuthHelper
import com.example.ui.components.ArtifactBookDialog
import com.example.ui.components.BakuNightBackdrop
import com.example.ui.components.SettingsDialog
import com.example.ui.components.SimulatedAdOverlay
import com.example.ui.components.SozBottomNavBar
import com.example.ui.components.TopResourceBar
import com.example.ui.screens.ChaptersMapScreen
import com.example.ui.screens.DailyWordScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.PuzzleGameScreen
import com.example.ui.screens.SocialScreen
import com.example.ui.screens.StoreScreen
import com.example.ui.theme.BakuGoldLight
import com.example.ui.theme.BakuIvory
import com.example.ui.theme.BakuNavyElevated
import com.example.ui.theme.SozDunyasiTheme
import com.example.viewmodel.AdRewardTarget
import com.example.viewmodel.GameUiState
import com.example.viewmodel.GameViewModel
import com.example.viewmodel.MainTab

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            SozDunyasiTheme {
                val context = LocalContext.current
                val currentUser by AuthHelper.authStateFlow()
                    .collectAsStateWithLifecycle(initialValue = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser)

                LaunchedEffect(Unit) {
                    AuthHelper.attemptAutoSignIn(context)
                }

                val uid = currentUser?.uid ?: GameViewModel.GUEST_UID
                key(uid) {
                    val app = context.applicationContext as Application
                    val viewModel: GameViewModel = viewModel(
                        key = uid,
                        factory = viewModelFactory {
                            initializer { GameViewModel(app, uid) }
                        }
                    )
                    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                    SozDunyasiApp(
                        uiState = uiState,
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}

@Composable
fun SozDunyasiApp(
    uiState: GameUiState,
    viewModel: GameViewModel
) {
    Box(modifier = Modifier.fillMaxSize()) {
        BakuNightBackdrop()

        Column(modifier = Modifier.fillMaxSize()) {
            TopResourceBar(
                coins = uiState.progress.coins,
                currentStreak = uiState.progress.currentStreak,
                onSettingsClick = { viewModel.openSettings(true) },
                onCoinsClick = {
                    if (uiState.activePuzzle == null && uiState.dailyWordState == null) {
                        viewModel.selectTab(MainTab.MAGAZA)
                    }
                }
            )

            val activePuzzle = uiState.activePuzzle
            val dailyWord = uiState.dailyWordState

            when {
                activePuzzle != null -> {
                    PuzzleGameScreen(
                        puzzle = activePuzzle,
                        activeRaceRoom = uiState.activeRaceRoom,
                        currentUserId = viewModel.currentUserId,
                        onBack = { viewModel.exitPuzzle() },
                        onSelectRow = { viewModel.selectRow(it) },
                        onSelectCell = { r, c -> viewModel.selectCell(r, c) },
                        onKeyPress = { viewModel.onKeyPressed(it) },
                        onBackspace = { viewModel.onBackspace() },
                        onOneLetterHelper = { viewModel.useOneLetterHelper() },
                        onAllRowsHelper = { viewModel.useAllRowsRandomLetterHelper() },
                        onFilterKeyboardHelper = { viewModel.useKeyboardFilterHelper() },
                        onRevealWordHelper = { viewModel.useRevealWordHelper() },
                        onNextStage = { viewModel.proceedToNextStageAfterWin() },
                        modifier = Modifier.weight(1f)
                    )
                }
                dailyWord != null -> {
                    DailyWordScreen(
                        state = dailyWord,
                        onBack = { viewModel.closeDailyWord() },
                        onKeyPress = { viewModel.onDailyKeyPress(it) },
                        onBackspace = { viewModel.onDailyBackspace() },
                        onSubmitGuess = { viewModel.onDailySubmitGuess() },
                        shareTextBuilder = { viewModel.buildDailyShareText() },
                        modifier = Modifier.weight(1f)
                    )
                }
                else -> {
                    Box(modifier = Modifier.weight(1f)) {
                        when (uiState.currentTab) {
                            MainTab.OYNA -> ChaptersMapScreen(
                                chapters = uiState.chapterMetas,
                                progress = uiState.progress,
                                weeklyChallenge = uiState.weeklyChallenge,
                                seasonalEvents = uiState.seasonalEvents,
                                onClaimDailyReward = { viewModel.claimDailyLoginReward() },
                                onOpenDailyWord = { viewModel.openDailyWord() },
                                onStartWeeklyChallenge = { viewModel.startWeeklyChallenge() },
                                onStartSeasonalEvent = { viewModel.startSeasonalEvent(it) },
                                onToggleTimedMode = { viewModel.toggleTimedMode(it) },
                                onPlayChapter = { viewModel.startChapter(it) },
                                onPlayStage = { ch, st -> viewModel.startStage(ch, st) }
                            )
                            MainTab.KITABXANA -> LibraryScreen(
                                chapters = uiState.chapterMetas,
                                progress = uiState.progress,
                                onBookClick = { viewModel.openBook(it) }
                            )
                            MainTab.SOSIAL -> SocialScreen(
                                currentUserId = viewModel.currentUserId,
                                isSignedIn = uiState.isSignedIn,
                                isAdmin = uiState.isAdmin,
                                isSocialBusy = uiState.isSocialBusy,
                                activeRaceRoom = uiState.activeRaceRoom,
                                overallLeaderboard = uiState.overallLeaderboard,
                                weeklyLeaderboard = uiState.weeklyLeaderboard,
                                approvedSubmissions = uiState.approvedSubmissions,
                                mySubmissions = uiState.mySubmissions,
                                pendingAdminSubmissions = uiState.pendingAdminSubmissions,
                                onCreateRaceRoom = { viewModel.createFriendRaceRoom() },
                                onJoinRaceRoom = { viewModel.joinFriendRaceRoom(it) },
                                onLeaveRaceRoom = { viewModel.leaveRaceRoom() },
                                onStartRacePuzzle = { viewModel.startRacePuzzle(it) },
                                onStartCommunityStage = { viewModel.startCommunityStage() },
                                onSubmitQuestion = { t, q, a, i, cb ->
                                    viewModel.submitCommunityQuestion(t, q, a, i, cb)
                                },
                                onModerateSubmission = { id, approve ->
                                    viewModel.moderateSubmission(id, approve)
                                }
                            )
                            MainTab.MAGAZA -> StoreScreen(
                                progress = uiState.progress,
                                onWatchAdCoins = { viewModel.startSupportAd(AdRewardTarget.STORE_COINS) },
                                onBuyCoinPack = { coins, price -> viewModel.purchaseCoinPack(coins, price) },
                                onBuyAdFree = { viewModel.purchaseAdFree() }
                            )
                            MainTab.PROFIL -> ProfileScreen(
                                progress = uiState.progress,
                                isSignedIn = uiState.isSignedIn,
                                displayName = uiState.displayName,
                                userEmail = uiState.userEmail,
                                onToggleSound = { viewModel.toggleSound(it) },
                                onToggleMusic = { viewModel.toggleMusic(it) },
                                onToggleTimedMode = { viewModel.toggleTimedMode(it) }
                            )
                        }
                    }

                    SozBottomNavBar(
                        currentTab = uiState.currentTab,
                        onSelectTab = { viewModel.selectTab(it) }
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = uiState.globalToast != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 86.dp, start = 24.dp, end = 24.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = BakuNavyElevated,
                border = BorderStroke(1.dp, BakuGoldLight),
                shadowElevation = 10.dp
            ) {
                Text(
                    text = uiState.globalToast.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium.copy(color = BakuIvory),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                )
            }
        }

        uiState.selectedBook?.let { meta ->
            ArtifactBookDialog(
                meta = meta,
                completedStages = uiState.progress.completedStageCount(meta.chapterId),
                isUnlocked = meta.chapterId in uiState.progress.unlockedBooks,
                onDismiss = { viewModel.openBook(null) }
            )
        }

        if (uiState.showSettingsDialog) {
            SettingsDialog(
                progress = uiState.progress,
                isSignedIn = uiState.isSignedIn,
                displayName = uiState.displayName,
                userEmail = uiState.userEmail,
                onToggleSound = { viewModel.toggleSound(it) },
                onToggleMusic = { viewModel.toggleMusic(it) },
                onToggleTimedMode = { viewModel.toggleTimedMode(it) },
                onDismiss = { viewModel.openSettings(false) }
            )
        }

        uiState.simulatedAd?.let { adState ->
            SimulatedAdOverlay(adState = adState)
        }
    }
}
