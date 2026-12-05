package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.CalendarDayItem
import com.example.data.ClubEntity
import com.example.data.DateUtils
import com.example.data.EmblemPresets
import com.example.data.MatchEntity
import com.example.data.MatchStatus
import com.example.data.PlayerEntity
import com.example.data.PlayerPositions
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MutedSage
import com.example.ui.theme.OnGold
import com.example.ui.theme.PitchCard
import com.example.ui.theme.PitchDeep
import com.example.ui.theme.PitchOutline
import com.example.ui.theme.PitchOutlineSoft
import com.example.ui.theme.SageText

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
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

@Composable
fun CreateMatchDialog(
    weekDays: List<CalendarDayItem>,
    clubs: List<ClubEntity>,
    initialHomeClub: String? = null,
    onDismiss: () -> Unit,
    onConfirm: (
        title: String,
        championship: String,
        homeClubName: String,
        awayClubName: String,
        fieldName: String,
        neighborhood: String,
        dateIso: String,
        timeLabel: String,
        format: String,
        feePerPlayer: String,
        maxPlayers: Int,
        isOpenForRegistration: Boolean,
        notes: String
    ) -> Unit
) {
    val defaultHome = initialHomeClub ?: clubs.getOrNull(0)?.name ?: "Esmeralda FC"
    val defaultAway = clubs.firstOrNull { !it.name.equals(defaultHome, ignoreCase = true) }?.name ?: "Águia Dourada"
    var title by remember { mutableStateOf("") }
    var championship by remember {
        mutableStateOf(
            clubs.firstOrNull { it.name.equals(defaultHome, ignoreCase = true) }?.championship ?: "Liga BE-Lwezer"
        )
    }
    var homeClub by remember { mutableStateOf(defaultHome) }
    var awayClub by remember { mutableStateOf(defaultAway) }
    var fieldName by remember { mutableStateOf("Arena Lwezer Society") }
    var neighborhood by remember { mutableStateOf("Polana Cimento") }
    var selectedDateIso by remember { mutableStateOf(DateUtils.dateIsoWithOffset(0)) }
    var timeLabel by remember { mutableStateOf("19:30") }
    val formats = listOf("Society 7x7", "Futsal 5x5", "Campo 11x11")
    var selectedFormat by remember { mutableStateOf(formats[0]) }
    var fee by remember { mutableStateOf("150 MT") }
    var maxPlayersText by remember { mutableStateOf("14") }
    var isOpen by remember { mutableStateOf(true) }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PitchCard,
        title = {
            Text("+ Criar Novo Jogo", style = MaterialTheme.typography.headlineSmall, color = GoldBright)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Título da partida") },
                    placeholder = { Text("Ex: Jornada 14 • Clássico", color = MutedSage) },
                    singleLine = true,
                    colors = fieldColors(),
                    modifier = Modifier.fillMaxWidth().testTag("input_match_title")
                )
                OutlinedTextField(
                    value = championship,
                    onValueChange = { championship = it },
                    label = { Text("Campeonato / Liga") },
                    singleLine = true,
                    colors = fieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = homeClub,
                        onValueChange = { homeClub = it },
                        label = { Text("Casa") },
                        singleLine = true,
                        colors = fieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = awayClub,
                        onValueChange = { awayClub = it },
                        label = { Text("Visitante") },
                        singleLine = true,
                        colors = fieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                }
                Text("Dia do jogo", style = MaterialTheme.typography.labelMedium, color = GoldBright)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(weekDays) { day ->
                        FilterChip(
                            selected = day.dateIso == selectedDateIso,
                            onClick = { selectedDateIso = day.dateIso },
                            label = { Text(if (day.isToday) "Hoje" else "${day.dayOfWeekShort} ${day.dayNumber}") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldPrimary,
                                selectedLabelColor = OnGold,
                                containerColor = PitchDeep,
                                labelColor = SageText
                            )
                        )
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(formats) { fmt ->
                        FilterChip(
                            selected = fmt == selectedFormat,
                            onClick = {
                                selectedFormat = fmt
                                maxPlayersText = when (fmt) {
                                    "Futsal 5x5" -> "10"
                                    "Campo 11x11" -> "22"
                                    else -> "14"
                                }
                            },
                            label = { Text(fmt) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GoldPrimary,
                                selectedLabelColor = OnGold,
                                containerColor = PitchDeep,
                                labelColor = SageText
                            )
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = timeLabel,
                        onValueChange = { timeLabel = it },
                        label = { Text("Hora") },
                        singleLine = true,
                        colors = fieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = fee,
                        onValueChange = { fee = it },
                        label = { Text("Taxa") },
                        singleLine = true,
                        colors = fieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = maxPlayersText,
                        onValueChange = { maxPlayersText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Vagas") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = fieldColors(),
                        modifier = Modifier.width(72.dp)
                    )
                }
                OutlinedTextField(
                    value = fieldName,
                    onValueChange = { fieldName = it },
                    label = { Text("Campo / Arena") },
                    singleLine = true,
                    colors = fieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = neighborhood,
                    onValueChange = { neighborhood = it },
                    label = { Text("Bairro / Local") },
                    singleLine = true,
                    colors = fieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Inscrições abertas", style = MaterialTheme.typography.bodyMedium, color = IvoryText)
                    Switch(
                        checked = isOpen,
                        onCheckedChange = { isOpen = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = OnGold, checkedTrackColor = GoldPrimary)
                    )
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Observações (opcional)") },
                    colors = fieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(
                        title,
                        championship,
                        homeClub.ifBlank { "Equipa A" },
                        awayClub.ifBlank { "Equipa B" },
                        fieldName,
                        neighborhood,
                        selectedDateIso,
                        timeLabel,
                        selectedFormat,
                        fee,
                        maxPlayersText.toIntOrNull() ?: 14,
                        isOpen,
                        notes
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = OnGold),
                modifier = Modifier.testTag("confirm_create_match")
            ) { Text("Guardar Jogo", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = SageText) }
        }
    )
}

@Composable
fun MatchDetailDialog(
    match: MatchEntity,
    players: List<PlayerEntity>,
    onDismiss: () -> Unit,
    onToggleEnroll: () -> Unit,
    onSaveResult: (homeScore: Int, awayScore: Int, mvpName: String) -> Unit,
    onDelete: () -> Unit
) {
    var homeScore by remember(match.id) { mutableIntStateOf(match.homeScore ?: 0) }
    var awayScore by remember(match.id) { mutableIntStateOf(match.awayScore ?: 0) }
    var mvpName by remember(match.id) { mutableStateOf(match.mvpPlayerName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PitchCard,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(match.title, style = MaterialTheme.typography.titleLarge, color = GoldBright, modifier = Modifier.weight(1f))
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Remover partida", tint = AlertCrimson)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "${match.championship} • ${DateUtils.formatFriendlyDate(match.dateIso)} • ${match.timeLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = SageText
                )
                Text(
                    "${match.fieldName} (${match.neighborhood}) • ${match.format} • ${match.feePerPlayer}",
                    style = MaterialTheme.typography.bodySmall,
                    color = IvoryText
                )
                if (match.notes.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = PitchDeep,
                        border = BorderStroke(1.dp, PitchOutlineSoft)
                    ) {
                        Text(match.notes, style = MaterialTheme.typography.bodySmall, color = SageText, modifier = Modifier.padding(10.dp))
                    }
                }
                if (match.status == MatchStatus.OPEN) {
                    OutlinedButton(
                        onClick = onToggleEnroll,
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, if (match.isUserEnrolled) GoldPrimary else EmeraldLive)
                    ) {
                        Text(
                            text = if (match.isUserEnrolled) "Cancelar inscrição (${match.enrolledPlayers}/${match.maxPlayers})"
                            else "Confirmar inscrição (${match.enrolledPlayers}/${match.maxPlayers})",
                            color = if (match.isUserEnrolled) GoldBright else EmeraldLive,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                HorizontalDivider(color = PitchOutlineSoft)
                Text(
                    text = if (match.status == MatchStatus.FINISHED) "Editar Resultado & MVP" else "Registar Resultado & Finalizar",
                    style = MaterialTheme.typography.titleSmall,
                    color = GoldBright
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ScoreStepper(match.homeShortCode, homeScore, { homeScore = (homeScore - 1).coerceAtLeast(0) }, { homeScore++ })
                    Text("×", style = MaterialTheme.typography.headlineMedium, color = MutedSage)
                    ScoreStepper(match.awayShortCode, awayScore, { awayScore = (awayScore - 1).coerceAtLeast(0) }, { awayScore++ })
                }
                OutlinedTextField(
                    value = mvpName,
                    onValueChange = { mvpName = it },
                    label = { Text("MVP do jogo") },
                    singleLine = true,
                    colors = fieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
                if (players.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(players.take(6)) { p ->
                            FilterChip(
                                selected = mvpName.equals(p.name, ignoreCase = true),
                                onClick = { mvpName = p.name },
                                label = { Text(p.nickname) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GoldContainer,
                                    selectedLabelColor = GoldBright,
                                    containerColor = PitchDeep,
                                    labelColor = SageText
                                )
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSaveResult(homeScore, awayScore, mvpName) },
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = OnGold)
            ) { Text("Guardar", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Fechar", color = SageText) }
        }
    )
}

@Composable
private fun ScoreStepper(label: String, value: Int, onDec: () -> Unit, onInc: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = IvoryText)
        Spacer(modifier = Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onDec, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Filled.Remove, contentDescription = "Menos", tint = SageText)
            }
            Text("$value", style = MaterialTheme.typography.headlineMedium, color = GoldBright, textAlign = TextAlign.Center, modifier = Modifier.width(34.dp))
            IconButton(onClick = onInc, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Filled.Add, contentDescription = "Mais", tint = EmeraldLive)
            }
        }
    }
}

@Composable
fun CreatePlayerDialog(
    clubs: List<ClubEntity>,
    onDismiss: () -> Unit,
    onConfirm: (
        name: String,
        nickname: String,
        position: String,
        clubName: String,
        championship: String,
        shirtNumber: Int,
        matchesPlayed: Int,
        goals: Int,
        assists: Int,
        draws: Int,
        mvpCount: Int
    ) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var nickname by remember { mutableStateOf("") }
    var selectedPos by remember { mutableStateOf("Avançado") }
    var clubName by remember { mutableStateOf(clubs.firstOrNull()?.name ?: "Esmeralda FC") }
    var championship by remember { mutableStateOf(clubs.firstOrNull()?.championship ?: "Liga BE-Lwezer") }
    var shirtText by remember { mutableStateOf("9") }
    var matchesText by remember { mutableStateOf("1") }
    var goalsText by remember { mutableStateOf("1") }
    var assistsText by remember { mutableStateOf("0") }
    var drawsText by remember { mutableStateOf("0") }
    var mvpText by remember { mutableStateOf("0") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PitchCard,
        title = { Text("+ Adicionar Artilheiro", color = GoldBright) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nome completo") }, singleLine = true, colors = fieldColors(), modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = nickname, onValueChange = { nickname = it }, label = { Text("Alcunha") }, singleLine = true, colors = fieldColors(), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = shirtText, onValueChange = { shirtText = it.filter { c -> c.isDigit() } }, label = { Text("Nº") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, colors = fieldColors(), modifier = Modifier.width(68.dp))
                }
                Text("Posição", style = MaterialTheme.typography.labelMedium, color = GoldBright)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(PlayerPositions.all) { pos ->
                        FilterChip(
                            selected = pos == selectedPos,
                            onClick = { selectedPos = pos },
                            label = { Text(pos) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldPrimary, selectedLabelColor = OnGold, containerColor = PitchDeep, labelColor = SageText)
                        )
                    }
                }
                OutlinedTextField(value = clubName, onValueChange = { clubName = it }, label = { Text("Clube") }, singleLine = true, colors = fieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = championship, onValueChange = { championship = it }, label = { Text("Campeonato") }, singleLine = true, colors = fieldColors(), modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = matchesText, onValueChange = { matchesText = it.filter { c -> c.isDigit() } }, label = { Text("Jogos") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, colors = fieldColors(), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = goalsText, onValueChange = { goalsText = it.filter { c -> c.isDigit() } }, label = { Text("Golos") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, colors = fieldColors(), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = assistsText, onValueChange = { assistsText = it.filter { c -> c.isDigit() } }, label = { Text("Assist.") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, colors = fieldColors(), modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = drawsText, onValueChange = { drawsText = it.filter { c -> c.isDigit() } }, label = { Text("Empates (E)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, colors = fieldColors(), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = mvpText, onValueChange = { mvpText = it.filter { c -> c.isDigit() } }, label = { Text("Prémios MVP") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, colors = fieldColors(), modifier = Modifier.weight(1f))
                }
            }
        },
        confirmButton = {
            Button(
                enabled = name.isNotBlank(),
                onClick = {
                    onConfirm(
                        name, nickname, selectedPos, clubName, championship,
                        shirtText.toIntOrNull() ?: 9,
                        matchesText.toIntOrNull() ?: 1,
                        goalsText.toIntOrNull() ?: 0,
                        assistsText.toIntOrNull() ?: 0,
                        drawsText.toIntOrNull() ?: 0,
                        mvpText.toIntOrNull() ?: 0
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = OnGold)
            ) { Text("Registar", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = SageText) }
        }
    )
}

@Composable
fun EditPlayerStatsDialog(
    player: PlayerEntity,
    onDismiss: () -> Unit,
    onAdjust: (goals: Int, assists: Int, draws: Int, mvp: Int, matches: Int) -> Unit,
    onDelete: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PitchCard,
        title = {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(player.name, color = GoldBright, style = MaterialTheme.typography.titleLarge)
                    Text("${player.position} • ${player.clubName} • G+: ${player.gPlus}", style = MaterialTheme.typography.labelSmall, color = SageText)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Remover", tint = AlertCrimson)
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                StatAdjustRow("Golos (G)", player.goals, { onAdjust(-1, 0, 0, 0, 0) }, { onAdjust(1, 0, 0, 0, 0) })
                StatAdjustRow("Assistências (A)", player.assists, { onAdjust(0, -1, 0, 0, 0) }, { onAdjust(0, 1, 0, 0, 0) })
                StatAdjustRow("Empates (E)", player.draws, { onAdjust(0, 0, -1, 0, 0) }, { onAdjust(0, 0, 1, 0, 0) })
                StatAdjustRow("Prémios MVP", player.mvpCount, { onAdjust(0, 0, 0, -1, 0) }, { onAdjust(0, 0, 0, 1, 0) })
                StatAdjustRow("Jogos Realiz. (J)", player.matchesPlayed, { onAdjust(0, 0, 0, 0, -1) }, { onAdjust(0, 0, 0, 0, 1) })
            }
        },
        confirmButton = {
            Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = OnGold)) {
                Text("Concluir", fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun StatAdjustRow(label: String, value: Int, onMinus: () -> Unit, onPlus: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = IvoryText)
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onMinus, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Filled.Remove, contentDescription = "Diminuir", tint = SageText)
            }
            Text("$value", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = GoldBright, textAlign = TextAlign.Center, modifier = Modifier.width(34.dp))
            IconButton(onClick = onPlus, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Filled.Add, contentDescription = "Aumentar", tint = EmeraldLive)
            }
        }
    }
}

@Composable
fun CreateClubDialog(
    onDismiss: () -> Unit,
    onConfirm: (
        name: String,
        shortCode: String,
        neighborhood: String,
        championship: String,
        president: String,
        coach: String,
        emblemPreset: String,
        members: Int
    ) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var shortCode by remember { mutableStateOf("") }
    var neighborhood by remember { mutableStateOf("") }
    var championship by remember { mutableStateOf("Liga BE-Lwezer") }
    var president by remember { mutableStateOf("") }
    var coach by remember { mutableStateOf("") }
    var selectedPreset by remember { mutableStateOf(EmblemPresets.ESMERALDA) }
    var membersText by remember { mutableStateOf("16") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PitchCard,
        title = { Text("+ Adicionar Clube", color = GoldBright) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nome da equipa") }, singleLine = true, colors = fieldColors(), modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = shortCode, onValueChange = { shortCode = it.take(3).uppercase() }, label = { Text("Sigla") }, singleLine = true, colors = fieldColors(), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = membersText, onValueChange = { membersText = it.filter { c -> c.isDigit() } }, label = { Text("Plantel") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, colors = fieldColors(), modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = neighborhood, onValueChange = { neighborhood = it }, label = { Text("Bairro / Localização") }, singleLine = true, colors = fieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = championship, onValueChange = { championship = it }, label = { Text("Campeonato") }, singleLine = true, colors = fieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = president, onValueChange = { president = it }, label = { Text("Presidente") }, singleLine = true, colors = fieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = coach, onValueChange = { coach = it }, label = { Text("Treinador") }, singleLine = true, colors = fieldColors(), modifier = Modifier.fillMaxWidth())
                Text("Emblema", style = MaterialTheme.typography.labelMedium, color = GoldBright)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(EmblemPresets.all) { preset ->
                        val selected = preset.key == selectedPreset
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) GoldContainer else PitchDeep,
                            border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) GoldBright else PitchOutlineSoft),
                            modifier = Modifier.clickable { selectedPreset = preset.key }
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                ClubEmblemBadge(shortCode = preset.shortCode, preset = preset.key, size = 36.dp)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(preset.shortCode, style = MaterialTheme.typography.labelSmall, color = IvoryText)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = name.isNotBlank(),
                onClick = { onConfirm(name, shortCode, neighborhood, championship, president, coach, selectedPreset, membersText.toIntOrNull() ?: 16) },
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = OnGold)
            ) { Text("Guardar Clube", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = SageText) }
        }
    )
}

@Composable
fun CreateNoticeDialog(
    defaultAuthor: String,
    onDismiss: () -> Unit,
    onConfirm: (title: String, body: String, category: String, author: String, isPinned: Boolean) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    val cats = listOf("AVISOS GERAIS", "TORNEIO")
    var selectedCat by remember { mutableStateOf("AVISOS GERAIS") }
    var author by remember { mutableStateOf(defaultAuthor) }
    var pinned by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PitchCard,
        title = { Text("Escrever Notificação", color = GoldBright) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Título") }, singleLine = true, colors = fieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Mensagem") }, minLines = 3, colors = fieldColors(), modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    cats.forEach { c ->
                        FilterChip(
                            selected = c == selectedCat,
                            onClick = { selectedCat = c },
                            label = { Text(if (c == "TORNEIO") "Torneio" else "Avisos Gerais") },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldPrimary, selectedLabelColor = OnGold, containerColor = PitchDeep, labelColor = SageText)
                        )
                    }
                }
                OutlinedTextField(value = author, onValueChange = { author = it }, label = { Text("Autor") }, singleLine = true, colors = fieldColors(), modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Fixar no topo", color = IvoryText)
                    Switch(checked = pinned, onCheckedChange = { pinned = it }, colors = SwitchDefaults.colors(checkedThumbColor = OnGold, checkedTrackColor = GoldPrimary))
                }
            }
        },
        confirmButton = {
            Button(
                enabled = title.isNotBlank() && body.isNotBlank(),
                onClick = { onConfirm(title, body, selectedCat, author, pinned) },
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = OnGold)
            ) { Text("Publicar", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = SageText) }
        }
    )
}

@Composable
fun CreateAdDialog(
    onDismiss: () -> Unit,
    onConfirm: (title: String, subtitle: String, sponsor: String, category: String, badge: String, contact: String, address: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var subtitle by remember { mutableStateOf("") }
    var sponsor by remember { mutableStateOf("") }
    val cats = listOf("RESTAURANTES", "BARBEARIAS", "OFICINAS", "OUTROS")
    var selectedCat by remember { mutableStateOf("RESTAURANTES") }
    var badge by remember { mutableStateOf("10% OFF") }
    var contact by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PitchCard,
        title = { Text("+ Publicar Anúncio Local", color = GoldBright) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Título do anúncio") }, singleLine = true, colors = fieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = subtitle, onValueChange = { subtitle = it }, label = { Text("Descrição da oferta") }, minLines = 2, colors = fieldColors(), modifier = Modifier.fillMaxWidth())
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(cats) { c ->
                        FilterChip(
                            selected = c == selectedCat,
                            onClick = { selectedCat = c },
                            label = { Text(c.lowercase().replaceFirstChar { it.uppercase() }) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldPrimary, selectedLabelColor = OnGold, containerColor = PitchDeep, labelColor = SageText)
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = sponsor, onValueChange = { sponsor = it }, label = { Text("Negócio / Loja") }, singleLine = true, colors = fieldColors(), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = badge, onValueChange = { badge = it }, label = { Text("Selo") }, singleLine = true, colors = fieldColors(), modifier = Modifier.width(104.dp))
                }
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Morada / Bairro") }, singleLine = true, colors = fieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = contact, onValueChange = { contact = it }, label = { Text("Contacto (Tel / WhatsApp)") }, singleLine = true, colors = fieldColors(), modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                enabled = title.isNotBlank(),
                onClick = { onConfirm(title, subtitle, sponsor, selectedCat, badge, contact, address) },
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = OnGold)
            ) { Text("Publicar", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = SageText) }
        }
    )
}

@Composable
fun SubmitPaymentProofDialog(
    defaultEmail: String,
    leagues: List<String>,
    onDismiss: () -> Unit,
    onConfirm: (leagueName: String, method: String, referenceCode: String, email: String) -> Unit
) {
    var leagueName by remember { mutableStateOf(leagues.firstOrNull() ?: "Liga BE-Lwezer") }
    var method by remember { mutableStateOf("M-Pesa") }
    var reference by remember { mutableStateOf("") }
    var email by remember { mutableStateOf(defaultEmail) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PitchCard,
        title = { Text("Submeter Comprovativo (600 MT)", color = GoldBright) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Método de pagamento", style = MaterialTheme.typography.labelMedium, color = GoldBright)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("M-Pesa", "e-Mola").forEach { m ->
                        FilterChip(
                            selected = method == m,
                            onClick = { method = m },
                            label = { Text(m) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldPrimary, selectedLabelColor = OnGold, containerColor = PitchDeep, labelColor = SageText)
                        )
                    }
                }
                OutlinedTextField(value = leagueName, onValueChange = { leagueName = it }, label = { Text("Liga") }, singleLine = true, colors = fieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = reference, onValueChange = { reference = it }, label = { Text("ID / Referência da transação") }, placeholder = { Text("Ex: MP261205.1840.B123", color = MutedSage) }, singleLine = true, colors = fieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("E-mail da conta") }, singleLine = true, colors = fieldColors(), modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                enabled = reference.isNotBlank(),
                onClick = { onConfirm(leagueName, method, reference, email) },
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = OnGold)
            ) { Text("Enviar", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = SageText) }
        }
    )
}

@Composable
fun CreateLeagueDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, location: String, teamsCount: Int) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var teamsText by remember { mutableStateOf("8") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PitchCard,
        title = { Text("Nova Liga Registada", color = GoldBright) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nome da liga") }, singleLine = true, colors = fieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Cidade / Bairro") }, singleLine = true, colors = fieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = teamsText, onValueChange = { teamsText = it.filter { c -> c.isDigit() } }, label = { Text("Nº de equipas") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, colors = fieldColors(), modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                enabled = name.isNotBlank(),
                onClick = { onConfirm(name, location, teamsText.toIntOrNull() ?: 8) },
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = OnGold)
            ) { Text("Registar (+30d)", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = SageText) }
        }
    )
}

@Composable
fun CreateSupportTicketDialog(
    onDismiss: () -> Unit,
    onConfirm: (type: String, subject: String, message: String) -> Unit
) {
    var type by remember { mutableStateOf("SUGESTÃO") }
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PitchCard,
        title = { Text("Nova Mensagem • Ouvidoria", color = GoldBright) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf("SUGESTÃO", "RECLAMAÇÃO", "SUPORTE")) { t ->
                        FilterChip(
                            selected = type == t,
                            onClick = { type = t },
                            label = { Text(t.lowercase().replaceFirstChar { it.uppercase() }) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = GoldPrimary, selectedLabelColor = OnGold, containerColor = PitchDeep, labelColor = SageText)
                        )
                    }
                }
                OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Assunto") }, singleLine = true, colors = fieldColors(), modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = message, onValueChange = { message = it }, label = { Text("Descreva a sua mensagem") }, minLines = 3, colors = fieldColors(), modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                enabled = subject.isNotBlank() && message.isNotBlank(),
                onClick = { onConfirm(type, subject, message) },
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = OnGold)
            ) { Text("Enviar", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = SageText) }
        }
    )
}
