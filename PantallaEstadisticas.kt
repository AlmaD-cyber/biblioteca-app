package com.biblioteca.shared.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.biblioteca.shared.model.EstadisticaUsuario
import com.biblioteca.shared.ui.Ambar
import com.biblioteca.shared.ui.EstadisticasViewModel
import com.biblioteca.shared.ui.EstadoCarga
import com.biblioteca.shared.ui.Tarjeta
import com.biblioteca.shared.ui.Texto
import com.biblioteca.shared.ui.TextoSuave
import com.biblioteca.shared.ui.TituloPantalla

/** Actividad: qué libros ha visto cada lector (solo BIBLIOTECARIO). */
@Composable
fun PantallaEstadisticas(vm: EstadisticasViewModel) {
    LaunchedEffect(Unit) { vm.cargar() }

    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        TituloPantalla("Actividad")
        Text("Libros que ha visto cada lector", color = TextoSuave, modifier = Modifier.padding(bottom = 8.dp))

        EstadoCarga(
            cargando = vm.cargando,
            error = vm.error,
            vacio = vm.usuarios.isEmpty(),
            mensajeVacio = "Todavía no hay lectores registrados",
            onReintentar = { vm.cargar() }
        ) {
            LazyColumn(
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(vm.usuarios) { usuario -> TarjetaLector(usuario) }
            }
        }
    }
}

@Composable
private fun TarjetaLector(usuario: EstadisticaUsuario) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Tarjeta)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(usuario.nombre, color = Texto, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text(usuario.email, color = TextoSuave, fontSize = 13.sp)

        if (usuario.libros.isEmpty()) {
            Text("Aún no ha visto libros", color = TextoSuave, fontSize = 14.sp)
        } else {
            usuario.libros.forEach { visto ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        visto.titulo,
                        color = Texto,
                        fontSize = 15.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        if (visto.veces == 1) "1 vez" else "${visto.veces} veces",
                        color = Ambar,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
