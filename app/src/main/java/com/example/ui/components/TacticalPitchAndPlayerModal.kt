package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.MatchLineupPlayerEntity
import com.example.data.TacticalSlot
import com.example.data.TacticsConfig
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.AlertCrimsonContainer
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.EmeraldLiveContainer
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MutedSage
import com.example.ui.theme.OnGold
import com.example.ui.theme.PitchCard
import com.example.ui.theme.PitchDeep
import com.example.ui.theme.PitchObsidian
import com.example.ui.theme.PitchOutline
import com.example.ui.theme.PitchOutlineSoft
import com.example.ui.theme.SageText
import kotlin.math.roundToInt

private val TurfDark = Color(0xFF0E4A29)
private val TurfLight = Color(0xFF135C34)
private val CardYellow = Color(0xFFF6C945)
private val CardRed = Color(0xFFE5484D)

@Composable
fun TacticalPitchWithBench(
    formationName: String,
    teamSide: String,
    teamName: String,
    starters: List<MatchLineupPlayerEntity>,
    bench: List<MatchLineupPlayerEntity>,
    onStarterClick: (MatchLineupPlayerEntity) -> Unit,
    onSwapStarterWithSub: (starter: MatchLineupPlayerEntity, sub: MatchLineupPlayerEntity) -> Unit,
    onPromoteSubToEmptySlot: (sub: MatchLineupPlayerEntity, slot: TacticalSlot) -> Unit,
    onAddSubClick: () -> Unit,
    isReadOnly: Boolean = false,
    modifier: Modifier = Modifier
) {
    val spec = remember(formationName) { TacticsConfig.byName(formationName) }
    var selectedSubForTap by remember(teamSide) { mutableStateOf<MatchLineupPlayerEntity?>(null) }

    // Drag-and-drop state in root coordinates
    var containerRootTopLeft by remember { mutableStateOf(Offset.Zero) }
    val slotBoundsInRoot = remember(teamSide, formationName) { mutableStateMapOf<Int, Rect>() }
    var draggingSub by remember { mutableStateOf<MatchLineupPlayerEntity?>(null) }
    var dragPointerRoot by remember { mutableStateOf(Offset.Zero) }
    var hoveredSlotIndex by remember { mutableStateOf<Int?>(null) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .onGloballyPositioned { coords ->
                containerRootTopLeft = coords.boundsInRoot().topLeft
            }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // Helper banner when a sub is selected or dragged
            if (!isReadOnly && selectedSubForTap != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = GoldContainer,
                    border = BorderStroke(1.dp, GoldBright),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Toque num jogador no campo para substituir por ${selectedSubForTap!!.name} (#${selectedSubForTap!!.shirtNumber})",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = GoldBright,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "Cancelar",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = IvoryText,
                            modifier = Modifier
                                .clickable { selectedSubForTap = null }
                                .padding(start = 8.dp)
                        )
                    }
                }
            }

            // Drawn Green Football Pitch
            Card(
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.5.dp, EmeraldLive.copy(alpha = 0.55f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(430.dp)
            ) {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val pitchWidth = maxWidth
                    val pitchHeight = maxHeight

                    // Pitch Stripes & Markings Canvas
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stripeCount = 10
                        val stripeH = size.height / stripeCount
                        for (i in 0 until stripeCount) {
                            drawRect(
                                color = if (i % 2 == 0) TurfLight else TurfDark,
                                topLeft = Offset(0f, i * stripeH),
                                size = Size(size.width, stripeH + 1f)
                            )
                        }

                        val lineColor = Color.White.copy(alpha = 0.52f)
                        val stroke = Stroke(width = 1.6.dp.toPx())
                        val pad = 12.dp.toPx()
                        val fieldW = size.width - pad * 2
                        val fieldH = size.height - pad * 2

                        // Outer boundary
                        drawRect(
                            color = lineColor,
                            topLeft = Offset(pad, pad),
                            size = Size(fieldW, fieldH),
                            style = stroke
                        )
                        // Halfway line
                        val midY = size.height / 2f
                        drawLine(
                            color = lineColor,
                            start = Offset(pad, midY),
                            end = Offset(size.width - pad, midY),
                            strokeWidth = stroke.width
                        )
                        // Center circle & dot
                        val centerRadius = fieldW * 0.16f
                        drawCircle(
                            color = lineColor,
                            radius = centerRadius,
                            center = Offset(size.width / 2f, midY),
                            style = stroke
                        )
                        drawCircle(
                            color = lineColor,
                            radius = 3.dp.toPx(),
                            center = Offset(size.width / 2f, midY)
                        )
                        // Top penalty box (attacking goal)
                        val boxW = fieldW * 0.54f
                        val boxH = fieldH * 0.16f
                        drawRect(
                            color = lineColor,
                            topLeft = Offset((size.width - boxW) / 2f, pad),
                            size = Size(boxW, boxH),
                            style = stroke
                        )
                        val smallW = fieldW * 0.26f
                        val smallH = fieldH * 0.06f
                        drawRect(
                            color = lineColor,
                            topLeft = Offset((size.width - smallW) / 2f, pad),
                            size = Size(smallW, smallH),
                            style = stroke
                        )
                        // Bottom penalty box (defending goal / goalkeeper)
                        drawRect(
                            color = lineColor,
                            topLeft = Offset((size.width - boxW) / 2f, size.height - pad - boxH),
                            size = Size(boxW, boxH),
                            style = stroke
                        )
                        drawRect(
                            color = lineColor,
                            topLeft = Offset((size.width - smallW) / 2f, size.height - pad - smallH),
                            size = Size(smallW, smallH),
                            style = stroke
                        )
                    }

                    // Top subtle formation tag
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = PitchObsidian.copy(alpha = 0.65f),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "${spec.shortCode} • ${if (teamSide == "A") "Mandante" else "Visitante"}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = GoldBright,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }

                    // 11 Positioned Tactical Nodes
                    val nodeW = 68.dp
                    val nodeH = 62.dp
                    spec.slots.forEach { slot ->
                        val occupant = starters.firstOrNull { it.slotIndex == slot.slotIndex }
                        val isHovered = hoveredSlotIndex == slot.slotIndex
                        val isTargetMode = selectedSubForTap != null || draggingSub != null

                        val xDp = (pitchWidth * slot.xFraction) - (nodeW / 2)
                        val yDp = (pitchHeight * slot.yFraction) - (nodeH / 2)

                        Box(
                            modifier = Modifier
                                .offset(x = xDp, y = yDp)
                                .width(nodeW)
                                .height(nodeH)
                                .onGloballyPositioned { coords ->
                                    slotBoundsInRoot[slot.slotIndex] = coords.boundsInRoot().inflate(18f)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (occupant != null) {
                                StarterPitchToken(
                                    player = occupant,
                                    teamSide = teamSide,
                                    highlight = isHovered || selectedSubForTap != null,
                                    onClick = {
                                        if (!isReadOnly) {
                                            val pendingSub = selectedSubForTap
                                            if (pendingSub != null) {
                                                onSwapStarterWithSub(occupant, pendingSub)
                                                selectedSubForTap = null
                                            } else {
                                                onStarterClick(occupant)
                                            }
                                        }
                                    }
                                )
                            } else {
                                // Empty slot after moving player to bench
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable(enabled = !isReadOnly) {
                                            val pendingSub = selectedSubForTap ?: bench.firstOrNull()
                                            if (pendingSub != null) {
                                                onPromoteSubToEmptySlot(pendingSub, slot)
                                                selectedSubForTap = null
                                            }
                                        }
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isHovered || isTargetMode) GoldPrimary.copy(alpha = 0.35f)
                                                else PitchObsidian.copy(alpha = 0.55f)
                                            )
                                            .border(
                                                1.5.dp,
                                                if (isHovered || isTargetMode) GoldBright else Color.White.copy(alpha = 0.6f),
                                                CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Add,
                                            contentDescription = "Colocar suplente",
                                            tint = GoldBright,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = slot.shortCode,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 8.5.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = GoldBright
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Substitutes Bench (Drag onto pitch OR Tap to swap)
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = PitchCard),
                border = BorderStroke(1.dp, PitchOutline)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Banco de Suplentes (${bench.size})",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = IvoryText
                            )
                            Text(
                                text = if (isReadOnly) {
                                    "Visualização dos suplentes • $teamName"
                                } else {
                                    "Arraste um suplente para o campo ou toque para substituir • $teamName"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                color = MutedSage,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (!isReadOnly) {
                            Text(
                                text = "+ Atleta",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = GoldBright,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onAddSubClick() }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    if (bench.isEmpty()) {
                        Text(
                            text = "Nenhum suplente disponível no banco.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSage
                        )
                    } else {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(bench, key = { it.id }) { sub ->
                                val isSelected = selectedSubForTap?.id == sub.id
                                var chipRootTopLeft by remember(sub.id) { mutableStateOf(Offset.Zero) }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isSelected) GoldContainer else PitchDeep,
                                    border = BorderStroke(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) GoldBright else PitchOutlineSoft
                                    ),
                                    modifier = Modifier
                                        .onGloballyPositioned { coords ->
                                            chipRootTopLeft = coords.boundsInRoot().topLeft
                                        }
                                        .then(
                                            if (isReadOnly) {
                                                Modifier
                                            } else {
                                                Modifier
                                                    .pointerInput(sub.id, starters) {
                                                        detectDragGestures(
                                                            onDragStart = { localOffset ->
                                                                draggingSub = sub
                                                                dragPointerRoot = chipRootTopLeft + localOffset
                                                            },
                                                            onDrag = { change, dragAmount ->
                                                                change.consume()
                                                                dragPointerRoot += dragAmount
                                                                hoveredSlotIndex = slotBoundsInRoot.entries
                                                                    .firstOrNull { (_, rect) -> rect.contains(dragPointerRoot) }
                                                                    ?.key
                                                            },
                                                            onDragEnd = {
                                                                val targetSlotIdx = hoveredSlotIndex
                                                                val dragged = draggingSub
                                                                if (targetSlotIdx != null && dragged != null) {
                                                                    val occupant = starters.firstOrNull { it.slotIndex == targetSlotIdx }
                                                                    if (occupant != null) {
                                                                        onSwapStarterWithSub(occupant, dragged)
                                                                    } else {
                                                                        spec.slots.firstOrNull { it.slotIndex == targetSlotIdx }?.let { emptySlot ->
                                                                            onPromoteSubToEmptySlot(dragged, emptySlot)
                                                                        }
                                                                    }
                                                                }
                                                                draggingSub = null
                                                                hoveredSlotIndex = null
                                                            },
                                                            onDragCancel = {
                                                                draggingSub = null
                                                                hoveredSlotIndex = null
                                                            }
                                                        )
                                                    }
                                                    .clickable {
                                                        selectedSubForTap = if (isSelected) null else sub
                                                    }
                                            }
                                        )
                                        .testTag("bench_sub_${sub.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(if (isSelected) GoldPrimary else PitchCard),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "#${sub.shirtNumber}",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = 9.5.sp,
                                                    fontWeight = FontWeight.ExtraBold
                                                ),
                                                color = if (isSelected) OnGold else GoldBright
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = sub.name.substringBefore(" "),
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = IvoryText,
                                                maxLines = 1
                                            )
                                            Text(
                                                text = sub.shortCode,
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                                                color = EmeraldLive
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Floating Drag Ghost Token
        draggingSub?.let { sub ->
            val rel = dragPointerRoot - containerRootTopLeft
            Box(
                modifier = Modifier
                    .offset { IntOffset((rel.x - 28.dp.toPx()).roundToInt(), (rel.y - 28.dp.toPx()).roundToInt()) }
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(GoldPrimary.copy(alpha = 0.92f))
                    .border(2.dp, IvoryText, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "#${sub.shirtNumber}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = OnGold
                    )
                    Text(
                        text = sub.shortCode,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, fontWeight = FontWeight.Bold),
                        color = OnGold
                    )
                }
            }
        }
    }
}

@Composable
private fun StarterPitchToken(
    player: MatchLineupPlayerEntity,
    teamSide: String,
    highlight: Boolean,
    onClick: () -> Unit
) {
    val isExpelled = player.redCards > 0
    val circleBg = when {
        isExpelled -> Color(0xFF4D171A)
        teamSide == "A" -> Color(0xFF0A2417)
        else -> Color(0xFF2B2108)
    }
    val borderColor = when {
        highlight -> GoldBright
        isExpelled -> CardRed
        teamSide == "A" -> EmeraldLive
        else -> GoldPrimary
    }

    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .testTag("pitch_player_${player.id}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(circleBg)
                    .border(if (highlight) 2.5.dp else 2.dp, borderColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${player.shirtNumber}",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp
                    ),
                    color = IvoryText
                )
            }
            // Yellow / Red card mini badge on top-right
            if (player.redCards > 0 || player.yellowCards > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 3.dp, y = (-2).dp)
                        .size(width = 8.dp, height = 11.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(if (player.redCards > 0) CardRed else CardYellow)
                        .border(0.6.dp, PitchObsidian, RoundedCornerShape(2.dp))
                )
            }
            // Goals mini badge on top-left
            if (player.goalsInMatch > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = (-4).dp, y = (-2).dp)
                        .clip(CircleShape)
                        .background(GoldBright)
                        .padding(horizontal = 3.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${player.goalsInMatch}G",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 7.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = PitchObsidian
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = PitchObsidian.copy(alpha = 0.85f)
        ) {
            Text(
                text = if (player.name.startsWith("Camisa #")) "#${player.shirtNumber} ${player.shortCode}"
                else player.name.substringBefore(" "),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = IvoryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
            )
        }
    }
}

/**
 * Modal de Ações do Jogador — opens whenever tapping a starter on the tactical pitch.
 */
@Composable
fun PlayerActionsModal(
    player: MatchLineupPlayerEntity,
    teamLabel: String, // e.g. "Equipa A - Mandante"
    onDismiss: () -> Unit,
    onYellowCard: () -> Unit,
    onRedCard: () -> Unit,
    onAddGoal: () -> Unit,
    onAddAssist: () -> Unit,
    onMoveToBench: () -> Unit
) {
    val initials = remember(player.name, player.shirtNumber) {
        TacticsConfig.initialsFor(player.name, player.shirtNumber)
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0A1D14)),
            border = BorderStroke(1.2.dp, GoldPrimary.copy(alpha = 0.6f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("player_actions_modal")
        ) {
            Column {
                // Dark Header with Athlete Details
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF05110B), Color(0xFF0D271A))
                            )
                        )
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(GoldContainer)
                                    .border(2.dp, GoldBright, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = initials,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = GoldBright
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (player.name.startsWith("Camisa #")) player.name else "${player.name}",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = IvoryText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "$teamLabel • Camisa #${player.shirtNumber}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = GoldPrimary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = player.fullPosition,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SageText
                                )
                            }
                        }
                        IconButton(onClick = onDismiss, modifier = Modifier.size(30.dp)) {
                            Icon(Icons.Filled.Close, contentDescription = "Fechar", tint = MutedSage)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(
                            label = if (player.isStarter) "Onze Inicial" else "Suplente",
                            containerColor = EmeraldLiveContainer,
                            contentColor = EmeraldLive
                        )
                        if (player.goalsInMatch > 0) {
                            StatusPill("${player.goalsInMatch} Gol(s)", GoldContainer, GoldBright)
                        }
                        if (player.assistsInMatch > 0) {
                            StatusPill("${player.assistsInMatch} Assist.", EmeraldLiveContainer, EmeraldLive)
                        }
                        if (player.yellowCards > 0) {
                            StatusPill("${player.yellowCards} Amarelo", Color(0xFF3E330B), CardYellow)
                        }
                        if (player.redCards > 0) {
                            StatusPill("Expulso", AlertCrimsonContainer, CardRed)
                        }
                    }
                }

                HorizontalDivider(color = PitchOutlineSoft)

                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Ação Disciplinar (Cartões)
                    Text(
                        text = "AÇÃO DISCIPLINAR (CARTÕES)",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.7.sp
                        ),
                        color = SageText
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Cartão Amarelo
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFF352B08),
                            border = BorderStroke(1.5.dp, CardYellow),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onYellowCard() }
                                .testTag("action_yellow_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 22.dp, height = 30.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(CardYellow)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Cartão Amarelo",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = CardYellow,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = if (player.yellowCards == 0) "1º Amarelo" else "2º Amarelo (Expulsão)",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                    color = IvoryText.copy(alpha = 0.8f),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        // Cartão Vermelho
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFF3B1215),
                            border = BorderStroke(1.5.dp, CardRed),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onRedCard() }
                                .testTag("action_red_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 22.dp, height = 30.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(CardRed)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Cartão Vermelho",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = CardRed,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "Expulsão Direta",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                    color = IvoryText.copy(alpha = 0.8f),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    // Estatísticas na Partida
                    Text(
                        text = "ESTATÍSTICAS NA PARTIDA",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.7.sp
                        ),
                        color = SageText
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onAddGoal,
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("action_add_goal"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldLive,
                                contentColor = Color(0xFF042012)
                            )
                        ) {
                            Icon(Icons.Filled.SportsSoccer, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("+1 Gol", fontWeight = FontWeight.ExtraBold)
                        }

                        Button(
                            onClick = onAddAssist,
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("action_add_assist"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldPrimary,
                                contentColor = OnGold
                            )
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("+1 Assist.", fontWeight = FontWeight.ExtraBold)
                        }
                    }

                    HorizontalDivider(color = PitchOutlineSoft)

                    // Substituição Footer Button
                    OutlinedButton(
                        onClick = onMoveToBench,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("action_move_to_bench"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, AmberWarn.copy(alpha = 0.7f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = AmberWarn)
                    ) {
                        Icon(Icons.Filled.SwapVert, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Mover para Banco de Suplentes", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
