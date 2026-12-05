package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storefront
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.BakuAmberFlame
import com.example.ui.theme.BakuGold
import com.example.ui.theme.BakuGoldLight
import com.example.ui.theme.BakuGoldSoft
import com.example.ui.theme.BakuIvory
import com.example.ui.theme.BakuMuted
import com.example.ui.theme.BakuNavyCard
import com.example.ui.theme.BakuNavyDeep
import com.example.ui.theme.BakuNavySurface
import com.example.ui.theme.BakuSeaBottom
import com.example.ui.theme.BakuSeaTop
import com.example.ui.theme.BakuSkyGlow
import com.example.ui.theme.BakuSkyHorizon
import com.example.ui.theme.BakuSkyMid
import com.example.ui.theme.BakuSkyTop
import com.example.ui.theme.BakuSkyline
import com.example.ui.theme.BakuStarGlow
import com.example.ui.theme.StreakFlame
import com.example.viewmodel.MainTab

@Composable
fun BakuNightBackdrop(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    BakuSkyTop,
                    BakuSkyMid,
                    BakuSkyHorizon,
                    BakuSkyGlow
                )
            )
        )

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    BakuGoldLight.copy(alpha = 0.28f),
                    BakuAmberFlame.copy(alpha = 0.16f),
                    Color.Transparent
                ),
                center = Offset(w * 0.78f, h * 0.62f),
                radius = w * 0.48f
            ),
            center = Offset(w * 0.78f, h * 0.62f),
            radius = w * 0.48f
        )

        val stars = listOf(
            Offset(0.12f, 0.09f) to 1.8f,
            Offset(0.28f, 0.14f) to 1.3f,
            Offset(0.45f, 0.07f) to 2.1f,
            Offset(0.64f, 0.12f) to 1.4f,
            Offset(0.84f, 0.08f) to 2.0f,
            Offset(0.19f, 0.24f) to 1.4f,
            Offset(0.55f, 0.22f) to 1.2f,
            Offset(0.91f, 0.21f) to 1.6f,
            Offset(0.08f, 0.35f) to 1.3f,
            Offset(0.39f, 0.31f) to 1.5f
        )
        stars.forEach { (norm, r) ->
            drawCircle(
                color = BakuStarGlow,
                radius = r.dp.toPx(),
                center = Offset(w * norm.x, h * norm.y)
            )
        }

        val seaTop = h * 0.78f
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(BakuSeaTop, BakuSeaBottom),
                startY = seaTop,
                endY = h
            ),
            topLeft = Offset(0f, seaTop)
        )

        for (i in 0..5) {
            val yLine = seaTop + (h - seaTop) * (0.14f + i * 0.14f)
            val lineStart = w * (0.55f - i * 0.05f)
            val lineEnd = w * (0.92f - i * 0.02f)
            drawLine(
                color = BakuGoldLight.copy(alpha = 0.24f),
                start = Offset(lineStart, yLine),
                end = Offset(lineEnd, yLine),
                strokeWidth = 1.5.dp.toPx()
            )
        }

        val skylinePath = Path().apply {
            moveTo(0f, seaTop)
            lineTo(0f, seaTop - h * 0.04f)
            lineTo(w * 0.08f, seaTop - h * 0.04f)
            lineTo(w * 0.08f, seaTop - h * 0.075f)
            lineTo(w * 0.15f, seaTop - h * 0.075f)
            lineTo(w * 0.15f, seaTop - h * 0.035f)
            lineTo(w * 0.32f, seaTop - h * 0.035f)
            lineTo(w * 0.35f, seaTop - h * 0.055f)
            lineTo(w * 0.45f, seaTop - h * 0.055f)
            lineTo(w * 0.48f, seaTop - h * 0.025f)
            lineTo(w, seaTop - h * 0.025f)
            lineTo(w, seaTop)
            close()
        }
        drawPath(path = skylinePath, color = BakuSkyline)

        fun drawFlameTower(baseX: Float, baseWidth: Float, height: Float, leanRight: Float, glowAlpha: Float) {
            val towerPath = Path().apply {
                moveTo(baseX - baseWidth * 0.5f, seaTop - h * 0.02f)
                quadraticTo(
                    baseX - baseWidth * 0.45f,
                    seaTop - height * 0.55f,
                    baseX + leanRight,
                    seaTop - height
                )
                quadraticTo(
                    baseX + baseWidth * 0.42f,
                    seaTop - height * 0.52f,
                    baseX + baseWidth * 0.5f,
                    seaTop - h * 0.02f
                )
                close()
            }
            drawPath(
                path = towerPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        BakuAmberFlame.copy(alpha = glowAlpha),
                        BakuGold.copy(alpha = 0.32f),
                        BakuSkyline
                    ),
                    startY = seaTop - height,
                    endY = seaTop
                )
            )
            drawPath(
                path = towerPath,
                color = BakuGoldLight.copy(alpha = 0.36f),
                style = Stroke(width = 1.dp.toPx())
            )
        }

        drawFlameTower(w * 0.69f, w * 0.075f, h * 0.15f, -w * 0.006f, 0.36f)
        drawFlameTower(w * 0.78f, w * 0.09f, h * 0.195f, w * 0.008f, 0.46f)
        drawFlameTower(w * 0.875f, w * 0.072f, h * 0.135f, w * 0.014f, 0.34f)

        drawLine(
            color = BakuGold.copy(alpha = 0.25f),
            start = Offset(0f, seaTop),
            end = Offset(w, seaTop),
            strokeWidth = 1.dp.toPx()
        )
    }
}

@Composable
fun OrnateGoldCard(
    modifier: Modifier = Modifier,
    isHighlighted: Boolean = false,
    backgroundColor: Color = BakuNavyCard.copy(alpha = 0.90f),
    content: @Composable BoxScope.() -> Unit
) {
    val borderColor = if (isHighlighted) BakuGoldLight else BakuGoldSoft.copy(alpha = 0.55f)
    val borderWidth = if (isHighlighted) 1.5.dp else 1.dp

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = backgroundColor,
        border = BorderStroke(borderWidth, borderColor),
        shadowElevation = if (isHighlighted) 8.dp else 2.dp
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val corner = 8.dp.toPx()
                val strokeColor = BakuGold.copy(alpha = if (isHighlighted) 0.55f else 0.25f)
                val s = 1.dp.toPx()
                drawLine(strokeColor, Offset(corner, 4.dp.toPx()), Offset(corner + 12.dp.toPx(), 4.dp.toPx()), s)
                drawLine(
                    strokeColor,
                    Offset(size.width - corner - 12.dp.toPx(), size.height - 4.dp.toPx()),
                    Offset(size.width - corner, size.height - 4.dp.toPx()),
                    s
                )
            }
            content()
        }
    }
}

@Composable
fun TopResourceBar(
    coins: Int,
    currentStreak: Int,
    onSettingsClick: () -> Unit,
    onCoinsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ResourcePill(
                icon = Icons.Rounded.MonetizationOn,
                iconTint = BakuGoldLight,
                value = coins.toString(),
                contentDesc = stringResource(R.string.cd_coins),
                onClick = onCoinsClick,
                modifier = Modifier.testTag("coins_pill")
            )
            ResourcePill(
                icon = Icons.Rounded.LocalFireDepartment,
                iconTint = StreakFlame,
                value = "$currentStreak",
                contentDesc = stringResource(R.string.cd_streak),
                onClick = null,
                modifier = Modifier.testTag("streak_pill")
            )
        }

        Text(
            text = "Söz Dünyası",
            style = MaterialTheme.typography.titleMedium.copy(
                color = BakuGoldLight,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.4.sp
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        IconButton(
            onClick = onSettingsClick,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .size(40.dp)
                .clip(CircleShape)
                .background(BakuNavySurface.copy(alpha = 0.85f))
                .border(1.dp, BakuGoldSoft.copy(alpha = 0.5f), CircleShape)
                .testTag("settings_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.Settings,
                contentDescription = stringResource(R.string.cd_settings),
                tint = BakuGoldLight,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun ResourcePill(
    icon: ImageVector,
    iconTint: Color,
    value: String,
    contentDesc: String,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val clickableMod = if (onClick != null) {
        Modifier.clickable(onClick = onClick)
    } else Modifier

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(BakuNavySurface.copy(alpha = 0.9f))
            .border(1.dp, BakuGoldSoft.copy(alpha = 0.55f), RoundedCornerShape(50))
            .then(clickableMod)
            .padding(horizontal = 9.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDesc,
            tint = iconTint,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(
                color = BakuIvory,
                fontSize = 12.sp
            ),
            maxLines = 1
        )
    }
}

@Composable
fun SozBottomNavBar(
    currentTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = BakuNavyDeep.copy(alpha = 0.96f),
        border = BorderStroke(1.dp, BakuGoldSoft.copy(alpha = 0.35f)),
        shadowElevation = 12.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavTabItem(
                label = stringResource(R.string.nav_play),
                icon = Icons.Rounded.Explore,
                selected = currentTab == MainTab.OYNA,
                testTag = "tab_oyna",
                onClick = { onSelectTab(MainTab.OYNA) },
                modifier = Modifier.weight(1f)
            )
            NavTabItem(
                label = stringResource(R.string.nav_library),
                icon = Icons.Rounded.AutoStories,
                selected = currentTab == MainTab.KITABXANA,
                testTag = "tab_kitabxana",
                onClick = { onSelectTab(MainTab.KITABXANA) },
                modifier = Modifier.weight(1f)
            )
            NavTabItem(
                label = stringResource(R.string.nav_social),
                icon = Icons.Rounded.Groups,
                selected = currentTab == MainTab.SOSIAL,
                testTag = "tab_sosial",
                onClick = { onSelectTab(MainTab.SOSIAL) },
                modifier = Modifier.weight(1f)
            )
            NavTabItem(
                label = stringResource(R.string.nav_store),
                icon = Icons.Rounded.Storefront,
                selected = currentTab == MainTab.MAGAZA,
                testTag = "tab_magaza",
                onClick = { onSelectTab(MainTab.MAGAZA) },
                modifier = Modifier.weight(1f)
            )
            NavTabItem(
                label = stringResource(R.string.nav_profile),
                icon = Icons.Rounded.Person,
                selected = currentTab == MainTab.PROFIL,
                testTag = "tab_profil",
                onClick = { onSelectTab(MainTab.PROFIL) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun NavTabItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = if (selected) BakuGold.copy(alpha = 0.16f) else Color.Transparent
    val contentColor = if (selected) BakuGoldLight else BakuMuted

    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 2.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = contentColor,
            modifier = Modifier.size(21.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = contentColor,
                fontSize = 10.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
