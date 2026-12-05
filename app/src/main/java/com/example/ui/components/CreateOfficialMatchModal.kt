package com.example.ui.components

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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.CalendarDayItem
import com.example.data.ClubEntity
import com.example.data.DateUtils
import com.example.data.EmblemPresets
import com.example.data.PlayerEntity
import com.example.data.TacticsConfig
import com.example.ui.DraftLineupSlot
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

@Composable
private fun officialFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = PitchDeep,
    unfocusedContainerColor = PitchDeep,
    focusedBorderColor = GoldPrimary,
    unfocusedBorderColor = PitchOutline,
    focusedTextColor = IvoryText,
    unfocusedTextColor = IvoryText,
    focusedLabelColor = GoldBright,
    unfocusedLabelColor = SageText,
    cursorColor = GoldBright
)

private fun buildDefaultDraftLineup(
    formationName: String,
    clubName: String,
    registeredPlayers: List<PlayerEntity>
): List<DraftLineupSlot> {
    val spec = TacticsConfig.byName(formationName)
    val clubPlayers = registeredPlayers.filter { it.clubName.equals(clubName.trim(), ignoreCase = true) }
    return spec.slots.mapIndexed { idx, slot ->
        val found = clubPlayers.getOrNull(idx)
        DraftLineupSlot(
            slotIndex = idx,
            shirtNumber = found?.shirtNumber ?: slot.defaultNumber,
            name = found?.name ?: "Camisa #${slot.defaultNumber}",
            shortCode = slot.shortCode,
            fullPosition = slot.fullPosition
        )
    }
}

@Composable
fun CreateOfficialMatchModal(
    weekDays: List<CalendarDayItem>,
    clubs: List<ClubEntity>,
    registeredPlayers: List<PlayerEntity>,
    availableLeagues: List<String>,
    initialHomeClub: String? = null,
    onDismiss: () -> Unit,
    onCreateNewLeague: (name: String, location: String) -> Unit,
    onCreateOfficialMatch: (
        championship: String,
        homeClubName: String,
        homeEmblemPreset: String,
        awayClubName: String,
        awayEmblemPreset: String,
        visitorMode: String,
        formation: String,
        homeLineup: List<DraftLineupSlot>,
        awayLineup: List<DraftLineupSlot>,
        dateIso: String,
        timeLabel: String,
        fieldName: String,
        neighborhood: String,
        priceMzn: Int,
        maxPlayers: Int,
        notes: String
    ) -> Unit
) {
    val defaultHomeObj = clubs.firstOrNull { it.name.equals(initialHomeClub, ignoreCase = true) } ?: clubs.firstOrNull()
    val defaultAwayObj = clubs.firstOrNull { it.name != defaultHomeObj?.name } ?: clubs.lastOrNull()

    var selectedLeague by remember {
        mutableStateOf(defaultHomeObj?.championship ?: availableLeagues.firstOrNull() ?: "Liga BE-Lwezer")
    }
    var showNewLeagueDialog by remember { mutableStateOf(false) }

    var homeClubName by remember { mutableStateOf(defaultHomeObj?.name ?: "Esmeralda FC") }
    var homePreset by remember { mutableStateOf(defaultHomeObj?.emblemPreset ?: EmblemPresets.ESMERALDA) }

    var visitorMode by remember { mutableStateOf("CLUBE") } // CLUBE, RIVAL, INTERNO
    var awayClubName by remember { mutableStateOf(defaultAwayObj?.name ?: "Águia Dourada") }
    var awayPreset by remember { mutableStateOf(defaultAwayObj?.emblemPreset ?: EmblemPresets.AGUIA_DOURADA) }
    var rivalName by remember { mutableStateOf("Rival do Bairro FC") }
    var rivalPreset by remember { mutableStateOf(EmblemPresets.ESTRELA_VERMELHA) }

    val effectiveAwayName = when (visitorMode) {
        "RIVAL" -> rivalName.ifBlank { "Rival FC" }
        "INTERNO" -> "${homeClubName.substringBefore(" ")} B (Interno)"
        else -> awayClubName
    }
    val effectiveAwayPreset = when (visitorMode) {
        "RIVAL" -> rivalPreset
        "INTERNO" -> homePreset
        else -> awayPreset
    }

    var selectedFormation by remember { mutableStateOf(TacticsConfig.formations.first().name) }
    var editingTeamTab by remember { mutableStateOf("A") } // A or B

    var homeLineup by remember {
        mutableStateOf(buildDefaultDraftLineup(selectedFormation, homeClubName, registeredPlayers))
    }
    var awayLineup by remember {
        mutableStateOf(buildDefaultDraftLineup(selectedFormation, effectiveAwayName, registeredPlayers))
    }

    // Re-sync positions when formation changes while preserving custom entered names
    LaunchedEffect(selectedFormation) {
        val spec = TacticsConfig.byName(selectedFormation)
        homeLineup = spec.slots.mapIndexed { idx, slot ->
            val prev = homeLineup.getOrNull(idx)
            DraftLineupSlot(
                slotIndex = idx,
                shirtNumber = prev?.shirtNumber ?: slot.defaultNumber,
                name = prev?.name ?: "Camisa #${slot.defaultNumber}",
                shortCode = slot.shortCode,
                fullPosition = slot.fullPosition
            )
        }
        awayLineup = spec.slots.mapIndexed { idx, slot ->
            val prev = awayLineup.getOrNull(idx)
            DraftLineupSlot(
                slotIndex = idx,
                shirtNumber = prev?.shirtNumber ?: slot.defaultNumber,
                name = prev?.name ?: "Camisa #${slot.defaultNumber}",
                shortCode = slot.shortCode,
                fullPosition = slot.fullPosition
            )
        }
    }

    var editingSlot by remember { mutableStateOf<Pair<String, DraftLineupSlot>?>(null) }
    var selectedDateIso by remember { mutableStateOf(DateUtils.dateIsoWithOffset(0)) }
    var timeLabel by remember { mutableStateOf("19:30") }
    var fieldName by remember { mutableStateOf("Arena Lwezer Society") }
    var neighborhood by remember { mutableStateOf(defaultHomeObj?.neighborhood ?: "Polana Cimento") }
    var priceMznText by remember { mutableStateOf("150") }
    var limitPlayersText by remember { mutableStateOf("22") }
    var rulesNotes by remember { mutableStateOf("") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = PitchObsidian
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(PitchDeep, PitchObsidian)))
                    .statusBarsPadding()
            ) {
                // Top Modal Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Filled.Close, contentDescription = "Fechar", tint = SageText)
                        }
                        Column {
                            Text(
                                text = "Criar Nova Partida",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = GoldBright
                            )
                            Text(
                                text = "Confronto oficial, tática e onze inicial",
                                style = MaterialTheme.typography.labelSmall,
                                color = SageText
                            )
                        }
                    }
                    StatusPill("OFICIAL", EmeraldLiveContainer, EmeraldLive)
                }

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 1. Visual Confrontation Panel with Swap Sides button
                    item {
                        Card(
                            shape = MaterialTheme.shapes.extraLarge,
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF071B11)),
                            border = BorderStroke(1.2.dp, GoldPrimary.copy(alpha = 0.6f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(GoldPrimary.copy(alpha = 0.14f), Color.Transparent)
                                        )
                                    )
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = selectedLeague.uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 1.sp
                                    ),
                                    color = GoldBright
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    // Mandante
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        ClubEmblemBadge(
                                            shortCode = homeClubName.take(3).uppercase(),
                                            preset = homePreset,
                                            size = 58.dp
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = homeClubName,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = IvoryText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = TextAlign.Center
                                        )
                                        Text("MANDANTE", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = EmeraldLive)
                                    }

                                    // Invert Sides Button
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.padding(horizontal = 6.dp)
                                    ) {
                                        IconButton(
                                            onClick = {
                                                if (visitorMode == "CLUBE") {
                                                    val tmpName = homeClubName
                                                    val tmpPreset = homePreset
                                                    val tmpLineup = homeLineup
                                                    homeClubName = awayClubName
                                                    homePreset = awayPreset
                                                    awayClubName = tmpName
                                                    awayPreset = tmpPreset
                                                    homeLineup = awayLineup
                                                    awayLineup = tmpLineup
                                                } else if (visitorMode == "RIVAL") {
                                                    val tmpName = homeClubName
                                                    val tmpPreset = homePreset
                                                    homeClubName = rivalName.ifBlank { "Rival FC" }
                                                    homePreset = rivalPreset
                                                    rivalName = tmpName
                                                    rivalPreset = tmpPreset
                                                } else {
                                                    val tmp = homeLineup
                                                    homeLineup = awayLineup
                                                    awayLineup = tmp
                                                }
                                            },
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(CircleShape)
                                                .background(GoldContainer)
                                                .border(1.dp, GoldPrimary, CircleShape)
                                                .testTag("swap_teams_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.SwapHoriz,
                                                contentDescription = "Inverter mandante e visitante",
                                                tint = GoldBright
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text("Inverter", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = GoldPrimary)
                                    }

                                    // Visitante
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        ClubEmblemBadge(
                                            shortCode = effectiveAwayName.take(3).uppercase(),
                                            preset = effectiveAwayPreset,
                                            size = 58.dp
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = effectiveAwayName,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = IvoryText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = TextAlign.Center
                                        )
                                        Text("VISITANTE", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = GoldBright)
                                    }
                                }
                            }
                        }
                    }

                    // 2. Liga / Campeonato Selector with "+ Criar nova liga"
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            SectionHeader(
                                title = "Liga / Campeonato",
                                actionLabel = "+ Criar nova liga",
                                onActionClick = { showNewLeagueDialog = true }
                            )
                            val leagues = (availableLeagues + selectedLeague).distinct()
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(leagues) { lg ->
                                    val selected = lg.equals(selectedLeague, ignoreCase = true)
                                    FilterChip(
                                        selected = selected,
                                        onClick = { selectedLeague = lg },
                                        label = { Text(lg) },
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
                    }

                    // 3. Home Team (Mandante)
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Equipa da Casa (Mandante)",
                                style = MaterialTheme.typography.titleSmall,
                                color = EmeraldLive
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(clubs) { club ->
                                    val selected = club.name.equals(homeClubName, ignoreCase = true)
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            homeClubName = club.name
                                            homePreset = club.emblemPreset
                                            neighborhood = club.neighborhood
                                            homeLineup = buildDefaultDraftLineup(selectedFormation, club.name, registeredPlayers)
                                        },
                                        label = { Text(club.name) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = EmeraldLive,
                                            selectedLabelColor = OnGold,
                                            containerColor = PitchCard,
                                            labelColor = SageText
                                        )
                                    )
                                }
                            }
                        }
                    }

                    // 4. Visitor Team with Tabs: "Clube", "Rival", "Jogo Interno"
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Equipa Visitante",
                                style = MaterialTheme.typography.titleSmall,
                                color = GoldBright
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(PitchDeep)
                                    .border(1.dp, PitchOutlineSoft, RoundedCornerShape(14.dp))
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                listOf(
                                    "CLUBE" to "Clube",
                                    "RIVAL" to "Rival",
                                    "INTERNO" to "Jogo Interno"
                                ).forEach { (key, label) ->
                                    val selected = visitorMode == key
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (selected) GoldPrimary else Color.Transparent)
                                            .clickable {
                                                visitorMode = key
                                                if (key == "INTERNO") {
                                                    awayLineup = buildDefaultDraftLineup(selectedFormation, "$homeClubName B", emptyList())
                                                }
                                            }
                                            .padding(vertical = 9.dp)
                                            .testTag("visitor_mode_${key.lowercase()}"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium
                                            ),
                                            color = if (selected) OnGold else SageText
                                        )
                                    }
                                }
                            }

                            when (visitorMode) {
                                "CLUBE" -> {
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(clubs) { club ->
                                            val selected = club.name.equals(awayClubName, ignoreCase = true)
                                            FilterChip(
                                                selected = selected,
                                                onClick = {
                                                    awayClubName = club.name
                                                    awayPreset = club.emblemPreset
                                                    awayLineup = buildDefaultDraftLineup(selectedFormation, club.name, registeredPlayers)
                                                },
                                                label = { Text(club.name) },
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

                                "RIVAL" -> {
                                    OutlinedTextField(
                                        value = rivalName,
                                        onValueChange = { rivalName = it },
                                        label = { Text("Nome da equipa rival") },
                                        singleLine = true,
                                        colors = officialFieldColors(),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(EmblemPresets.all) { preset ->
                                            val selected = rivalPreset == preset.key
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = if (selected) GoldContainer else PitchCard,
                                                border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) GoldBright else PitchOutlineSoft),
                                                modifier = Modifier.clickable { rivalPreset = preset.key }
                                            ) {
                                                Box(modifier = Modifier.padding(6.dp)) {
                                                    ClubEmblemBadge(preset.shortCode, preset.key, size = 34.dp)
                                                }
                                            }
                                        }
                                    }
                                }

                                else -> {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = EmeraldLiveContainer.copy(alpha = 0.45f),
                                        border = BorderStroke(1.dp, EmeraldLive.copy(alpha = 0.4f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "Jogo treino interno entre ${homeClubName} (Equipa A) e $effectiveAwayName (Equipa B).",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = IvoryText,
                                            modifier = Modifier.padding(12.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 5. Plantel & Esquema Tático (1 a 11 com edição manual)
                    item {
                        Card(
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(containerColor = PitchCard),
                            border = BorderStroke(1.dp, PitchOutline)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                SectionHeader(title = "Plantel & Esquema Tático")
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(TacticsConfig.formations) { f ->
                                        val selected = f.name == selectedFormation
                                        FilterChip(
                                            selected = selected,
                                            onClick = { selectedFormation = f.name },
                                            label = { Text(f.name) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = EmeraldLive,
                                                selectedLabelColor = OnGold,
                                                containerColor = PitchDeep,
                                                labelColor = SageText
                                            )
                                        )
                                    }
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilterChip(
                                        selected = editingTeamTab == "A",
                                        onClick = { editingTeamTab = "A" },
                                        label = { Text("Equipa A (${homeClubName.take(12)})") },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = GoldPrimary,
                                            selectedLabelColor = OnGold,
                                            containerColor = PitchDeep,
                                            labelColor = SageText
                                        )
                                    )
                                    FilterChip(
                                        selected = editingTeamTab == "B",
                                        onClick = { editingTeamTab = "B" },
                                        label = { Text("Equipa B (${effectiveAwayName.take(12)})") },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = GoldPrimary,
                                            selectedLabelColor = OnGold,
                                            containerColor = PitchDeep,
                                            labelColor = SageText
                                        )
                                    )
                                }

                                val currentList = if (editingTeamTab == "A") homeLineup else awayLineup
                                Text(
                                    text = "Onze Inicial (1 a 11) • Toque num atleta para editar ou adicionar nome manual:",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedSage
                                )

                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    currentList.forEach { slot ->
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = PitchDeep,
                                            border = BorderStroke(1.dp, PitchOutlineSoft),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable { editingSlot = editingTeamTab to slot }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(28.dp)
                                                        .clip(CircleShape)
                                                        .background(if (editingTeamTab == "A") EmeraldLiveContainer else GoldContainer),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = "${slot.shirtNumber}",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                                        color = if (editingTeamTab == "A") EmeraldLive else GoldBright
                                                    )
                                                }
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = slot.name,
                                                        style = MaterialTheme.typography.labelLarge,
                                                        color = IvoryText,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = slot.fullPosition,
                                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                                        color = MutedSage
                                                    )
                                                }
                                                Icon(
                                                    imageVector = Icons.Filled.Edit,
                                                    contentDescription = "Editar atleta",
                                                    tint = GoldPrimary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 6. Data, Hora, Campo, Preço (MZN), Limite & Regras
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            SectionHeader(title = "Data, Local & Regras")
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(weekDays) { day ->
                                    FilterChip(
                                        selected = day.dateIso == selectedDateIso,
                                        onClick = { selectedDateIso = day.dateIso },
                                        label = { Text(if (day.isToday) "Hoje (${day.dayNumber})" else "${day.dayOfWeekShort} ${day.dayNumber}") },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = GoldPrimary,
                                            selectedLabelColor = OnGold,
                                            containerColor = PitchCard,
                                            labelColor = SageText
                                        )
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = selectedDateIso,
                                    onValueChange = { selectedDateIso = it },
                                    label = { Text("Data (AAAA-MM-DD)") },
                                    singleLine = true,
                                    colors = officialFieldColors(),
                                    modifier = Modifier.weight(1.2f)
                                )
                                OutlinedTextField(
                                    value = timeLabel,
                                    onValueChange = { timeLabel = it },
                                    label = { Text("Hora") },
                                    singleLine = true,
                                    colors = officialFieldColors(),
                                    modifier = Modifier.weight(0.8f)
                                )
                            }
                            OutlinedTextField(
                                value = fieldName,
                                onValueChange = { fieldName = it },
                                label = { Text("Campo / Arena") },
                                singleLine = true,
                                colors = officialFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = neighborhood,
                                onValueChange = { neighborhood = it },
                                label = { Text("Localização / Bairro") },
                                singleLine = true,
                                colors = officialFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = priceMznText,
                                    onValueChange = { priceMznText = it.filter { c -> c.isDigit() } },
                                    label = { Text("Preço/Jogador (MZN)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    colors = officialFieldColors(),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = limitPlayersText,
                                    onValueChange = { limitPlayersText = it.filter { c -> c.isDigit() } },
                                    label = { Text("Limite Jogadores") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    colors = officialFieldColors(),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            OutlinedTextField(
                                value = rulesNotes,
                                onValueChange = { rulesNotes = it },
                                label = { Text("Descrição / Regras da partida") },
                                placeholder = { Text("Ex: Chegar 15 min antes, coletes obrigatórios...", color = MutedSage) },
                                minLines = 2,
                                colors = officialFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }
                }

                // Bottom Green CTA: "Criar Partida Oficial"
                Surface(
                    color = PitchDeep,
                    shadowElevation = 10.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        HorizontalDivider(color = PitchOutlineSoft)
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = {
                                onCreateOfficialMatch(
                                    selectedLeague,
                                    homeClubName,
                                    homePreset,
                                    effectiveAwayName,
                                    effectiveAwayPreset,
                                    visitorMode,
                                    selectedFormation,
                                    homeLineup,
                                    awayLineup,
                                    selectedDateIso,
                                    timeLabel,
                                    fieldName,
                                    neighborhood,
                                    priceMznText.toIntOrNull() ?: 150,
                                    limitPlayersText.toIntOrNull() ?: 22,
                                    rulesNotes
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 52.dp)
                                .testTag("confirm_create_official_match"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldLive,
                                contentColor = Color(0xFF042012)
                            )
                        ) {
                            Icon(Icons.Filled.SportsSoccer, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Criar Partida Oficial",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold)
                            )
                        }
                    }
                }
            }
        }
    }

    // Inline Edit Slot Dialog (manual player name & shirt number)
    editingSlot?.let { (teamSide, slot) ->
        var pName by remember(slot) { mutableStateOf(slot.name) }
        var pNum by remember(slot) { mutableStateOf("${slot.shirtNumber}") }
        AlertDialog(
            onDismissRequest = { editingSlot = null },
            containerColor = PitchCard,
            title = { Text("Editar ${slot.shortCode} • Equipa $teamSide", color = GoldBright) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(slot.fullPosition, style = MaterialTheme.typography.bodySmall, color = SageText)
                    OutlinedTextField(
                        value = pName,
                        onValueChange = { pName = it },
                        label = { Text("Nome do atleta") },
                        singleLine = true,
                        colors = officialFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = pNum,
                        onValueChange = { pNum = it.filter { c -> c.isDigit() }.take(2) },
                        label = { Text("Nº da camisa") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = officialFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val updated = slot.copy(
                            name = pName.trim().ifEmpty { "Camisa #${pNum.ifBlank { "${slot.shirtNumber}" }}" },
                            shirtNumber = pNum.toIntOrNull()?.coerceIn(1, 99) ?: slot.shirtNumber
                        )
                        if (teamSide == "A") {
                            homeLineup = homeLineup.map { if (it.slotIndex == slot.slotIndex) updated else it }
                        } else {
                            awayLineup = awayLineup.map { if (it.slotIndex == slot.slotIndex) updated else it }
                        }
                        editingSlot = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldLive, contentColor = OnGold)
                ) { Text("Aplicar", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { editingSlot = null }) { Text("Cancelar", color = SageText) }
            }
        )
    }

    // Inline "+ Criar nova liga" dialog
    if (showNewLeagueDialog) {
        var newName by remember { mutableStateOf("") }
        var newLoc by remember { mutableStateOf("Maputo") }
        AlertDialog(
            onDismissRequest = { showNewLeagueDialog = false },
            containerColor = PitchCard,
            title = { Text("+ Criar Nova Liga", color = GoldBright) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text("Nome da liga / torneio") },
                        singleLine = true,
                        colors = officialFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newLoc,
                        onValueChange = { newLoc = it },
                        label = { Text("Cidade / Bairro") },
                        singleLine = true,
                        colors = officialFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = newName.isNotBlank(),
                    onClick = {
                        val clean = newName.trim()
                        onCreateNewLeague(clean, newLoc.trim())
                        selectedLeague = clean
                        showNewLeagueDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = OnGold)
                ) { Text("Criar", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showNewLeagueDialog = false }) { Text("Cancelar", color = SageText) }
            }
        )
    }
}
