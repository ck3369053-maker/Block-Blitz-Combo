package com.ck3369053.blockblitzcombo.ui.screens

import android.app.Activity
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.OndemandVideo
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.ck3369053.blockblitzcombo.R
import com.ck3369053.blockblitzcombo.ads.AdBannerView
import com.ck3369053.blockblitzcombo.ads.AdManager
import com.ck3369053.blockblitzcombo.data.AppPreferences
import com.ck3369053.blockblitzcombo.game.DailyMissionDefinition
import com.ck3369053.blockblitzcombo.game.PlayerRank
import com.ck3369053.blockblitzcombo.game.PowerUpType
import com.ck3369053.blockblitzcombo.ui.components.ArcadeBackground
import com.ck3369053.blockblitzcombo.ui.theme.LocalGameTheme
import com.ck3369053.blockblitzcombo.ui.theme.TextMuted
import com.ck3369053.blockblitzcombo.ui.theme.TextPrimary
import com.ck3369053.blockblitzcombo.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun MainMenuScreen(
    preferences: AppPreferences,
    dailyMission: DailyMissionDefinition,
    adManager: AdManager,
    onPlay: () -> Unit,
    onOpenThemes: () -> Unit,
    onOpenSettings: () -> Unit,
    onClaimDailyMission: (multiplier: Int) -> Unit,
    onGrantBonusPowerUp: (PowerUpType) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val palette = LocalGameTheme.current
    val context = LocalContext.current
    val activity = context as? Activity
    val isAdLoading = adManager.isShowingAdLoadingOverlay.collectAsStateWithLifecycle().value
    val rank = PlayerRank.forScore(preferences.highScore)
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_combo_blitz_icon_1798694776658)
    } else null

    val missionComplete = preferences.missionProgress >= dailyMission.target
    val adUnavailableText = stringResource(R.string.dialog_ad_unavailable)

    val heroAnim = remember { Animatable(0f) }
    val cardAnim = remember { Animatable(0f) }
    val ctaAnim = remember { Animatable(0f) }
    val secondaryAnim = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch { heroAnim.animateTo(1f, tween(340, easing = FastOutSlowInEasing)) }
        launch {
            delay(70L)
            cardAnim.animateTo(1f, tween(340, easing = FastOutSlowInEasing))
        }
        launch {
            delay(140L)
            ctaAnim.animateTo(1f, tween(340, easing = FastOutSlowInEasing))
        }
        launch {
            delay(200L)
            secondaryAnim.animateTo(1f, tween(340, easing = FastOutSlowInEasing))
        }
    }

    ArcadeBackground {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .windowInsetsPadding(WindowInsets.navigationBars),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .widthIn(max = 520.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Top Stats Strip: Daily Streak flame, Coins, Best Score
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatPill(
                            icon = Icons.Rounded.LocalFireDepartment,
                            iconTint = palette.tertiaryAccent,
                            text = stringResource(R.string.menu_streak_days, preferences.dailyStreak)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatPill(
                                icon = Icons.Rounded.MonetizationOn,
                                iconTint = palette.tertiaryAccent,
                                text = stringResource(R.string.menu_coins, preferences.coins)
                            )
                            StatPill(
                                icon = Icons.Rounded.EmojiEvents,
                                iconTint = palette.primaryAccent,
                                text = preferences.highScore.toString()
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Hero Logo & Title
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.graphicsLayer {
                            alpha = heroAnim.value
                            translationY = (1f - heroAnim.value) * 28f
                        }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(96.dp)
                                .shadow(16.dp, RoundedCornerShape(24.dp), ambientColor = palette.primaryAccent, spotColor = palette.secondaryAccent)
                                .clip(RoundedCornerShape(24.dp))
                                .background(palette.surface)
                                .border(2.dp, palette.border, RoundedCornerShape(24.dp))
                        ) {
                            AsyncImage(
                                model = R.drawable.img_combo_blitz_icon_1798694776658,
                                contentDescription = stringResource(R.string.cd_game_logo),
                                placeholder = previewPainter,
                                error = previewPainter,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Text(
                                text = stringResource(R.string.menu_title_block),
                                style = MaterialTheme.typography.headlineLarge,
                                color = palette.primaryAccent
                            )
                            Text(
                                text = stringResource(R.string.menu_title_blitz),
                                style = MaterialTheme.typography.displayMedium,
                                color = palette.tertiaryAccent
                            )
                        }

                        Text(
                            text = stringResource(R.string.menu_subtitle),
                            style = MaterialTheme.typography.titleMedium,
                            color = TextSecondary,
                            fontWeight = FontWeight.SemiBold
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = palette.surfaceHigh,
                            border = BorderStroke(1.dp, palette.border)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = palette.primaryAccent,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "Rank: ${rank.title}  ·  Best: ${preferences.highScore}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextPrimary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Daily Challenge Mission Card
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                alpha = cardAnim.value
                                translationY = (1f - cardAnim.value) * 32f
                            }
                    ) {
                        DailyMissionCard(
                            mission = dailyMission,
                            progress = preferences.missionProgress,
                            isClaimed = preferences.missionClaimed,
                            isComplete = missionComplete,
                            onClaim = { onClaimDailyMission(1) },
                            onClaimDoubleWithAd = {
                                adManager.showRewardedAd(
                                    activity = activity,
                                    onRewardEarned = { onClaimDailyMission(2) },
                                    onUnavailable = { msg -> onShowMessage(msg.ifBlank { adUnavailableText }) }
                                )
                            },
                            onBonusPowerUpWithAd = {
                                adManager.showRewardedAd(
                                    activity = activity,
                                    onRewardEarned = {
                                        onGrantBonusPowerUp(dailyMission.powerUpReward)
                                        onShowMessage("+1 ${dailyMission.powerUpReward.label} earned!")
                                    },
                                    onUnavailable = { msg -> onShowMessage(msg.ifBlank { adUnavailableText }) }
                                )
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Primary PLAY CTA
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(68.dp)
                            .graphicsLayer {
                                alpha = ctaAnim.value
                                val s = 0.94f + 0.06f * ctaAnim.value
                                scaleX = s
                                scaleY = s
                                translationY = (1f - ctaAnim.value) * 26f
                            }
                            .shadow(14.dp, RoundedCornerShape(20.dp))
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(palette.primaryAccent, palette.secondaryAccent)
                                )
                            )
                            .testTag("play_button")
                            .clickable(onClick = onPlay)
                            .padding(horizontal = 22.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = palette.bgDeep,
                                modifier = Modifier.size(34.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.menu_play).uppercase(),
                                style = MaterialTheme.typography.headlineMedium,
                                color = palette.bgDeep,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Secondary actions row: Themes & Settings
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                alpha = secondaryAnim.value
                                translationY = (1f - secondaryAnim.value) * 24f
                            },
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MenuSecondaryButton(
                            icon = Icons.Rounded.Palette,
                            iconTint = palette.tertiaryAccent,
                            label = stringResource(R.string.menu_themes),
                            testTag = "themes_button",
                            onClick = onOpenThemes,
                            modifier = Modifier.weight(1f)
                        )
                        MenuSecondaryButton(
                            icon = Icons.Rounded.Settings,
                            iconTint = TextSecondary,
                            label = stringResource(R.string.menu_settings),
                            testTag = "settings_button",
                            onClick = onOpenSettings,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = stringResource(R.string.settings_offline_note),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Bottom Banner Ad
                AdBannerView(adUnitId = adManager.bannerAdUnitId)
            }

            if (isAdLoading) {
                AdLoadingOverlay()
            }
        }
    }
}

@Composable
private fun DailyMissionCard(
    mission: DailyMissionDefinition,
    progress: Int,
    isClaimed: Boolean,
    isComplete: Boolean,
    onClaim: () -> Unit,
    onClaimDoubleWithAd: () -> Unit,
    onBonusPowerUpWithAd: () -> Unit
) {
    val palette = LocalGameTheme.current
    val frac = (progress.toFloat() / mission.target.coerceAtLeast(1)).coerceIn(0f, 1f)

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = palette.surface,
        border = BorderStroke(
            width = if (isComplete && !isClaimed) 1.5.dp else 1.dp,
            color = if (isComplete && !isClaimed) palette.tertiaryAccent else palette.border
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("daily_mission_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.daily_challenge_title).uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.tertiaryAccent,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${progress.coerceAtMost(mission.target)} / ${mission.target}",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = mission.title,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(palette.surfaceHigh)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(frac)
                        .height(8.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(palette.primaryAccent, palette.tertiaryAccent)
                            )
                        )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Reward: ${mission.coinReward} Coins + 1 ${mission.powerUpReward.label}",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )

            Spacer(modifier = Modifier.height(10.dp))

            if (isClaimed) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = palette.primaryAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        stringResource(R.string.daily_claimed),
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.primaryAccent
                    )
                }
            } else if (isComplete) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onClaim,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.primaryAccent,
                            contentColor = palette.bgDeep
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("daily_claim_button")
                    ) {
                        Text(stringResource(R.string.daily_claim), style = MaterialTheme.typography.labelMedium)
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = palette.secondaryAccent.copy(alpha = 0.25f),
                        border = BorderStroke(1.dp, palette.secondaryAccent),
                        modifier = Modifier
                            .weight(1.2f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .testTag("daily_claim_2x_button")
                            .clickable(onClick = onClaimDoubleWithAd)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        ) {
                            Icon(
                                Icons.Rounded.OndemandVideo,
                                contentDescription = null,
                                tint = palette.tertiaryAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "2× (Ad)",
                                style = MaterialTheme.typography.labelLarge,
                                color = TextPrimary
                            )
                        }
                    }
                }
            } else {
                // Optional bonus power-up ad without falsely claiming today's mission early
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = palette.secondaryAccent.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, palette.secondaryAccent.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .testTag("daily_boost_ad_button")
                            .clickable(onClick = onBonusPowerUpWithAd)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                Icons.Rounded.OndemandVideo,
                                contentDescription = null,
                                tint = palette.secondaryAccent,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = stringResource(R.string.daily_bonus_powerup_ad, mission.powerUpReward.label),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatPill(
    icon: ImageVector,
    iconTint: Color,
    text: String
) {
    val palette = LocalGameTheme.current
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(17.dp))
            Text(text = text, style = MaterialTheme.typography.labelLarge, color = TextPrimary)
        }
    }
}

@Composable
private fun MenuSecondaryButton(
    icon: ImageVector,
    iconTint: Color,
    label: String,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalGameTheme.current
    Surface(
        modifier = modifier
            .height(56.dp)
            .clip(RoundedCornerShape(18.dp))
            .testTag(testTag)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(21.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(label, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        }
    }
}
