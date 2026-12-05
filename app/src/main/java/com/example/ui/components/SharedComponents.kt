package com.example.ui.components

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Leaderboard
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.SportsSoccer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DateUtils
import com.example.data.EmblemPresets
import com.example.data.ImageStorage
import com.example.data.MatchEntity
import com.example.data.MatchStatus
import com.example.ui.MainTab
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.EmeraldLiveContainer
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.IvoryText
import com.example.ui.theme.MutedSage
import com.example.ui.theme.OnGold
import com.example.ui.theme.PitchCard
import com.example.ui.theme.PitchCardElevated
import com.example.ui.theme.PitchDeep
import com.example.ui.theme.PitchObsidian
import com.example.ui.theme.PitchOutline
import com.example.ui.theme.PitchOutlineSoft
import com.example.ui.theme.SageText

fun tabIcon(tab: MainTab, selected: Boolean): ImageVector = when (tab) {
    MainTab.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
    MainTab.MATCHES -> if (selected) Icons.Filled.SportsSoccer else Icons.Outlined.SportsSoccer
    MainTab.STATS -> if (selected) Icons.Filled.Leaderboard else Icons.Outlined.Leaderboard
    MainTab.CLUBS -> if (selected) Icons.Filled.Shield else Icons.Outlined.Shield
    MainTab.NOTICES -> if (selected) Icons.Filled.Campaign else Icons.Outlined.Campaign
    MainTab.ADS -> if (selected) Icons.Filled.LocalOffer else Icons.Outlined.LocalOffer
}

@Composable
fun BeLwezerBottomBar(
    currentTab: MainTab,
    unreadNoticesCount: Int,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = PitchDeep.copy(alpha = 0.98f),
        tonalElevation = 8.dp,
        shadowElevation = 12.dp
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                PitchOutlineSoft,
                                GoldPrimary.copy(alpha = 0.45f),
                                PitchOutlineSoft
                            )
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MainTab.entries.forEach { tab ->
                    val selected = tab == currentTab
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectTab(tab) }
                            .padding(vertical = 4.dp, horizontal = 2.dp)
                            .testTag("nav_tab_${tab.name.lowercase()}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (selected) GoldPrimary.copy(alpha = 0.18f)
                                    else Color.Transparent
                                )
                                .border(
                                    width = if (selected) 1.dp else 0.dp,
                                    color = if (selected) GoldPrimary.copy(alpha = 0.5f) else Color.Transparent,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = tabIcon(tab, selected),
                                contentDescription = tab.fullLabel,
                                tint = if (selected) GoldBright else MutedSage,
                                modifier = Modifier.size(20.dp)
                            )
                            if (tab == MainTab.NOTICES && unreadNoticesCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(EmeraldLive)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.5.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (selected) GoldBright else MutedSage,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BeLwezerNavRail(
    currentTab: MainTab,
    unreadNoticesCount: Int,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationRail(
        modifier = modifier,
        containerColor = PitchDeep,
        contentColor = IvoryText
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        MainTab.entries.forEach { tab ->
            val selected = tab == currentTab
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}"),
                icon = {
                    Box {
                        Icon(
                            imageVector = tabIcon(tab, selected),
                            contentDescription = tab.fullLabel
                        )
                        if (tab == MainTab.NOTICES && unreadNoticesCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldLive)
                            )
                        }
                    }
                },
                label = {
                    Text(text = tab.fullLabel, maxLines = 1, overflow = TextOverflow.Ellipsis)
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = GoldBright,
                    selectedTextColor = GoldBright,
                    indicatorColor = GoldPrimary.copy(alpha = 0.2f),
                    unselectedIconColor = MutedSage,
                    unselectedTextColor = MutedSage
                )
            )
        }
    }
}

@Composable
fun ClubEmblemBadge(
    shortCode: String,
    preset: String = EmblemPresets.ESMERALDA,
    customImagePath: String = "",
    size: Dp = 44.dp
) {
    val customBitmap = remember(customImagePath) {
        if (customImagePath.isNotBlank()) ImageStorage.loadImageBitmap(customImagePath) else null
    }

    val (borderColor, topBg, icon) = when (preset) {
        EmblemPresets.ESTRELA_VERMELHA -> Triple(AlertCrimson, Color(0xFF47161B), Icons.Filled.Star)
        EmblemPresets.AGUIA_DOURADA -> Triple(GoldBright, Color(0xFF3E300E), Icons.Filled.Bolt)
        EmblemPresets.PANTERA_NEGRA -> Triple(Color(0xFFC9D6D0), Color(0xFF1A2220), Icons.Filled.Pets)
        EmblemPresets.LEOES_DO_SUL -> Triple(Color(0xFFF5A942), Color(0xFF3D270C), Icons.Filled.LocalFireDepartment)
        EmblemPresets.COROA_DOURADA -> Triple(GoldPrimary, GoldContainer, Icons.Filled.WorkspacePremium)
        else -> Triple(EmeraldLive, EmeraldLiveContainer, Icons.Filled.Diamond) // Esmeralda FC
    }

    val shape = RoundedCornerShape(
        topStart = size * 0.28f,
        topEnd = size * 0.28f,
        bottomStart = size * 0.42f,
        bottomEnd = size * 0.42f
    )

    Box(
        modifier = Modifier
            .size(size)
            .clip(shape)
            .background(Brush.verticalGradient(listOf(topBg, PitchObsidian)))
            .border(1.5.dp, borderColor.copy(alpha = 0.9f), shape),
        contentAlignment = Alignment.Center
    ) {
        if (customBitmap != null) {
            Image(
                bitmap = customBitmap,
                contentDescription = "Emblema $shortCode",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = borderColor,
                    modifier = Modifier.size(size * 0.38f)
                )
                if (size >= 38.dp) {
                    Text(
                        text = shortCode.take(3).uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = if (size >= 50.dp) 10.sp else 8.sp,
                            letterSpacing = 0.4.sp
                        ),
                        color = IvoryText,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun StatusPill(
    label: String,
    containerColor: Color,
    contentColor: Color
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = containerColor,
        border = BorderStroke(1.dp, contentColor.copy(alpha = 0.35f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = contentColor,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            maxLines = 1
        )
    }
}

@Composable
fun MatchCard(
    match: MatchEntity,
    onCardClick: () -> Unit,
    onToggleEnroll: () -> Unit,
    showEnrollButton: Boolean = true,
    modifier: Modifier = Modifier
) {
    val isFinished = match.status == MatchStatus.FINISHED
    val isOpen = match.status == MatchStatus.OPEN
    val spotsLeft = (match.maxPlayers - match.enrolledPlayers).coerceAtLeast(0)
    val progress = if (match.maxPlayers > 0) {
        (match.enrolledPlayers.toFloat() / match.maxPlayers.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable { onCardClick() }
            .testTag("match_card_${match.id}"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = PitchCard),
        border = BorderStroke(
            width = 1.dp,
            color = when {
                isOpen && match.isUserEnrolled -> GoldPrimary.copy(alpha = 0.6f)
                isOpen -> EmeraldLive.copy(alpha = 0.32f)
                else -> PitchOutline
            }
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    StatusPill(
                        label = when (match.status) {
                            MatchStatus.OPEN -> "Inscrições Abertas"
                            MatchStatus.SCHEDULED -> "Agendada"
                            else -> "Finalizada"
                        },
                        containerColor = when (match.status) {
                            MatchStatus.OPEN -> EmeraldLiveContainer
                            MatchStatus.SCHEDULED -> GoldContainer
                            else -> PitchCardElevated
                        },
                        contentColor = when (match.status) {
                            MatchStatus.OPEN -> EmeraldLive
                            MatchStatus.SCHEDULED -> GoldBright
                            else -> SageText
                        }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = match.format,
                        style = MaterialTheme.typography.labelMedium,
                        color = GoldPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = match.feePerPlayer,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = IvoryText
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${match.championship} • ${match.title}",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = SageText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(PitchDeep.copy(alpha = 0.72f))
                    .border(1.dp, PitchOutlineSoft, RoundedCornerShape(16.dp))
                    .padding(horizontal = 12.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    ClubEmblemBadge(
                        shortCode = match.homeShortCode,
                        preset = match.homeEmblemPreset,
                        size = 44.dp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = match.homeClubName,
                        style = MaterialTheme.typography.labelLarge,
                        color = IvoryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 10.dp)
                ) {
                    if (isFinished && match.homeScore != null && match.awayScore != null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${match.homeScore}",
                                style = MaterialTheme.typography.headlineMedium,
                                color = if (match.homeScore >= match.awayScore) GoldBright else IvoryText
                            )
                            Text(
                                text = "  ×  ",
                                style = MaterialTheme.typography.titleMedium,
                                color = MutedSage
                            )
                            Text(
                                text = "${match.awayScore}",
                                style = MaterialTheme.typography.headlineMedium,
                                color = if (match.awayScore >= match.homeScore) GoldBright else IvoryText
                            )
                        }
                        Text(
                            text = DateUtils.formatFriendlyDate(match.dateIso),
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedSage
                        )
                    } else {
                        Text(
                            text = match.timeLabel,
                            style = MaterialTheme.typography.headlineSmall,
                            color = GoldBright
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = DateUtils.formatFriendlyDate(match.dateIso),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = SageText
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    ClubEmblemBadge(
                        shortCode = match.awayShortCode,
                        preset = match.awayEmblemPreset,
                        size = 44.dp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = match.awayClubName,
                        style = MaterialTheme.typography.labelLarge,
                        color = IvoryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = "Local",
                    tint = GoldPrimary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${match.fieldName} • ${match.neighborhood}",
                    style = MaterialTheme.typography.bodySmall,
                    color = SageText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (isFinished) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (match.mvpPlayerName.isNotBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.EmojiEvents,
                                contentDescription = "MVP",
                                tint = GoldBright,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "MVP: ${match.mvpPlayerName}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = GoldBright
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }
                    Text(
                        text = "Ver súmula",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = SageText
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${match.enrolledPlayers}/${match.maxPlayers} confirmados",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = IvoryText
                            )
                            Text(
                                text = if (spotsLeft == 0) "Lotada" else "$spotsLeft vagas",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (spotsLeft == 0) GoldPrimary else EmeraldLive
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50)),
                            color = if (spotsLeft == 0) GoldPrimary else EmeraldLive,
                            trackColor = PitchObsidian,
                            strokeCap = StrokeCap.Round
                        )
                    }

                    if (isOpen && showEnrollButton) {
                        if (match.isUserEnrolled) {
                            OutlinedButton(
                                onClick = onToggleEnroll,
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 40.dp)
                                    .testTag("enroll_btn_${match.id}"),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, GoldPrimary),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = GoldBright,
                                    containerColor = GoldContainer.copy(alpha = 0.55f)
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "Inscrito",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        } else {
                            Button(
                                onClick = onToggleEnroll,
                                enabled = spotsLeft > 0,
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 40.dp)
                                    .testTag("enroll_btn_${match.id}"),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GoldPrimary,
                                    contentColor = OnGold
                                )
                            ) {
                                Text(
                                    text = if (spotsLeft > 0) "Inscrever-se" else "Lotado",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Schedule,
                                contentDescription = null,
                                tint = GoldPrimary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Detalhes",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = GoldPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(18.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Brush.verticalGradient(listOf(GoldBright, GoldDeep)))
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = IvoryText
            )
        }
        if (actionLabel != null && onActionClick != null) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = GoldBright,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onActionClick() }
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = PitchCard.copy(alpha = 0.65f)),
        border = BorderStroke(1.dp, PitchOutlineSoft)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 30.dp, horizontal = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(GoldContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = GoldBright,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = IvoryText,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = SageText,
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = onAction,
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = OnGold),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(actionLabel, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
