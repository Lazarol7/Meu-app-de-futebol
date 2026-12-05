package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Sports
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DateUtils
import com.example.data.ImageStorage
import com.example.data.MatchEntity
import com.example.data.MatchEventEntity
import com.example.data.MatchLineupPlayerEntity
import com.example.data.MatchPhotoEntity
import com.example.data.MatchStatus
import com.example.data.PlayerPositions
import com.example.data.TacticalSlot
import com.example.ui.components.ClubEmblemBadge
import com.example.ui.components.PlayerActionsModal
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.TacticalPitchWithBench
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
import kotlinx.coroutines.delay

private enum class LiveSubTab(val label: String) {
    PITCH("Onze Inicial & Campo"),
    DETAILS("Detalhes & Campo"),
    PAYMENTS("Divisão & Pagamentos")
}

private fun formatClock(seconds: Int): String {
    val m = seconds / 60
    val s = seconds % 60
    return "${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}"
}

@Composable
fun LiveMatchScreen(
    match: MatchEntity,
    lineup: List<MatchLineupPlayerEntity>,
    events: List<MatchEventEntity>,
    photos: List<MatchPhotoEntity>,
    onBack: () -> Unit,
    onToggleEnroll: () -> Unit,
    onPersistClock: (elapsedSeconds: Int, addedMinutes: Int, periodLabel: String) -> Unit,
    onToggleLiveBroadcast: () -> Unit,
    onQuickEvent: (teamSide: String, eventType: String, playerName: String, detail: String, incrementScore: Boolean, elapsedSeconds: Int) -> Unit,
    onYellowCard: (MatchLineupPlayerEntity, Int) -> Unit,
    onRedCard: (MatchLineupPlayerEntity, Int) -> Unit,
    onAddGoal: (MatchLineupPlayerEntity, Int) -> Unit,
    onAddAssist: (MatchLineupPlayerEntity, Int) -> Unit,
    onSwapStarterWithSub: (starter: MatchLineupPlayerEntity, sub: MatchLineupPlayerEntity, elapsedSeconds: Int) -> Unit,
    onMoveToBench: (MatchLineupPlayerEntity, Int) -> Unit,
    onPromoteSubToSlot: (MatchLineupPlayerEntity, TacticalSlot, Int) -> Unit,
    onAddManualSub: (teamSide: String, name: String, shirtNumber: Int, position: String) -> Unit,
    onToggleFeePaid: (MatchLineupPlayerEntity) -> Unit,
    onAddSnapshotUri: (Uri) -> Unit,
    onDeleteSnapshot: (MatchPhotoEntity) -> Unit,
    onFinalizeMatch: (elapsedSeconds: Int, mvpName: String) -> Unit,
    onDeleteMatch: () -> Unit,
    isAdmin: Boolean = false,
    isSyncing: Boolean = false,
    isSheetsConfigured: Boolean = false,
    onRefreshClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var elapsedSeconds by remember(match.id) { mutableIntStateOf(match.elapsedSeconds) }
    var addedMinutes by remember(match.id) { mutableIntStateOf(match.addedMinutes) }
    var periodLabel by remember(match.id) { mutableStateOf(match.periodLabel) }
    var isRunning by remember(match.id) { mutableStateOf(false) }

    // Keep clock synced when remote Google Sheets refresh arrives
    LaunchedEffect(match.elapsedSeconds, match.addedMinutes, match.periodLabel) {
        if (!isRunning) {
            elapsedSeconds = match.elapsedSeconds
            addedMinutes = match.addedMinutes
            periodLabel = match.periodLabel
        }
    }

    // Auto-refresh live match every 20s for spectators when Google Sheets is connected
    LaunchedEffect(match.id, isAdmin, isSheetsConfigured) {
        if (!isAdmin && isSheetsConfigured) {
            while (true) {
                delay(20_000L)
                onRefreshClick()
            }
        }
    }

    var activeSubTab by remember { mutableStateOf(LiveSubTab.PITCH) }
    var selectedTeamSide by remember { mutableStateOf("A") } // "A" or "B"
    var selectedPlayerId by remember { mutableStateOf<Long?>(null) }

    var quickEventDialogType by remember { mutableStateOf<String?>(null) } // GOLO, PENALTI, LIVRE, CARTAO
    var showFinalizeDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showAddSubDialog by remember { mutableStateOf(false) }

    val selectedPlayer = remember(selectedPlayerId, lineup) {
        lineup.firstOrNull { it.id == selectedPlayerId }
    }

    // Live 1-second stopwatch coroutine
    LaunchedEffect(isRunning) {
        while (isRunning) {
            delay(1000L)
            elapsedSeconds += 1
        }
    }

    // Persist clock when leaving screen
    DisposableEffect(match.id) {
        onDispose {
            onPersistClock(elapsedSeconds, addedMinutes, periodLabel)
        }
    }

    // Zero-permission Photo Picker for match gallery snapshots
    val snapshotPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onAddSnapshotUri(uri)
    }

    val teamAStarters = remember(lineup) { lineup.filter { it.teamSide == "A" && it.isStarter } }
    val teamABench = remember(lineup) { lineup.filter { it.teamSide == "A" && !it.isStarter } }
    val teamBStarters = remember(lineup) { lineup.filter { it.teamSide == "B" && it.isStarter } }
    val teamBBench = remember(lineup) { lineup.filter { it.teamSide == "B" && !it.isStarter } }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 8.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Header Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        if (isAdmin) onPersistClock(elapsedSeconds, addedMinutes, periodLabel)
                        onBack()
                    },
                    modifier = Modifier.testTag("live_match_back")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar", tint = GoldBright)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isAdmin) "Gestão da Partida" else "Partida ao Vivo",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = IvoryText
                    )
                    Text(
                        text = "${match.championship} • ${match.formation}",
                        style = MaterialTheme.typography.labelSmall,
                        color = SageText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (match.isLiveBroadcast) {
                    StatusPill("● AO VIVO", AlertCrimsonContainer, AlertCrimson)
                } else if (match.status == MatchStatus.FINISHED) {
                    StatusPill("Finalizada", GoldContainer, GoldBright)
                }
                IconButton(
                    onClick = onRefreshClick,
                    enabled = !isSyncing,
                    modifier = Modifier.testTag("live_match_refresh_btn")
                ) {
                    if (isSyncing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = EmeraldLive
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "Atualizar placar",
                            tint = if (isSheetsConfigured) EmeraldLive else GoldBright
                        )
                    }
                }
            }
        }

        // 1. Placar e Cronómetro Oficial
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF04100A)),
                border = BorderStroke(1.3.dp, GoldPrimary.copy(alpha = 0.65f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF0C2B1B), Color(0xFF05130C))
                            )
                        )
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Period Pill + Added time badge
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(
                            label = periodLabel,
                            containerColor = if (isRunning) EmeraldLiveContainer else GoldContainer,
                            contentColor = if (isRunning) EmeraldLive else GoldBright
                        )
                        if (addedMinutes > 0) {
                            StatusPill("+$addedMinutes' acrésc.", Color(0xFF3E330B), AmberWarn)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Scoreboard Row (Mandante vs Visitante)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            ClubEmblemBadge(match.homeShortCode, match.homeEmblemPreset, size = 54.dp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = match.homeClubName,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = IvoryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                            Text("Mandante", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = EmeraldLive)
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "${match.homeScore ?: 0}",
                                    style = MaterialTheme.typography.displaySmall.copy(
                                        fontSize = 42.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = GoldBright
                                )
                                Text(
                                    text = " : ",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MutedSage
                                )
                                Text(
                                    text = "${match.awayScore ?: 0}",
                                    style = MaterialTheme.typography.displaySmall.copy(
                                        fontSize = 42.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = GoldBright
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = PitchObsidian,
                                border = BorderStroke(1.dp, if (isRunning) EmeraldLive else PitchOutline)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Timer,
                                        contentDescription = null,
                                        tint = if (isRunning) EmeraldLive else GoldPrimary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = formatClock(elapsedSeconds),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 1.sp
                                        ),
                                        color = if (isRunning) EmeraldLive else IvoryText,
                                        modifier = Modifier.testTag("match_timer_text")
                                    )
                                }
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            ClubEmblemBadge(match.awayShortCode, match.awayEmblemPreset, size = 54.dp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = match.awayClubName,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = IvoryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                            Text("Visitante", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = GoldBright)
                        }
                    }

                    if (isAdmin) {
                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = PitchOutlineSoft)
                        Spacer(modifier = Modifier.height(12.dp))

                        // Timer Controls Row 1: Iniciar Jogo + "+ Acréscimos de Tempo"
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                        Button(
                            onClick = {
                                isRunning = !isRunning
                                if (isRunning && periodLabel == "Intervalo") {
                                    periodLabel = "2º Tempo"
                                }
                                onPersistClock(elapsedSeconds, addedMinutes, periodLabel)
                            },
                            modifier = Modifier
                                .weight(1.1f)
                                .defaultMinSize(minHeight = 44.dp)
                                .testTag("timer_start_pause_btn"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isRunning) AmberWarn else EmeraldLive,
                                contentColor = Color(0xFF042012)
                            )
                        ) {
                            Icon(
                                imageVector = if (isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isRunning) "Pausar" else "Iniciar Jogo",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                maxLines = 1
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                addedMinutes += 1
                                onPersistClock(elapsedSeconds, addedMinutes, periodLabel)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 44.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, GoldPrimary),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Text(
                                text = "+ Acréscimos",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = GoldBright,
                                maxLines = 1
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Timer Controls Row 2: Intervalo (45'), Finalizar Partida, Zerar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                isRunning = false
                                elapsedSeconds = 45 * 60
                                periodLabel = if (periodLabel == "Intervalo") "2º Tempo" else "Intervalo"
                                onPersistClock(elapsedSeconds, addedMinutes, periodLabel)
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, PitchOutline),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = if (periodLabel == "Intervalo") "2º Tempo" else "Intervalo (45')",
                                style = MaterialTheme.typography.labelSmall,
                                color = IvoryText,
                                maxLines = 1
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                isRunning = false
                                showFinalizeDialog = true
                            },
                            modifier = Modifier.weight(1.05f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, EmeraldLive.copy(alpha = 0.7f)),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Finalizar Partida",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = EmeraldLive,
                                maxLines = 1
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                isRunning = false
                                elapsedSeconds = 0
                                addedMinutes = 0
                                periodLabel = "1º Tempo"
                                onPersistClock(0, 0, "1º Tempo")
                            },
                            modifier = Modifier.weight(0.65f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, AlertCrimson.copy(alpha = 0.6f)),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = "Zerar", tint = AlertCrimson, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(2.dp))
                            Text("Zerar", style = MaterialTheme.typography.labelSmall, color = AlertCrimson, maxLines = 1)
                        }
                    }
                    }
                }
            }
        }

        // 2. Ações Rápidas de Jogo (Admin only)
        if (isAdmin) {
            item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader(title = "Ações Rápidas de Jogo")
                Button(
                    onClick = onToggleLiveBroadcast,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("toggle_live_broadcast_btn"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (match.isLiveBroadcast) AlertCrimson else EmeraldLive,
                        contentColor = if (match.isLiveBroadcast) IvoryText else Color(0xFF042012)
                    )
                ) {
                    Icon(Icons.Filled.Videocam, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (match.isLiveBroadcast) "Encerrar Live do Jogo (● AO VIVO)" else "Iniciar Live do Jogo",
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickEventButton(
                        label = "Registar Golo",
                        icon = Icons.Filled.SportsSoccer,
                        bg = EmeraldLiveContainer,
                        accent = EmeraldLive,
                        modifier = Modifier.weight(1f),
                        onClick = { quickEventDialogType = "GOLO" }
                    )
                    QuickEventButton(
                        label = "Pênalti",
                        icon = Icons.Filled.Flag,
                        bg = GoldContainer,
                        accent = GoldBright,
                        modifier = Modifier.weight(1f),
                        onClick = { quickEventDialogType = "PENALTI" }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickEventButton(
                        label = "Livre",
                        icon = Icons.Filled.Sports,
                        bg = Color(0xFF10343E),
                        accent = Color(0xFF56CCF2),
                        modifier = Modifier.weight(1f),
                        onClick = { quickEventDialogType = "LIVRE" }
                    )
                    QuickEventButton(
                        label = "Cartão",
                        icon = Icons.Filled.Warning,
                        bg = Color(0xFF3E2D0D),
                        accent = AmberWarn,
                        modifier = Modifier.weight(1f),
                        onClick = { quickEventDialogType = "CARTAO" }
                    )
                }
            }
        }
        }

        // 3. Sub-tabs: "Onze Inicial & Campo", "Detalhes & Campo", "Divisão & Pagamentos"
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(LiveSubTab.entries) { tab ->
                    val selected = tab == activeSubTab
                    FilterChip(
                        selected = selected,
                        onClick = { activeSubTab = tab },
                        label = {
                            Text(
                                text = tab.label,
                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldPrimary,
                            selectedLabelColor = OnGold,
                            containerColor = PitchCard,
                            labelColor = SageText
                        )
                    )
                }
            }
        }

        // Active Sub-tab Content
        when (activeSubTab) {
            LiveSubTab.PITCH -> {
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Team A / Team B selector
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(PitchDeep)
                                .border(1.dp, PitchOutlineSoft, RoundedCornerShape(14.dp))
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            TeamSwitchTab(
                                label = "Equipa A • ${match.homeShortCode}",
                                selected = selectedTeamSide == "A",
                                accent = EmeraldLive,
                                modifier = Modifier.weight(1f),
                                onClick = { selectedTeamSide = "A" }
                            )
                            TeamSwitchTab(
                                label = "Equipa B • ${match.awayShortCode}",
                                selected = selectedTeamSide == "B",
                                accent = GoldBright,
                                modifier = Modifier.weight(1f),
                                onClick = { selectedTeamSide = "B" }
                            )
                        }

                        TacticalPitchWithBench(
                            formationName = match.formation,
                            teamSide = selectedTeamSide,
                            teamName = if (selectedTeamSide == "A") match.homeClubName else match.awayClubName,
                            starters = if (selectedTeamSide == "A") teamAStarters else teamBStarters,
                            bench = if (selectedTeamSide == "A") teamABench else teamBBench,
                            onStarterClick = { player -> if (isAdmin) selectedPlayerId = player.id },
                            onSwapStarterWithSub = { starter, sub ->
                                if (isAdmin) onSwapStarterWithSub(starter, sub, elapsedSeconds)
                            },
                            onPromoteSubToEmptySlot = { sub, slot ->
                                if (isAdmin) onPromoteSubToSlot(sub, slot, elapsedSeconds)
                            },
                            onAddSubClick = { if (isAdmin) showAddSubDialog = true },
                            isReadOnly = !isAdmin
                        )
                    }
                }
            }

            LiveSubTab.DETAILS -> {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = PitchCard),
                        border = BorderStroke(1.dp, PitchOutline)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Informações da Partida", style = MaterialTheme.typography.titleMedium, color = GoldBright)
                            DetailLine("Campeonato", match.championship)
                            DetailLine("Data & Hora", "${DateUtils.formatFriendlyDate(match.dateIso)} às ${match.timeLabel}")
                            DetailLine("Campo", "${match.fieldName} • ${match.neighborhood}")
                            DetailLine("Esquema Tático", match.formation)
                            DetailLine("Modalidade", "${match.format} (${match.enrolledPlayers}/${match.maxPlayers} vagas)")
                            DetailLine("Preço / Jogador", match.feePerPlayer)
                            if (match.mvpPlayerName.isNotBlank()) {
                                DetailLine("MVP Oficial", match.mvpPlayerName)
                            }
                            if (match.notes.isNotBlank()) {
                                HorizontalDivider(color = PitchOutlineSoft)
                                Text("Regras / Observações:", style = MaterialTheme.typography.labelSmall, color = GoldPrimary)
                                Text(match.notes, style = MaterialTheme.typography.bodySmall, color = SageText)
                            }
                            if (isAdmin && match.status == MatchStatus.OPEN) {
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedButton(
                                    onClick = onToggleEnroll,
                                    modifier = Modifier.fillMaxWidth(),
                                    border = BorderStroke(1.dp, if (match.isUserEnrolled) GoldPrimary else EmeraldLive)
                                ) {
                                    Text(
                                        text = if (match.isUserEnrolled) "Cancelar minha inscrição" else "Inscrever-me neste jogo",
                                        color = if (match.isUserEnrolled) GoldBright else EmeraldLive,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                // Live Event Timeline
                item {
                    SectionHeader(
                        title = "Cronologia de Eventos (${events.size})",
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
                if (events.isEmpty()) {
                    item {
                        Text(
                            text = if (isAdmin) {
                                "Nenhum evento registado ainda. Use os botões acima ou toque num jogador no campo."
                            } else {
                                "Nenhum evento registado ainda nesta partida."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSage,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                } else {
                    items(events, key = { it.id }) { ev ->
                        EventTimelineRow(ev, modifier = Modifier.padding(horizontal = 16.dp))
                    }
                }
            }

            LiveSubTab.PAYMENTS -> {
                item {
                    val unitMzn = match.feeAmountMzn.coerceAtLeast(0)
                    val paidCount = lineup.count { it.hasPaidFee }
                    val totalExpected = lineup.size * unitMzn
                    val totalCollected = paidCount * unitMzn
                    val progress = if (lineup.isNotEmpty()) paidCount.toFloat() / lineup.size.toFloat() else 0f

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = PitchCard),
                        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.45f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Caixa da Partida", style = MaterialTheme.typography.titleMedium, color = GoldBright)
                                Text("$unitMzn MT / atleta", style = MaterialTheme.typography.labelMedium, color = SageText)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "$totalCollected MT arrecadados",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = EmeraldLive
                                )
                                Text(
                                    text = "Meta: $totalExpected MT ($paidCount/${lineup.size})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedSage
                                )
                            }
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = EmeraldLive,
                                trackColor = PitchObsidian,
                                strokeCap = StrokeCap.Round
                            )
                        }
                    }
                }

                items(lineup, key = { "pay_${it.id}" }) { p ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (p.hasPaidFee) EmeraldLiveContainer.copy(alpha = 0.35f) else PitchDeep,
                        border = BorderStroke(
                            1.dp,
                            if (p.hasPaidFee) EmeraldLive.copy(alpha = 0.5f) else PitchOutlineSoft
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(enabled = isAdmin) { onToggleFeePaid(p) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (p.hasPaidFee) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (p.hasPaidFee) EmeraldLive else MutedSage,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "#${p.shirtNumber} ${p.name}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = IvoryText
                                )
                                Text(
                                    text = "Equipa ${p.teamSide} • ${p.shortCode}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedSage
                                )
                            }
                            StatusPill(
                                label = if (p.hasPaidFee) "Pago" else "Pendente",
                                containerColor = if (p.hasPaidFee) EmeraldLiveContainer else GoldContainer,
                                contentColor = if (p.hasPaidFee) EmeraldLive else GoldBright
                            )
                        }
                    }
                }
            }
        }

        // Compact Recent Events strip even when on Pitch tab
        if (activeSubTab == LiveSubTab.PITCH && events.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Últimos Eventos",
                    actionLabel = "Ver todos",
                    onActionClick = { activeSubTab = LiveSubTab.DETAILS },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            items(events.take(3), key = { "mini_${it.id}" }) { ev ->
                EventTimelineRow(ev, modifier = Modifier.padding(horizontal = 16.dp))
            }
        }

        // 4. Galeria & Snapshots do Jogo
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "Galeria & Snapshots do Jogo",
                    actionLabel = if (isAdmin) "+ Adicionar Foto" else null,
                    onActionClick = if (isAdmin) {
                        {
                            snapshotPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    } else null,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                if (photos.isEmpty()) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clip(MaterialTheme.shapes.large)
                            .clickable(enabled = isAdmin) {
                                snapshotPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = PitchDeep),
                        border = BorderStroke(1.dp, PitchOutline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Filled.AddAPhoto, contentDescription = null, tint = GoldBright)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Nenhuma foto da partida ainda", style = MaterialTheme.typography.titleSmall, color = IvoryText)
                                Text(
                                    text = if (isAdmin) "Toque em '+ Adicionar Foto' para partilhar momentos." else "As fotos oficiais aparecerão aqui.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedSage
                                )
                            }
                        }
                    }
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(photos, key = { it.id }) { photo ->
                            val bmp = remember(photo.filePath) { ImageStorage.loadImageBitmap(photo.filePath) }
                            Box(
                                modifier = Modifier
                                    .size(width = 164.dp, height = 112.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(PitchCard)
                                    .border(1.dp, GoldPrimary.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                            ) {
                                if (bmp != null) {
                                    Image(
                                        bitmap = bmp,
                                        contentDescription = photo.caption,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                if (isAdmin) {
                                    IconButton(
                                        onClick = { onDeleteSnapshot(photo) },
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(4.dp)
                                            .size(26.dp)
                                            .clip(CircleShape)
                                            .background(PitchObsidian.copy(alpha = 0.75f))
                                    ) {
                                        Icon(Icons.Filled.Close, contentDescription = "Remover foto", tint = IvoryText, modifier = Modifier.size(14.dp))
                                    }
                                }
                                Text(
                                    text = photo.addedAtLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                                    color = IvoryText,
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .background(PitchObsidian.copy(alpha = 0.65f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 5. Zona de Perigo ("Excluir Partida" - Admin only)
        if (isAdmin) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF280E11)),
                    border = BorderStroke(1.dp, AlertCrimson.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "ZONA DE PERIGO",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 0.8.sp),
                            color = AlertCrimson
                        )
                        Button(
                            onClick = { showDeleteConfirm = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("delete_match_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AlertCrimson,
                                contentColor = IvoryText
                            )
                        ) {
                            Icon(Icons.Filled.DeleteForever, contentDescription = null, modifier = Modifier.size(19.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Excluir Partida", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }
    }

    // Player Actions Modal (Admin only, clicking any player on the pitch)
    if (isAdmin) {
        selectedPlayer?.let { player ->
            val teamLabel = if (player.teamSide == "A") "Equipa A - Mandante" else "Equipa B - Visitante"
            PlayerActionsModal(
                player = player,
                teamLabel = teamLabel,
                onDismiss = { selectedPlayerId = null },
                onYellowCard = { onYellowCard(player, elapsedSeconds) },
                onRedCard = { onRedCard(player, elapsedSeconds) },
                onAddGoal = { onAddGoal(player, elapsedSeconds) },
                onAddAssist = { onAddAssist(player, elapsedSeconds) },
                onMoveToBench = {
                    onMoveToBench(player, elapsedSeconds)
                    selectedPlayerId = null
                }
            )
        }
    }

    // Quick Event Dialog (Golo, Pênalti, Livre, Cartão)
    quickEventDialogType?.let { type ->
        var team by remember { mutableStateOf("A") }
        var playerName by remember { mutableStateOf("") }
        var extraNote by remember { mutableStateOf(if (type == "PENALTI") "Convertido" else if (type == "CARTAO") "Amarelo" else "") }
        val teamPlayers = lineup.filter { it.teamSide == team && it.isStarter }

        AlertDialog(
            onDismissRequest = { quickEventDialogType = null },
            containerColor = PitchCard,
            title = {
                val titleStr = when (type) {
                    "GOLO" -> "Registar Golo"
                    "PENALTI" -> "Registar Pênalti"
                    "LIVRE" -> "Registar Livre"
                    else -> "Registar Cartão"
                }
                Text(titleStr, color = GoldBright)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = team == "A",
                            onClick = { team = "A" },
                            label = { Text(match.homeShortCode) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmeraldLive, selectedLabelColor = OnGold, containerColor = PitchDeep, labelColor = SageText)
                        )
                        FilterChip(
                            selected = team == "B",
                            onClick = { team = "B" },
                            label = { Text(match.awayShortCode) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldPrimary, selectedLabelColor = OnGold, containerColor = PitchDeep, labelColor = SageText)
                        )
                    }
                    if (type == "PENALTI") {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Convertido", "Falhado").forEach { opt ->
                                FilterChip(
                                    selected = extraNote == opt,
                                    onClick = { extraNote = opt },
                                    label = { Text(opt) },
                                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldPrimary, selectedLabelColor = OnGold, containerColor = PitchDeep, labelColor = SageText)
                                )
                            }
                        }
                    } else if (type == "CARTAO") {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Amarelo", "Vermelho").forEach { opt ->
                                FilterChip(
                                    selected = extraNote == opt,
                                    onClick = { extraNote = opt },
                                    label = { Text(opt) },
                                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = if (opt == "Vermelho") AlertCrimson else AmberWarn, selectedLabelColor = PitchObsidian, containerColor = PitchDeep, labelColor = SageText)
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = playerName,
                        onValueChange = { playerName = it },
                        label = { Text("Jogador") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = PitchDeep, unfocusedContainerColor = PitchDeep,
                            focusedBorderColor = GoldPrimary, unfocusedBorderColor = PitchOutline,
                            focusedTextColor = IvoryText, unfocusedTextColor = IvoryText
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (teamPlayers.isNotEmpty()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(teamPlayers.take(6)) { tp ->
                                FilterChip(
                                    selected = playerName == tp.name,
                                    onClick = { playerName = tp.name },
                                    label = { Text("#${tp.shirtNumber} ${tp.name.substringBefore(" ")}") }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val isGoal = type == "GOLO" || (type == "PENALTI" && extraNote == "Convertido")
                        val evType = when {
                            type == "CARTAO" && extraNote == "Vermelho" -> "VERMELHO"
                            type == "CARTAO" -> "AMARELO"
                            else -> type
                        }
                        val desc = when (type) {
                            "GOLO" -> "Golo marcado!"
                            "PENALTI" -> "Pênalti $extraNote"
                            "LIVRE" -> "Livre perigoso cobrado"
                            else -> "Cartão $extraNote aplicado"
                        }
                        onQuickEvent(team, evType, playerName, desc, isGoal, elapsedSeconds)
                        quickEventDialogType = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldLive, contentColor = OnGold)
                ) { Text("Registar", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { quickEventDialogType = null }) { Text("Cancelar", color = SageText) }
            }
        )
    }

    // Add Manual Substitute Dialog
    if (showAddSubDialog) {
        var subName by remember { mutableStateOf("") }
        var subNum by remember { mutableStateOf("18") }
        var subPos by remember { mutableStateOf("Médio Centro") }
        AlertDialog(
            onDismissRequest = { showAddSubDialog = false },
            containerColor = PitchCard,
            title = { Text("+ Adicionar Suplente (Equipa $selectedTeamSide)", color = GoldBright) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = subName,
                        onValueChange = { subName = it },
                        label = { Text("Nome do atleta") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = PitchDeep, unfocusedContainerColor = PitchDeep,
                            focusedBorderColor = GoldPrimary, unfocusedBorderColor = PitchOutline,
                            focusedTextColor = IvoryText, unfocusedTextColor = IvoryText
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = subNum,
                        onValueChange = { subNum = it.filter { c -> c.isDigit() }.take(2) },
                        label = { Text("Nº camisa") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = PitchDeep, unfocusedContainerColor = PitchDeep,
                            focusedBorderColor = GoldPrimary, unfocusedBorderColor = PitchOutline,
                            focusedTextColor = IvoryText, unfocusedTextColor = IvoryText
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(PlayerPositions.all) { pos ->
                            FilterChip(selected = subPos == pos, onClick = { subPos = pos }, label = { Text(pos) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = subName.isNotBlank(),
                    onClick = {
                        onAddManualSub(selectedTeamSide, subName, subNum.toIntOrNull() ?: 18, subPos)
                        showAddSubDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = OnGold)
                ) { Text("Adicionar", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showAddSubDialog = false }) { Text("Cancelar", color = SageText) }
            }
        )
    }

    // Finalize Match Dialog (select MVP)
    if (showFinalizeDialog) {
        var mvpName by remember { mutableStateOf(match.mvpPlayerName) }
        AlertDialog(
            onDismissRequest = { showFinalizeDialog = false },
            containerColor = PitchCard,
            title = { Text("Finalizar Partida", color = GoldBright) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Placar final: ${match.homeClubName} ${match.homeScore ?: 0} × ${match.awayScore ?: 0} ${match.awayClubName}",
                        style = MaterialTheme.typography.titleSmall,
                        color = IvoryText
                    )
                    OutlinedTextField(
                        value = mvpName,
                        onValueChange = { mvpName = it },
                        label = { Text("MVP do jogo (opcional)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = PitchDeep, unfocusedContainerColor = PitchDeep,
                            focusedBorderColor = GoldPrimary, unfocusedBorderColor = PitchOutline,
                            focusedTextColor = IvoryText, unfocusedTextColor = IvoryText
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        periodLabel = "Finalizada"
                        onFinalizeMatch(elapsedSeconds, mvpName)
                        showFinalizeDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldLive, contentColor = OnGold)
                ) { Text("Confirmar Final", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showFinalizeDialog = false }) { Text("Cancelar", color = SageText) }
            }
        )
    }

    // Delete Match Confirmation
    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = PitchCard,
            title = { Text("Excluir Partida?", color = AlertCrimson) },
            text = {
                Text(
                    "Esta ação apaga permanentemente o jogo, escalações, eventos e fotos locais.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SageText
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteMatch()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AlertCrimson, contentColor = IvoryText)
                ) { Text("Excluir", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancelar", color = SageText) }
            }
        )
    }
}

@Composable
private fun QuickEventButton(
    label: String,
    icon: ImageVector,
    bg: Color,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
        modifier = modifier
            .defaultMinSize(minHeight = 46.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(17.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun TeamSwitchTab(
    label: String,
    selected: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) accent.copy(alpha = 0.2f) else Color.Transparent)
            .border(if (selected) 1.dp else 0.dp, if (selected) accent else Color.Transparent, RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium),
            color = if (selected) accent else SageText,
            maxLines = 1
        )
    }
}

@Composable
private fun DetailLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MutedSage)
        Spacer(modifier = Modifier.width(12.dp))
        Text(value, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = IvoryText, textAlign = TextAlign.End)
    }
}

@Composable
private fun EventTimelineRow(ev: MatchEventEntity, modifier: Modifier = Modifier) {
    val accent = when (ev.eventType) {
        "GOLO" -> EmeraldLive
        "ASSISTENCIA" -> GoldBright
        "AMARELO" -> AmberWarn
        "VERMELHO" -> AlertCrimson
        "SUBSTITUICAO" -> Color(0xFF56CCF2)
        else -> SageText
    }
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = PitchDeep,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.3f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = ev.minuteLabel,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = accent,
                modifier = Modifier.width(34.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = ev.playerName,
                    style = MaterialTheme.typography.labelLarge,
                    color = IvoryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = ev.detail,
                    style = MaterialTheme.typography.labelSmall,
                    color = SageText
                )
            }
            StatusPill("Eq. ${ev.teamSide}", PitchCard, accent)
        }
    }
}
