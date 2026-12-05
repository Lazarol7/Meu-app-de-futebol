package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.SupportAgent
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.SupportTicketEntity
import com.example.ui.BeLwezerUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.AlertCrimsonContainer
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
fun SupportScreen(
    state: BeLwezerUiState,
    onBack: () -> Unit,
    onFilterChange: (String) -> Unit,
    onNewTicketClick: () -> Unit,
    onReplyTicket: (SupportTicketEntity, String) -> Unit,
    onDeleteTicket: (SupportTicketEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val isAdmin = state.isAdminAuthenticated
    val filters = listOf(
        "TODAS" to "Todas (${state.supportTickets.size})",
        "PENDENTES" to "Pendentes (${state.pendingTicketsCount})",
        "RESPONDIDAS" to "Respondidas (${state.supportTickets.count { it.status == "RESPONDIDA" }})"
    )
    var replyingTicket by remember { mutableStateOf<SupportTicketEntity?>(null) }
    var replyText by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 10.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("support_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar", tint = GoldBright)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Ouvidoria & Suporte",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = IvoryText
                    )
                    Text(
                        text = "Reclamações, sugestões e apoio da liga",
                        style = MaterialTheme.typography.labelSmall,
                        color = SageText
                    )
                }
            }
        }

        if (isAdmin) {
            item {
                Button(
                    onClick = onNewTicketClick,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = OnGold),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("new_ticket_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("+ Enviar Mensagem / Sugestão", fontWeight = FontWeight.ExtraBold)
                }
            }
        }

        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filters) { (key, label) ->
                    val selected = state.supportStatusFilter == key
                    FilterChip(
                        selected = selected,
                        onClick = { onFilterChange(key) },
                        label = { Text(label, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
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

        val list = state.filteredSupportTickets
        if (list.isEmpty()) {
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    EmptyStateCard(
                        icon = Icons.Filled.SupportAgent,
                        title = "Nenhuma mensagem neste filtro",
                        subtitle = if (isAdmin) {
                            "Envie uma reclamação, dúvida ou sugestão para a administração."
                        } else {
                            "Nenhuma mensagem publicada nesta categoria."
                        },
                        actionLabel = if (isAdmin) "+ Enviar Mensagem" else null,
                        onAction = if (isAdmin) onNewTicketClick else null
                    )
                }
            }
        } else {
            items(list, key = { it.id }) { ticket ->
                val isAnswered = ticket.status == "RESPONDIDA"
                val (typeBg, typeFg) = when (ticket.type) {
                    "RECLAMAÇÃO" -> AlertCrimsonContainer to AlertCrimson
                    "SUGESTÃO" -> EmeraldLiveContainer to EmeraldLive
                    else -> GoldContainer to GoldBright
                }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("ticket_card_${ticket.id}"),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = PitchCard),
                    border = BorderStroke(
                        1.dp,
                        if (isAnswered) EmeraldLive.copy(alpha = 0.35f) else GoldPrimary.copy(alpha = 0.5f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                StatusPill(ticket.type, typeBg, typeFg)
                                StatusPill(
                                    label = if (isAnswered) "Respondida" else "Pendente",
                                    containerColor = if (isAnswered) EmeraldLiveContainer else GoldContainer,
                                    contentColor = if (isAnswered) EmeraldLive else GoldBright
                                )
                            }
                            if (isAdmin) {
                                IconButton(
                                    onClick = { onDeleteTicket(ticket) },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        Icons.Filled.DeleteOutline,
                                        contentDescription = "Remover",
                                        tint = MutedSage,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                        Text(text = ticket.subject, style = MaterialTheme.typography.titleMedium, color = IvoryText)
                        Text(text = ticket.message, style = MaterialTheme.typography.bodyMedium, color = SageText)
                        Text(
                            text = "${ticket.senderName} (${ticket.senderEmail}) • ${ticket.createdAtLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedSage
                        )

                        if (ticket.adminReply.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = PitchDeep,
                                border = BorderStroke(1.dp, EmeraldLive.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "Resposta do Admin Master • ${ticket.repliedAtLabel}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = EmeraldLive
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = ticket.adminReply,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = IvoryText
                                    )
                                }
                            }
                        }

                        if (isAdmin) {
                            OutlinedButton(
                                onClick = {
                                    replyingTicket = ticket
                                    replyText = ticket.adminReply
                                },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, GoldPrimary),
                                modifier = Modifier.align(Alignment.End)
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.Reply,
                                    contentDescription = null,
                                    tint = GoldBright,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = if (isAnswered) "Editar Resposta" else "Responder",
                                    color = GoldBright,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    replyingTicket?.let { t ->
        AlertDialog(
            onDismissRequest = { replyingTicket = null },
            containerColor = PitchCard,
            title = { Text("Responder a ${t.senderName}", color = GoldBright) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(t.message, style = MaterialTheme.typography.bodySmall, color = SageText)
                    OutlinedTextField(
                        value = replyText,
                        onValueChange = { replyText = it },
                        label = { Text("Resposta oficial") },
                        minLines = 3,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = PitchDeep,
                            unfocusedContainerColor = PitchDeep,
                            focusedBorderColor = GoldPrimary,
                            unfocusedBorderColor = PitchOutline,
                            focusedTextColor = IvoryText,
                            unfocusedTextColor = IvoryText
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = replyText.isNotBlank(),
                    onClick = {
                        onReplyTicket(t, replyText)
                        replyingTicket = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = OnGold)
                ) { Text("Enviar Resposta", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { replyingTicket = null }) {
                    Text("Cancelar", color = SageText)
                }
            }
        )
    }
}
