package com.example.cafeteriapolitecnico.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.cafeteriapolitecnico.R
import com.example.cafeteriapolitecnico.model.Bocata

data class LineaPedido(val bocata: Bocata, val cantidad: Int)

@Composable
private fun safePainter(id: Int): Painter? =
    runCatching { painterResource(id = id) }.getOrNull()

@Composable
fun PantallaCafeteria(modifier: Modifier = Modifier) {

    val bocatas = listOf(
        Bocata("Jamón", 10, R.drawable.jamon),
        Bocata("Queso", 8, R.drawable.queso),
        Bocata("Tortilla", 7, R.drawable.tortilla)
    )

    var nombre by rememberSaveable { mutableStateOf("") }

    var desplegable by rememberSaveable { mutableStateOf(false) }
    var bocataIndex by rememberSaveable { mutableStateOf(0) }
    val bocataSeleccionado = bocatas[bocataIndex]

    var cantidad by rememberSaveable { mutableStateOf(1) }

    val pedidos = remember { mutableStateListOf<LineaPedido>() }
    var mostrarDialogo by rememberSaveable { mutableStateOf(false) }

    val precioLinea = cantidad * bocataSeleccionado.precio
    val total = pedidos.sumOf { it.cantidad * it.bocata.precio }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // LOGO centrado (mejor aspecto)
        val logoPainter = safePainter(R.drawable.logo)
        if (logoPainter != null) {
            Image(
                painter = logoPainter,
                contentDescription = "Logo",
                modifier = Modifier
                    .size(140.dp)
                    .padding(top = 4.dp),
                contentScale = ContentScale.Fit
            )
        }

        Spacer(Modifier.height(6.dp))

        Text(
            text = "Cafetería Politécnico",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text("Nombre cliente") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(Modifier.height(14.dp))

        // Dropdown tipo píldora
        Box(modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = { desplegable = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(50),
                contentPadding = PaddingValues(vertical = 14.dp)
            ) {
                Text("Bocadillo: ${bocataSeleccionado.nombre}  ▼")
            }

            DropdownMenu(
                expanded = desplegable,
                onDismissRequest = { desplegable = false }
            ) {
                bocatas.forEachIndexed { index, b ->
                    DropdownMenuItem(
                        text = { Text(b.nombre) },
                        onClick = {
                            bocataIndex = index
                            desplegable = false
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        Text(
            text = "Cantidad:",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(Modifier.height(10.dp))

        // Cantidad ( -  1  + )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedButton(
                onClick = { if (cantidad > 1) cantidad-- },
                shape = RoundedCornerShape(50),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp)
            ) { Text("-") }

            Spacer(Modifier.width(18.dp))

            Text(
                text = cantidad.toString(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.width(18.dp))

            OutlinedButton(
                onClick = { cantidad++ },
                shape = RoundedCornerShape(50),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp)
            ) { Text("+") }
        }

        Spacer(Modifier.height(18.dp))

        // Añadir pedido tipo ancho completo
        Button(
            onClick = { pedidos.add(LineaPedido(bocataSeleccionado, cantidad)) },
            enabled = nombre.isNotBlank(),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(50),
            contentPadding = PaddingValues(vertical = 14.dp)
        ) {
            Text("Añadir pedido (${precioLinea}€)")
        }

        Spacer(Modifier.height(16.dp))

        Text(
            text = "Lista de pedidos (${pedidos.size}) para ${if (nombre.isBlank()) "..." else nombre}",
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(pedidos) { _, item ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val p = safePainter(item.bocata.imagenRes)
                        if (p != null) {
                            Image(
                                painter = p,
                                contentDescription = item.bocata.nombre,
                                modifier = Modifier.size(70.dp),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Spacer(Modifier.size(70.dp))
                        }

                        Spacer(Modifier.width(12.dp))

                        Text(
                            text = "${item.cantidad} x ${item.bocata.nombre}",
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(
                            text = "${item.cantidad * item.bocata.precio}€",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = { mostrarDialogo = true },
            enabled = pedidos.isNotEmpty() && nombre.isNotBlank(),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(50),
            contentPadding = PaddingValues(vertical = 14.dp)
        ) {
            Text("Confirma pedido")
        }
    }

    if (mostrarDialogo) {
        AlertDialog(
            onDismissRequest = { mostrarDialogo = false },
            title = { Text("Confirmación del pedido") },
            text = { Text("Gracias por realizar un pedido en la Cafetería del Politécnico.\nTotal: ${total}€") },
            confirmButton = {
                Button(onClick = {
                    pedidos.clear()
                    cantidad = 1
                    bocataIndex = 0
                    mostrarDialogo = false
                }) { Text("Aceptar") }
            }
        )
    }
}
