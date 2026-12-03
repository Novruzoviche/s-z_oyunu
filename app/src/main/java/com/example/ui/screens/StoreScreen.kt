package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
import com.example.ui.theme.BakuNavyElevated

private data class CoinPackage(
    val coins: Int,
    val priceAzn: String,
    val subtitle: String,
    val badge: String? = null
)

private val COIN_PACKAGES = listOf(
    CoinPackage(250, "1.99 AZN", "Başlanğıc dəsti"),
    CoinPackage(750, "4.99 AZN", "Ən populyar seçim", "Populyar"),
    CoinPackage(2000, "9.99 AZN", "Böyük söz səfəri üçün"),
    CoinPackage(5000, "19.99 AZN", "Xəzinə sandığı", "Ən sərfəli")
)

@Composable
fun StoreScreen(
    progress: PlayerProgress,
    onWatchAdCoins: () -> Unit,
    onBuyCoinPack: (Int, String) -> Unit,
    onBuyAdFree: () -> Unit,
    modifier: Modifier = Modifier
) {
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
            // Top Rewarded Ad Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    BakuNavyElevated,
                                    BakuGold.copy(alpha = 0.28f),
                                    BakuNavyElevated
                                )
                            )
                        )
                        .border(1.5.dp, BakuGoldLight, RoundedCornerShape(18.dp))
                        .clickable(onClick = onWatchAdCoins)
                        .padding(16.dp)
                        .testTag("store_watch_ad_banner")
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
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(BakuGold),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayCircle,
                                    contentDescription = "Reklama bax",
                                    tint = BakuNavyDeep,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Reklama Bax → +50 Jeton Qazan",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = BakuGoldLight,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = if (progress.adFree) "Reklamsız rejimlə ani mükafat" else "Qısa 3 saniyəlik video mükafat",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = BakuIvory.copy(alpha = 0.85f),
                                        fontSize = 12.sp
                                    )
                                )
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Jeton Paketləri",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = BakuGoldLight,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            // AZN Coin Packs
            items(COIN_PACKAGES.size) { index ->
                val pack = COIN_PACKAGES[index]
                OrnateGoldCard(
                    isHighlighted = pack.badge != null,
                    backgroundColor = BakuNavyCard.copy(alpha = 0.92f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(BakuGold.copy(alpha = 0.18f))
                                    .border(1.dp, BakuGold, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MonetizationOn,
                                    contentDescription = null,
                                    tint = BakuGoldLight,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "${pack.coins} Jeton",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            color = BakuIvory,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    if (pack.badge != null) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = BakuGold.copy(alpha = 0.2f),
                                            border = BorderStroke(1.dp, BakuGold)
                                        ) {
                                            Text(
                                                text = pack.badge,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = BakuGoldLight,
                                                    fontSize = 10.sp
                                                ),
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = pack.subtitle,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = BakuMuted,
                                        fontSize = 12.sp
                                    )
                                )
                            }
                        }

                        Button(
                            onClick = { onBuyCoinPack(pack.coins, pack.priceAzn) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BakuGold,
                                contentColor = BakuNavyDeep
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("buy_pack_${pack.coins}")
                        ) {
                            Text(
                                text = pack.priceAzn,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            }

            // Ad-Free Game Card
            item {
                Spacer(modifier = Modifier.height(2.dp))
                OrnateGoldCard(
                    isHighlighted = true,
                    backgroundColor = BakuNavyElevated.copy(alpha = 0.94f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (progress.adFree) BakuEmerald.copy(alpha = 0.2f)
                                        else BakuGold.copy(alpha = 0.2f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (progress.adFree) Icons.Rounded.CheckCircle else Icons.Rounded.Block,
                                    contentDescription = null,
                                    tint = if (progress.adFree) BakuEmerald else BakuGoldLight,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Reklamsız Oyun",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = BakuIvory,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = "Bütün reklamları silin və ani dəstək əldə edin",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = BakuMuted,
                                        fontSize = 12.sp
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        if (progress.adFree) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = BakuEmerald.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, BakuEmerald)
                            ) {
                                Text(
                                    text = "Aktivdir",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = BakuEmerald,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        } else {
                            Button(
                                onClick = onBuyAdFree,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BakuGoldLight,
                                    contentColor = BakuNavyDeep
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("buy_ad_free_btn")
                            ) {
                                Text(
                                    text = "14.99 AZN",
                                    style = MaterialTheme.typography.labelLarge.copy(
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
