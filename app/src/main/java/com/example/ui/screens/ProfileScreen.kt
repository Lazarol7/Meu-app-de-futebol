package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.outlined.StarOutline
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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.EmblemPresets
import com.example.data.ImageStorage
import com.example.data.PlayerPositions
import com.example.data.UserProfileEntity
import com.example.ui.BeLwezerUiState
import com.example.ui.components.ClubEmblemBadge
import com.example.ui.components.SectionHeader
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
import java.util.Locale

@Composable
fun ProfileScreen(
    state: BeLwezerUiState,
    onBack: () -> Unit,
    onSaveProfile: (UserProfileEntity) -> Unit,
    onAvatarPicked: (Uri) -> Unit,
    onAvatarCaptured: (Bitmap) -> Unit,
    onCustomEmblemPicked: (Uri) -> Unit,
    onRequestAdminLogin: () -> Unit,
    onChangeAdminPasswordClick: () -> Unit,
    onLogoutAdmin: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    onUpdateScriptUrl: (String) -> Unit,
    onRefreshSheets: () -> Unit,
    onPushSheets: () -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val base = state.profile
    val isAdminAuthenticated = state.isAdminAuthenticated

    var name by remember(base.name) { mutableStateOf(base.name) }
    var email by remember(base.email) { mutableStateOf(base.email) }
    var selectedClub by remember(base.clubName) { mutableStateOf(base.clubName) }
    var selectedPreset by remember(base.emblemPreset) { mutableStateOf(base.emblemPreset) }
    var useCustomEmblem by remember(base.customEmblemPath) { mutableStateOf(base.customEmblemPath.isNotBlank()) }
    var selectedPosition by remember(base.position) { mutableStateOf(base.position) }
    var defense by remember(base.defenseRating) { mutableIntStateOf(base.defenseRating) }
    var pass by remember(base.passRating) { mutableIntStateOf(base.passRating) }
    var finishing by remember(base.finishingRating) { mutableIntStateOf(base.finishingRating) }

    val draftProfile = base.copy(
        name = name.ifBlank { base.name },
        email = email.ifBlank { base.email },
        isAdmin = isAdminAuthenticated,
        clubName = selectedClub,
        emblemPreset = selectedPreset,
        customEmblemPath = if (useCustomEmblem) base.customEmblemPath else "",
        position = selectedPosition,
        defenseRating = defense,
        passRating = pass,
        finishingRating = finishing
    )

    val avatarBitmap = remember(base.avatarPath) {
        ImageStorage.loadImageBitmap(base.avatarPath)
    }

    // Zero-permission Photo Picker for profile photo (Google Play compliant)
    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onAvatarPicked(uri)
    }

    // Zero-permission Photo Picker for custom club emblem
    val emblemPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            useCustomEmblem = true
            onCustomEmblemPicked(uri)
        }
    }

    // Camera capture preview (thumbnail bitmap saved internally)
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bmp ->
        if (bmp != null) onAvatarCaptured(bmp)
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            cameraLauncher.launch(null)
        } else {
            onNotify("Permissão de câmara negada. Use 'Galeria' para carregar uma foto.")
        }
    }

    val clubShort = remember(selectedClub, state.clubs) {
        state.clubs.firstOrNull { it.name.equals(selectedClub, ignoreCase = true) }?.shortCode
            ?: selectedClub.take(3).uppercase()
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 10.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("profile_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar", tint = GoldBright)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isAdminAuthenticated) "Perfil & Configurações" else "Configurações",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = IvoryText
                    )
                    Text(
                        text = if (isAdminAuthenticated) {
                            "Administrador Único • Perfil, clube, emblema e segurança"
                        } else {
                            "Modo Espectador • Somente visualização"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = SageText
                    )
                }
            }
        }

        // Spectator View (Read-only + Discreet "Entrar como Admin" button)
        if (!isAdminAuthenticated) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = CardDefaults.cardColors(containerColor = PitchCard),
                    border = BorderStroke(1.dp, PitchOutline)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Visibility,
                                contentDescription = null,
                                tint = EmeraldLive,
                                modifier = Modifier.size(24.dp)
                            )
                            Column {
                                Text(
                                    text = "Modo Espectador Ativo",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = IvoryText
                                )
                                Text(
                                    text = "Acesso público somente leitura",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldLive
                                )
                            }
                        }
                        Text(
                            text = "Pode acompanhar jogos, placares ao vivo, campo tático, estatísticas, clubes, avisos e anúncios da liga BE-Lwezer. A criação e edição de conteúdos são exclusivas do Administrador Único.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SageText
                        )
                    }
                }
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    OutlinedButton(
                        onClick = onRequestAdminLogin,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, PitchOutline),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MutedSage),
                        modifier = Modifier.testTag("settings_admin_login_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Acesso Admin",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        } else {

        // Dynamic Player OVR Card Preview
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = MaterialTheme.shapes.extraLarge,
                border = BorderStroke(1.5.dp, GoldBright.copy(alpha = 0.75f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    GoldContainer.copy(alpha = 0.85f),
                                    Color(0xFF0A2619),
                                    PitchObsidian
                                )
                            )
                        )
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Left OVR + Position + Club Emblem
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${draftProfile.ovr}",
                                style = MaterialTheme.typography.displaySmall.copy(
                                    fontSize = 42.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = GoldBright
                            )
                            Text(
                                text = "OVR • ${PlayerPositions.shortLabel(draftProfile.position)}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = IvoryText
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            ClubEmblemBadge(
                                shortCode = clubShort,
                                preset = selectedPreset,
                                customImagePath = if (useCustomEmblem) base.customEmblemPath else "",
                                size = 42.dp
                            )
                        }

                        // Center Avatar
                        Box(
                            modifier = Modifier
                                .size(98.dp)
                                .clip(CircleShape)
                                .background(PitchDeep)
                                .border(2.5.dp, GoldPrimary, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (avatarBitmap != null) {
                                Image(
                                    bitmap = avatarBitmap,
                                    contentDescription = "Foto do jogador",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.Person,
                                    contentDescription = null,
                                    tint = GoldBright,
                                    modifier = Modifier.size(48.dp)
                                )
                            }
                        }

                        // Right Mini Attrs
                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            StatusPill(
                                label = "Admin Único",
                                containerColor = GoldContainer,
                                contentColor = GoldBright
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("DEF  $defense/5", style = MaterialTheme.typography.labelSmall, color = SageText)
                            Text("PAS  $pass/5", style = MaterialTheme.typography.labelSmall, color = SageText)
                            Text("FIN  $finishing/5", style = MaterialTheme.typography.labelSmall, color = SageText)
                            Text(
                                text = "★ ${String.format(Locale.US, "%.1f", draftProfile.averageStars)}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = GoldBright
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = draftProfile.name,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = IvoryText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "${draftProfile.clubName} • ${draftProfile.position}",
                        style = MaterialTheme.typography.bodySmall,
                        color = GoldBright,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                avatarPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, GoldPrimary),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldBright)
                        ) {
                            Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Galeria", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.CAMERA
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) cameraLauncher.launch(null)
                                else cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, EmeraldLive),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldLive)
                        ) {
                            Icon(Icons.Filled.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Câmara", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // User Identity & Admin Toggle
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader(title = "Dados do Utilizador")
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nome do utilizador") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = PitchCard,
                        unfocusedContainerColor = PitchDeep,
                        focusedBorderColor = GoldPrimary,
                        unfocusedBorderColor = PitchOutline,
                        focusedTextColor = IvoryText,
                        unfocusedTextColor = IvoryText
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("E-mail") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = PitchCard,
                        unfocusedContainerColor = PitchDeep,
                        focusedBorderColor = GoldPrimary,
                        unfocusedBorderColor = PitchOutline,
                        focusedTextColor = IvoryText,
                        unfocusedTextColor = IvoryText
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                // Authenticated Admin Security Controls
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = PitchCard,
                    border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = GoldBright, modifier = Modifier.size(20.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Administrador Único Ativo",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = GoldBright
                                )
                                Text(
                                    text = "Todos os botões de criação e edição estão liberados",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedSage
                                )
                            }
                        }
                        OutlinedButton(
                            onClick = onOpenAdminPanel,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, GoldPrimary),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldBright)
                        ) {
                            Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Gestão de Ligas e Mensalidades", fontWeight = FontWeight.Bold)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = onChangeAdminPasswordClick,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, PitchOutline),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = IvoryText)
                            ) {
                                Icon(Icons.Filled.Key, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Alterar Senha", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = onLogoutAdmin,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_admin_logout_button"),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, EmeraldLive.copy(alpha = 0.6f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldLive)
                            ) {
                                Icon(Icons.Filled.Logout, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Sair (Espectador)", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                            }
                        }
                    }
                }

                // Google Sheets Online Real-Time Sync Card (Admin only)
                var scriptUrlDraft by remember(state.sheetsScriptUrl) {
                    mutableStateOf(
                        if (state.sheetsScriptUrl == "COLE_AQUI_SUA_URL") "" else state.sheetsScriptUrl
                    )
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = PitchCard,
                    border = BorderStroke(
                        1.dp,
                        if (state.isSheetsConfigured) EmeraldLive.copy(alpha = 0.55f) else PitchOutline
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (state.isSheetsConfigured) Icons.Filled.CloudDone else Icons.Filled.CloudOff,
                                contentDescription = null,
                                tint = if (state.isSheetsConfigured) EmeraldLive else MutedSage,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Banco Online • Google Sheets",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = IvoryText
                                )
                                Text(
                                    text = if (state.isSheetsConfigured) {
                                        "Conectado" + if (state.lastSyncLabel.isNotBlank()) " • Última sinc.: ${state.lastSyncLabel}" else ""
                                    } else {
                                        "Cole a URL do Google Apps Script Web App"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (state.isSheetsConfigured) EmeraldLive else MutedSage
                                )
                            }
                        }
                        OutlinedTextField(
                            value = scriptUrlDraft,
                            onValueChange = { scriptUrlDraft = it },
                            label = { Text("URL do Web App (GOOGLE_SCRIPT_URL)") },
                            placeholder = { Text("https://script.google.com/macros/s/.../exec", color = MutedSage) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = PitchDeep,
                                unfocusedContainerColor = PitchDeep,
                                focusedBorderColor = EmeraldLive,
                                unfocusedBorderColor = PitchOutline,
                                focusedTextColor = IvoryText,
                                unfocusedTextColor = IvoryText
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("sheets_url_input")
                        )
                        Button(
                            onClick = { onUpdateScriptUrl(scriptUrlDraft) },
                            enabled = !state.isSyncing,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("save_sheets_url_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldLive,
                                contentColor = Color(0xFF042012)
                            )
                        ) {
                            Text("Guardar URL e Conectar", fontWeight = FontWeight.ExtraBold)
                        }
                        if (state.isSheetsConfigured) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = onRefreshSheets,
                                    enabled = !state.isSyncing,
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, EmeraldLive.copy(alpha = 0.6f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldLive)
                                ) {
                                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Atualizar", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = onPushSheets,
                                    enabled = !state.isSyncing,
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, GoldPrimary),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldBright)
                                ) {
                                    Icon(Icons.Filled.CloudUpload, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Enviar Tudo", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Club selection
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeader(title = "Selecionar Clube", modifier = Modifier.padding(horizontal = 16.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.clubs) { club ->
                        val selected = selectedClub.equals(club.name, ignoreCase = true)
                        FilterChip(
                            selected = selected,
                            onClick = {
                                selectedClub = club.name
                                selectedPreset = club.emblemPreset
                                useCustomEmblem = false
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
        }

        // Club Emblem Gallery + Upload
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(
                    title = "Emblema do Clube",
                    actionLabel = "Upload",
                    onActionClick = {
                        emblemPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Column(
                            modifier = Modifier
                                .width(84.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(PitchCard)
                                .border(
                                    1.5.dp,
                                    if (useCustomEmblem && base.customEmblemPath.isNotBlank()) GoldBright else PitchOutline,
                                    RoundedCornerShape(16.dp)
                                )
                                .clickable {
                                    emblemPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                                .padding(vertical = 12.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(GoldContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Upload, contentDescription = "Carregar emblema", tint = GoldBright)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Carregar",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = GoldBright,
                                maxLines = 1
                            )
                        }
                    }
                    items(EmblemPresets.all) { preset ->
                        val selected = !useCustomEmblem && selectedPreset == preset.key
                        Column(
                            modifier = Modifier
                                .width(92.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (selected) GoldContainer.copy(alpha = 0.75f) else PitchDeep)
                                .border(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) GoldBright else PitchOutlineSoft,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable {
                                    selectedPreset = preset.key
                                    useCustomEmblem = false
                                }
                                .padding(vertical = 10.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            ClubEmblemBadge(
                                shortCode = preset.shortCode,
                                preset = preset.key,
                                size = 44.dp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = preset.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.5.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (selected) GoldBright else SageText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        // Main Position Selector
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeader(title = "Posição Principal", modifier = Modifier.padding(horizontal = 16.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(PlayerPositions.all) { pos ->
                        val selected = selectedPosition == pos
                        FilterChip(
                            selected = selected,
                            onClick = { selectedPosition = pos },
                            label = { Text(pos) },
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

        // Attribute Ratings 1..5 (Defesa, Passe, Finalização) + Auto OVR
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader(title = "Atributos (1 a 5) • OVR ${draftProfile.ovr}")
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = PitchCard),
                    border = BorderStroke(1.dp, PitchOutline)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AttributeStarRow("Defesa", defense) { defense = it }
                        AttributeStarRow("Passe", pass) { pass = it }
                        AttributeStarRow("Finalização", finishing) { finishing = it }
                        Text(
                            text = "A nota geral (OVR ${draftProfile.ovr}) é ponderada automaticamente conforme a tua posição principal ($selectedPosition).",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedSage
                        )
                    }
                }
            }
        }

        // Save Profile CTA
        item {
            Button(
                onClick = { onSaveProfile(draftProfile) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .defaultMinSize(minHeight = 50.dp)
                    .testTag("save_profile_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = OnGold)
            ) {
                Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Guardar Perfil (OVR ${draftProfile.ovr})", fontWeight = FontWeight.ExtraBold)
            }
        }
        }
    }
}

@Composable
private fun AttributeStarRow(
    label: String,
    value: Int,
    onSelect: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = IvoryText,
            modifier = Modifier.width(96.dp)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            for (star in 1..5) {
                IconButton(
                    onClick = { onSelect(star) },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = if (star <= value) Icons.Filled.Star else Icons.Outlined.StarOutline,
                        contentDescription = "$label $star de 5",
                        tint = if (star <= value) GoldBright else MutedSage,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
        Text(
            text = "$value/5",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
            color = GoldBright,
            modifier = Modifier.width(28.dp),
            textAlign = TextAlign.End
        )
    }
}
