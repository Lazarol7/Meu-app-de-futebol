package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Sports
import androidx.compose.material.icons.filled.SportsSoccer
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ClubEntity
import com.example.ui.BeLwezerUiState
import com.example.ui.components.ClubEmblemBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.AlertCrimson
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
import com.example.ui.theme.PitchOutline
import com.example.ui.theme.PitchOutlineSoft
import com.example.ui.theme.SageText

@Composable
fun ClubsScreen(
    state: BeLwezerUiState,
    onChampionshipFilterChange: (String) -> Unit,
    onLocationFilterChange: (String) -> Unit,
    onAddClubClick: () -> Unit,
    onCreateMatchForClub: (ClubEntity) -> Unit,
    onToggleJoinClub: (ClubEntity) -> Unit,
    onDeleteClub: (ClubEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val isAdmin = state.isAdminAuthenticated
    val champs = listOf("TODOS") + state.availableChampionships
    val locations = listOf("TODOS") + state.availableLocations
    val filtered = state.filteredClubs

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 14.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header + "+ Adicionar Clube"
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column {
                    Text(
                        text = "Clubes do Bairro",
                        style = MaterialTheme.typography.headlineMedium,
                        color = IvoryText
                    )
                    Text(
                        text = "${filtered.size} equipa(s) encontradas • ${state.clubs.size} registadas",
                        style = MaterialTheme.typography.bodySmall,
                        color = SageText
                    )
                }
                if (isAdmin) {
                    Button(
                        onClick = onAddClubClick,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldPrimary,
                            contentColor = OnGold
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("clubs_add_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("+ Adicionar Clube", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }

        // Filter by Championship
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Campeonato",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = GoldBright,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(champs) { ch ->
                        val selected = state.clubChampionshipFilter.equals(ch, ignoreCase = true)
                        FilterChip(
                            selected = selected,
                            onClick = { onChampionshipFilterChange(ch) },
                            label = { Text(if (ch == "TODOS") "Todos" else ch) },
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

        // Filter by Location / Bairro
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Localização / Bairro",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = EmeraldLive,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(locations) { loc ->
                        val selected = state.clubLocationFilter.equals(loc, ignoreCase = true)
                        FilterChip(
                            selected = selected,
                            onClick = { onLocationFilterChange(loc) },
                            label = { Text(if (loc == "TODOS") "Todos os Bairros" else loc) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldLive,
                                selectedLabelColor = OnGold,
                                containerColor = PitchDeep,
                                labelColor = SageText
                            )
                        )
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    EmptyStateCard(
                        icon = Icons.Filled.Shield,
                        title = "Nenhum clube neste filtro",
                        subtitle = if (isAdmin) "Altere o campeonato/bairro ou adicione um novo clube." else "Altere o campeonato ou bairro para ver outros clubes.",
                        actionLabel = if (isAdmin) "+ Adicionar Clube" else null,
                        onAction = if (isAdmin) onAddClubClick else null
                    )
                }
            }
        } else {
            itemsIndexed(filtered, key = { _, c -> c.id }) { idx, club ->
                NeighborhoodClubCard(
                    rank = idx + 1,
                    club = club,
                    isAdmin = isAdmin,
                    onCreateMatch = { onCreateMatchForClub(club) },
                    onToggleJoin = { onToggleJoinClub(club) },
                    onDelete = { onDeleteClub(club) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }
}

@Composable
private fun NeighborhoodClubCard(
    rank: Int,
    club: ClubEntity,
    isAdmin: Boolean,
    onCreateMatch: () -> Unit,
    onToggleJoin: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("club_card_${club.id}"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = PitchCard),
        border = BorderStroke(
            width = 1.dp,
            color = when {
                club.isUserMember -> EmeraldLive.copy(alpha = 0.6f)
                rank == 1 -> GoldPrimary.copy(alpha = 0.6f)
                else -> PitchOutline
            }
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ClubEmblemBadge(
                    shortCode = club.shortCode,
                    preset = club.emblemPreset,
                    customImagePath = club.customEmblemPath,
                    size = 54.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = club.name,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = IvoryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (club.isUserMember) {
                            Spacer(modifier = Modifier.width(6.dp))
                            StatusPill("Teu Clube", EmeraldLiveContainer, EmeraldLive)
                        }
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.LocationOn, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = club.neighborhood,
                            style = MaterialTheme.typography.bodySmall,
                            color = SageText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = GoldBright, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "${club.championship} • ${club.points} pts (${club.wins}V ${club.draws}E ${club.losses}D)",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldBright,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (isAdmin) {
                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                        Icon(
                            Icons.Filled.DeleteOutline,
                            contentDescription = "Remover clube",
                            tint = MutedSage.copy(alpha = 0.8f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = PitchOutlineSoft)
            Spacer(modifier = Modifier.height(10.dp))

            // Presidente, Treinador & Plantel Counter
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = PitchDeep,
                border = BorderStroke(1.dp, PitchOutlineSoft),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Person, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Presidente: ${club.presidentName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = IvoryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Sports, contentDescription = null, tint = EmeraldLive, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Treinador: ${club.coachName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = SageText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = GoldContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.Group, contentDescription = null, tint = GoldBright, modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${club.membersCount} no plantel",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = GoldBright
                                )
                            }
                        }
                    }
                }
            }

            if (isAdmin) {
                Spacer(modifier = Modifier.height(12.dp))

                // Action Buttons: "Criar Jogo" e "Juntar-se" (Admin only)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onCreateMatch,
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 44.dp)
                            .testTag("club_create_match_${club.id}"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, GoldPrimary),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldBright)
                    ) {
                        Icon(Icons.Filled.SportsSoccer, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Criar Jogo", fontWeight = FontWeight.Bold, maxLines = 1)
                    }

                    if (club.isUserMember) {
                        OutlinedButton(
                            onClick = onToggleJoin,
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 44.dp)
                                .testTag("club_join_${club.id}"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, EmeraldLive),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = EmeraldLive,
                                containerColor = EmeraldLiveContainer.copy(alpha = 0.5f)
                            )
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Membro", fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    } else {
                        Button(
                            onClick = onToggleJoin,
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 44.dp)
                                .testTag("club_join_${club.id}"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldPrimary,
                                contentColor = OnGold
                            )
                        ) {
                            Icon(Icons.Filled.GroupAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Juntar-se", fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}
