package com.ck3369053.blockblitzcombo.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.OndemandVideo
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ck3369053.blockblitzcombo.R
import com.ck3369053.blockblitzcombo.game.PlayerRank
import com.ck3369053.blockblitzcombo.ui.theme.BlockThemeId
import com.ck3369053.blockblitzcombo.ui.theme.LocalGameTheme
import com.ck3369053.blockblitzcombo.ui.theme.TextMuted
import com.ck3369053.blockblitzcombo.ui.theme.TextPrimary
import com.ck3369053.blockblitzcombo.ui.theme.TextSecondary
import com.ck3369053.blockblitzcombo.ui.theme.paletteFor
import com.ck3369053.blockblitzcombo.viewmodel.MilestoneDialog

@Composable
private fun ModalBackdrop(
    onDismiss: (() -> Unit)? = null,
    cardModifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val palette = LocalGameTheme.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.70f))
            .then(
                if (onDismiss != null) Modifier.clickable(onClick = onDismiss)
                else Modifier.clickable(enabled = false, onClick = {})
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = cardModifier
                .fillMaxWidth()
                .widthIn(max = 370.dp)
                .clickable(enabled = false, onClick = {}),
            shape = RoundedCornerShape(28.dp),
            color = palette.surface,
            border = BorderStroke(1.5.dp, palette.border),
            shadowElevation = 18.dp
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                content()
            }
        }
    }
}

@Composable
fun PauseDialog(
    score: Int,
    highScore: Int,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onThemes: () -> Unit,
    onMainMenu: () -> Unit
) {
    val palette = LocalGameTheme.current
    val popScale = remember { Animatable(0.9f) }
    LaunchedEffect(Unit) {
        popScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
        )
    }

    ModalBackdrop(
        onDismiss = onResume,
        cardModifier = Modifier.graphicsLayer {
            scaleX = popScale.value
            scaleY = popScale.value
        }
    ) {
        Text(
            text = stringResource(R.string.dialog_paused_title),
            style = MaterialTheme.typography.headlineLarge,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(14.dp))

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = palette.surfaceHigh,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        stringResource(R.string.game_score_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                    Text(
                        score.toString(),
                        style = MaterialTheme.typography.headlineMedium,
                        color = palette.primaryAccent,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        stringResource(R.string.game_best_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                    Text(
                        highScore.toString(),
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.tertiaryAccent,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Button(
            onClick = onResume,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = palette.primaryAccent,
                contentColor = palette.bgDeep
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("pause_resume_button")
        ) {
            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.dialog_resume), style = MaterialTheme.typography.labelLarge)
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedButton(
            onClick = onRestart,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("pause_restart_button")
        ) {
            Icon(Icons.Rounded.Refresh, contentDescription = null, tint = TextPrimary)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.dialog_restart), color = TextPrimary)
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedButton(
            onClick = onThemes,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("pause_themes_button")
        ) {
            Icon(Icons.Rounded.Palette, contentDescription = null, tint = palette.tertiaryAccent)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.dialog_themes), color = TextPrimary)
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedButton(
            onClick = onMainMenu,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("pause_menu_button")
        ) {
            Icon(Icons.Rounded.Home, contentDescription = null, tint = TextSecondary)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.dialog_main_menu), color = TextSecondary)
        }
    }
}

@Composable
fun GameOverDialog(
    score: Int,
    highScore: Int,
    isNewBest: Boolean,
    rank: PlayerRank,
    linesCleared: Int,
    bestCombo: Int,
    precisionCount: Int,
    canRevive: Boolean,
    onRetry: () -> Unit,
    onWatchAdRevive: () -> Unit,
    onShareScore: () -> Unit,
    onMainMenu: () -> Unit
) {
    val palette = LocalGameTheme.current
    val shakeX = remember { Animatable(0f) }
    val popScale = remember { Animatable(0.88f) }

    LaunchedEffect(Unit) {
        popScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
        )
        if (!isNewBest) {
            listOf(16f, -14f, 10f, -8f, 4f, 0f).forEach { target ->
                shakeX.animateTo(target, tween(durationMillis = 48))
            }
        }
    }

    ModalBackdrop(
        cardModifier = Modifier.graphicsLayer {
            translationX = shakeX.value
            scaleX = popScale.value
            scaleY = popScale.value
        }
    ) {
        Icon(
            imageVector = if (isNewBest) Icons.Rounded.EmojiEvents else Icons.Rounded.LocalFireDepartment,
            contentDescription = null,
            tint = if (isNewBest) palette.tertiaryAccent else palette.dangerAccent,
            modifier = Modifier.size(52.dp)
        )
        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = stringResource(R.string.dialog_game_over_title),
            style = MaterialTheme.typography.headlineLarge,
            color = TextPrimary,
            textAlign = TextAlign.Center
        )

        if (isNewBest) {
            Text(
                text = stringResource(R.string.dialog_new_best),
                style = MaterialTheme.typography.titleMedium,
                color = palette.tertiaryAccent
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = palette.primaryAccent.copy(alpha = 0.18f),
            border = BorderStroke(1.dp, palette.primaryAccent)
        ) {
            Text(
                text = stringResource(R.string.dialog_rank_achieved, rank.title),
                style = MaterialTheme.typography.labelLarge,
                color = palette.primaryAccent,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = palette.surfaceHigh,
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(stringResource(R.string.game_score_label), style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        Text(score.toString(), style = MaterialTheme.typography.headlineLarge, color = palette.primaryAccent, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(stringResource(R.string.game_best_label), style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        Text(highScore.toString(), style = MaterialTheme.typography.headlineMedium, color = palette.tertiaryAccent)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MiniStat("Lines", linesCleared.toString())
                    MiniStat("Max Combo", "${bestCombo}×")
                    MiniStat("Precision", precisionCount.toString())
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Rewarded Ad Revive button (once per game)
        if (canRevive) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.horizontalGradient(listOf(palette.secondaryAccent, palette.tertiaryAccent)))
                    .testTag("watch_ad_revive_button")
                    .clickable(onClick = onWatchAdRevive),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.OndemandVideo, contentDescription = null, tint = palette.bgDeep, modifier = Modifier.size(20.dp))
                        Text(
                            stringResource(R.string.dialog_watch_ad_revive),
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.bgDeep,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        stringResource(R.string.dialog_revive_subtitle),
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.bgDeep.copy(alpha = 0.85f)
                    )
                }
            }
        } else {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = palette.surfaceHigh.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.dialog_revive_used),
                    style = MaterialTheme.typography.labelMedium,
                    color = TextMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 10.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = onRetry,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = palette.primaryAccent,
                contentColor = palette.bgDeep
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("game_over_retry_button")
        ) {
            Icon(Icons.Rounded.Refresh, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text(stringResource(R.string.dialog_retry), style = MaterialTheme.typography.labelLarge)
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onShareScore,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("share_score_button")
            ) {
                Icon(Icons.Rounded.Share, contentDescription = stringResource(R.string.cd_share), tint = TextPrimary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(5.dp))
                Text(stringResource(R.string.dialog_share_score), style = MaterialTheme.typography.labelMedium, color = TextPrimary)
            }
            OutlinedButton(
                onClick = onMainMenu,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("game_over_menu_button")
            ) {
                Icon(Icons.Rounded.Home, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(5.dp))
                Text("Menu", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            }
        }
    }
}

@Composable
fun ThemeUnlockedDialog(
    milestone: MilestoneDialog,
    onEquipTheme: (BlockThemeId) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalGameTheme.current
    ModalBackdrop(onDismiss = onDismiss) {
        Icon(
            Icons.Rounded.AutoAwesome,
            contentDescription = null,
            tint = palette.tertiaryAccent,
            modifier = Modifier.size(52.dp)
        )
        Spacer(modifier = Modifier.height(10.dp))

        when (milestone) {
            is MilestoneDialog.ThemeUnlocked -> {
                val preview = paletteFor(milestone.themeId)
                Text(
                    stringResource(R.string.dialog_theme_unlocked_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.tertiaryAccent,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    milestone.themeId.displayName,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    preview.blockColors.take(5).forEach { color ->
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(color)
                                .border(1.dp, preview.border, RoundedCornerShape(8.dp))
                        )
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
                Button(
                    onClick = { onEquipTheme(milestone.themeId) },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = preview.primaryAccent,
                        contentColor = preview.bgDeep
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("equip_unlocked_theme_button")
                ) {
                    Text(stringResource(R.string.dialog_equip_now), style = MaterialTheme.typography.labelLarge)
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text(stringResource(R.string.dialog_keep_playing), color = TextSecondary)
                }
            }

            is MilestoneDialog.BonusPowerUp -> {
                Text(
                    stringResource(R.string.dialog_milestone_bonus_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.tertiaryAccent,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    stringResource(R.string.dialog_milestone_bonus_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(18.dp))
                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.primaryAccent,
                        contentColor = palette.bgDeep
                    ),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text(stringResource(R.string.dialog_keep_playing), style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun MiniStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
        Text(value, style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun AdLoadingOverlay() {
    val palette = LocalGameTheme.current
    ModalBackdrop {
        CircularProgressIndicator(color = palette.primaryAccent, modifier = Modifier.size(44.dp))
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.dialog_ad_loading),
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary
        )
    }
}
