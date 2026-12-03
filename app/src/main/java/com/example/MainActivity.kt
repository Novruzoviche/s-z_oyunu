package com.example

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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.ArtifactBookDialog
import com.example.ui.components.BakuNightBackdrop
import com.example.ui.components.SettingsDialog
import com.example.ui.components.SimulatedAdOverlay
import com.example.ui.components.SozBottomNavBar
import com.example.ui.components.TopResourceBar
import com.example.ui.screens.ChaptersMapScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.PuzzleGameScreen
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
                val viewModel: GameViewModel = viewModel()
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                SozDunyasiApp(
                    uiState = uiState,
                    viewModel = viewModel
                )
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
        // Atmospheric evening Baku skyline background
        BakuNightBackdrop()

        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar: Coins, "Söz Dünyası" logo, Settings icon
            TopResourceBar(
                coins = uiState.progress.coins,
                onSettingsClick = { viewModel.openSettings(true) },
                onCoinsClick = {
                    if (uiState.activePuzzle == null) {
                        viewModel.selectTab(MainTab.MAGAZA)
                    }
                }
            )

            // Main content area
            val activePuzzle = uiState.activePuzzle
            if (activePuzzle != null) {
                PuzzleGameScreen(
                    puzzle = activePuzzle,
                    onBack = { viewModel.exitPuzzle() },
                    onSelectRow = { viewModel.selectRow(it) },
                    onSelectCell = { r, c -> viewModel.selectCell(r, c) },
                    onKeyPress = { viewModel.onKeyPressed(it) },
                    onBackspace = { viewModel.onBackspace() },
                    onHintClick = { viewModel.useHint() },
                    onRetryClick = { viewModel.useRetry() },
                    onSupportAdClick = { viewModel.startSupportAd(AdRewardTarget.IN_GAME_HINT) },
                    onNextStage = { viewModel.proceedToNextStageAfterWin() },
                    modifier = Modifier.weight(1f)
                )
            } else {
                Box(modifier = Modifier.weight(1f)) {
                    when (uiState.currentTab) {
                        MainTab.OYNA -> ChaptersMapScreen(
                            chapters = uiState.chapterMetas,
                            progress = uiState.progress,
                            onPlayChapter = { viewModel.startChapter(it) },
                            onPlayStage = { ch, st -> viewModel.startStage(ch, st) }
                        )
                        MainTab.KITABXANA -> LibraryScreen(
                            chapters = uiState.chapterMetas,
                            progress = uiState.progress,
                            onBookClick = { viewModel.openBook(it) }
                        )
                        MainTab.MAGAZA -> StoreScreen(
                            progress = uiState.progress,
                            onWatchAdCoins = { viewModel.startSupportAd(AdRewardTarget.STORE_COINS) },
                            onBuyCoinPack = { coins, price -> viewModel.purchaseCoinPack(coins, price) },
                            onBuyAdFree = { viewModel.purchaseAdFree() }
                        )
                        MainTab.PROFIL -> ProfileScreen(
                            progress = uiState.progress,
                            onToggleSound = { viewModel.toggleSound(it) },
                            onToggleMusic = { viewModel.toggleMusic(it) }
                        )
                    }
                }

                SozBottomNavBar(
                    currentTab = uiState.currentTab,
                    onSelectTab = { viewModel.selectTab(it) }
                )
            }
        }

        // Global transient toast notification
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

        // Selected Artifact Book Dialog
        uiState.selectedBook?.let { meta ->
            ArtifactBookDialog(
                meta = meta,
                isUnlocked = meta.chapterId in uiState.progress.unlockedBooks,
                onDismiss = { viewModel.openBook(null) }
            )
        }

        // Settings Dialog
        if (uiState.showSettingsDialog) {
            SettingsDialog(
                progress = uiState.progress,
                onToggleSound = { viewModel.toggleSound(it) },
                onToggleMusic = { viewModel.toggleMusic(it) },
                onDismiss = { viewModel.openSettings(false) }
            )
        }

        // Simulated 3-second Ad Overlay
        uiState.simulatedAd?.let { adState ->
            SimulatedAdOverlay(adState = adState)
        }
    }
}
