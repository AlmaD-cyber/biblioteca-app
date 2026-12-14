package com.biblioteca.shared.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.biblioteca.shared.model.ROL_BIBLIOTECARIO
import com.biblioteca.shared.model.Usuario
import com.biblioteca.shared.ui.Ambar
import com.biblioteca.shared.ui.BotonSecundario
import com.biblioteca.shared.ui.Chip
import com.biblioteca.shared.ui.Texto
import com.biblioteca.shared.ui.TextoSobreAmbar
import com.biblioteca.shared.ui.TextoSuave

@Composable
fun PantallaPerfil(usuario: Usuario, onCerrarSesion: () -> Unit) {
    val etiquetaRol = if (usuario.rol == ROL_BIBLIOTECARIO) "Bibliotecario" else "Lector"

    Column(
        Modifier.fillMaxSize().padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            Modifier.size(96.dp).clip(CircleShape).background(Ambar),
            contentAlignment = Alignment.Center
        ) {
            Text(
                usuario.nombre.take(1).uppercase(),
                color = TextoSobreAmbar,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 44.sp
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(usuario.nombre, color = Texto, fontWeight = FontWeight.Bold, fontSize = 24.sp)
        Text(usuario.email, color = TextoSuave, fontSize = 16.sp)
        Spacer(Modifier.height(12.dp))
        Box(
            Modifier.clip(RoundedCornerShape(12.dp)).background(Chip).padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            Text(etiquetaRol, color = Ambar, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(40.dp))
        BotonSecundario("Cerrar sesión", onCerrarSesion)
    }
}
