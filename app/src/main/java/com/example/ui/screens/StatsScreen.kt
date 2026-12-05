package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PlayerEntity
import com.example.data.PlayerPositions
import com.example.ui.BeLwezerUiState
import com.example.ui.MonthlyPerfPoint
import com.example.ui.RankingCategory
import com.example.ui.components.ClubEmblemBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.BronzeMedal
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDeep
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
import com.example.ui.theme.SilverMedal
import java.util.Locale

@Composable
fun StatsScreen(
    state: BeLwezerUiState,
    onChampionshipFilterChange: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onSelectRanking: (RankingCategory) -> Unit,
    onAddScorerClick: () -> Unit,
    onPlayerClick: (PlayerEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val isAdmin = state.isAdminAuthenticated
    val champs = listOf("TODOS") + state.availableChampionships
    val podium = state.podiumTopThree
    val ranked = state.rankedPlayers

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 14.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header + "+ Adicionar Artilheiro"
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Estatísticas e Líderes",
                            style = MaterialTheme.typography.headlineMedium,
                            color = IvoryText
                        )
                        Text(
                            text = "Golos, assistências, G+, E e MVP",
                            style = MaterialTheme.typography.bodySmall,
                            color = SageText
                        )
                    }
                }
                if (isAdmin) {
                    Button(
                        onClick = onAddScorerClick,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldPrimary,
                            contentColor = OnGold
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("stats_add_player_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("+ Adicionar Artilheiro", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }

        // Top Summary Card with Championship Filter & 4 Counters
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(containerColor = PitchCard),
                border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "FILTRAR POR CAMPEONATO",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.7.sp
                        ),
                        color = GoldBright
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(champs) { ch ->
                            val selected = state.statsChampionshipFilter.equals(ch, ignoreCase = true)
                            FilterChip(
                                selected = selected,
                                onClick = { onChampionshipFilterChange(ch) },
                                label = { Text(if (ch == "TODOS") "Todos" else ch) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GoldPrimary,
                                    selectedLabelColor = OnGold,
                                    containerColor = PitchDeep,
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

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SummaryStatBox(
                            value = "${state.statsMatchesCount}",
                            label = "Jogos Realiz.",
                            accent = IvoryText,
                            modifier = Modifier.weight(1f)
                        )
                        SummaryStatBox(
                            value = "${state.statsTotalGoals}",
                            label = "Golos Marc.",
                            accent = GoldBright,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SummaryStatBox(
                            value = "${state.statsTotalAssists}",
                            label = "Assistências",
                            accent = EmeraldLive,
                            modifier = Modifier.weight(1f)
                        )
                        SummaryStatBox(
                            value = String.format(Locale.US, "%.2f", state.statsGoalsPerMatch),
                            label = "Média Golos/J",
                            accent = GoldPrimary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Pódio dos Craques (Top 3 Scorers with club emblem, goals, average per game)
        if (podium.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "Pódio dos Craques",
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    PodioDosCraquesCard(
                        topThree = podium,
                        isAdmin = isAdmin,
                        onPlayerClick = onPlayerClick,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }

        // Monthly Performance Chart (Golos & Assistências)
        item {
            MonthlyPerformanceChartCard(
                points = state.monthlyPerformance,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // Full Top Scorers Table with Search Bar + Ranking Metric Chips
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader(title = "Tabela de Artilharia")
                OutlinedTextField(
                    value = state.statsSearchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("Pesquisar jogador, clube ou posição...", color = MutedSage) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Pesquisar", tint = GoldPrimary) },
                    trailingIcon = {
                        if (state.statsSearchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Filled.Close, contentDescription = "Limpar", tint = SageText)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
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
                        .testTag("stats_search_input")
                )
            }
        }

        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(RankingCategory.entries) { cat ->
                    val selected = cat == state.selectedRanking
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectRanking(cat) },
                        label = { Text(cat.shortLabel, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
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

        if (ranked.isEmpty()) {
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    EmptyStateCard(
                        icon = Icons.Filled.EmojiEvents,
                        title = "Nenhum artilheiro encontrado",
                        subtitle = if (isAdmin) "Ajuste a pesquisa ou adicione um novo jogador." else "Ajuste a pesquisa para encontrar atletas.",
                        actionLabel = if (isAdmin) "+ Adicionar Artilheiro" else null,
                        onAction = if (isAdmin) onAddScorerClick else null
                    )
                }
            }
        } else {
            item {
                CompleteScorersTableCard(
                    players = ranked,
                    activeCategory = state.selectedRanking,
                    isAdmin = isAdmin,
                    onPlayerClick = onPlayerClick,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }
}

@Composable
private fun SummaryStatBox(
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = PitchDeep,
        border = BorderStroke(1.dp, PitchOutlineSoft)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = accent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = SageText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PodioDosCraquesCard(
    topThree: List<PlayerEntity>,
    isAdmin: Boolean,
    onPlayerClick: (PlayerEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val first = topThree.getOrNull(0)
    val second = topThree.getOrNull(1)
    val third = topThree.getOrNull(2)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = Color(0xFF04100A)),
        border = BorderStroke(1.2.dp, GoldPrimary.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        listOf(
                            GoldPrimary.copy(alpha = 0.16f),
                            Color(0xFF06160E),
                            Color(0xFF030D08)
                        )
                    )
                )
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = GoldBright, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "TOP 3 MELHORES MARCADORES",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.9.sp
                    ),
                    color = GoldBright
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                if (second != null) {
                    CraquePodiumSlot(
                        player = second,
                        rank = 2,
                        medalColor = SilverMedal,
                        pedestalHeight = 76,
                        clickable = isAdmin,
                        onClick = { onPlayerClick(second) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (first != null) {
                    CraquePodiumSlot(
                        player = first,
                        rank = 1,
                        medalColor = GoldBright,
                        pedestalHeight = 98,
                        clickable = isAdmin,
                        onClick = { onPlayerClick(first) },
                        modifier = Modifier.weight(1.12f)
                    )
                }
                if (third != null) {
                    CraquePodiumSlot(
                        player = third,
                        rank = 3,
                        medalColor = BronzeMedal,
                        pedestalHeight = 64,
                        clickable = isAdmin,
                        onClick = { onPlayerClick(third) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun CraquePodiumSlot(
    player: PlayerEntity,
    rank: Int,
    medalColor: Color,
    pedestalHeight: Int,
    clickable: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val avgLabel = String.format(Locale.US, "%.2f/j", player.goalsPerMatch)
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = clickable) { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.BottomEnd) {
            ClubEmblemBadge(
                shortCode = player.clubShortCode,
                preset = player.emblemPreset,
                size = if (rank == 1) 56.dp else 46.dp
            )
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(medalColor)
                    .border(1.dp, PitchObsidian, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${rank}º",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = PitchObsidian
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = player.nickname,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = IvoryText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        Text(
            text = player.clubName,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
            color = MutedSage,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(pedestalHeight.dp)
                .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp, bottomStart = 8.dp, bottomEnd = 8.dp))
                .background(Brush.verticalGradient(listOf(medalColor.copy(alpha = 0.25f), PitchDeep)))
                .border(
                    1.dp,
                    medalColor.copy(alpha = 0.55f),
                    RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp, bottomStart = 8.dp, bottomEnd = 8.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${player.goals}",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = medalColor
                )
                Text(
                    text = "golos",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                    color = IvoryText
                )
                Text(
                    text = avgLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp, fontWeight = FontWeight.SemiBold),
                    color = EmeraldLive
                )
            }
        }
    }
}

@Composable
private fun MonthlyPerformanceChartCard(
    points: List<MonthlyPerfPoint>,
    modifier: Modifier = Modifier
) {
    val maxVal = (points.maxOfOrNull { maxOf(it.goals, it.assists) } ?: 10).coerceAtLeast(4)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = PitchDeep),
        border = BorderStroke(1.dp, PitchOutline)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Desempenho Mensal",
                    style = MaterialTheme.typography.titleMedium,
                    color = IvoryText
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LegendDot("Golos", GoldBright)
                    LegendDot("Assist.", EmeraldLive)
                }
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(126.dp)
            ) {
                val gridLines = 3
                for (i in 0..gridLines) {
                    val y = size.height * (i.toFloat() / gridLines.toFloat())
                    drawLine(
                        color = PitchOutlineSoft,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }
                if (points.isNotEmpty()) {
                    val groupWidth = size.width / points.size
                    val barW = (groupWidth * 0.28f).coerceAtMost(24.dp.toPx())
                    val gap = 4.dp.toPx()
                    points.forEachIndexed { idx, pt ->
                        val centerX = groupWidth * idx + groupWidth / 2f
                        val gHeight = (pt.goals.toFloat() / maxVal.toFloat()) * (size.height - 8.dp.toPx())
                        val aHeight = (pt.assists.toFloat() / maxVal.toFloat()) * (size.height - 8.dp.toPx())
                        drawRoundRect(
                            brush = Brush.verticalGradient(listOf(GoldBright, GoldDeep)),
                            topLeft = Offset(centerX - barW - gap / 2f, size.height - gHeight),
                            size = Size(barW, gHeight),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                        )
                        drawRoundRect(
                            color = EmeraldLive,
                            topLeft = Offset(centerX + gap / 2f, size.height - aHeight),
                            size = Size(barW, aHeight),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                points.forEach { pt ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = pt.monthLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = IvoryText
                        )
                        Text(
                            text = "${pt.goals}/${pt.assists}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                            color = MutedSage
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = SageText)
    }
}

@Composable
private fun CompleteScorersTableCard(
    players: List<PlayerEntity>,
    activeCategory: RankingCategory,
    isAdmin: Boolean,
    onPlayerClick: (PlayerEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = PitchCard),
        border = BorderStroke(1.dp, PitchOutline)
    ) {
        Column(modifier = Modifier.padding(vertical = 10.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ATLETA",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = GoldBright,
                    modifier = Modifier.weight(1f)
                )
                listOf("J", "G", "A", "G+", "E", "MVP").forEach { col ->
                    Text(
                        text = col,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = GoldBright,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.width(if (col == "MVP") 32.dp else 28.dp)
                    )
                }
            }
            HorizontalDivider(color = PitchOutlineSoft)
            players.forEachIndexed { idx, p ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = isAdmin) { onPlayerClick(p) }
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("player_row_${p.id}"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${idx + 1}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = when (idx) {
                            0 -> GoldBright
                            1 -> SilverMedal
                            2 -> BronzeMedal
                            else -> MutedSage
                        },
                        modifier = Modifier.width(18.dp)
                    )
                    ClubEmblemBadge(
                        shortCode = p.clubShortCode,
                        preset = p.emblemPreset,
                        size = 28.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = p.nickname,
                            style = MaterialTheme.typography.labelLarge,
                            color = IvoryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${PlayerPositions.shortLabel(p.position)} • ${p.clubShortCode}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = MutedSage,
                            maxLines = 1
                        )
                    }
                    StatNumCell("${p.matchesPlayed}", false, MutedSage)
                    StatNumCell("${p.goals}", activeCategory == RankingCategory.GOALS)
                    StatNumCell("${p.assists}", activeCategory == RankingCategory.ASSISTS, EmeraldLive)
                    StatNumCell("${p.gPlus}", activeCategory == RankingCategory.G_PLUS)
                    StatNumCell("${p.draws}", activeCategory == RankingCategory.DRAWS)
                    StatNumCell("${p.mvpCount}", activeCategory == RankingCategory.MVP, GoldBright, 32)
                }
                if (idx < players.lastIndex) {
                    HorizontalDivider(color = PitchOutlineSoft.copy(alpha = 0.55f))
                }
            }
            if (isAdmin) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, start = 12.dp, end = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Tune, contentDescription = null, tint = MutedSage, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Toque em qualquer jogador para atualizar golos, assistências, E ou MVP.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSage
                    )
                }
            }
        }
    }
}

@Composable
private fun StatNumCell(
    text: String,
    highlight: Boolean,
    color: Color = IvoryText,
    widthDp: Int = 28
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium.copy(
            fontWeight = if (highlight) FontWeight.ExtraBold else FontWeight.Medium
        ),
        color = if (highlight) GoldBright else color,
        textAlign = TextAlign.Center,
        modifier = Modifier.width(widthDp.dp)
    )
}
