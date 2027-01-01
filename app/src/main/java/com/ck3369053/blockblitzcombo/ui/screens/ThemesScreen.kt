package com.ck3369053.blockblitzcombo.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ck3369053.blockblitzcombo.R
import com.ck3369053.blockblitzcombo.ads.AdBannerView
import com.ck3369053.blockblitzcombo.ui.components.ArcadeBackground
import com.ck3369053.blockblitzcombo.ui.theme.BlockThemeId
import com.ck3369053.blockblitzcombo.ui.theme.LocalGameTheme
import com.ck3369053.blockblitzcombo.ui.theme.TextMuted
import com.ck3369053.blockblitzcombo.ui.theme.TextPrimary
import com.ck3369053.blockblitzcombo.ui.theme.TextSecondary
import com.ck3369053.blockblitzcombo.ui.theme.paletteFor

@Composable
fun ThemesScreen(
    activeTheme: BlockThemeId,
    unlockedThemes: Set<BlockThemeId>,
    highScore: Int,
    bannerAdUnitId: String,
    onSelectTheme: (BlockThemeId) -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalGameTheme.current

    ArcadeBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("themes_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = TextPrimary
                    )
                }
                Text(
                    text = stringResource(R.string.themes_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Unlock a new theme every 5,000 score milestone!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )

                BlockThemeId.entries.forEachIndexed { index, themeId ->
                    val themePalette = paletteFor(themeId)
                    val isUnlocked = themeId in unlockedThemes || highScore >= themeId.unlockScore
                    val isEquipped = themeId == activeTheme
                    val cardReveal = remember { Animatable(0f) }
                    LaunchedEffect(Unit) {
                        kotlinx.coroutines.delay(index * 45L)
                        cardReveal.animateTo(1f, tween(300, easing = FastOutSlowInEasing))
                    }

                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = themePalette.surface,
                        border = BorderStroke(
                            width = if (isEquipped) 2.dp else 1.dp,
                            color = if (isEquipped) themePalette.primaryAccent else themePalette.border
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                alpha = cardReveal.value
                                translationY = (1f - cardReveal.value) * 24f
                            }
                            .clip(RoundedCornerShape(22.dp))
                            .testTag("theme_card_${themeId.storageKey}")
                            .then(
                                if (isUnlocked) Modifier.clickable { onSelectTheme(themeId) }
                                else Modifier
                            )
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = themeId.displayName,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (isUnlocked) {
                                            themeId.description
                                        } else {
                                            stringResource(R.string.themes_locked_hint, themeId.unlockScore)
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextMuted
                                    )
                                }

                                when {
                                    isEquipped -> Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(themePalette.primaryAccent.copy(alpha = 0.2f))
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = themePalette.primaryAccent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            stringResource(R.string.themes_equipped),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = themePalette.primaryAccent
                                        )
                                    }
                                    isUnlocked -> Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = themePalette.primaryAccent
                                    ) {
                                        Text(
                                            stringResource(R.string.themes_equip),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = themePalette.bgDeep,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                        )
                                    }
                                    else -> Icon(
                                        Icons.Rounded.Lock,
                                        contentDescription = stringResource(R.string.cd_locked_theme),
                                        tint = TextMuted,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Live color-swatch preview bar
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                themePalette.blockColors.take(6).forEach { color ->
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(color)
                                            .border(1.dp, themePalette.border, RoundedCornerShape(8.dp))
                                    )
                                }
                                Spacer(modifier = Modifier.width(4.dp))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }

            // Bottom Banner Ad on Themes Screen
            AdBannerView(adUnitId = bannerAdUnitId)
        }
    }
}
