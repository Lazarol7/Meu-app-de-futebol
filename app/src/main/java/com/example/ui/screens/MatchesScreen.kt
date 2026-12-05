package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.MatchEntity
import com.example.data.MatchStatus
import com.example.ui.BeLwezerUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MatchCard
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MutedSage
import com.example.ui.theme.OnGold
import com.example.ui.theme.PitchCard
import com.example.ui.theme.PitchDeep
import com.example.ui.theme.PitchOutline
import com.example.ui.theme.SageText

@Composable
fun MatchesScreen(
    state: BeLwezerUiState,
    onSearchChange: (String) -> Unit,
    onStatusFilterChange: (String) -> Unit,
    onCreateMatchClick: () -> Unit,
    onMatchClick: (MatchEntity) -> Unit,
    onToggleEnroll: (MatchEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val isAdmin = state.isAdminAuthenticated
    val filters = listOf(
        "ALL" to "Todas (${state.matches.size})",
        MatchStatus.OPEN to "Abertas (${state.openMatchesCount})",
        MatchStatus.SCHEDULED to "Agendadas (${state.matches.count { it.status == MatchStatus.SCHEDULED }})",
        MatchStatus.FINISHED to "Finalizadas (${state.finishedMatchesCount})"
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 14.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Partidas",
                        style = MaterialTheme.typography.headlineMedium,
                        color = IvoryText
                    )
                    Text(
                        text = if (isAdmin) {
                            "Toque em um jogo para gerir placar, tempo e tática"
                        } else {
                            "Toque em um jogo para acompanhar placar e escalações"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = SageText
                    )
                }
                if (isAdmin) {
                    Button(
                        onClick = onCreateMatchClick,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldPrimary,
                            contentColor = OnGold
                        ),
                        modifier = Modifier.testTag("matches_create_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Novo Jogo", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = state.matchesSearchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Buscar clube, arena ou modalidade...", color = MutedSage) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Buscar",
                        tint = GoldPrimary
                    )
                },
                trailingIcon = {
                    if (state.matchesSearchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Limpar busca",
                                tint = SageText
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = PitchCard,
                    unfocusedContainerColor = PitchDeep,
                    focusedBorderColor = GoldPrimary,
                    unfocusedBorderColor = PitchOutline,
                    focusedTextColor = IvoryText,
                    unfocusedTextColor = IvoryText,
                    cursorColor = GoldBright
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("matches_search_input")
            )
        }

        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filters) { (key, label) ->
                    val selected = state.matchesStatusFilter == key
                    FilterChip(
                        selected = selected,
                        onClick = { onStatusFilterChange(key) },
                        label = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldPrimary,
                            selectedLabelColor = OnGold,
                            containerColor = PitchCard,
                            labelColor = SageText
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = PitchOutline,
                            selectedBorderColor = GoldBright
                        )
                    )
                }
            }
        }

        val list = state.filteredMatchesTab
        if (list.isEmpty()) {
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    EmptyStateCard(
                        icon = Icons.Filled.SportsSoccer,
                        title = "Nenhuma partida encontrada",
                        subtitle = if (isAdmin) {
                            "Ajuste os filtros ou crie uma nova partida."
                        } else {
                            "Ajuste os filtros para ver outros jogos."
                        },
                        actionLabel = if (isAdmin) "+ Criar Jogo" else null,
                        onAction = if (isAdmin) onCreateMatchClick else null
                    )
                }
            }
        } else {
            items(list, key = { it.id }) { match ->
                MatchCard(
                    match = match,
                    onCardClick = { onMatchClick(match) },
                    onToggleEnroll = { onToggleEnroll(match) },
                    showEnrollButton = isAdmin,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }
}
