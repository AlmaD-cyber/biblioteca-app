package com.biblioteca.shared.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.biblioteca.shared.ui.Ambar
import com.biblioteca.shared.ui.AuthViewModel
import com.biblioteca.shared.ui.BotonAmbar
import com.biblioteca.shared.ui.Fondo
import com.biblioteca.shared.ui.Texto
import com.biblioteca.shared.ui.TextoSuave
import com.biblioteca.shared.ui.coloresCampo

@Composable
fun PantallaLogin(auth: AuthViewModel, onRegistro: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Scaffold(containerColor = Fondo) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Spacer(Modifier.height(48.dp))
            Text(
                "Estante",
                color = Texto,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 48.sp
            )
            Text("Tu biblioteca digital", color = TextoSuave, fontSize = 18.sp)
            Spacer(Modifier.height(24.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Correo") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                colors = coloresCampo(),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Contraseña") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                colors = coloresCampo(),
                modifier = Modifier.fillMaxWidth()
            )

            auth.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            BotonAmbar(
                texto = if (auth.cargando) "Entrando..." else "Iniciar sesión",
                onClick = { auth.login(email, password) },
                enabled = !auth.cargando && email.isNotBlank() && password.isNotBlank()
            )
            TextButton(onClick = onRegistro, modifier = Modifier.fillMaxWidth()) {
                Text("¿No tienes cuenta? Regístrate", color = Ambar)
            }
        }
    }
}
