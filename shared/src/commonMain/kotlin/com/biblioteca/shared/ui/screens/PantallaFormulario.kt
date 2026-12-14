package com.biblioteca.shared.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.biblioteca.shared.model.GENEROS
import com.biblioteca.shared.model.Libro
import com.biblioteca.shared.ui.BotonAmbar
import com.biblioteca.shared.ui.BotonAtras
import com.biblioteca.shared.ui.ChipGenero
import com.biblioteca.shared.ui.Texto
import com.biblioteca.shared.ui.TextoSuave
import com.biblioteca.shared.ui.coloresCampo

/** Sirve para crear (libro == null) y para editar (libro != null). Solo lo usa el BIBLIOTECARIO. */
@Composable
fun PantallaFormulario(
    libro: Libro?,
    onGuardar: (Libro) -> Unit,
    onVolver: () -> Unit
) {
    var titulo by remember { mutableStateOf(libro?.titulo ?: "") }
    var autor by remember { mutableStateOf(libro?.autor ?: "") }
    var anio by remember { mutableStateOf(libro?.anio?.toString() ?: "") }
    var genero by remember { mutableStateOf(libro?.genero ?: GENEROS.first()) }
    var sinopsis by remember { mutableStateOf(libro?.sinopsis ?: "") }

    val valido = titulo.isNotBlank() && autor.isNotBlank() && sinopsis.length <= 1000

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BotonAtras(onVolver)
            Spacer(Modifier.width(12.dp))
            Text(
                if (libro == null) "Nuevo libro" else "Editar libro",
                color = Texto,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp
            )
        }

        OutlinedTextField(
            value = titulo,
            onValueChange = { titulo = it.take(150) },
            label = { Text("Título") },
            singleLine = true,
            colors = coloresCampo(),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = autor,
            onValueChange = { autor = it.take(100) },
            label = { Text("Autor") },
            singleLine = true,
            colors = coloresCampo(),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = anio,
            onValueChange = { anio = it.filter(Char::isDigit).take(4) },
            label = { Text("Año de publicación") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = coloresCampo(),
            modifier = Modifier.fillMaxWidth()
        )

        Text("Género", color = Texto, fontWeight = FontWeight.SemiBold)
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GENEROS.forEach { g -> ChipGenero(g, g == genero) { genero = g } }
        }

        OutlinedTextField(
            value = sinopsis,
            onValueChange = { sinopsis = it.take(1000) },
            label = { Text("Sinopsis") },
            minLines = 4,
            maxLines = 8,
            colors = coloresCampo(),
            modifier = Modifier.fillMaxWidth()
        )
        Text("${sinopsis.length}/1000", color = TextoSuave, fontSize = 12.sp)

        Spacer(Modifier.height(4.dp))
        BotonAmbar(
            texto = "Guardar",
            onClick = {
                onGuardar(
                    Libro(
                        id = libro?.id,
                        titulo = titulo.trim(),
                        autor = autor.trim(),
                        genero = genero,
                        anio = anio.toIntOrNull(),
                        sinopsis = sinopsis.trim()
                    )
                )
            },
            enabled = valido
        )
        Spacer(Modifier.height(24.dp))
    }
}
