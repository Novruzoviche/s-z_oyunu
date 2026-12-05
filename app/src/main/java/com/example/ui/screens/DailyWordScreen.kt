package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AzLocale
import com.example.data.WordInsightsBank
import com.example.data.WordleTileState
import com.example.ui.components.OrnateGoldCard
import com.example.ui.theme.BakuCrimson
import com.example.ui.theme.BakuGold
import com.example.ui.theme.BakuGoldLight
import com.example.ui.theme.BakuGoldSoft
import com.example.ui.theme.BakuIvory
import com.example.ui.theme.BakuKeyText
import com.example.ui.theme.BakuMuted
import com.example.ui.theme.BakuNavyCard
import com.example.ui.theme.BakuNavyDeep
import com.example.ui.theme.BakuNavyElevated
import com.example.ui.theme.BakuNavyKeyBright
import com.example.ui.theme.BakuNavySurface
import com.example.ui.theme.WordleAbsent
import com.example.ui.theme.WordleExact
import com.example.ui.theme.WordlePresent
import com.example.viewmodel.DailyWordUiState

@Composable
fun DailyWordScreen(
    state: DailyWordUiState,
    onBack: () -> Unit,
    onKeyPress: (String) -> Unit,
    onBackspace: () -> Unit,
    onSubmitGuess: () -> Unit,
    shareTextBuilder: () -> String,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current

    // Track best state per Azerbaijani letter for keyboard highlighting
    val letterStates = HashMap<Char, WordleTileState>()
    state.attempts.forEach { guess ->
        val eval = WordInsightsBank.evaluateWordleGuess(guess, state.targetWord)
        guess.forEachIndexed { idx, ch ->
            val tile = eval.getOrElse(idx) { WordleTileState.ABSENT }
            val existing = letterStates[ch]
            val rank = when (tile) {
                WordleTileState.CORRECT -> 3
                WordleTileState.PRESENT -> 2
                WordleTileState.ABSENT -> 1
                WordleTileState.EMPTY -> 0
            }
            val existingRank = when (existing) {
                WordleTileState.CORRECT -> 3
                WordleTileState.PRESENT -> 2
                WordleTileState.ABSENT -> 1
                else -> 0
            }
            if (rank > existingRank) {
                letterStates[ch] = tile
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(BakuNavySurface.copy(alpha = 0.85f))
                    .border(1.dp, BakuGoldSoft.copy(alpha = 0.45f), CircleShape)
                    .testTag("daily_word_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = BakuGoldLight,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Gündəlik Söz",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = BakuGoldLight,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = "${state.dateKey} • Hər kəs üçün eyni 5 hərfli söz",
                    style = MaterialTheme.typography.labelSmall.copy(color = BakuMuted)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 6x5 Wordle Grid
        Column(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 360.dp)
                .padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            for (rowIdx in 0 until 6) {
                val isSubmittedRow = rowIdx < state.attempts.size
                val isCurrentRow = rowIdx == state.attempts.size && !state.isSolved && !state.isLost
                val rowWord = when {
                    isSubmittedRow -> state.attempts[rowIdx]
                    isCurrentRow -> state.currentGuess
                    else -> ""
                }
                val eval = if (isSubmittedRow) {
                    WordInsightsBank.evaluateWordleGuess(rowWord, state.targetWord)
                } else emptyList()

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    for (colIdx in 0 until 5) {
                        val ch = rowWord.getOrNull(colIdx)?.toString().orEmpty()
                        val tileState = if (isSubmittedRow) {
                            eval.getOrElse(colIdx) { WordleTileState.ABSENT }
                        } else WordleTileState.EMPTY

                        val bg = when (tileState) {
                            WordleTileState.CORRECT -> WordleExact
                            WordleTileState.PRESENT -> WordlePresent
                            WordleTileState.ABSENT -> WordleAbsent
                            WordleTileState.EMPTY -> if (isCurrentRow && ch.isNotEmpty()) BakuNavyElevated else BakuNavyCard.copy(alpha = 0.85f)
                        }
                        val border = when {
                            tileState == WordleTileState.CORRECT -> WordleExact
                            tileState == WordleTileState.PRESENT -> WordlePresent
                            isCurrentRow && colIdx == state.currentGuess.length -> BakuGoldLight
                            ch.isNotEmpty() -> BakuGoldSoft
                            else -> BakuGoldSoft.copy(alpha = 0.35f)
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(bg)
                                .border(1.4.dp, border, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = ch,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    color = BakuIvory,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 22.sp
                                )
                            )
                        }
                    }
                }
            }
        }

        if (state.errorMessage != null) {
            Text(
                text = state.errorMessage,
                style = MaterialTheme.typography.labelLarge.copy(color = BakuCrimson),
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        if (state.isSolved || state.isLost) {
            OrnateGoldCard(
                isHighlighted = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (state.isSolved) "Təbriklər! (+100 Jeton)" else "Söz: ${state.targetWord}",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = if (state.isSolved) WordleExact else BakuGoldLight,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "Nəticəni dostlarınızla paylaşın!",
                            style = MaterialTheme.typography.labelSmall.copy(color = BakuMuted)
                        )
                    }
                    Button(
                        onClick = {
                            val text = shareTextBuilder()
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                putExtra(Intent.EXTRA_TEXT, text)
                                type = "text/plain"
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Nəticəni Paylaş"))
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BakuGold,
                            contentColor = BakuNavyDeep
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("daily_word_share_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = stringResource(R.string.cd_share),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Paylaş", fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            Button(
                onClick = onSubmitGuess,
                enabled = state.currentGuess.length == 5,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BakuGold,
                    contentColor = BakuNavyDeep
                ),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(vertical = 10.dp, horizontal = 24.dp),
                modifier = Modifier
                    .padding(vertical = 4.dp)
                    .testTag("daily_word_submit_button")
            ) {
                Icon(imageVector = Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "Yoxla", fontWeight = FontWeight.Bold)
            }
        }

        // Colorized 32-letter keyboard
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .padding(horizontal = 4.dp, vertical = 4.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(BakuNavyDeep.copy(alpha = 0.88f))
                .border(1.2.dp, BakuGoldSoft.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                .padding(horizontal = 4.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(AzLocale.KEYBOARD_ROW_1, AzLocale.KEYBOARD_ROW_2).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    row.forEach { letter ->
                        DailyKeyButton(
                            letter = letter,
                            tileState = letterStates[letter[0]],
                            onClick = { onKeyPress(letter) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                AzLocale.KEYBOARD_ROW_3.forEach { letter ->
                    DailyKeyButton(
                        letter = letter,
                        tileState = letterStates[letter[0]],
                        onClick = { onKeyPress(letter) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Surface(
                    modifier = Modifier
                        .weight(1.45f)
                        .height(54.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onBackspace)
                        .testTag("daily_key_backspace"),
                    shape = RoundedCornerShape(10.dp),
                    color = BakuGold.copy(alpha = 0.30f),
                    border = BorderStroke(1.dp, BakuGoldLight)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Backspace,
                            contentDescription = stringResource(R.string.cd_backspace),
                            tint = BakuKeyText,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyKeyButton(
    letter: String,
    tileState: WordleTileState?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = when (tileState) {
        WordleTileState.CORRECT -> WordleExact
        WordleTileState.PRESENT -> WordlePresent
        WordleTileState.ABSENT -> WordleAbsent
        else -> BakuNavyKeyBright.copy(alpha = 0.92f)
    }
    Surface(
        modifier = modifier
            .height(54.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag("daily_key_$letter"),
        shape = RoundedCornerShape(10.dp),
        color = bg,
        border = BorderStroke(1.dp, BakuGoldLight.copy(alpha = 0.65f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = letter,
                style = MaterialTheme.typography.titleMedium.copy(
                    color = BakuKeyText,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                ),
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}
