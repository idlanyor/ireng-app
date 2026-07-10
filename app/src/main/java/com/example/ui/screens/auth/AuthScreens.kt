package com.example.ui.screens.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

// Reusable background for auth screens — decorative gradient circles + cloud logo header.
@Composable
private fun AuthScaffold(
    title: String,
    subtitle: String,
    isLoading: Boolean,
    children: @Composable ColumnScope.() -> Unit
) {
    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Box(
            modifier = Modifier
                .size(400.dp)
                .offset(x = (-150).dp, y = (-150).dp)
                .background(Brush.radialGradient(listOf(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f), Color.Transparent)))
        )
        Box(
            modifier = Modifier
                .size(400.dp)
                .align(Alignment.BottomEnd)
                .offset(x = 150.dp, y = 150.dp)
                .background(Brush.radialGradient(listOf(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), Color.Transparent)))
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.tertiary)), RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Cloud, contentDescription = "Cloud Icon", tint = MaterialTheme.colorScheme.background, modifier = Modifier.size(48.dp))
            }
            Spacer(modifier = Modifier.height(20.dp))
            Text(title, color = MaterialTheme.colorScheme.onSurface, fontSize = 24.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, letterSpacing = 1.5.sp)
            Text(subtitle, color = MaterialTheme.colorScheme.secondary, fontSize = 11.sp, fontWeight = FontWeight.Medium, letterSpacing = 1.sp, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(32.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(24.dp), content = children)
            }
        }
    }
}

// Shared text-field styling.
@Composable
private fun AuthTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    isPasswordVisible: Boolean = false,
    onTogglePassword: (() -> Unit)? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = { Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.secondary) },
        trailingIcon = if (isPassword && onTogglePassword != null) {
            { IconButton(onClick = onTogglePassword) { Icon(if (isPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff, "Toggle", tint = MaterialTheme.colorScheme.onSurfaceVariant) } }
        } else null,
        visualTransformation = if (isPassword && !isPasswordVisible) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = MaterialTheme.colorScheme.onSurface, unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
            focusedBorderColor = MaterialTheme.colorScheme.primary, unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            focusedLabelColor = MaterialTheme.colorScheme.primary, unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        singleLine = true,
        shape = RoundedCornerShape(12.dp)
    )
}

@Composable
private fun AuthPrimaryButton(text: String, isLoading: Boolean, enabled: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(50.dp),
        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
        shape = RoundedCornerShape(12.dp),
        enabled = enabled && !isLoading
    ) {
        if (isLoading) {
            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.background, strokeWidth = 2.dp)
        } else {
            Text(text, color = MaterialTheme.colorScheme.background, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp, fontSize = 14.sp)
        }
    }
}

// ===================== REGISTER =====================

@Composable
fun RegisterScreen(
    onRegister: (String, String, String, String) -> Unit,
    onBackToLogin: () -> Unit,
    isLoading: Boolean
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var whatsapp by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    AuthScaffold(title = "CREATE ACCOUNT", subtitle = "Register a new IrengCloud client account", isLoading = isLoading) {
        AuthTextField(name, { name = it }, "Full Name", Icons.Default.Person)
        Spacer(modifier = Modifier.height(14.dp))
        AuthTextField(email, { email = it }, "Email", Icons.Default.Email, keyboardType = KeyboardType.Email)
        Spacer(modifier = Modifier.height(14.dp))
        AuthTextField(password, { password = it }, "Password (min 8 chars)", Icons.Default.Lock, keyboardType = KeyboardType.Password, isPassword = true, isPasswordVisible = passwordVisible, onTogglePassword = { passwordVisible = !passwordVisible })
        Spacer(modifier = Modifier.height(14.dp))
        AuthTextField(whatsapp, { whatsapp = it }, "WhatsApp (+62...)", Icons.Default.Phone, keyboardType = KeyboardType.Phone)
        Spacer(modifier = Modifier.height(24.dp))
        AuthPrimaryButton(
            text = "REGISTER",
            isLoading = isLoading,
            enabled = name.isNotBlank() && email.isNotBlank() && password.length >= 8 && whatsapp.isNotBlank(),
            onClick = { onRegister(name, email, password, whatsapp) }
        )
        Spacer(modifier = Modifier.height(16.dp))
        TextButton(onClick = onBackToLogin, modifier = Modifier.fillMaxWidth()) {
            Text("Already have an account? Sign in", color = MaterialTheme.colorScheme.secondary, fontSize = 13.sp)
        }
    }
}

// ===================== FORGOT PASSWORD =====================

@Composable
fun ForgotPasswordScreen(
    onSubmit: (String) -> Unit,
    onBackToLogin: () -> Unit,
    isLoading: Boolean
) {
    var email by remember { mutableStateOf("") }

    AuthScaffold(title = "RESET PASSWORD", subtitle = "We'll send a reset link to your email", isLoading = isLoading) {
        AuthTextField(email, { email = it }, "Email", Icons.Default.Email, keyboardType = KeyboardType.Email)
        Spacer(modifier = Modifier.height(20.dp))
        AuthPrimaryButton(
            text = "SEND RESET LINK",
            isLoading = isLoading,
            enabled = email.isNotBlank(),
            onClick = { onSubmit(email) }
        )
        Spacer(modifier = Modifier.height(16.dp))
        TextButton(onClick = onBackToLogin, modifier = Modifier.fillMaxWidth()) {
            Text("Back to sign in", color = MaterialTheme.colorScheme.secondary, fontSize = 13.sp)
        }
    }
}

// ===================== RESET PASSWORD =====================

@Composable
fun ResetPasswordScreen(
    emailArg: String?,
    tokenArg: String?,
    onReset: (String, String, String, String) -> Unit,
    onBackToLogin: () -> Unit,
    isLoading: Boolean
) {
    var email by remember { mutableStateOf(emailArg ?: "") }
    var token by remember { mutableStateOf(tokenArg ?: "") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    AuthScaffold(title = "NEW PASSWORD", subtitle = "Enter the reset token from your email", isLoading = isLoading) {
        AuthTextField(email, { email = it }, "Email", Icons.Default.Email, keyboardType = KeyboardType.Email)
        Spacer(modifier = Modifier.height(14.dp))
        AuthTextField(token, { token = it }, "Reset Token", Icons.Default.VpnKey)
        Spacer(modifier = Modifier.height(14.dp))
        AuthTextField(password, { password = it }, "New Password (min 8)", Icons.Default.Lock, keyboardType = KeyboardType.Password, isPassword = true, isPasswordVisible = passwordVisible, onTogglePassword = { passwordVisible = !passwordVisible })
        Spacer(modifier = Modifier.height(14.dp))
        AuthTextField(confirmPassword, { confirmPassword = it }, "Confirm Password", Icons.Default.Lock, keyboardType = KeyboardType.Password, isPassword = true, isPasswordVisible = passwordVisible, onTogglePassword = { passwordVisible = !passwordVisible })
        Spacer(modifier = Modifier.height(24.dp))
        AuthPrimaryButton(
            text = "RESET PASSWORD",
            isLoading = isLoading,
            enabled = email.isNotBlank() && token.isNotBlank() && password.length >= 8 && password == confirmPassword,
            onClick = { onReset(email, token, password, confirmPassword) }
        )
        Spacer(modifier = Modifier.height(16.dp))
        TextButton(onClick = onBackToLogin, modifier = Modifier.fillMaxWidth()) {
            Text("Back to sign in", color = MaterialTheme.colorScheme.secondary, fontSize = 13.sp)
        }
    }
}
