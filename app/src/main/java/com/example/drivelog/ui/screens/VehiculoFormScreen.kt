package com.example.drivelog.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.drivelog.data.local.VehiculoEntity
import com.example.drivelog.viewmodel.VehiculoViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehiculoFormScreen(
    viewModel: VehiculoViewModel,
    onNavigateBack: () -> Unit
) {
    val vehiculosList by viewModel.vehiculos.collectAsState()

    var nombre by remember { mutableStateOf("") }
    var matricula by remember { mutableStateOf("") }
    var marca by remember { mutableStateOf("") }
    var modelo by remember { mutableStateOf("") }

    var fechaMatriculacionMillis by remember { mutableStateOf<Long?>(null) }
    var mostrarSelectorFecha by remember { mutableStateOf(false) }

    var kmActuales by remember { mutableStateOf("") }

    var tipoVehiculoExpanded by remember { mutableStateOf(false) }
    var tipoVehiculoSeleccionado by remember { mutableStateOf("Coche") }
    val opcionesVehiculo = listOf("Coche", "Moto")

    val matriculaLimpia = matricula.trim()
    val matriculaDuplicada = vehiculosList.any { it.matricula.equals(matriculaLimpia, ignoreCase = true) }

    val formatoFecha = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }
    val fechaMatriculacionStr = fechaMatriculacionMillis?.let { formatoFecha.format(Date(it)) } ?: ""

    val fechaValida = fechaMatriculacionMillis != null
    val camposRellenos = nombre.isNotBlank() && matriculaLimpia.isNotBlank()
    val datosValidos = camposRellenos && !matriculaDuplicada && fechaValida

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("REGISTRO DE NUEVA UNIDAD", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (datosValidos && fechaMatriculacionMillis != null) {
                        val kmBase = kmActuales.toIntOrNull() ?: 0
                        val esCoche = tipoVehiculoSeleccionado == "Coche"
                        val incrementoKm = if (esCoche) 10000 else 5000

                        val calendarMatriculacion = Calendar.getInstance().apply { timeInMillis = fechaMatriculacionMillis!! }
                        val anioMatriculacion = calendarMatriculacion.get(Calendar.YEAR)
                        val anioActual = Calendar.getInstance().get(Calendar.YEAR)

                        var proximoAnioITV = anioMatriculacion + 4
                        val anioLimiteBianual = anioMatriculacion + 10

                        while (proximoAnioITV < anioActual) {
                            if (esCoche) {
                                proximoAnioITV += if (proximoAnioITV < anioLimiteBianual) 2 else 1
                            } else {
                                proximoAnioITV += 2
                            }
                        }

                        val calendarItv = Calendar.getInstance().apply {
                            timeInMillis = fechaMatriculacionMillis!!
                            set(Calendar.YEAR, proximoAnioITV)
                        }

                        val nuevoVehiculo = VehiculoEntity(
                            nombre = nombre.trim(),
                            matricula = matriculaLimpia,
                            marca = marca.trim().ifBlank { "Desconocida" },
                            modelo = modelo.trim().ifBlank { "Desconocido" },
                            fechaMatriculacion = fechaMatriculacionMillis!!,
                            tipoVehiculo = tipoVehiculoSeleccionado,
                            kmActuales = kmBase,
                            kmProximaRevision = kmBase + incrementoKm,
                            fechaProximaITV = calendarItv.timeInMillis
                        )

                        viewModel.insertarVehiculo(nuevoVehiculo)
                        onNavigateBack()
                    }
                },
                containerColor = if (datosValidos) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
            ) {
                Icon(Icons.Filled.Check, contentDescription = "Guardar unidad")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // 1. Tipo de Unidad
            ExposedDropdownMenuBox(
                expanded = tipoVehiculoExpanded,
                onExpandedChange = { tipoVehiculoExpanded = !tipoVehiculoExpanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = tipoVehiculoSeleccionado,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Categoría de Vehículo") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = tipoVehiculoExpanded)
                    },
                    modifier = Modifier
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable, true)
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = tipoVehiculoExpanded,
                    onDismissRequest = { tipoVehiculoExpanded = false }
                ) {
                    opcionesVehiculo.forEach { opcion ->
                        DropdownMenuItem(
                            text = { Text(opcion) },
                            onClick = {
                                tipoVehiculoSeleccionado = opcion
                                tipoVehiculoExpanded = false
                            }
                        )
                    }
                }
            }

            // 2. Marca y Modelo
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = marca,
                    onValueChange = { marca = it },
                    label = { Text("Marca") },
                    modifier = Modifier.weight(1f)
                )

                OutlinedTextField(
                    value = modelo,
                    onValueChange = { modelo = it },
                    label = { Text("Modelo") },
                    modifier = Modifier.weight(1f)
                )
            }

            // 3. Selector de Fecha de Matriculación
            OutlinedTextField(
                value = fechaMatriculacionStr.ifEmpty { "Seleccionar fecha de matriculación..." },
                onValueChange = {},
                readOnly = true,
                label = { Text("Fecha de Matriculación") },
                trailingIcon = {
                    IconButton(onClick = { mostrarSelectorFecha = true }) {
                        Icon(Icons.Filled.DateRange, contentDescription = "Abrir calendario")
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { mostrarSelectorFecha = true },
                enabled = false,
                colors = OutlinedTextFieldDefaults.colors(
                    disabledTextColor = MaterialTheme.colorScheme.onSurface,
                    disabledBorderColor = MaterialTheme.colorScheme.outline,
                    disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )

            // 4. Kilometraje Actual
            OutlinedTextField(
                value = kmActuales,
                onValueChange = { kmActuales = it },
                label = { Text("Odómetro Inicial (KM)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            // 5. Matrícula
            OutlinedTextField(
                value = matricula,
                onValueChange = { matricula = it },
                label = { Text("Matrícula (Identificador Único)") },
                isError = matricula.isBlank() || matriculaDuplicada,
                modifier = Modifier.fillMaxWidth()
            )

            // 6. Nombre de Identificación
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Alias / Nombre de Unidad") },
                isError = nombre.isBlank(),
                modifier = Modifier.fillMaxWidth()
            )

            if (matriculaDuplicada) {
                Text(
                    text = "⚠️ Error: Esta matrícula ya se encuentra registrada en el sistema.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold
                )
            } else if (!camposRellenos) {
                Text(
                    text = "Campos obligatorios: Es necesario asignar un alias y una matrícula.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            } else if (!fechaValida) {
                Text(
                    text = "Aviso: Debe especificar la fecha de matriculación para calcular la ITV.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }

    if (mostrarSelectorFecha) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { mostrarSelectorFecha = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val adjustedMillis = millis + (Calendar.getInstance().timeZone.getOffset(millis))
                        fechaMatriculacionMillis = adjustedMillis
                    }
                    mostrarSelectorFecha = false
                }) {
                    Text("CONFIRMAR")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarSelectorFecha = false }) {
                    Text("CANCELAR")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}