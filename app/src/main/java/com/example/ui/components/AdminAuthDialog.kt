package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.AdminAuthManager
import com.example.ui.theme.AlertCrimson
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
fun AdminAuthDialog(
    hasPasswordConfigured: Boolean,
    onDismiss: () -> Unit,
    onSetupPassword: (String) -> Boolean,
    onLogin: (String) -> Boolean
) {
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = PitchDeep,
        unfocusedContainerColor = PitchDeep,
        focusedBorderColor = GoldPrimary,
        unfocusedBorderColor = PitchOutline,
        focusedTextColor = IvoryText,
        unfocusedTextColor = IvoryText,
        cursorColor = GoldBright
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PitchCard,
        shape = RoundedCornerShape(22.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.AdminPanelSettings,
                    contentDescription = null,
                    tint = GoldBright,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (hasPasswordConfigured) "Acesso Admin" else "Definir Senha de Admin",
                    color = GoldBright,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (hasPasswordConfigured) {
                        "Insira a sua senha secreta de Administrador Único para liberar a criação e edição de jogos, clubes, estatísticas e avisos."
                    } else {
                        "Primeiro acesso: defina a sua senha secreta de Administrador Único (mínimo ${AdminAuthManager.MIN_PASSWORD_LENGTH} caracteres). Visitantes continuarão em Modo Espectador."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = SageText
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        errorMessage = null
                    },
                    label = { Text(if (hasPasswordConfigured) "Senha secreta" else "Nova senha secreta") },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null, tint = GoldPrimary) },
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                imageVector = if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = if (showPassword) "Ocultar senha" else "Mostrar senha",
                                tint = MutedSage
                            )
                        }
                    },
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_password_input")
                )

                if (!hasPasswordConfigured) {
                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = {
                            confirmPassword = it
                            errorMessage = null
                        },
                        label = { Text("Confirmar senha secreta") },
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Filled.Key, contentDescription = null, tint = GoldPrimary) },
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_password_confirm_input")
                    )
                }

                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = AlertCrimson
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmed = password.trim()
                    if (!hasPasswordConfigured) {
                        when {
                            trimmed.length < AdminAuthManager.MIN_PASSWORD_LENGTH -> {
                                errorMessage = "A senha deve ter pelo menos ${AdminAuthManager.MIN_PASSWORD_LENGTH} caracteres."
                            }
                            trimmed != confirmPassword.trim() -> {
                                errorMessage = "As senhas não coincidem."
                            }
                            onSetupPassword(trimmed) -> onDismiss()
                            else -> errorMessage = "Não foi possível guardar a senha."
                        }
                    } else {
                        if (trimmed.isEmpty()) {
                            errorMessage = "Insira a senha secreta."
                        } else if (onLogin(trimmed)) {
                            onDismiss()
                        } else {
                            errorMessage = "Senha incorreta. Acesso negado."
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = OnGold),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("admin_login_confirm_button")
            ) {
                Text(
                    text = if (hasPasswordConfigured) "Entrar" else "Guardar e Entrar",
                    fontWeight = FontWeight.ExtraBold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = SageText)
            }
        }
    )
}

@Composable
fun ChangeAdminPasswordDialog(
    onDismiss: () -> Unit,
    onChangePassword: (current: String, next: String) -> Boolean
) {
    var current by remember { mutableStateOf("") }
    var next by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = PitchDeep,
        unfocusedContainerColor = PitchDeep,
        focusedBorderColor = GoldPrimary,
        unfocusedBorderColor = PitchOutline,
        focusedTextColor = IvoryText,
        unfocusedTextColor = IvoryText,
        cursorColor = GoldBright
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PitchCard,
        shape = RoundedCornerShape(22.dp),
        title = {
            Text(
                text = "Alterar Senha Secreta",
                color = GoldBright,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = current,
                    onValueChange = { current = it; errorMessage = null },
                    label = { Text("Senha atual") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = next,
                    onValueChange = { next = it; errorMessage = null },
                    label = { Text("Nova senha (mín. ${AdminAuthManager.MIN_PASSWORD_LENGTH} caracteres)") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = confirm,
                    onValueChange = { confirm = it; errorMessage = null },
                    label = { Text("Confirmar nova senha") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = AlertCrimson
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmedNext = next.trim()
                    when {
                        trimmedNext.length < AdminAuthManager.MIN_PASSWORD_LENGTH -> {
                            errorMessage = "A nova senha deve ter pelo menos ${AdminAuthManager.MIN_PASSWORD_LENGTH} caracteres."
                        }
                        trimmedNext != confirm.trim() -> {
                            errorMessage = "As novas senhas não coincidem."
                        }
                        onChangePassword(current.trim(), trimmedNext) -> onDismiss()
                        else -> errorMessage = "Senha atual incorreta."
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, contentColor = OnGold),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Atualizar", fontWeight = FontWeight.ExtraBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = SageText)
            }
        }
    )
}
