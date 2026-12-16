package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.data.PlayerEntity
import com.example.ui.theme.JetInk
import com.example.ui.theme.PicoCobalt
import com.example.ui.theme.PicoElectricGreen
import com.example.ui.theme.PicoGold
import com.example.ui.theme.PicoMagenta
import com.example.ui.theme.PicoboomTheme
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RichInk
import com.example.ui.theme.UiSansFontFamily
import com.example.ui.theme.picoboomForegroundOn
import kotlin.math.roundToInt

/**
 * Interactive Drag-and-Drop Team A vs. Team B assigner with floating drag overlay,
 * drop-column hover glow, haptic feedback, and instant tap-to-swap fallback.
 */
@Composable
fun DragAndDropTeamAssigner(
    players: List<PlayerEntity>,
    isTeamB: (PlayerEntity) -> Boolean,
    onAssignToTeamB: (playerId: String, toTeamB: Boolean) -> Unit,
    modifier: Modifier = Modifier,
    teamALabel: String = "TEAM A",
    teamBLabel: String = "TEAM B",
    teamAColor: Color = PicoMagenta,
    teamBColor: Color = PicoCobalt,
    hapticsEnabled: Boolean = true
) {
    val haptic = LocalHapticFeedback.current
    val teamAPlayers = players.filter { !isTeamB(it) }
    val teamBPlayers = players.filter { isTeamB(it) }

    var boardBounds by remember { mutableStateOf(Rect.Zero) }
    var teamABounds by remember { mutableStateOf(Rect.Zero) }
    var teamBBounds by remember { mutableStateOf(Rect.Zero) }

    var draggingPlayer by remember { mutableStateOf<PlayerEntity?>(null) }
    var draggingRootPos by remember { mutableStateOf(Offset.Zero) }

    fun resolveTargetTeamB(pos: Offset): Boolean? {
        if (teamABounds == Rect.Zero && teamBBounds == Rect.Zero) return null
        val midX = if (teamABounds != Rect.Zero && teamBBounds != Rect.Zero) {
            (teamABounds.right + teamBBounds.left) * 0.5f
        } else {
            boardBounds.center.x
        }
        return when {
            teamABounds.contains(pos) -> false
            teamBBounds.contains(pos) -> true
            pos.x < midX -> false
            else -> true
        }
    }

    val hoveredTeamB: Boolean? = remember(draggingPlayer, draggingRootPos, teamABounds, teamBBounds) {
        if (draggingPlayer == null) null else resolveTargetTeamB(draggingRootPos)
    }

    val handleEndDrag: () -> Unit = {
        val dropped = draggingPlayer
        val targetB = if (dropped != null) resolveTargetTeamB(draggingRootPos) else null
        if (dropped != null && targetB != null && isTeamB(dropped) != targetB) {
            if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onAssignToTeamB(dropped.id, targetB)
        }
        draggingPlayer = null
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .onGloballyPositioned { coords ->
                boardBounds = coords.boundsInRoot()
            }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Helper instruction banner
            val themeColors = PicoboomTheme.colors
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Drag or tap to swap teams",
                    fontFamily = UiSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = themeColors.secondaryText
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = themeColors.surfaceCard,
                    border = BorderStroke(1.dp, themeColors.subtleBorder)
                ) {
                    Text(
                        text = "${teamAPlayers.size} vs ${teamBPlayers.size}",
                        fontFamily = UiSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = themeColors.primaryText,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Side-by-side Team A and Team B drop columns
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TeamDropColumn(
                    label = teamALabel,
                    count = teamAPlayers.size,
                    accentColor = teamAColor,
                    isHovered = hoveredTeamB == false && draggingPlayer != null && isTeamB(draggingPlayer!!),
                    players = teamAPlayers,
                    draggingPlayerId = draggingPlayer?.id,
                    onBoundsChanged = { teamABounds = it },
                    onTapPlayer = { player ->
                        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onAssignToTeamB(player.id, true)
                    },
                    onStartDrag = { player, rootPos ->
                        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        draggingPlayer = player
                        draggingRootPos = rootPos
                    },
                    onDragMove = { delta ->
                        draggingRootPos += delta
                    },
                    onEndDrag = handleEndDrag,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("team_assigner_col_a")
                )

                TeamDropColumn(
                    label = teamBLabel,
                    count = teamBPlayers.size,
                    accentColor = teamBColor,
                    isHovered = hoveredTeamB == true && draggingPlayer != null && !isTeamB(draggingPlayer!!),
                    players = teamBPlayers,
                    draggingPlayerId = draggingPlayer?.id,
                    onBoundsChanged = { teamBBounds = it },
                    onTapPlayer = { player ->
                        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onAssignToTeamB(player.id, false)
                    },
                    onStartDrag = { player, rootPos ->
                        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        draggingPlayer = player
                        draggingRootPos = rootPos
                    },
                    onDragMove = { delta ->
                        draggingRootPos += delta
                    },
                    onEndDrag = handleEndDrag,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("team_assigner_col_b")
                )
            }
        }

        // Floating elevated dragged chip following finger across columns
        val activeDrag = draggingPlayer
        if (activeDrag != null && boardBounds != Rect.Zero) {
            val localX = (draggingRootPos.x - boardBounds.left).roundToInt() - 72
            val localY = (draggingRootPos.y - boardBounds.top).roundToInt() - 28
            val activeAccent = when (hoveredTeamB) {
                false -> teamAColor
                true -> teamBColor
                null -> if (isTeamB(activeDrag)) teamBColor else teamAColor
            }
            Box(
                modifier = Modifier
                    .zIndex(20f)
                    .offset { IntOffset(localX, localY) }
                    .graphicsLayer {
                        scaleX = 1.07f
                        scaleY = 1.07f
                        rotationZ = -3f
                    }
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = PicoGold,
                    border = BorderStroke(1.5.dp, activeAccent),
                    shadowElevation = 12.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PlayerAvatar(
                            name = activeDrag.name,
                            photoDataUrl = activeDrag.photoDataUrl,
                            size = 30.dp
                        )
                        Text(
                            text = activeDrag.name,
                            fontFamily = UiSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = JetInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TeamDropColumn(
    label: String,
    count: Int,
    accentColor: Color,
    isHovered: Boolean,
    players: List<PlayerEntity>,
    draggingPlayerId: String?,
    onBoundsChanged: (Rect) -> Unit,
    onTapPlayer: (PlayerEntity) -> Unit,
    onStartDrag: (PlayerEntity, Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onEndDrag: () -> Unit,
    modifier: Modifier = Modifier
) {
    val themeColors = PicoboomTheme.colors
    val columnBg by animateColorAsState(
        targetValue = if (isHovered) PicoElectricGreen.copy(alpha = 0.16f) else themeColors.surfaceCard,
        animationSpec = tween(160),
        label = "teamColBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isHovered) PicoElectricGreen else themeColors.subtleBorder,
        animationSpec = tween(160),
        label = "teamColBorder"
    )
    val colScale by animateFloatAsState(
        targetValue = if (isHovered) 1.02f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "teamColScale"
    )

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = columnBg,
        border = BorderStroke(if (isHovered) 2.dp else 1.dp, borderColor),
        shadowElevation = if (isHovered) 6.dp else 0.dp,
        modifier = modifier
            .scale(colScale)
            .onGloballyPositioned { coords ->
                onBoundsChanged(coords.boundsInRoot())
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 160.dp)
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Vibrant Team Header Pill
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = accentColor,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = label,
                        fontFamily = UiSansFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = picoboomForegroundOn(accentColor),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(PureWhite),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = count.toString(),
                            fontFamily = UiSansFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                            color = RichInk
                        )
                    }
                }
            }

            if (players.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 76.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accentColor.copy(alpha = if (themeColors.isDark) 0.14f else 0.08f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isHovered) "Drop here!" else "Drag player here",
                        fontFamily = UiSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = if (isHovered) PicoElectricGreen else themeColors.mutedCaption,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            } else {
                players.forEach { player ->
                    DraggableTeamPlayerChip(
                        player = player,
                        accentColor = accentColor,
                        isBeingDragged = draggingPlayerId == player.id,
                        onTap = { onTapPlayer(player) },
                        onStartDrag = { windowPos -> onStartDrag(player, windowPos) },
                        onDragMove = onDragMove,
                        onEndDrag = onEndDrag
                    )
                }
                if (isHovered) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(34.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(PicoElectricGreen.copy(alpha = 0.28f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Drop here!",
                            fontFamily = UiSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = themeColors.primaryText
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DraggableTeamPlayerChip(
    player: PlayerEntity,
    accentColor: Color,
    isBeingDragged: Boolean,
    onTap: () -> Unit,
    onStartDrag: (Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onEndDrag: () -> Unit
) {
    val themeColors = PicoboomTheme.colors
    var chipRootTopLeft by remember { mutableStateOf(Offset.Zero) }
    val currentOnStartDrag by rememberUpdatedState(onStartDrag)
    val currentOnDragMove by rememberUpdatedState(onDragMove)
    val currentOnEndDrag by rememberUpdatedState(onEndDrag)

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = accentColor.copy(alpha = if (themeColors.isDark) 0.20f else 0.12f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = if (themeColors.isDark) 0.45f else 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .alpha(if (isBeingDragged) 0.30f else 1f)
            .onGloballyPositioned { coords ->
                chipRootTopLeft = coords.positionInRoot()
            }
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onTap)
            .pointerInput(player.id) {
                detectDragGestures(
                    onDragStart = { startOffset ->
                        currentOnStartDrag(chipRootTopLeft + startOffset)
                    },
                    onDragEnd = { currentOnEndDrag() },
                    onDragCancel = { currentOnEndDrag() },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        currentOnDragMove(dragAmount)
                    }
                )
            }
            .testTag("team_chip_${player.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PlayerAvatar(
                name = player.name,
                photoDataUrl = player.photoDataUrl,
                size = 30.dp
            )
            Text(
                text = player.name,
                fontFamily = UiSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = themeColors.primaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "⋮⋮",
                fontFamily = UiSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = themeColors.mutedCaption
            )
        }
    }
}
