package com.example.drivelog.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.drivelog.data.local.GastoEntity
import com.example.drivelog.viewmodel.GastoViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GastoScreen(
    vehiculoId: Int,
    viewModel: GastoViewModel,
    onBackClick: () -> Unit
) {
    val gastos by viewModel.obtenerGastos(vehiculoId).collectAsState(initial = emptyList())

    var mostrarDialogo by remember { mutableStateOf(false) }
    var titulo by remember { mutableStateOf("") }
    var importeStr by remember { mutableStateOf("") }
    var kilometrosStr by remember { mutableStateOf("") } // <-- Nuevo estado para los km del gasto

    var categoriaExpanded by remember { mutableStateOf(false) }
    var categoriaSeleccionada by remember { mutableStateOf("Mantenimiento") }
    val categoriasDisponibles = listOf("Reparación", "Mantenimiento", "ITV", "Modificación", "Otros")

    val anioActualStr = Calendar.getInstance().get(Calendar.YEAR).toString()
    val anosDisponibles = remember(gastos) {
        val anos = gastos.map { gasto ->
            val cal = Calendar.getInstance().apply { timeInMillis = gasto.fechaGasto }
            cal.get(Calendar.YEAR).toString()
        }.toSet().toMutableList()
        if (!anos.contains(anioActualStr)) anos.add(anioActualStr)
        anos.sortedDescending()
    }

    var anioSeleccionado by remember(anosDisponibles) { mutableStateOf(anioActualStr) }
    var anioDropdownExpanded by remember { mutableStateOf(false) }

    val gastosFiltrados = remember(gastos, anioSeleccionado) {
        if (anioSeleccionado == "Todos") {
            gastos
        } else {
            gastos.filter { gasto ->
                val cal = Calendar.getInstance().apply { timeInMillis = gasto.fechaGasto }
                cal.get(Calendar.YEAR).toString() == anioSeleccionado
            }
        }
    }

    val totalGastosFiltrados = gastosFiltrados.sumOf { it.importe }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Gestión de Gastos") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { mostrarDialogo = true }) {
                Icon(Icons.Filled.Add, contentDescription = "Añadir Gasto")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Filtrar por año:", style = MaterialTheme.typography.bodyLarge)

                ExposedDropdownMenuBox(
                    expanded = anioDropdownExpanded,
                    onExpandedChange = { anioDropdownExpanded = !anioDropdownExpanded },
                    modifier = Modifier.width(150.dp)
                ) {
                    OutlinedTextField(
                        value = anioSeleccionado,
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = anioDropdownExpanded) },
                        modifier = Modifier.menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = anioDropdownExpanded,
                        onDismissRequest = { anioDropdownExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Todos") },
                            onClick = {
                                anioSeleccionado = "Todos"
                                anioDropdownExpanded = false
                            }
                        )
                        anosDisponibles.forEach { anio ->
                            DropdownMenuItem(
                                text = { Text(anio) },
                                onClick = {
                                    anioSeleccionado = anio
                                    anioDropdownExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Total Gastos ($anioSeleccionado)", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${String.format(Locale.getDefault(), "%.2f", totalGastosFiltrados)} €",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("Historial de Gastos", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(8.dp))

            if (gastosFiltrados.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No hay gastos registrados para el año $anioSeleccionado.")
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(gastosFiltrados) { gasto ->
                        GastoItemCard(
                            gasto = gasto,
                            onDelete = { viewModel.eliminarGasto(gasto) }
                        )
                    }
                }
            }
        }

        if (mostrarDialogo) {
            AlertDialog(
                onDismissRequest = { mostrarDialogo = false },
                title = { Text("Añadir Nuevo Gasto") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = titulo,
                            onValueChange = { titulo = it },
                            label = { Text("Concepto (ej. Gasolina 95)") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        ExposedDropdownMenuBox(
                            expanded = categoriaExpanded,
                            onExpandedChange = { categoriaExpanded = !categoriaExpanded },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = categoriaSeleccionada,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Categoría") },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoriaExpanded)
                                },
                                modifier = Modifier
                                    .menuAnchor()
                                    .fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = categoriaExpanded,
                                onDismissRequest = { categoriaExpanded = false }
                            ) {
                                categoriasDisponibles.forEach { categoria ->
                                    DropdownMenuItem(
                                        text = { Text(categoria) },
                                        onClick = {
                                            categoriaSeleccionada = categoria
                                            categoriaExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = importeStr,
                            onValueChange = { importeStr = it },
                            label = { Text("Importe (€)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = kilometrosStr,
                            onValueChange = { kilometrosStr = it },
                            label = { Text("Kilómetros actuales en marcador") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            val importeVal = importeStr.toDoubleOrNull() ?: 0.0
                            val kmVal = kilometrosStr.toIntOrNull() ?: 0
                            if (titulo.isNotBlank() && importeVal > 0 && kmVal > 0) {
                                val nuevoGasto = GastoEntity(
                                    vehiculoId = vehiculoId,
                                    titulo = titulo.trim(),
                                    categoria = categoriaSeleccionada,
                                    importe = importeVal,
                                    fechaGasto = System.currentTimeMillis(),
                                    kilometrosVehiculo = kmVal
                                )
                                viewModel.insertarGastoConKilometraje(nuevoGasto)
                                titulo = ""
                                importeStr = ""
                                kilometrosStr = ""
                                categoriaSeleccionada = "Mantenimiento"
                                mostrarDialogo = false
                            }
                        }
                    ) {
                        Text("Guardar")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { mostrarDialogo = false }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}

@Composable
fun GastoItemCard(gasto: GastoEntity, onDelete: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = gasto.titulo, style = MaterialTheme.typography.titleMedium)
                Text(text = "Categoría: ${gasto.categoria} • ${gasto.kilometrosVehiculo} km", style = MaterialTheme.typography.bodySmall)

                val fechaFormateada = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(gasto.fechaGasto))
                Text(text = fechaFormateada, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${String.format(Locale.getDefault(), "%.2f", gasto.importe)} €",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.Delete, contentDescription = "Borrar", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}