package com.biblioteca.shared.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.biblioteca.shared.ui.TextoSuave
import com.biblioteca.shared.ui.TituloPantalla

/** Pantalla provisional: en la etapa 3 muestra "Por leer" y "Favoritos". */
@Composable
fun PantallaMiLista() {
    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        TituloPantalla("Mi lista")
        Text(
            "Aquí verás los libros que guardes para leer y tus favoritos. Esta función llega en la siguiente etapa.",
            color = TextoSuave,
            fontSize = 16.sp
        )
    }
}
