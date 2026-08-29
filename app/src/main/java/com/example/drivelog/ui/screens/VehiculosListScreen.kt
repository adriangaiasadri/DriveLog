package com.example.drivelog.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.drivelog.data.local.GastoEntity
import com.example.drivelog.data.local.VehiculoEntity
import com.example.drivelog.viewmodel.VehiculoViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehiculosListScreen(
    viewModel: VehiculoViewModel,
    gastoViewModel: com.example.drivelog.viewmodel.GastoViewModel,
    onNavigateToFormulario: () -> Unit,
    onBackClick: () -> Unit,
    onNavigateToGastos: (Int) -> Unit
) {
    val vehiculos by viewModel.vehiculos.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mi Flota") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver atrás"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateToFormulario) {
                Icon(Icons.Filled.Add, contentDescription = "Añadir Vehículo")
            }
        }
    ) { innerPadding ->
        if (vehiculos.isEmpty()) {
            Text(
                text = "No hay vehículos registrados.",
                modifier = Modifier.padding(innerPadding).padding(16.dp)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(vehiculos) { vehiculo ->
                    val gastosVehiculo by gastoViewModel.obtenerGastos(vehiculo.id).collectAsState(initial = emptyList())

                    VehiculoCard(
                        vehiculo = vehiculo,
                        gastos = gastosVehiculo,
                        onDeleteClick = { viewModel.eliminarVehiculo(vehiculo) },
                        onNavigateToGastos = onNavigateToGastos,
                        onRenovarItvClick = { viewModel.renovarITV(vehiculo) } // Conexión del evento al ViewModel
                    )
                }
            }
        }
    }
}

@Composable
fun VehiculoCard(
    vehiculo: VehiculoEntity,
    gastos: List<GastoEntity>,
    onDeleteClick: () -> Unit,
    onNavigateToGastos: (Int) -> Unit,
    onRenovarItvClick: () -> Unit // Nuevo parámetro para delegar el clic
) {
    var expandido by remember { mutableStateOf(false) }

    val ahora = System.currentTimeMillis()
    val treintaDiasMillis = 30L * 24 * 60 * 60 * 1000
    val itvProximaOVencida = vehiculo.fechaProximaITV - ahora <= treintaDiasMillis
    val revisionSuperada = vehiculo.kmActuales >= vehiculo.kmProximaRevision

    val colorAlerta = if (itvProximaOVencida || revisionSuperada) {
        MaterialTheme.colorScheme.errorContainer
    } else {
        MaterialTheme.colorScheme.surface
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expandido = !expandido },
        colors = CardDefaults.cardColors(containerColor = colorAlerta),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = vehiculo.nombre,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDeleteClick) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = "Eliminar vehículo",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            if (!expandido && (itvProximaOVencida || revisionSuperada)) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "⚠️ ¡Atención requerida (ITV o Revisión)!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Bold
                )
            }

            if (expandido) {
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "${vehiculo.marca} ${vehiculo.modelo} - ${vehiculo.matricula}",
                    style = MaterialTheme.typography.bodyMedium
                )

                val formatoFecha = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }
                val fechaMatriculacionFormateada = remember(vehiculo.fechaMatriculacion) {
                    formatoFecha.format(Date(vehiculo.fechaMatriculacion))
                }

                Text(
                    text = "Matriculado: $fechaMatriculacionFormateada | Tipo: ${vehiculo.tipoVehiculo}",
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Km actuales: ${vehiculo.kmActuales}",
                    style = MaterialTheme.typography.bodySmall
                )

                Text(
                    text = "Próxima revisión: ${vehiculo.kmProximaRevision} km",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (revisionSuperada) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (revisionSuperada) FontWeight.Bold else FontWeight.Normal
                )

                val fechaITV = remember(vehiculo.fechaProximaITV) {
                    formatoFecha.format(Date(vehiculo.fechaProximaITV))
                }

                Text(
                    text = "Próxima ITV: $fechaITV",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (itvProximaOVencida) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    fontWeight = if (itvProximaOVencida) FontWeight.Bold else FontWeight.Normal
                )

                // Botón integrado en la vista
                Button(
                    onClick = onRenovarItvClick,
                    modifier = Modifier.padding(top = 8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text(text = "ITV del año en curso OK")
                }

                Spacer(modifier = Modifier.height(8.dp))

                val anioActual = Calendar.getInstance().get(Calendar.YEAR)
                val gastoAnioActual = gastos.filter { gasto ->
                    val cal = Calendar.getInstance().apply { timeInMillis = gasto.fechaGasto }
                    cal.get(Calendar.YEAR) == anioActual
                }.sumOf { it.importe }

                Text(
                    text = "Gasto total año $anioActual: ${String.format(Locale.getDefault(), "%.2f", gastoAnioActual)} €",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = { onNavigateToGastos(vehiculo.id) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Gestionar y Ver Gastos")
                }
            }
        }
    }
}