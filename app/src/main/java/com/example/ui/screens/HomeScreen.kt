package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CalendarDayItem
import com.example.data.DateUtils
import com.example.data.ImageStorage
import com.example.data.MatchEntity
import com.example.data.MatchStatus
import com.example.data.UserProfileEntity
import com.example.ui.BeLwezerUiState
import com.example.ui.HomeMatchSubTab
import com.example.ui.MainTab
import com.example.ui.RankingCategory
import com.example.ui.SecondaryScreen
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MatchCard
import com.example.ui.components.SectionHeader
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
fun HomeScreen(
    state: BeLwezerUiState,
    onCreateMatchClick: () -> Unit,
    onSelectDate: (String?) -> Unit,
    onSelectSubTab: (HomeMatchSubTab) -> Unit,
    onMatchClick: (MatchEntity) -> Unit,
    onToggleEnroll: (MatchEntity) -> Unit,
    onOpenRanking: (RankingCategory) -> Unit,
    onOpenTab: (MainTab) -> Unit,
    onOpenSecondary: (SecondaryScreen) -> Unit,
    onRefreshClick: () -> Unit,
    onRequestAdminLogin: () -> Unit,
    onLogoutAdmin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isAdmin = state.isAdminAuthenticated
    val avatarBitmap = remember(state.profile.avatarPath) {
        ImageStorage.loadImageBitmap(state.profile.avatarPath)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 1. Top Brand Header + Quick Access (Admin, Ouvidoria, Perfil)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_belwezer_icon),
                        contentDescription = "Escudo BE-Lwezer",
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .border(1.5.dp, GoldPrimary.copy(alpha = 0.8f), RoundedCornerShape(13.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "BE-Lwezer",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.4.sp
                            ),
                            color = GoldBright,
                            maxLines = 1
                        )
                        Text(
                            text = if (state.lastSyncLabel.isNotBlank()) {
                                "Atualizado • ${state.lastSyncLabel}"
                            } else {
                                DateUtils.currentHeaderDate()
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (state.lastSyncLabel.isNotBlank()) EmeraldLive else SageText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Botão Atualizar (Google Sheets em tempo real)
                    IconButton(
                        onClick = onRefreshClick,
                        enabled = !state.isSyncing,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(PitchCard)
                            .border(
                                1.dp,
                                if (state.isSheetsConfigured) EmeraldLive.copy(alpha = 0.55f) else PitchOutline,
                                CircleShape
                            )
                            .testTag("home_refresh_button")
                    ) {
                        if (state.isSyncing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = EmeraldLive
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = "Atualizar dados da planilha",
                                tint = if (state.isSheetsConfigured) EmeraldLive else GoldBright,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    if (isAdmin) {
                        // Painel Admin / Gestão de Ligas (apenas Administrador Único)
                        HeaderIconCircle(
                            icon = Icons.Filled.AdminPanelSettings,
                            contentDescription = "Painel Admin e Mensalidades",
                            hasBadge = state.pendingProofsCount > 0,
                            tint = GoldBright,
                            testTag = "open_admin_button",
                            onClick = { onOpenSecondary(SecondaryScreen.ADMIN) }
                        )
                    }
                    // Ouvidoria & Suporte (leitura para visitantes)
                    HeaderIconCircle(
                        icon = Icons.Filled.SupportAgent,
                        contentDescription = "Ouvidoria e Suporte",
                        hasBadge = isAdmin && state.pendingTicketsCount > 0,
                        tint = EmeraldLive,
                        testTag = "open_support_button",
                        onClick = { onOpenSecondary(SecondaryScreen.SUPPORT) }
                    )
                    // Configurações / Perfil
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (isAdmin) GoldContainer else PitchCard)
                            .border(1.5.dp, if (isAdmin) GoldPrimary else PitchOutline, CircleShape)
                            .clickable { onOpenSecondary(SecondaryScreen.PROFILE) }
                            .testTag("open_profile_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isAdmin && avatarBitmap != null) {
                            Image(
                                bitmap = avatarBitmap,
                                contentDescription = "Perfil do Administrador",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                imageVector = if (isAdmin) Icons.Filled.Person else Icons.Filled.Settings,
                                contentDescription = if (isAdmin) "Perfil do Administrador" else "Configurações",
                                tint = if (isAdmin) GoldBright else SageText,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        // 2. Dark Green Welcome Card
        item {
            HeroWelcomeCard(
                profile = state.profile,
                isAdmin = isAdmin,
                openMatchesCount = state.openMatchesCount,
                todayMatchesCount = state.todayMatchesCount,
                onCreateMatchClick = onCreateMatchClick,
                onProfileClick = { onOpenSecondary(SecondaryScreen.PROFILE) },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // 3. Interactive Shortcut Strip (Admin pill hidden in Spectator Mode)
        if (isAdmin) {
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        QuickActionPill(
                            icon = Icons.Filled.AdminPanelSettings,
                            label = "Gestão de Ligas",
                            accent = GoldBright,
                            badge = if (state.pendingProofsCount > 0) "${state.pendingProofsCount}" else null,
                            onClick = { onOpenSecondary(SecondaryScreen.ADMIN) }
                        )
                    }
                    item {
                        QuickActionPill(
                            icon = Icons.Filled.SupportAgent,
                            label = "Ouvidoria",
                            accent = EmeraldLive,
                            badge = if (state.pendingTicketsCount > 0) "${state.pendingTicketsCount}" else null,
                            onClick = { onOpenSecondary(SecondaryScreen.SUPPORT) }
                        )
                    }
                    item {
                        QuickActionPill(
                            icon = Icons.Filled.Person,
                            label = "Perfil • OVR ${state.profile.ovr}",
                            accent = GoldPrimary,
                            badge = null,
                            onClick = { onOpenSecondary(SecondaryScreen.PROFILE) }
                        )
                    }
                }
            }
        }

        // 4. Interactive Weekly Calendar (QUI, SEX, HOJE, DOM, SEG...)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "Calendário Semanal",
                    actionLabel = if (state.selectedDateIso != null) "Ver todos" else null,
                    onActionClick = { onSelectDate(null) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    item {
                        AllDaysChip(
                            selected = state.selectedDateIso == null,
                            totalMatches = state.matches.size,
                            onClick = { onSelectDate(null) }
                        )
                    }
                    items(state.weekDays, key = { it.dateIso }) { day ->
                        WeeklyDayCard(
                            day = day,
                            matchCount = state.matchCountForDate(day.dateIso),
                            selected = state.selectedDateIso == day.dateIso,
                            onClick = { onSelectDate(day.dateIso) }
                        )
                    }
                }
            }
        }

        // 5. Tab Filters: "Todos os Jogos", "Inscrições Abertas" e "Hoje"
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader(
                    title = "Partidas e Resultados",
                    actionLabel = "Ver todas",
                    onActionClick = { onOpenTab(MainTab.MATCHES) }
                )
                HomeThreeTabBar(
                    selected = state.homeSubTab,
                    allCount = state.matches.size,
                    openCount = state.openMatchesCount,
                    todayCount = state.todayMatchesCount,
                    onSelect = onSelectSubTab
                )
            }
        }

        // 6. Match List
        val displayedMatches = state.filteredHomeMatches
        if (displayedMatches.isEmpty()) {
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    EmptyStateCard(
                        icon = Icons.Filled.SportsSoccer,
                        title = "Nenhum jogo encontrado",
                        subtitle = if (state.selectedDateIso != null)
                            "Sem partidas registadas para ${DateUtils.formatFriendlyDate(state.selectedDateIso)}."
                        else if (isAdmin)
                            "Toque em \"+ Criar Jogo\" para agendar a próxima partida."
                        else
                            "Não há partidas agendadas neste momento.",
                        actionLabel = if (isAdmin) "+ Criar Jogo" else null,
                        onAction = if (isAdmin) onCreateMatchClick else null
                    )
                }
            }
        } else {
            items(displayedMatches, key = { it.id }) { match ->
                MatchCard(
                    match = match,
                    onCardClick = { onMatchClick(match) },
                    onToggleEnroll = { onToggleEnroll(match) },
                    showEnrollButton = isAdmin,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        // 7. Highlights & Leaders Carousel
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "Líderes da Época",
                    actionLabel = "Estatísticas",
                    onActionClick = { onOpenTab(MainTab.STATS) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        HighlightLeaderCard(
                            badge = "ARTILHEIRO",
                            playerName = state.topScorer?.nickname ?: "—",
                            clubName = state.topScorer?.clubName ?: "—",
                            value = "${state.topScorer?.goals ?: 0}",
                            unit = "golos",
                            icon = Icons.Filled.SportsSoccer,
                            accentColor = GoldBright,
                            onClick = { onOpenRanking(RankingCategory.GOALS) }
                        )
                    }
                    item {
                        HighlightLeaderCard(
                            badge = "GARÇOM",
                            playerName = state.topAssister?.nickname ?: "—",
                            clubName = state.topAssister?.clubName ?: "—",
                            value = "${state.topAssister?.assists ?: 0}",
                            unit = "assist.",
                            icon = Icons.Filled.AutoAwesome,
                            accentColor = EmeraldLive,
                            onClick = { onOpenRanking(RankingCategory.ASSISTS) }
                        )
                    }
                    item {
                        HighlightLeaderCard(
                            badge = "LÍDER G+",
                            playerName = state.topGPlus?.nickname ?: "—",
                            clubName = state.topGPlus?.clubName ?: "—",
                            value = "${state.topGPlus?.gPlus ?: 0}",
                            unit = "G+A",
                            icon = Icons.Filled.TrendingUp,
                            accentColor = GoldPrimary,
                            onClick = { onOpenRanking(RankingCategory.G_PLUS) }
                        )
                    }
                    item {
                        HighlightLeaderCard(
                            badge = "MVP",
                            playerName = state.topMvp?.nickname ?: "—",
                            clubName = state.topMvp?.clubName ?: "—",
                            value = "${state.topMvp?.mvpCount ?: 0}",
                            unit = "prémios",
                            icon = Icons.Filled.EmojiEvents,
                            accentColor = GoldBright,
                            onClick = { onOpenRanking(RankingCategory.MVP) }
                        )
                    }
                }
            }
        }

        // 8. Discreet Admin Access Footer
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            if (isAdmin) onLogoutAdmin() else onRequestAdminLogin()
                        }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("footer_admin_access_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = if (isAdmin) Icons.Filled.VerifiedUser else Icons.Filled.Lock,
                        contentDescription = null,
                        tint = if (isAdmin) GoldPrimary.copy(alpha = 0.75f) else MutedSage.copy(alpha = 0.65f),
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = if (isAdmin) "Administrador Único • Sair para Espectador" else "Acesso Admin",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = if (isAdmin) GoldPrimary.copy(alpha = 0.8f) else MutedSage.copy(alpha = 0.72f)
                    )
                }
            }
        }
    }
}

@Composable
private fun HeaderIconCircle(
    icon: ImageVector,
    contentDescription: String,
    hasBadge: Boolean,
    tint: Color,
    testTag: String,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(PitchCard)
            .border(1.dp, PitchOutline, CircleShape)
            .testTag(testTag)
    ) {
        Box {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
            if (hasBadge) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(EmeraldLive)
                        .border(1.dp, PitchCard, CircleShape)
                )
            }
        }
    }
}

@Composable
private fun QuickActionPill(
    icon: ImageVector,
    label: String,
    accent: Color,
    badge: String?,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = PitchCard,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = IvoryText
            )
            if (badge != null) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(accent)
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = PitchObsidian
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroWelcomeCard(
    profile: UserProfileEntity,
    isAdmin: Boolean,
    openMatchesCount: Int,
    todayMatchesCount: Int,
    onCreateMatchClick: () -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(if (isAdmin) 216.dp else 156.dp),
        shape = MaterialTheme.shapes.extraLarge,
        border = BorderStroke(1.2.dp, if (isAdmin) GoldPrimary.copy(alpha = 0.55f) else EmeraldLive.copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_stadium_1796461014374),
                contentDescription = "Relvado nocturno iluminado",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF0A281A).copy(alpha = 0.72f),
                                Color(0xFF071E13).copy(alpha = 0.88f),
                                PitchObsidian.copy(alpha = 0.96f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Row: Status badge ("Admin Único" or "Modo Espectador") + Open Matches counter
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isAdmin) GoldContainer.copy(alpha = 0.95f) else PitchCard.copy(alpha = 0.92f),
                        border = BorderStroke(1.dp, if (isAdmin) GoldBright else SageText.copy(alpha = 0.55f)),
                        modifier = Modifier.clickable { onProfileClick() }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = if (isAdmin) Icons.Filled.VerifiedUser else Icons.Filled.Visibility,
                                contentDescription = null,
                                tint = if (isAdmin) GoldBright else SageText,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = if (isAdmin) "Admin Único" else "Modo Espectador",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.4.sp
                                ),
                                color = if (isAdmin) GoldBright else IvoryText
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = PitchCard.copy(alpha = 0.9f),
                        border = BorderStroke(1.dp, EmeraldLive.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = "$openMatchesCount jogos abertos",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = EmeraldLive,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                // Greeting + "+ Criar Jogo" button (admin only)
                Column {
                    Text(
                        text = if (isAdmin) "Olá, ${profile.name}" else "Bem-vindo ao BE-Lwezer",
                        style = MaterialTheme.typography.headlineMedium,
                        color = IvoryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = if (isAdmin) {
                            "${profile.clubName} • ${profile.position} • $todayMatchesCount jogo(s) hoje"
                        } else {
                            "Acompanhe jogos, placares ao vivo e estatísticas • $todayMatchesCount jogo(s) hoje"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = SageText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (isAdmin) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = onCreateMatchClick,
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("create_match_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldPrimary,
                                contentColor = OnGold
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "+ Criar Jogo",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.3.sp
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AllDaysChip(
    selected: Boolean,
    totalMatches: Int,
    onClick: () -> Unit
) {
    val bg by animateColorAsState(if (selected) GoldPrimary else PitchCard, label = "allBg")
    Column(
        modifier = Modifier
            .width(60.dp)
            .height(80.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(bg)
            .border(1.dp, if (selected) GoldBright else PitchOutline, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(vertical = 9.dp)
            .testTag("calendar_all_days"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "VER",
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
            color = if (selected) OnGold.copy(alpha = 0.8f) else MutedSage
        )
        Text(
            text = "Todos",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold, fontSize = 12.sp),
            color = if (selected) OnGold else IvoryText
        )
        Text(
            text = "$totalMatches",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = if (selected) OnGold else GoldBright
        )
    }
}

@Composable
private fun WeeklyDayCard(
    day: CalendarDayItem,
    matchCount: Int,
    selected: Boolean,
    onClick: () -> Unit
) {
    val bg by animateColorAsState(
        targetValue = when {
            selected -> GoldPrimary
            day.isToday -> PitchCard
            else -> PitchDeep
        },
        label = "dayBg"
    )
    Column(
        modifier = Modifier
            .width(58.dp)
            .height(80.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(bg)
            .border(
                width = if (selected || day.isToday) 1.5.dp else 1.dp,
                color = when {
                    selected -> GoldBright
                    day.isToday -> EmeraldLive.copy(alpha = 0.8f)
                    else -> PitchOutlineSoft
                },
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onClick() }
            .padding(vertical = 9.dp)
            .testTag("calendar_day_${day.dateIso}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = if (day.isToday) "HOJE" else day.dayOfWeekShort,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 9.5.sp),
            color = when {
                selected -> OnGold.copy(alpha = 0.85f)
                day.isToday -> EmeraldLive
                else -> MutedSage
            }
        )
        Text(
            text = day.dayNumber,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
            color = if (selected) OnGold else IvoryText
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.height(8.dp)
        ) {
            if (matchCount > 0) {
                repeat(matchCount.coerceAtMost(3)) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(if (selected) OnGold else EmeraldLive)
                    )
                }
            } else {
                Text(
                    text = day.monthShort,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                    color = if (selected) OnGold.copy(alpha = 0.7f) else MutedSage.copy(alpha = 0.65f)
                )
            }
        }
    }
}

@Composable
private fun HomeThreeTabBar(
    selected: HomeMatchSubTab,
    allCount: Int,
    openCount: Int,
    todayCount: Int,
    onSelect: (HomeMatchSubTab) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(PitchDeep)
            .border(1.dp, PitchOutlineSoft, RoundedCornerShape(16.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        val items = listOf(
            Triple(HomeMatchSubTab.ALL, "Todos os Jogos", allCount),
            Triple(HomeMatchSubTab.OPEN, "Inscrições Abertas", openCount),
            Triple(HomeMatchSubTab.TODAY, "Hoje", todayCount)
        )
        items.forEach { (tab, label, count) ->
            val isSelected = tab == selected
            val bg by animateColorAsState(
                if (isSelected) GoldPrimary else Color.Transparent,
                label = "subTabBg"
            )
            Box(
                modifier = Modifier
                    .weight(if (tab == HomeMatchSubTab.TODAY) 0.68f else 1.15f)
                    .defaultMinSize(minHeight = 42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(bg)
                    .clickable { onSelect(tab) }
                    .padding(horizontal = 4.dp, vertical = 8.dp)
                    .testTag("home_subtab_${tab.name.lowercase()}"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "$label ($count)",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                        fontSize = 10.5.sp
                    ),
                    color = if (isSelected) OnGold else SageText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun HighlightLeaderCard(
    badge: String,
    playerName: String,
    clubName: String,
    value: String,
    unit: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(148.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = PitchCard),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier
                .background(Brush.verticalGradient(listOf(accentColor.copy(alpha = 0.12f), Color.Transparent)))
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 9.5.sp
                    ),
                    color = accentColor
                )
                Icon(icon, contentDescription = badge, tint = accentColor, modifier = Modifier.size(16.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.displaySmall.copy(fontSize = 26.sp),
                    color = IvoryText
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = unit,
                    style = MaterialTheme.typography.labelSmall,
                    color = SageText,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = playerName,
                style = MaterialTheme.typography.titleSmall,
                color = IvoryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = clubName,
                style = MaterialTheme.typography.labelSmall,
                color = MutedSage,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
