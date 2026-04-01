package com.jakenguyen2408vn.telegramgroupleaver.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.jakenguyen2408vn.telegramgroupleaver.viewmodel.AuthScreen
import com.jakenguyen2408vn.telegramgroupleaver.viewmodel.AuthViewModel

@Composable
fun LoginScreen(viewModel: AuthViewModel) {
    val state by viewModel.state.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Sign In",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = when (state.screen) {
                AuthScreen.PhoneInput -> "Enter your phone number"
                AuthScreen.CodeInput -> "Enter the code sent to ${state.phone}"
                AuthScreen.PasswordInput -> "Enter your 2FA password"
                else -> ""
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(40.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                when (state.screen) {
                    AuthScreen.PhoneInput -> PhoneInputContent(
                        isLoading = state.isLoading,
                        error = state.error,
                        onSubmit = { viewModel.sendPhone(it) }
                    )
                    AuthScreen.CodeInput -> CodeInputContent(
                        isLoading = state.isLoading,
                        error = state.error,
                        onSubmit = { viewModel.checkCode(it) }
                    )
                    AuthScreen.PasswordInput -> PasswordInputContent(
                        isLoading = state.isLoading,
                        error = state.error,
                        onSubmit = { viewModel.checkPassword(it) }
                    )
                    else -> Unit
                }
            }
        }
    }
}

@Composable
private fun PhoneInputContent(isLoading: Boolean, error: String?, onSubmit: (String) -> Unit) {
    var phone by remember { mutableStateOf("+") }
    OutlinedTextField(
        value = phone,
        onValueChange = { phone = it },
        label = { Text("Phone number (e.g. +84912345678)") },
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        singleLine = true,
    )
    SubmitSection(isLoading, error, "Send Code") { onSubmit(phone) }
}

@Composable
private fun CodeInputContent(isLoading: Boolean, error: String?, onSubmit: (String) -> Unit) {
    var code by remember { mutableStateOf("") }
    OutlinedTextField(
        value = code,
        onValueChange = { code = it },
        label = { Text("Verification code") },
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
    )
    SubmitSection(isLoading, error, "Verify") { onSubmit(code) }
}

@Composable
private fun PasswordInputContent(isLoading: Boolean, error: String?, onSubmit: (String) -> Unit) {
    var password by remember { mutableStateOf("") }
    OutlinedTextField(
        value = password,
        onValueChange = { password = it },
        label = { Text("2FA Password") },
        modifier = Modifier.fillMaxWidth(),
        visualTransformation = PasswordVisualTransformation(),
        singleLine = true,
    )
    SubmitSection(isLoading, error, "Sign In") { onSubmit(password) }
}

@Composable
private fun SubmitSection(isLoading: Boolean, error: String?, buttonText: String, onSubmit: () -> Unit) {
    Spacer(modifier = Modifier.height(16.dp))
    error?.let {
        Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        Spacer(modifier = Modifier.height(8.dp))
    }
    Button(
        onClick = onSubmit,
        modifier = Modifier.fillMaxWidth(),
        enabled = !isLoading
    ) {
        if (isLoading) CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
        else Text(buttonText)
    }
}
