package com.LvKNnT.thecodecup.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.LvKNnT.thecodecup.R

/**
 * Branded loading gate shown while [com.LvKNnT.thecodecup.viewmodel.AppViewModel.isReady] is false,
 * matching Figma's Splash frame: full-bleed café-table photo, dark scrim for legibility, centered
 * coffee-cup mark + wordmark. Once loaded, [showLogin] turns the same screen into a phone-number
 * login step (no password/OTP for this project) that gates entry to the app.
 */
@Composable
fun SplashScreen(
    showLogin: Boolean = false,
    onLogin: (String) -> Unit = {}
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.background),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f))
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(R.drawable.ic_splash_cup),
                contentDescription = null,
                modifier = Modifier.size(96.dp)
            )
            Text(
                text = stringResource(R.string.app_wordmark),
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 20.dp)
            )

            if (showLogin) {
                LoginFields(onLogin = onLogin)
            }
        }
    }
}

@Composable
private fun LoginFields(onLogin: (String) -> Unit) {
    var phone by remember { mutableStateOf("") }
    // Roughly phone-shaped: at least 8 digits, optional leading + and separators.
    val digits = phone.count { it.isDigit() }
    val valid = digits >= 8

    Spacer(Modifier.height(36.dp))
    Text(
        text = stringResource(R.string.login_prompt),
        style = MaterialTheme.typography.bodyMedium,
        color = Color.White.copy(alpha = 0.85f),
        textAlign = TextAlign.Center
    )
    Spacer(Modifier.height(12.dp))
    OutlinedTextField(
        value = phone,
        onValueChange = { input -> phone = input.filter { it.isDigit() || it == '+' || it == ' ' || it == '-' } },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        placeholder = { Text(stringResource(R.string.login_phone_hint), color = Color.White.copy(alpha = 0.6f)) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        shape = MaterialTheme.shapes.medium,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedBorderColor = Color.White,
            unfocusedBorderColor = Color.White.copy(alpha = 0.5f),
            cursorColor = Color.White
        )
    )
    Spacer(Modifier.height(16.dp))
    Button(
        onClick = { onLogin(phone) },
        enabled = valid,
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.White,
            contentColor = Color(0xFF001833),
            disabledContainerColor = Color.White.copy(alpha = 0.4f)
        ),
        shape = MaterialTheme.shapes.extraLarge
    ) {
        Text(stringResource(R.string.login_continue))
    }
}
