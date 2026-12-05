package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AdEntity
import com.example.data.NoticeEntity
import com.example.ui.BeLwezerUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusPill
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
fun NoticesScreen(
    state: BeLwezerUiState,
    onFilterChange: (String) -> Unit,
    onAddNoticeClick: () -> Unit,
    onToggleRead: (NoticeEntity) -> Unit,
    onDeleteNotice: (NoticeEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val isAdmin = state.isAdminAuthenticated
    val filters = listOf(
        "TODAS" to "Todas as Notificações",
        "AVISOS GERAIS" to "Avisos Gerais",
        "TORNEIO" to "Torneio"
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 14.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column {
                    Text(
                        text = "Mural de Avisos",
                        style = MaterialTheme.typography.headlineMedium,
                        color = IvoryText
                    )
                    Text(
                        text = if (state.unreadNoticesCount > 0)
                            "${state.unreadNoticesCount} notificação(ões) por ler"
                        else
                            "Todas as notificações lidas",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (state.unreadNoticesCount > 0) EmeraldLive else SageText
                    )
                }
                if (isAdmin) {
                    Button(
                        onClick = onAddNoticeClick,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldPrimary,
                            contentColor = OnGold
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("notices_add_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("+ Escrever Notificação Agora", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }

        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filters) { (key, label) ->
                    val selected = state.noticeCategoryFilter.equals(key, ignoreCase = true)
                    FilterChip(
                        selected = selected,
                        onClick = { onFilterChange(key) },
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

        val list = state.filteredNotices
        if (list.isEmpty()) {
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    EmptyStateCard(
                        icon = Icons.Filled.Campaign,
                        title = "Sem notificações nesta categoria",
                        subtitle = if (isAdmin) {
                            "Escreva um comunicado para os clubes e atletas da liga."
                        } else {
                            "Nenhum aviso publicado nesta categoria."
                        },
                        actionLabel = if (isAdmin) "+ Escrever Notificação Agora" else null,
                        onAction = if (isAdmin) onAddNoticeClick else null
                    )
                }
            }
        } else {
            items(list, key = { it.id }) { notice ->
                val isTournament = notice.category.equals("TORNEIO", ignoreCase = true)
                val pillBg = if (isTournament) GoldContainer else EmeraldLiveContainer
                val pillFg = if (isTournament) GoldBright else EmeraldLive

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(MaterialTheme.shapes.large)
                        .clickable(enabled = isAdmin) { onToggleRead(notice) }
                        .testTag("notice_card_${notice.id}"),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = if (notice.isRead) PitchDeep else PitchCard
                    ),
                    border = BorderStroke(
                        width = 1.dp,
                        color = when {
                            notice.isPinned -> GoldPrimary.copy(alpha = 0.6f)
                            !notice.isRead -> EmeraldLive.copy(alpha = 0.45f)
                            else -> PitchOutlineSoft
                        }
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                StatusPill(label = notice.category, containerColor = pillBg, contentColor = pillFg)
                                if (notice.isPinned) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.Filled.PushPin,
                                        contentDescription = "Fixado",
                                        tint = GoldBright,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                if (!notice.isRead) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(EmeraldLive)
                                    )
                                }
                            }
                            if (isAdmin) {
                                IconButton(
                                    onClick = { onDeleteNotice(notice) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.DeleteOutline,
                                        contentDescription = "Excluir aviso",
                                        tint = MutedSage,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(text = notice.title, style = MaterialTheme.typography.titleMedium, color = IvoryText)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = notice.body, style = MaterialTheme.typography.bodyMedium, color = SageText)
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "Por ${notice.author}", style = MaterialTheme.typography.labelSmall, color = MutedSage)
                            Text(
                                text = if (isAdmin) {
                                    "${notice.dateLabel} • ${if (notice.isRead) "Lida" else "Toque p/ marcar lida"}"
                                } else {
                                    notice.dateLabel
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (!isAdmin || notice.isRead) MutedSage else EmeraldLive
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdsScreen(
    state: BeLwezerUiState,
    onFilterChange: (String) -> Unit,
    onAddAdClick: () -> Unit,
    onDeleteAd: (AdEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val isAdmin = state.isAdminAuthenticated
    val categories = listOf(
        "TODOS" to "Todos",
        "RESTAURANTES" to "Restaurantes",
        "BARBEARIAS" to "Barbearias",
        "OFICINAS" to "Oficinas",
        "OUTROS" to "Outros"
    )
    var selectedAdForContact by remember { mutableStateOf<AdEntity?>(null) }

    val featured = state.ads.firstOrNull { it.isFeatured }
    val list = state.filteredAds.filter { it.id != featured?.id || state.adCategoryFilter != "TODOS" }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 14.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column {
                    Text(
                        text = "Anúncios Locais",
                        style = MaterialTheme.typography.headlineMedium,
                        color = IvoryText
                    )
                    Text(
                        text = "Restaurantes, barbearias, oficinas e parceiros do bairro",
                        style = MaterialTheme.typography.bodySmall,
                        color = SageText
                    )
                }
                if (isAdmin) {
                    Button(
                        onClick = onAddAdClick,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldPrimary,
                            contentColor = OnGold
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ads_add_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("+ Publicar Anúncio", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }

        if (featured != null && state.adCategoryFilter == "TODOS") {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(190.dp)
                        .clip(MaterialTheme.shapes.extraLarge)
                        .clickable { selectedAdForContact = featured },
                    shape = MaterialTheme.shapes.extraLarge,
                    border = BorderStroke(1.5.dp, GoldPrimary.copy(alpha = 0.7f))
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_promo_trophy_1796461015149),
                            contentDescription = "Troféu dourado BE-Lwezer",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            PitchObsidian.copy(alpha = 0.94f),
                                            PitchObsidian.copy(alpha = 0.72f),
                                            PitchObsidian.copy(alpha = 0.18f)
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
                            StatusPill(
                                label = featured.offerBadge,
                                containerColor = GoldContainer.copy(alpha = 0.95f),
                                contentColor = GoldBright
                            )
                            Column(modifier = Modifier.fillMaxWidth(0.76f)) {
                                Text(text = featured.title, style = MaterialTheme.typography.headlineSmall, color = IvoryText)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = featured.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SageText,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Ver contacto →",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = GoldBright
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { (key, label) ->
                    val selected = state.adCategoryFilter.equals(key, ignoreCase = true)
                    FilterChip(
                        selected = selected,
                        onClick = { onFilterChange(key) },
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

        if (list.isEmpty()) {
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    EmptyStateCard(
                        icon = Icons.Filled.LocalOffer,
                        title = "Nenhum anúncio nesta categoria",
                        subtitle = if (isAdmin) {
                            "Divulgue restaurantes, barbearias, oficinas ou serviços locais."
                        } else {
                            "Nenhum anúncio disponível nesta categoria."
                        },
                        actionLabel = if (isAdmin) "+ Publicar Anúncio" else null,
                        onAction = if (isAdmin) onAddAdClick else null
                    )
                }
            }
        } else {
            items(list, key = { it.id }) { ad ->
                val catIcon = when (ad.category.uppercase()) {
                    "RESTAURANTES" -> Icons.Filled.Restaurant
                    "BARBEARIAS" -> Icons.Filled.ContentCut
                    "OFICINAS" -> Icons.Filled.Build
                    else -> Icons.Filled.Storefront
                }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(MaterialTheme.shapes.large)
                        .clickable { selectedAdForContact = ad }
                        .testTag("ad_card_${ad.id}"),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = PitchCard),
                    border = BorderStroke(1.dp, PitchOutline)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusPill(
                                label = ad.offerBadge,
                                containerColor = GoldContainer,
                                contentColor = GoldBright
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(catIcon, contentDescription = null, tint = EmeraldLive, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(text = ad.category, style = MaterialTheme.typography.labelSmall, color = EmeraldLive)
                                if (isAdmin) {
                                    IconButton(
                                        onClick = { onDeleteAd(ad) },
                                        modifier = Modifier.size(30.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.DeleteOutline,
                                            contentDescription = "Remover anúncio",
                                            tint = MutedSage,
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(text = ad.title, style = MaterialTheme.typography.titleMedium, color = IvoryText)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = ad.subtitle, style = MaterialTheme.typography.bodySmall, color = SageText)
                        if (ad.address.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.LocationOn, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(text = ad.address, style = MaterialTheme.typography.labelSmall, color = MutedSage)
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = ad.sponsorName, style = MaterialTheme.typography.labelMedium, color = IvoryText)
                            Text(
                                text = "Ver contacto →",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = GoldBright
                            )
                        }
                    }
                }
            }
        }
    }

    selectedAdForContact?.let { ad ->
        AlertDialog(
            onDismissRequest = { selectedAdForContact = null },
            containerColor = PitchCard,
            title = { Text(ad.title, color = GoldBright) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(ad.subtitle, style = MaterialTheme.typography.bodyMedium, color = SageText)
                    Text("Negócio: ${ad.sponsorName}", style = MaterialTheme.typography.labelLarge, color = IvoryText)
                    if (ad.address.isNotBlank()) {
                        Text("Local: ${ad.address}", style = MaterialTheme.typography.bodySmall, color = SageText)
                    }
                    Text(
                        text = "Contacto: ${ad.contactInfo.ifBlank { "Não informado" }}",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = EmeraldLive
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedAdForContact = null }) {
                    Text("Fechar", color = GoldBright, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}
