package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DateUtils
import com.example.data.LeagueLicenseEntity
import com.example.data.PaymentProofEntity
import com.example.data.UserLicenseEntity
import com.example.ui.BeLwezerUiState
import com.example.ui.components.SectionHeader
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
fun AdminPanelScreen(
    state: BeLwezerUiState,
    onBack: () -> Unit,
    onGrantOrSuspendEmail: (email: String, grant: Boolean) -> Unit,
    onToggleUserLicense: (UserLicenseEntity) -> Unit,
    onDeleteUserLicense: (UserLicenseEntity) -> Unit,
    onRenewLeague: (LeagueLicenseEntity) -> Unit,
    onAddLeagueClick: () -> Unit,
    onSubmitProofClick: () -> Unit,
    onUpdateProofStatus: (PaymentProofEntity, String) -> Unit,
    onCopiedMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var emailInput by remember { mutableStateOf("") }

    fun copyNumber(label: String, number: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText(label, number))
        onCopiedMessage("Número $label ($number) copiado!")
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 10.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Navigation Row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Voltar",
                        tint = GoldBright
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Gestão & Mensalidades",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = IvoryText
                    )
                    Text(
                        text = "Painel Admin Master • Licenças & Pagamentos",
                        style = MaterialTheme.typography.labelSmall,
                        color = SageText
                    )
                }
            }
        }

        // Master Admin Free Banner
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = MaterialTheme.shapes.extraLarge,
                border = BorderStroke(1.2.dp, GoldBright.copy(alpha = 0.65f))
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.horizontalGradient(
                                listOf(GoldContainer, PitchCard)
                            )
                        )
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = GoldBright)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (state.profile.isAdmin) "PAINEL MASTER • GRATUITO" else "CONTA ATIVA",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = GoldBright
                        )
                    }
                    Text(
                        text = if (state.profile.isAdmin)
                            "Como Administrador Principal (${state.profile.email}), todas as funcionalidades são 100% gratuitas e ilimitadas."
                        else
                            "Mensalidade de 600 MT/mês via M-Pesa ou e-Mola. Submeta o comprovativo para validação do Admin Master.",
                        style = MaterialTheme.typography.bodySmall,
                        color = IvoryText
                    )
                }
            }
        }

        // 1. Grant / Suspend user access by email (Master Admin)
        if (state.profile.isAdmin) {
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SectionHeader(title = "Controlo de Acessos (1 mês)")
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = PitchCard),
                        border = BorderStroke(1.dp, PitchOutline)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = emailInput,
                                onValueChange = { emailInput = it },
                                label = { Text("E-mail do utilizador") },
                                placeholder = { Text("exemplo@clube.mz", color = MutedSage) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = PitchDeep,
                                    unfocusedContainerColor = PitchDeep,
                                    focusedBorderColor = GoldPrimary,
                                    unfocusedBorderColor = PitchOutline,
                                    focusedTextColor = IvoryText,
                                    unfocusedTextColor = IvoryText
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_user_email_input")
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    enabled = emailInput.contains("@"),
                                    onClick = {
                                        onGrantOrSuspendEmail(emailInput, true)
                                        emailInput = ""
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = EmeraldLive,
                                        contentColor = OnGold
                                    )
                                ) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text("Liberar (30d)", fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    enabled = emailInput.contains("@"),
                                    onClick = {
                                        onGrantOrSuspendEmail(emailInput, false)
                                        emailInput = ""
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, AlertCrimson),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AlertCrimson)
                                ) {
                                    Icon(Icons.Filled.Block, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text("Suspender", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            items(state.userLicenses, key = { "u_${it.id}" }) { lic ->
                val active = lic.status == "ATIVA"
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PitchDeep),
                    border = BorderStroke(1.dp, if (active) EmeraldLive.copy(alpha = 0.35f) else AlertCrimson.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = lic.email,
                                style = MaterialTheme.typography.labelLarge,
                                color = IvoryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Validade: ${DateUtils.formatDateNumeric(lic.expiresAtIso)} • ${lic.note}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedSage,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        StatusPill(
                            label = if (active) "Ativa" else "Suspensa",
                            containerColor = if (active) EmeraldLiveContainer else AlertCrimsonContainer,
                            contentColor = if (active) EmeraldLive else AlertCrimson
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        IconButton(onClick = { onToggleUserLicense(lic) }, modifier = Modifier.size(34.dp)) {
                            Icon(
                                imageVector = if (active) Icons.Filled.Block else Icons.Filled.Verified,
                                contentDescription = if (active) "Suspender" else "Liberar",
                                tint = if (active) AlertCrimson else EmeraldLive,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(onClick = { onDeleteUserLicense(lic) }, modifier = Modifier.size(30.dp)) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "Remover",
                                tint = MutedSage,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        // 2. Monthly Subscription Payment Area (600 MT/mês • M-Pesa & e-Mola)
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader(title = "Mensalidade • 600 MT/mês")
                PaymentMethodCard(
                    provider = "M-Pesa (Vodacom)",
                    number = "84 520 6001",
                    holder = "BE-Lwezer Ligas • Lázaro Atália",
                    accent = Color(0xFFE53935),
                    onCopy = { copyNumber("M-Pesa", "845206001") }
                )
                PaymentMethodCard(
                    provider = "e-Mola (Movitel)",
                    number = "86 810 6002",
                    holder = "BE-Lwezer Ligas • Lázaro Atália",
                    accent = Color(0xFFF5A623),
                    onCopy = { copyNumber("e-Mola", "868106002") }
                )
                Button(
                    onClick = onSubmitProofClick,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = OnGold),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("submit_proof_button")
                ) {
                    Icon(Icons.Filled.ReceiptLong, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("+ Submeter Comprovativo", fontWeight = FontWeight.ExtraBold)
                }
            }
        }

        // Submitted payment proofs validation list
        if (state.paymentProofs.isNotEmpty()) {
            item {
                Text(
                    text = "Comprovativos Recentes",
                    style = MaterialTheme.typography.titleSmall,
                    color = GoldBright,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            items(state.paymentProofs, key = { "p_${it.id}" }) { proof ->
                val (bg, fg) = when (proof.status) {
                    "APROVADO" -> EmeraldLiveContainer to EmeraldLive
                    "REJEITADO" -> AlertCrimsonContainer to AlertCrimson
                    else -> GoldContainer to GoldBright
                }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = PitchCard),
                    border = BorderStroke(1.dp, PitchOutlineSoft)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${proof.method} • ${proof.amountMt} MT",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = IvoryText
                            )
                            StatusPill(proof.status, bg, fg)
                        }
                        Text(
                            text = "${proof.leagueName} • Ref: ${proof.referenceCode}",
                            style = MaterialTheme.typography.bodySmall,
                            color = SageText
                        )
                        Text(
                            text = "${proof.payerEmail} • ${proof.submittedAtLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedSage
                        )
                        if (state.profile.isAdmin && proof.status == "PENDENTE") {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(top = 4.dp)
                            ) {
                                Button(
                                    onClick = { onUpdateProofStatus(proof, "APROVADO") },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldLive, contentColor = OnGold)
                                ) { Text("Validar", fontWeight = FontWeight.Bold) }
                                OutlinedButton(
                                    onClick = { onUpdateProofStatus(proof, "REJEITADO") },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, AlertCrimson)
                                ) { Text("Rejeitar", color = AlertCrimson, fontWeight = FontWeight.Bold) }
                            }
                        }
                    }
                }
            }
        }

        // 3. Registered Leagues & Licenses ("Renovar (+30 dias)")
        item {
            SectionHeader(
                title = "Ligas Registadas",
                actionLabel = "+ Nova Liga",
                onActionClick = onAddLeagueClick,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        items(state.leagueLicenses, key = { "l_${it.id}" }) { league ->
            val active = league.status == "ATIVA"
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = PitchCard),
                border = BorderStroke(
                    1.dp,
                    if (active) EmeraldLive.copy(alpha = 0.45f) else AlertCrimson.copy(alpha = 0.5f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = league.name,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = IvoryText
                            )
                            Text(
                                text = "${league.location} • ${league.teamsCount} equipas • ${league.monthlyFeeMt} MT/mês",
                                style = MaterialTheme.typography.bodySmall,
                                color = SageText
                            )
                        }
                        StatusPill(
                            label = if (active) "Ativa" else "Expirada",
                            containerColor = if (active) EmeraldLiveContainer else AlertCrimsonContainer,
                            contentColor = if (active) EmeraldLive else AlertCrimson
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Validade: ${DateUtils.formatDateNumeric(league.expiresAtIso)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (active) GoldBright else AlertCrimson
                        )
                        Button(
                            onClick = { onRenewLeague(league) },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldPrimary,
                                contentColor = OnGold
                            ),
                            modifier = Modifier.testTag("renew_league_${league.id}")
                        ) {
                            Icon(Icons.Filled.Autorenew, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Renovar (+30 dias)", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PaymentMethodCard(
    provider: String,
    number: String,
    holder: String,
    accent: Color,
    onCopy: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = PitchCard,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = provider,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = accent
                )
                Text(
                    text = number,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = IvoryText
                )
                Text(
                    text = holder,
                    style = MaterialTheme.typography.labelSmall,
                    color = SageText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            OutlinedButton(
                onClick = onCopy,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, GoldPrimary),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldBright)
            ) {
                Icon(Icons.Filled.ContentCopy, contentDescription = "Copiar número", modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(5.dp))
                Text("Copiar", fontWeight = FontWeight.Bold)
            }
        }
    }
}
