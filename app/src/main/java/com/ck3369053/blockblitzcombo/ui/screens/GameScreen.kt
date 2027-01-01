package com.ck3369053.blockblitzcombo.ui.screens

import android.app.Activity
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.OndemandVideo
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ck3369053.blockblitzcombo.R
import com.ck3369053.blockblitzcombo.ads.AdManager
import com.ck3369053.blockblitzcombo.game.BlockGrid
import com.ck3369053.blockblitzcombo.game.PowerUpType
import com.ck3369053.blockblitzcombo.game.TrayBlock
import com.ck3369053.blockblitzcombo.ui.components.ArcadeBackground
import com.ck3369053.blockblitzcombo.ui.components.ConfettiOverlay
import com.ck3369053.blockblitzcombo.ui.components.drawBevelBlock
import com.ck3369053.blockblitzcombo.ui.components.drawShapePreview
import com.ck3369053.blockblitzcombo.ui.theme.GameThemePalette
import com.ck3369053.blockblitzcombo.ui.theme.LocalGameTheme
import com.ck3369053.blockblitzcombo.ui.theme.TextMuted
import com.ck3369053.blockblitzcombo.ui.theme.TextPrimary
import com.ck3369053.blockblitzcombo.viewmodel.ClearFxStyle
import com.ck3369053.blockblitzcombo.viewmodel.ClearingCell
import com.ck3369053.blockblitzcombo.viewmodel.GamePhase
import com.ck3369053.blockblitzcombo.viewmodel.GameUiState
import com.ck3369053.blockblitzcombo.viewmodel.GameViewModel
import com.ck3369053.blockblitzcombo.viewmodel.ScorePopup
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.min
import kotlin.math.roundToInt

private val ValidGlowGreen = Color(0xFF10E7A2)
private val InvalidGlowRed = Color(0xFFFF4D6D)

private data class TraySlotGeometry(
    val slotOriginInRoot: Offset,
    val blockOriginInRoot: Offset,
    val trayCellSizePx: Float
)

private data class DragSession(
    val block: TrayBlock,
    val homeTopLeftUnscaled: Offset,
    val homeScale: Float,
    val pivotX: Float,
    val pivotY: Float,
    val isSettling: Boolean = false,
    val isSnappingToGrid: Boolean = false
)

private data class HoverPlacement(
    val anchorRow: Int,
    val anchorCol: Int,
    val isValid: Boolean,
    val previewRows: List<Int>,
    val previewCols: List<Int>
)

@Composable
fun GameScreen(
    viewModel: GameViewModel,
    adManager: AdManager,
    onNavigateThemes: () -> Unit,
    onNavigateMainMenu: () -> Unit
) {
    val palette = LocalGameTheme.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isAdLoading by adManager.isShowingAdLoadingOverlay.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = context as? Activity
    val scope = rememberCoroutineScope()
    val adUnavailableText = stringResource(R.string.dialog_ad_unavailable)

    LaunchedEffect(state.statusMessage) {
        if (state.statusMessage != null) {
            delay(2200L)
            viewModel.clearStatusMessage()
        }
    }

    BackHandler {
        when {
            state.activePowerUpMode != null -> viewModel.cancelTargeting()
            state.phase == GamePhase.Playing -> viewModel.togglePause()
            state.phase == GamePhase.Paused -> viewModel.resume()
            else -> onNavigateMainMenu()
        }
    }

    // Geometry coordinates in root space
    var rootOriginInWindow by remember { mutableStateOf(Offset.Zero) }
    var gridTopLeftInRoot by remember { mutableStateOf(Offset.Zero) }
    var gridSizePx by remember { mutableFloatStateOf(1f) }
    val slotGeometryMap = remember { mutableStateMapOf<Long, TraySlotGeometry>() }

    // GPU-accelerated zero-recomposition drag state
    var dragSession by remember { mutableStateOf<DragSession?>(null) }
    val currentDragPos = remember { mutableStateOf(Offset.Zero) }
    val settleAnimPos = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    val dragScaleAnim = remember { Animatable(1f) }
    val dragAlphaAnim = remember { Animatable(1f) }

    val cellSizePx = (gridSizePx / BlockGrid.SIZE).coerceAtLeast(1f)
    val density = LocalDensity.current
    val maxTrayCellPx = with(density) { 24.dp.toPx() }
    val trayPaddingPx = with(density) { 8.dp.toPx() }

    // Compute discrete landing cell ONLY when the dragged block crosses into a new grid cell
    val hoverPlacement by remember(state.grid, gridTopLeftInRoot, gridSizePx) {
        derivedStateOf {
            val session = dragSession ?: return@derivedStateOf null
            if (session.isSettling || gridSizePx <= 10f) return@derivedStateOf null

            val pos = currentDragPos.value
            val shape = session.block.shape
            val relX = pos.x - gridTopLeftInRoot.x
            val relY = pos.y - gridTopLeftInRoot.y
            val col = (relX / cellSizePx).roundToInt()
            val row = (relY / cellSizePx).roundToInt()

            val blockEndX = relX + shape.cols * cellSizePx
            val blockEndY = relY + shape.rows * cellSizePx
            val overlapsBoard = blockEndX > -cellSizePx * 0.25f &&
                relX < gridSizePx + cellSizePx * 0.25f &&
                blockEndY > -cellSizePx * 0.25f &&
                relY < gridSizePx + cellSizePx * 0.25f

            if (!overlapsBoard) return@derivedStateOf null

            val valid = state.grid.canPlace(shape, row, col)
            val clears = if (valid) state.grid.previewLineClears(shape, row, col) else null
            HoverPlacement(row, col, valid, clears?.first.orEmpty(), clears?.second.orEmpty())
        }
    }

    ArcadeBackground(showFloatingBlocks = false) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .onGloballyPositioned { rootOriginInWindow = it.positionInRoot() }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                GameTopBar(
                    state = state,
                    onPause = { viewModel.togglePause() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 500.dp)
                )

                Spacer(modifier = Modifier.height(6.dp))

                ComboStreakMeter(
                    state = state,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 500.dp)
                )

                Spacer(modifier = Modifier.weight(0.45f))

                // Targeting prompt / Combo banner / Status message
                Box(
                    modifier = Modifier
                        .height(34.dp)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    val activeTargeting = state.activePowerUpMode
                    if (activeTargeting != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = palette.tertiaryAccent.copy(alpha = 0.22f),
                                border = BorderStroke(1.dp, palette.tertiaryAccent)
                            ) {
                                Text(
                                    text = if (activeTargeting == PowerUpType.BOMB) {
                                        stringResource(R.string.game_bomb_hint)
                                    } else {
                                        stringResource(R.string.game_rainbow_hint)
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = palette.tertiaryAccent,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = palette.surfaceHigh,
                                border = BorderStroke(1.dp, palette.border),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable { viewModel.cancelTargeting() }
                            ) {
                                Text(
                                    text = stringResource(R.string.game_cancel_targeting),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextPrimary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    } else {
                        androidx.compose.animation.AnimatedVisibility(
                            visible = state.statusBanner != null,
                            enter = scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(),
                            exit = fadeOut() + scaleOut()
                        ) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = palette.tertiaryAccent.copy(alpha = 0.20f),
                                border = BorderStroke(1.dp, palette.tertiaryAccent)
                            ) {
                                Text(
                                    text = state.statusBanner.orEmpty(),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = palette.tertiaryAccent,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                                )
                            }
                        }
                        if (state.statusBanner == null && state.statusMessage != null) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = palette.surfaceHigh,
                                border = BorderStroke(1.dp, palette.primaryAccent.copy(alpha = 0.7f))
                            ) {
                                Text(
                                    text = state.statusMessage.orEmpty(),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = palette.primaryAccent,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // 8x8 Board Grid
                val borderColor = when (state.activePowerUpMode) {
                    PowerUpType.BOMB -> palette.dangerAccent
                    PowerUpType.RAINBOW -> palette.tertiaryAccent
                    else -> palette.border
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 460.dp)
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(22.dp))
                        .background(palette.surface)
                        .border(
                            if (state.activePowerUpMode != null) 2.5.dp else 2.dp,
                            borderColor,
                            RoundedCornerShape(22.dp)
                        )
                        .padding(8.dp)
                        .testTag("game_board_grid")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .onGloballyPositioned { coords ->
                                gridTopLeftInRoot = coords.positionInRoot() - rootOriginInWindow
                                gridSizePx = coords.size.width.toFloat()
                            }
                            .pointerInput(state.activePowerUpMode, gridSizePx) {
                                if (state.activePowerUpMode == null) return@pointerInput
                                detectTapGestures { tapOffset ->
                                    val cell = (size.width / BlockGrid.SIZE.toFloat()).coerceAtLeast(1f)
                                    val col = (tapOffset.x / cell).toInt().coerceIn(0, BlockGrid.SIZE - 1)
                                    val row = (tapOffset.y / cell).toInt().coerceIn(0, BlockGrid.SIZE - 1)
                                    viewModel.onGridCellTapped(row, col)
                                }
                            }
                    ) {
                        GameBoardCanvas(
                            grid = state.grid,
                            palette = palette,
                            draggingBlock = dragSession?.takeIf { !it.isSettling }?.block,
                            hover = hoverPlacement,
                            clearingCells = state.clearingCells,
                            modifier = Modifier.fillMaxSize()
                        )

                        state.scorePopups.forEach { popup ->
                            FloatingScorePopup(popup = popup, cellSizePx = cellSizePx, palette = palette)
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(0.45f))

                // 3-Block Tray — never clips the floating overlay (overlay lives in root Box with high zIndex!)
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = palette.surface,
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 480.dp)
                        .height(114.dp)
                        .testTag("block_tray")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        state.tray.forEach { trayBlock ->
                            val isHiddenInTray = trayBlock.isPlaced ||
                                dragSession?.block?.instanceId == trayBlock.instanceId

                            val currentPhase by rememberUpdatedState(state.phase)
                            val currentBlock by rememberUpdatedState(trayBlock)
                            val currentTargeting by rememberUpdatedState(state.activePowerUpMode)
                            val currentHover by rememberUpdatedState(hoverPlacement)
                            val currentGridOrigin by rememberUpdatedState(gridTopLeftInRoot)
                            val currentCellSize by rememberUpdatedState(cellSizePx)

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .padding(4.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        if (trayBlock.isPlaced) Color.Transparent
                                        else palette.surfaceHigh.copy(alpha = 0.45f)
                                    )
                                    .onGloballyPositioned { coords ->
                                        val origin = coords.positionInRoot() - rootOriginInWindow
                                        val w = coords.size.width.toFloat()
                                        val h = coords.size.height.toFloat()
                                        val innerW = (w - trayPaddingPx * 2f).coerceAtLeast(1f)
                                        val innerH = (h - trayPaddingPx * 2f).coerceAtLeast(1f)
                                        val s = trayBlock.shape
                                        val cSize = min(innerW / s.cols, innerH / s.rows)
                                            .coerceAtMost(maxTrayCellPx)
                                        val bOrigin = Offset(
                                            x = origin.x + (w - s.cols * cSize) / 2f,
                                            y = origin.y + (h - s.rows * cSize) / 2f
                                        )
                                        slotGeometryMap[trayBlock.instanceId] = TraySlotGeometry(
                                            slotOriginInRoot = origin,
                                            blockOriginInRoot = bOrigin,
                                            trayCellSizePx = cSize
                                        )
                                    }
                                    .pointerInput(trayBlock.instanceId, trayBlock.isPlaced) {
                                        if (trayBlock.isPlaced) return@pointerInput
                                        detectDragGestures(
                                            onDragStart = { startOffset ->
                                                if (currentPhase != GamePhase.Playing ||
                                                    currentTargeting != null ||
                                                    dragSession != null
                                                ) {
                                                    return@detectDragGestures
                                                }
                                                val geom = slotGeometryMap[currentBlock.instanceId]
                                                    ?: return@detectDragGestures
                                                val s = currentBlock.shape
                                                val trayW = (s.cols * geom.trayCellSizePx).coerceAtLeast(1f)
                                                val trayH = (s.rows * geom.trayCellSizePx).coerceAtLeast(1f)
                                                val gridW = s.cols * currentCellSize
                                                val gridH = s.rows * currentCellSize

                                                // Exact offset between finger touch point and block's top-left corner
                                                val pointerInRoot = geom.slotOriginInRoot + startOffset
                                                val touchOffset = pointerInRoot - geom.blockOriginInRoot
                                                val pivotX = (touchOffset.x / trayW).coerceIn(0f, 1f)
                                                val pivotY = (touchOffset.y / trayH).coerceIn(0f, 1f)

                                                // Place overlay so with initialScale = trayCell/gridCell around pivot,
                                                // the block appears at the EXACT tray pixel with zero jump or centering!
                                                val homeScale = (geom.trayCellSizePx / currentCellSize)
                                                    .coerceIn(0.2f, 1f)
                                                val homeTopLeftUnscaled = Offset(
                                                    x = pointerInRoot.x - pivotX * gridW,
                                                    y = pointerInRoot.y - pivotY * gridH
                                                )

                                                currentDragPos.value = homeTopLeftUnscaled
                                                dragSession = DragSession(
                                                    block = currentBlock,
                                                    homeTopLeftUnscaled = homeTopLeftUnscaled,
                                                    homeScale = homeScale,
                                                    pivotX = pivotX,
                                                    pivotY = pivotY
                                                )
                                                viewModel.onBlockPickup()

                                                scope.launch {
                                                    dragScaleAnim.snapTo(homeScale)
                                                    dragAlphaAnim.snapTo(1f)
                                                    launch {
                                                        dragScaleAnim.animateTo(
                                                            targetValue = 1.1f,
                                                            animationSpec = spring(
                                                                dampingRatio = Spring.DampingRatioLowBouncy,
                                                                stiffness = Spring.StiffnessHigh
                                                            )
                                                        )
                                                    }
                                                    launch {
                                                        dragAlphaAnim.animateTo(
                                                            targetValue = 0.85f,
                                                            animationSpec = tween(durationMillis = 80)
                                                        )
                                                    }
                                                }
                                            },
                                            onDrag = { change, dragAmount ->
                                                val active = dragSession
                                                if (active == null ||
                                                    active.isSettling ||
                                                    active.block.instanceId != currentBlock.instanceId
                                                ) {
                                                    return@detectDragGestures
                                                }
                                                change.consume()
                                                // Pure state delta update — rendered via graphicsLayer with zero layout pass!
                                                currentDragPos.value = currentDragPos.value + dragAmount
                                            },
                                            onDragEnd = {
                                                val active = dragSession
                                                if (active == null ||
                                                    active.isSettling ||
                                                    active.block.instanceId != currentBlock.instanceId
                                                ) {
                                                    return@detectDragGestures
                                                }
                                                val releasePos = currentDragPos.value
                                                val h = currentHover

                                                if (h != null && h.isValid) {
                                                    val snapTarget = Offset(
                                                        x = currentGridOrigin.x + h.anchorCol * currentCellSize,
                                                        y = currentGridOrigin.y + h.anchorRow * currentCellSize
                                                    )
                                                    dragSession = active.copy(isSettling = true, isSnappingToGrid = true)
                                                    scope.launch {
                                                        settleAnimPos.snapTo(releasePos)
                                                        val posJob = launch {
                                                            settleAnimPos.animateTo(
                                                                targetValue = snapTarget,
                                                                animationSpec = spring(
                                                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                                                    stiffness = Spring.StiffnessHigh
                                                                )
                                                            )
                                                        }
                                                        val scaleJob = launch {
                                                            dragScaleAnim.animateTo(
                                                                targetValue = 1.0f,
                                                                animationSpec = tween(durationMillis = 100)
                                                            )
                                                        }
                                                        val alphaJob = launch {
                                                            dragAlphaAnim.animateTo(
                                                                targetValue = 1.0f,
                                                                animationSpec = tween(durationMillis = 100)
                                                            )
                                                        }
                                                        posJob.join()
                                                        scaleJob.join()
                                                        alphaJob.join()
                                                        dragSession = null
                                                        viewModel.placeBlock(
                                                            active.block.instanceId,
                                                            h.anchorRow,
                                                            h.anchorCol
                                                        )
                                                    }
                                                } else {
                                                    if (h != null) {
                                                        viewModel.onInvalidDrop()
                                                    }
                                                    dragSession = active.copy(isSettling = true, isSnappingToGrid = false)
                                                    scope.launch {
                                                        settleAnimPos.snapTo(releasePos)
                                                        val posJob = launch {
                                                            settleAnimPos.animateTo(
                                                                targetValue = active.homeTopLeftUnscaled,
                                                                animationSpec = spring(
                                                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                                                    stiffness = Spring.StiffnessMedium
                                                                )
                                                            )
                                                        }
                                                        val scaleJob = launch {
                                                            dragScaleAnim.animateTo(
                                                                targetValue = active.homeScale,
                                                                animationSpec = tween(durationMillis = 180)
                                                            )
                                                        }
                                                        val alphaJob = launch {
                                                            dragAlphaAnim.animateTo(
                                                                targetValue = 1.0f,
                                                                animationSpec = tween(durationMillis = 180)
                                                            )
                                                        }
                                                        posJob.join()
                                                        scaleJob.join()
                                                        alphaJob.join()
                                                        dragSession = null
                                                    }
                                                }
                                            },
                                            onDragCancel = {
                                                val active = dragSession ?: return@detectDragGestures
                                                if (active.isSettling ||
                                                    active.block.instanceId != currentBlock.instanceId
                                                ) {
                                                    return@detectDragGestures
                                                }
                                                val releasePos = currentDragPos.value
                                                dragSession = active.copy(isSettling = true, isSnappingToGrid = false)
                                                scope.launch {
                                                    settleAnimPos.snapTo(releasePos)
                                                    val p = launch {
                                                        settleAnimPos.animateTo(
                                                            targetValue = active.homeTopLeftUnscaled,
                                                            animationSpec = spring(
                                                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                                                stiffness = Spring.StiffnessMedium
                                                            )
                                                        )
                                                    }
                                                    val s = launch { dragScaleAnim.animateTo(active.homeScale, tween(160)) }
                                                    val a = launch { dragAlphaAnim.animateTo(1f, tween(160)) }
                                                    p.join(); s.join(); a.join()
                                                    dragSession = null
                                                }
                                            }
                                        )
                                    }
                                    .testTag("tray_slot_${trayBlock.instanceId}"),
                                contentAlignment = Alignment.Center
                            ) {
                                if (!isHiddenInTray) {
                                    val fits = state.grid.canFitAnywhere(trayBlock.shape)
                                    val isMystery = trayBlock.shape.isMystery
                                    val sparklePhase = if (isMystery) rememberSparklePhase() else 0f

                                    Canvas(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(8.dp)
                                            .alpha(if (fits) 1f else 0.4f)
                                    ) {
                                        val s = trayBlock.shape
                                        val maxCell = min(size.width / s.cols, size.height / s.rows)
                                            .coerceAtMost(maxTrayCellPx)
                                        val origin = Offset(
                                            x = (size.width - s.cols * maxCell) / 2f,
                                            y = (size.height - s.rows * maxCell) / 2f
                                        )
                                        if (isMystery) {
                                            val glowCenter = Offset(origin.x + maxCell / 2f, origin.y + maxCell / 2f)
                                            drawCircle(
                                                color = Color(0xFFFFD54F).copy(alpha = 0.22f + 0.24f * sparklePhase),
                                                radius = maxCell * (0.72f + 0.16f * sparklePhase),
                                                center = glowCenter
                                            )
                                        }
                                        drawShapePreview(s, origin, maxCell, palette)
                                        if (isMystery) {
                                            val starAlpha = 0.45f + 0.55f * sparklePhase
                                            val r1 = maxCell * (0.14f + 0.08f * sparklePhase)
                                            val r2 = maxCell * (0.18f - 0.07f * sparklePhase)
                                            val p1 = Offset(origin.x + maxCell * 0.92f, origin.y + maxCell * 0.10f)
                                            val p2 = Offset(origin.x + maxCell * 0.08f, origin.y + maxCell * 0.88f)
                                            drawSparkleStar(p1, r1, Color(0xFFFFF7D1).copy(alpha = starAlpha))
                                            drawSparkleStar(p2, r2, Color(0xFFFFE082).copy(alpha = 1f - 0.4f * sparklePhase))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Bottom Power-Ups Bar + Shuffle (Ad)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 480.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PowerUpButton(
                        icon = Icons.Rounded.Whatshot,
                        label = stringResource(R.string.game_bomb),
                        count = state.bombCount,
                        isSelected = state.activePowerUpMode == PowerUpType.BOMB,
                        accent = palette.dangerAccent,
                        testTag = "powerup_bomb_button",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            if (state.bombCount > 0) {
                                viewModel.togglePowerUpTargeting(PowerUpType.BOMB)
                            } else {
                                adManager.showRewardedAd(
                                    activity = activity,
                                    onRewardEarned = { viewModel.grantPowerUpFromAd(PowerUpType.BOMB) },
                                    onUnavailable = { msg -> viewModel.showStatusMessage(msg.ifBlank { adUnavailableText }) }
                                )
                            }
                        }
                    )
                    PowerUpButton(
                        icon = Icons.Rounded.AutoAwesome,
                        label = stringResource(R.string.game_rainbow),
                        count = state.rainbowCount,
                        isSelected = state.activePowerUpMode == PowerUpType.RAINBOW,
                        accent = palette.tertiaryAccent,
                        testTag = "powerup_rainbow_button",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            if (state.rainbowCount > 0) {
                                viewModel.togglePowerUpTargeting(PowerUpType.RAINBOW)
                            } else {
                                adManager.showRewardedAd(
                                    activity = activity,
                                    onRewardEarned = { viewModel.grantPowerUpFromAd(PowerUpType.RAINBOW) },
                                    onUnavailable = { msg -> viewModel.showStatusMessage(msg.ifBlank { adUnavailableText }) }
                                )
                            }
                        }
                    )
                    PowerUpButton(
                        icon = Icons.Rounded.CleaningServices,
                        label = stringResource(R.string.game_clear_rows),
                        count = state.clearRowsCount,
                        isSelected = false,
                        accent = palette.primaryAccent,
                        testTag = "powerup_clear_rows_button",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            if (state.clearRowsCount > 0) {
                                viewModel.togglePowerUpTargeting(PowerUpType.CLEAR_BOTTOM_TWO)
                            } else {
                                adManager.showRewardedAd(
                                    activity = activity,
                                    onRewardEarned = { viewModel.grantPowerUpFromAd(PowerUpType.CLEAR_BOTTOM_TWO) },
                                    onUnavailable = { msg -> viewModel.showStatusMessage(msg.ifBlank { adUnavailableText }) }
                                )
                            }
                        }
                    )
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = palette.secondaryAccent.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, palette.secondaryAccent.copy(alpha = 0.75f)),
                        modifier = Modifier
                            .height(54.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .testTag("shuffle_ad_button")
                            .clickable(enabled = state.phase == GamePhase.Playing) {
                                adManager.showRewardedAd(
                                    activity = activity,
                                    onRewardEarned = { viewModel.shuffleCurrentTray() },
                                    onUnavailable = { msg -> viewModel.showStatusMessage(msg.ifBlank { adUnavailableText }) }
                                )
                            }
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Rounded.Shuffle, contentDescription = stringResource(R.string.cd_shuffle), tint = palette.secondaryAccent, modifier = Modifier.size(18.dp))
                            Text("Ad", style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
            }

            // High-zIndex GPU-accelerated dragged block overlay (ZERO recomposition per frame!)
            dragSession?.let { session ->
                DraggedBlockOverlay(
                    session = session,
                    cellSizePx = cellSizePx,
                    palette = palette,
                    dragPosState = currentDragPos,
                    settlePos = settleAnimPos,
                    scaleAnim = dragScaleAnim,
                    alphaAnim = dragAlphaAnim,
                    modifier = Modifier.zIndex(100f)
                )
            }

            if (state.showConfetti) {
                ConfettiOverlay(
                    triggerToken = state.confettiToken,
                    modifier = Modifier.zIndex(150f)
                )
            }

            // Modals
            when (val phase = state.phase) {
                GamePhase.Playing -> Unit
                GamePhase.Paused -> PauseDialog(
                    score = state.score,
                    highScore = state.highScore,
                    onResume = { viewModel.resume() },
                    onRestart = { viewModel.startNewGame() },
                    onThemes = onNavigateThemes,
                    onMainMenu = onNavigateMainMenu
                )
                is GamePhase.GameOver -> GameOverDialog(
                    score = state.score,
                    highScore = state.highScore,
                    isNewBest = state.isNewBest,
                    rank = state.rank,
                    linesCleared = state.totalLinesCleared,
                    bestCombo = state.bestComboStreak,
                    precisionCount = state.precisionCount,
                    canRevive = !state.hasRevivedThisGame,
                    onRetry = {
                        if (phase.shouldShowInterstitial) {
                            adManager.showInterstitialIfReady(activity) { viewModel.startNewGame() }
                        } else {
                            viewModel.startNewGame()
                        }
                    },
                    onWatchAdRevive = {
                        adManager.showRewardedAd(
                            activity = activity,
                            onRewardEarned = { viewModel.reviveClearBottomTwo() },
                            onUnavailable = { msg -> viewModel.showStatusMessage(msg.ifBlank { adUnavailableText }) }
                        )
                    },
                    onShareScore = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(
                                Intent.EXTRA_TEXT,
                                "I scored ${state.score} points and reached Rank ${state.rank.title} in Block Blitz: Combo Puzzle! Can you beat my score?"
                            )
                        }
                        runCatching { context.startActivity(Intent.createChooser(shareIntent, "Share Score")) }
                    },
                    onMainMenu = {
                        if (phase.shouldShowInterstitial) {
                            adManager.showInterstitialIfReady(activity) { onNavigateMainMenu() }
                        } else {
                            onNavigateMainMenu()
                        }
                    }
                )
            }

            state.milestoneDialog?.let { milestone ->
                ThemeUnlockedDialog(
                    milestone = milestone,
                    onEquipTheme = { viewModel.equipUnlockedTheme(it) },
                    onDismiss = { viewModel.dismissMilestoneDialog() }
                )
            }

            if (isAdLoading) {
                AdLoadingOverlay()
            }
        }
    }
}

/**
 * Isolated overlay composable whose position, 1.1x lift scale, and 0.85 alpha run purely inside
 * [graphicsLayer] on the GPU RenderNode so dragging triggers zero layout or recomposition passes.
 */
@Composable
private fun DraggedBlockOverlay(
    session: DragSession,
    cellSizePx: Float,
    palette: GameThemePalette,
    dragPosState: MutableState<Offset>,
    settlePos: Animatable<Offset, *>,
    scaleAnim: Animatable<Float, *>,
    alphaAnim: Animatable<Float, *>,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val shape = session.block.shape
    val widthDp = with(density) { (shape.cols * cellSizePx).toDp() }
    val heightDp = with(density) { (shape.rows * cellSizePx).toDp() }

    Canvas(
        modifier = modifier
            .size(widthDp, heightDp)
            .graphicsLayer {
                val p = if (session.isSettling) settlePos.value else dragPosState.value
                translationX = p.x
                translationY = p.y
                scaleX = scaleAnim.value
                scaleY = scaleAnim.value
                alpha = alphaAnim.value
                transformOrigin = TransformOrigin(session.pivotX, session.pivotY)
            }
    ) {
        drawShapePreview(
            shape = shape,
            originOffset = Offset.Zero,
            cellSize = cellSizePx,
            palette = palette,
            alpha = 1f,
            isHighlighted = !session.isSettling || session.isSnappingToGrid
        )
    }
}

@Composable
private fun GameTopBar(
    state: GameUiState,
    onPause: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalGameTheme.current
    val rankProgress by animateFloatAsState(
        targetValue = state.rank.progressInRank(state.score),
        animationSpec = tween(260),
        label = "rank_progress"
    )
    val nextRank = state.rank.nextRank()

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = palette.surfaceHigh,
            border = BorderStroke(1.dp, palette.primaryAccent.copy(alpha = 0.6f)),
            modifier = Modifier.weight(1.1f)
        ) {
            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = state.rank.title.uppercase(),
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.primaryAccent,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    nextRank?.let {
                        Text(
                            text = "→ ${it.title}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                            maxLines = 1
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(palette.emptyCell)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(rankProgress)
                            .height(5.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Brush.horizontalGradient(listOf(palette.primaryAccent, palette.tertiaryAccent)))
                    )
                }
            }
        }

        HudBox(
            label = stringResource(R.string.game_score_label),
            value = state.score.toString(),
            valueColor = TextPrimary,
            modifier = Modifier.weight(0.95f)
        )

        HudBox(
            label = stringResource(R.string.game_best_label),
            value = state.highScore.toString(),
            valueColor = palette.tertiaryAccent,
            modifier = Modifier.weight(0.95f)
        )

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = palette.surfaceHigh,
            border = BorderStroke(1.dp, palette.border)
        ) {
            IconButton(
                onClick = onPause,
                modifier = Modifier.testTag("pause_button")
            ) {
                Icon(Icons.Rounded.Pause, contentDescription = stringResource(R.string.cd_pause), tint = TextPrimary)
            }
        }
    }
}

@Composable
private fun HudBox(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    val palette = LocalGameTheme.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted, maxLines = 1)
            Text(value, style = MaterialTheme.typography.titleLarge, color = valueColor, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}

@Composable
private fun ComboStreakMeter(
    state: GameUiState,
    modifier: Modifier = Modifier
) {
    val palette = LocalGameTheme.current
    val mult = state.scoringState.comboMultiplier
    val streakActive = state.scoringState.isStreakBonusActive
    val meterFrac by animateFloatAsState(
        targetValue = (state.scoringState.consecutiveClearMoves / 4f).coerceIn(0f, 1f),
        animationSpec = tween(250),
        label = "combo_meter"
    )

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                Icons.Rounded.LocalFireDepartment,
                contentDescription = null,
                tint = if (state.scoringState.consecutiveClearMoves > 0) palette.tertiaryAccent else TextMuted,
                modifier = Modifier.size(16.dp)
            )
            val multText = if (mult % 1f == 0f) "×${mult.toInt()}" else "×$mult"
            Text(
                text = "COMBO $multText",
                style = MaterialTheme.typography.labelSmall,
                color = if (mult > 1f) palette.tertiaryAccent else TextMuted,
                fontWeight = FontWeight.Bold
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .height(6.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(palette.surfaceHigh)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(meterFrac)
                    .height(6.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Brush.horizontalGradient(listOf(palette.primaryAccent, palette.tertiaryAccent)))
            )
        }

        if (streakActive) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = palette.tertiaryAccent.copy(alpha = 0.22f),
                border = BorderStroke(1.dp, palette.tertiaryAccent)
            ) {
                Text(
                    text = "1.5× (${state.scoringState.streakBonusMovesLeft})",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.tertiaryAccent,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        } else {
            Text(
                text = "NEXT: ${state.nextMilestoneScore}",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
        }
    }
}

@Composable
private fun PowerUpButton(
    icon: ImageVector,
    label: String,
    count: Int,
    isSelected: Boolean,
    accent: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalGameTheme.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = when {
            isSelected -> accent.copy(alpha = 0.30f)
            count > 0 -> palette.surfaceHigh
            else -> palette.surface.copy(alpha = 0.85f)
        },
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) accent else if (count > 0) palette.border else accent.copy(alpha = 0.45f)
        ),
        modifier = modifier
            .height(54.dp)
            .clip(RoundedCornerShape(14.dp))
            .testTag(testTag)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = if (count > 0) icon else Icons.Rounded.OndemandVideo,
                    contentDescription = label,
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = if (count > 0) "×$count" else "Ad",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (count > 0) TextPrimary else accent,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun GameBoardCanvas(
    grid: BlockGrid,
    palette: GameThemePalette,
    draggingBlock: TrayBlock?,
    hover: HoverPlacement?,
    clearingCells: List<ClearingCell>,
    modifier: Modifier = Modifier
) {
    val clearProgressMap = remember { mutableStateMapOf<Long, Animatable<Float, *>>() }
    val activeTokens = clearingCells.map { it.token }.distinct()

    LaunchedEffect(activeTokens) {
        activeTokens.forEach { token ->
            if (token !in clearProgressMap) {
                val anim = Animatable(0f)
                clearProgressMap[token] = anim
                anim.animateTo(1f, tween(durationMillis = 420, easing = FastOutSlowInEasing))
            }
        }
        clearProgressMap.keys.filterNot { it in activeTokens }.forEach { clearProgressMap.remove(it) }
    }

    val previewRows = hover?.previewRows?.toSet().orEmpty()
    val previewCols = hover?.previewCols?.toSet().orEmpty()
    val hoverCells = if (hover != null && draggingBlock != null) {
        draggingBlock.shape.cells.map { it.row + hover.anchorRow to it.col + hover.anchorCol }.toSet()
    } else emptySet()

    Canvas(modifier = modifier) {
        val cellSize = size.width / BlockGrid.SIZE
        val pad = cellSize * 0.06f
        val corner = CornerRadius(cellSize * 0.18f, cellSize * 0.18f)

        for (r in 0 until BlockGrid.SIZE) {
            for (c in 0 until BlockGrid.SIZE) {
                val topLeft = Offset(c * cellSize, r * cellSize)
                val colorId = grid.get(r, c)
                val willClear = r in previewRows || c in previewCols
                val isHoverCell = (r to c) in hoverCells

                drawRoundRect(
                    color = palette.emptyCell,
                    topLeft = Offset(topLeft.x + pad, topLeft.y + pad),
                    size = Size(cellSize - pad * 2f, cellSize - pad * 2f),
                    cornerRadius = corner
                )
                drawRoundRect(
                    color = if (willClear) palette.tertiaryAccent.copy(alpha = 0.72f) else palette.emptyCellBorder,
                    topLeft = Offset(topLeft.x + pad, topLeft.y + pad),
                    size = Size(cellSize - pad * 2f, cellSize - pad * 2f),
                    cornerRadius = corner,
                    style = Stroke(width = 1.dp.toPx())
                )

                if (colorId > 0) {
                    drawBevelBlock(
                        topLeft = topLeft,
                        cellSize = cellSize,
                        color = if (willClear) palette.tertiaryAccent else palette.blockColorForId(colorId),
                        alpha = if (willClear) 0.92f else 1f,
                        isHighlighted = willClear,
                        isMystery = colorId == GameThemePalette.MYSTERY_COLOR_ID,
                        isRainbow = colorId == GameThemePalette.RAINBOW_COLOR_ID
                    )
                }

                if (isHoverCell && draggingBlock != null && hover != null) {
                    val glowColor = if (hover.isValid) ValidGlowGreen else InvalidGlowRed
                    drawRoundRect(
                        color = glowColor.copy(alpha = if (hover.isValid) 0.42f else 0.36f),
                        topLeft = Offset(topLeft.x + pad, topLeft.y + pad),
                        size = Size(cellSize - pad * 2f, cellSize - pad * 2f),
                        cornerRadius = corner
                    )
                    drawRoundRect(
                        color = glowColor.copy(alpha = 0.95f),
                        topLeft = Offset(topLeft.x + pad, topLeft.y + pad),
                        size = Size(cellSize - pad * 2f, cellSize - pad * 2f),
                        cornerRadius = corner,
                        style = Stroke(width = 2.dp.toPx())
                    )
                }
            }
        }

        clearingCells.forEach { cell ->
            val progress = clearProgressMap[cell.token]?.value ?: 0f
            val flashAlpha = if (progress < 0.30f) (1f - progress / 0.30f) * 0.9f else 0f
            val shrink = ((progress - 0.14f) / 0.86f).coerceIn(0f, 1f)
            val scale = when (cell.style) {
                ClearFxStyle.BOMB_BLAST -> (1.18f - shrink * 1.1f).coerceAtLeast(0.05f)
                ClearFxStyle.MYSTERY_SPARKLE -> (1.0f + progress * 0.35f) * (1f - shrink * 0.85f)
                ClearFxStyle.LINE -> (1f - shrink * 0.85f).coerceAtLeast(0.05f)
            }
            val alpha = (1f - shrink).coerceIn(0f, 1f)
            val topLeft = Offset(cell.offset.col * cellSize, cell.offset.row * cellSize)

            drawBevelBlock(
                topLeft = topLeft,
                cellSize = cellSize,
                color = when (cell.style) {
                    ClearFxStyle.BOMB_BLAST -> Color(0xFFFF7A2F)
                    ClearFxStyle.MYSTERY_SPARKLE -> Color(0xFFFFE066)
                    ClearFxStyle.LINE -> palette.blockColorForId(cell.colorId)
                },
                alpha = alpha,
                scale = scale,
                isMystery = cell.style == ClearFxStyle.MYSTERY_SPARKLE
            )
            if (flashAlpha > 0f) {
                drawRoundRect(
                    color = Color.White.copy(alpha = flashAlpha),
                    topLeft = Offset(topLeft.x + pad, topLeft.y + pad),
                    size = Size(cellSize - pad * 2f, cellSize - pad * 2f),
                    cornerRadius = corner
                )
            }
        }
    }
}

@Composable
private fun FloatingScorePopup(
    popup: ScorePopup,
    cellSizePx: Float,
    palette: GameThemePalette
) {
    val anim = remember(popup.id) { Animatable(0f) }
    LaunchedEffect(popup.id) {
        anim.animateTo(1f, tween(durationMillis = 880, easing = FastOutSlowInEasing))
    }

    val p = anim.value
    val yRise = with(LocalDensity.current) { 58.dp.toPx() * p }
    val alpha = if (p < 0.65f) 1f else (1f - (p - 0.65f) / 0.35f).coerceIn(0f, 1f)
    val startX = (popup.anchorCol * cellSizePx - 24f).roundToInt()
    val startY = (popup.anchorRow * cellSizePx - yRise).roundToInt()

    Column(
        modifier = Modifier
            .offset { IntOffset(startX, startY) }
            .alpha(alpha),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (popup.text.isNotEmpty()) {
            Text(
                text = popup.text,
                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 24.sp),
                color = if (popup.isGold) palette.tertiaryAccent else TextPrimary,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }
        popup.subText?.let { sub ->
            Text(
                text = sub,
                style = MaterialTheme.typography.labelLarge,
                color = palette.primaryAccent,
                fontWeight = FontWeight.Bold
            )
        }
        popup.badgeText?.let { extra ->
            Text(
                text = extra,
                style = MaterialTheme.typography.labelSmall,
                color = palette.tertiaryAccent,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun rememberSparklePhase(): Float {
    val transition = rememberInfiniteTransition(label = "mystery_sparkle")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mystery_pulse"
    )
    return phase
}

private fun DrawScope.drawSparkleStar(center: Offset, radius: Float, color: Color) {
    if (radius <= 0.5f) return
    val inner = radius * 0.28f
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        lineTo(center.x + inner, center.y - inner)
        lineTo(center.x + radius, center.y)
        lineTo(center.x + inner, center.y + inner)
        lineTo(center.x, center.y + radius)
        lineTo(center.x - inner, center.y + inner)
        lineTo(center.x - radius, center.y)
        lineTo(center.x - inner, center.y - inner)
        close()
    }
    drawPath(path = path, color = color)
}

